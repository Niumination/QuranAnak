// file: TtsHelper.kt — text-to-speech perangkat untuk contoh sebutan (fallback).
// Jalur utama suara adalah berkas qari (AudioRepository + QariPlayer). TTS hanya
// dipakai bila audio qari belum tersedia. Kualitas TTS Arab SEPENUHNYA bergantung
// pada data suara Arab yang terpasang di mesin TTS HP: tanpa data itu, teks Arab
// dibaca dengan pelafalan yang salah. UI menampilkan peringatan + tombol pasang.
//
// v0.2.1 (G1) — perubahan terhadap 2e19b9b:
//   D1/D2  <queries> TTS_SERVICE ada di AndroidManifest.xml (wajib sejak Android 11)
//   D3     kandidat locale: ar-SA → ar-EG → ar-XA → Arab lain; kualitas tertinggi dulu
//   D4     pilih lewat getVoices() + setVoice() (bukan setLanguage() saja)
//   D5     HANYA voice offline yang dipakai (voice ber-jaringan tidak pernah dipakai —
//          aplikasi tidak mengirim teks ke layanan TTS online; privasi + tanpa internet)
//   D6     refresh() dipanggil saat app kembali ke depan (LifecycleEventObserver di UI)
//   D7     speak* MENUNGGU onInit SUCCESS: permintaan diantrekan, tidak ada race
//   D8     UtteranceProgressListener → callback ke main thread (status "sedang bicara")
//   D9     shutdown() selalu memanggil tts.shutdown(), juga saat onInit belum selesai
//   D10    onInit != SUCCESS → state ERROR + pesan + tombol pengaturan (bukan diam)
//   D11    setLanguage/setVoice SEBELUM setSpeechRate
//   D13    TIDAK ADA fallback diam-diam: tanpa voice Arab, teks Arab TIDAK dibacakan
//          dengan locale default (di v0.2.0 bisa terbaca dengan pelafalan Indonesia)
package id.niumination.qurananak.audio

import android.content.Context
import android.content.Intent
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.speech.tts.Voice
import java.util.Locale
import java.util.UUID

class TtsHelper(context: Context) : TextToSpeech.OnInitListener {

    enum class State { INITIALIZING, READY_AR, READY_NO_ARABIC_VOICE, ERROR, SHUTDOWN }

    data class Status(
        val state: State,
        val engine: String? = null,
        val voiceName: String? = null,
        val voiceLocale: String? = null,
        val needsNetwork: Boolean? = null,
        val message: String = "",
    )

    interface Listener {
        fun onStatus(status: Status)
        fun onSpeakingChanged(speaking: Boolean)
        fun onError(message: String)
    }

    /** Semua callback dikirim di main thread (dipasang UI di DisposableEffect). */
    var listener: Listener? = null

    private val main = Handler(Looper.getMainLooper())

    @Volatile
    private var tts: TextToSpeech? = null

    @Volatile
    private var ready: Boolean = false

    @Volatile
    private var released: Boolean = false

    /** Suara Arab terpilih (offline), null bila tidak ada suara Arab offline. */
    @Volatile
    private var arabicVoice: Voice? = null

    /** true bila voice Arab ADA tetapi SEMUANYA butuh jaringan (tidak dipakai — D5). */
    @Volatile
    private var networkOnly: Boolean = false

    @Volatile
    private var arabicMissingData: Boolean = false

    @Volatile
    private var status: Status = Status(State.INITIALIZING, message = "Menyiapkan mesin TTS…")

    private var pendingArabic: String? = null
    private var pendingArabicRepeat: Int = 1
    private var pendingChunk: Pair<String, String>? = null   // (glyph, name)
    private var pendingIndonesian: String? = null

    init {
        // Konstruktor tetap memulai TTS seperti v0.2.0; perbedaan: onInit gagal tidak
        // lagi diam (D10) dan semua speak* menunggu onInit SUCCESS (D7).
        tts = TextToSpeech(context.applicationContext, this)
    }

    // ------------------------------------------------------------------ init

    override fun onInit(status: Int) {
        if (released) return
        if (status != TextToSpeech.SUCCESS) {                    // D10
            ready = false
            pendingArabic = null
            pendingArabicRepeat = 1
            pendingChunk = null
            pendingIndonesian = null
            val message = "Mesin TTS tidak tersedia. Pasang/pilih mesin TTS di pengaturan."
            update(Status(State.ERROR, message = message))
            main.post { listener?.onError(message) }
            return
        }
        ready = true
        val t = tts ?: return
        runCatching {
            t.setOnUtteranceProgressListener(object : UtteranceProgressListener() {   // D8
                override fun onStart(utteranceId: String?) {
                    main.post { listener?.onSpeakingChanged(true) }
                }

                override fun onDone(utteranceId: String?) {
                    main.post { listener?.onSpeakingChanged(false) }
                }

                @Deprecated("Deprecated in Java")
                override fun onError(utteranceId: String?) {
                    main.post { onUtteranceError() }
                }

                override fun onError(utteranceId: String?, errorCode: Int) {
                    main.post { onUtteranceError() }
                }
            })
        }
        applyArabicVoice()
        // Permintaan yang diantrekan sebelum onInit SUCCESS (D7) dijalankan berurutan.
        val ok = arabicVoice != null
        pendingArabic?.let { text ->
            val times = pendingArabicRepeat
            pendingArabic = null
            pendingArabicRepeat = 1
            if (ok) speakNow(text, times) else tellMissingVoice()
        }
        pendingChunk?.let { (g, n) ->
            pendingChunk = null
            if (ok) speakNowChunk(g, n) else tellMissingVoice()
        }
        pendingIndonesian?.let { pendingIndonesian = null; speakNowIndonesian(it) }
    }

    private fun onUtteranceError() {
        listener?.onSpeakingChanged(false)
        listener?.onError("Gagal membacakan. Coba tekan lagi atau periksa mesin TTS di pengaturan.")
    }

    // ----------------------------------------------------- pemilihan voice

    /**
     * Baca ulang getVoices(), pilih voice Arab terbaik, terapkan SEBELUM speechRate (D11).
     * @return true bila voice Arab offline berhasil dipasang.
     */
    private fun applyArabicVoice(): Boolean {
        val t = tts ?: return false
        val (voice, onlyNetwork) = evaluateArabicVoice(runCatching { t.voices }.getOrNull())
        arabicVoice = voice
        networkOnly = onlyNetwork
        arabicMissingData = runCatching {
            t.isLanguageAvailable(Locale("ar")) == TextToSpeech.LANG_MISSING_DATA
        }.getOrDefault(false)
        val v = voice
        if (v == null) {
            update(noArabicStatus())
            return false
        }
        t.setLanguage(v.locale)                                  // D11: locale dulu …
        runCatching { t.voice = v }                              // … lalu voice (D4)
        t.setSpeechRate(safeRate(ARABIC_RATE))
        update(okStatus())
        return true
    }

    /** D6 — dipanggil saat aplikasi kembali ke depan (setelah user memasang data suara Arab). */
    fun refresh() {
        if (!ready || released) return
        applyArabicVoice()
    }

    // ---------------------------------------------------------------- bicara

    fun speakArabic(text: String) {
        if (released) return
        if (!ready) {                                           // D7: antre sampai onInit
            pendingArabic = text
            pendingArabicRepeat = 1
            return
        }
        if (arabicVoice == null) {                               // D13: jangan baca dengan locale default
            update(noArabicStatus())
            tellMissingVoice()
            return
        }
        speakNow(text)
    }

    /** Baca teks Arab berulang [times] kali: ucapan pertama QUEUE_FLUSH, sisanya QUEUE_ADD. */
    fun speakArabicRepeated(text: String, times: Int) {
        if (released || times <= 0) return
        if (!ready) {                                           // D7: antre sampai onInit
            pendingArabic = text
            pendingArabicRepeat = times
            return
        }
        if (arabicVoice == null) {                               // D13: tanpa voice Arab jangan baca
            update(noArabicStatus())
            tellMissingVoice()
            return
        }
        speakNow(text, times)
    }

    private fun speakNow(text: String, times: Int = 1) {
        val t = tts ?: return
        val v = arabicVoice ?: return
        t.setLanguage(v.locale)
        runCatching { t.voice = v }                              // D4: voice Arab eksplisit tiap kali
        t.setSpeechRate(safeRate(ARABIC_RATE))                   // D11: setelah voice/locale
        for (i in 0 until times) {
            val mode = if (i == 0) TextToSpeech.QUEUE_FLUSH else TextToSpeech.QUEUE_ADD
            t.speak(text, mode, null, "qa-ar-" + UUID.randomUUID())
        }
    }

    fun speakIndonesian(text: String) {
        if (released) return
        if (!ready) { pendingIndonesian = text; return }
        speakNowIndonesian(text)
    }

    private fun speakNowIndonesian(text: String) {
        val t = tts ?: return
        t.setLanguage(Locale("id", "ID"))
        t.setSpeechRate(safeRate(0.95f))
        t.speak(text, TextToSpeech.QUEUE_FLUSH, null, "qa-id-" + UUID.randomUUID())
    }

    /** Sebutan huruf Arab lalu namanya dalam Bahasa Indonesia. */
    fun speakLetter(glyph: String, name: String) {
        if (released) return
        if (!ready) { pendingChunk = glyph to name; return }
        if (arabicVoice == null) {                               // D13: tanpa voice Arab, jangan baca glyph
            update(noArabicStatus())
            tellMissingVoice()
            return
        }
        speakNowChunk(glyph, name)
    }

    private fun speakNowChunk(glyph: String, name: String) {
        val t = tts ?: return
        val v = arabicVoice ?: return
        t.setLanguage(v.locale)
        runCatching { t.voice = v }
        t.setSpeechRate(safeRate(0.7f))
        t.speak(glyph, TextToSpeech.QUEUE_FLUSH, null, "qa-letter-ar-" + UUID.randomUUID())
        // Nama huruf (Indonesia) disisipkan setelah glyph — sama seperti perilaku v0.2.0.
        t.setLanguage(Locale("id", "ID"))
        t.setSpeechRate(safeRate(0.95f))
        t.speak(name, TextToSpeech.QUEUE_ADD, null, "qa-letter-id-" + UUID.randomUUID())
    }

    private fun tellMissingVoice() {
        val msg = if (networkOnly)
            "Suara Arab di HP ini hanya tersedia online dan aplikasi tidak memakai TTS online — pasang data suara Arab offline."
        else "Pasang dulu data suara Arab (tombol \uD83D\uDD08 Pasang Suara Arab)."
        main.post { listener?.onError(msg) }
    }

    // ------------------------------------------------------------ status/aksen

    private fun okStatus(): Status {
        val v = arabicVoice ?: return noArabicStatus()
        return Status(
            state = State.READY_AR,
            engine = runCatching { tts?.defaultEngine }.getOrNull(),
            voiceName = v.name,
            voiceLocale = v.locale.toLanguageTag(),
            needsNetwork = v.isNetworkConnectionRequired,
            message = "Suara Arab siap",
        )
    }

    private fun noArabicStatus(): Status = Status(
        state = State.READY_NO_ARABIC_VOICE,
        engine = runCatching { tts?.defaultEngine }.getOrNull(),
        message = if (networkOnly)
            "Suara Arab hanya tersedia secara online di mesin TTS ini. Pasang data suara Arab offline di pengaturan TTS."
        else "Belum ada suara Arab di mesin TTS perangkat. Pasang data suara Arab.",
    )

    private fun update(s: Status) {
        status = s
        main.post { listener?.onStatus(s) }
    }

    /** Jaga speech rate tetap di atas batas bawah yang masih terdengar jelas. */
    private fun safeRate(rate: Float): Float = rate.coerceAtLeast(MIN_SAFE_RATE)

    fun currentStatus(): Status = status

    /** Ada suara Arab offline terpasang yang bisa dipakai? Bila false → UI menampilkan tombol pasang. */
    fun arabicVoiceAvailable(): Boolean = arabicVoice != null

    /** True bila voice Arab ADA tetapi semuanya butuh jaringan (tidak dipakai — D5). */
    fun arabicNetworkOnly(): Boolean = arabicVoice == null && networkOnly

    /** Nama suara Arab yang dipakai, untuk ditampilkan di dasbor orang tua. */
    fun arabicVoiceName(): String? = arabicVoice?.let { "${it.name} (${it.locale})" }

    /** True bila mesin TTS melaporkan data suara Arab belum terpasang. */
    fun arabicMissingData(): Boolean = arabicMissingData

    fun stop() {
        runCatching { tts?.stop() }
        main.post { listener?.onSpeakingChanged(false) }
    }

    /** D9 — selalu memanggil shutdown(), juga bila onInit belum/tidak pernah SUCCESS. */
    fun shutdown() {
        released = true
        ready = false
        runCatching { tts?.stop() }
        runCatching { tts?.shutdown() }
        tts = null
        status = Status(State.SHUTDOWN, message = "TTS dimatikan")
    }

    /** Pengaturan TTS: intent resmi ACTION_INSTALL_TTS_DATA dulu, lalu Settings (D10). */
    fun openTtsSettings(context: Context) {
        val candidates = listOf(
            Intent(TextToSpeech.Engine.ACTION_INSTALL_TTS_DATA),
            Intent("com.android.settings.TTS_SETTINGS"),
            Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS),
            Intent(Settings.ACTION_SETTINGS),
        )
        for (i in candidates) {
            try {
                context.startActivity(i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                return
            } catch (_: Exception) { /* coba berikutnya */ }
        }
        listener?.onError("Buka: Pengaturan → Aksesibilitas → Text-to-speech → pasang data suara Arab.")
    }

    companion object {
        const val ARABIC_RATE = 0.78f
        const val MIN_SAFE_RATE = 0.60f
    }

    /**
     * Petakan daftar Voice Android → (voice terpilih, hanyaJaringan).
     * Logika inti ada di [TtsVoicePolicy] (murni, bisa diuji tanpa android.jar).
     */
    private fun evaluateArabicVoice(voices: Collection<Voice>?): Pair<Voice?, Boolean> {
        val arabic = voices.orEmpty().filter { it.locale.language == "ar" }
        if (arabic.isEmpty()) return null to false
        val tags = arabic.map { it.locale.toLanguageTag() }
        val quality = arabic.map { it.quality }
        val net = arabic.map { it.isNetworkConnectionRequired }
        if (TtsVoicePolicy.policy(tags, net) != TtsVoicePolicy.Result.OK) return null to true
        val idx = TtsVoicePolicy.pickIndex(tags, quality, net)
        val v = arabic.getOrNull(idx) ?: return null to true
        return if (v.isNetworkConnectionRequired) null to true else v to false
    }
}
