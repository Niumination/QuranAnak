package id.niumination.qurananak.tts

/*
 * REFERENSI G1 — TtsHelper (v0.2.1) — JANGAN salin mentah tanpa mencocokkan nama paket & kelas
 * yang ada di repo. Ini acuan perilaku + kerangka; sesuaikan dengan kode nyata `TtsHelper`
 * (package, nama method, cara UI memanggil).
 *
 * Yang ditangani di sini (item audit D1–D13 dari 06-rencana-pengembangan/01-analisis-akar-masalah.md):
 *   D1/D2 manifest <queries> TTS_SERVICE — WAJIB di AndroidManifest (lihat AndroidManifest-snippet.xml)
 *   D3    kandidat locale: ar-SA → ar-EG → ar-XA → semua locale Arab lain
 *   D4    pakai getVoices() + setVoice() (bukan setLanguage() saja)
 *   D5    utamakan Voice offline (isNetworkConnectionRequired == false)
 *   D6    refresh() saat onResume — setelah user memasang data suara, voice baru dikenali tanpa restart
 *   D7    speak() selalu menunggu onInit(SUCCESS): antrekan permintaan
 *   D8    UtteranceProgressListener → callback state di main thread
 *   D9    shutdown() di onDestroy
 *   D10   onInit gagal → state ERROR + pesan (bukan diam)
 *   D11   setLanguage/setVoice SEBELUM setSpeechRate
 *   D13   TIDAK pernah fallback diam-diam ke locale non-Arab
 */

import android.content.Context
import android.content.Intent
import android.os.Handler
import android.os.Looper
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.speech.tts.Voice
import java.util.Locale
import java.util.UUID

class TtsHelper(context: Context) {

    enum class State { INITIALIZING, READY_AR, READY_NO_ARABIC_VOICE, ERROR, SHUTDOWN }

    data class Status(
        val state: State,
        val engine: String? = null,
        val voiceName: String? = null,
        val voiceLocale: String? = null,
        val needsNetwork: Boolean? = null,
        val message: String = ""
    )

    companion object {
        // D3 — urutan kandidat locale (murni data; diuji unit test lihat TtsVoiceSelectionTest)
        val CANDIDATE_LOCALES: List<Locale> = listOf(
            Locale.forLanguageTag("ar-SA"),
            Locale.forLanguageTag("ar-EG"),
            Locale.forLanguageTag("ar-XA"),
        )
        const val ARABIC_RATE = 0.78f      // untuk anak; batas bawah aman ~0.6
        const val MIN_SAFE_RATE = 0.60f
    }

    /** Logika murni — dipisah agar bisa diuji tanpa engine TTS. */
    fun pickBestArabicVoice(voices: Collection<Voice>?): Voice? {
        if (voices.isNullOrEmpty()) return null
        val arabic = voices.filter { it.locale.language == "ar" }
        if (arabic.isEmpty()) return null
        val offline = arabic.filter { !it.isNetworkConnectionRequired }
        val pool = offline.ifEmpty { arabic }   // D5: utamakan offline; jaringan hanya bila tak ada pilihan
        // urut sesuai CANDIDATE_LOCALES, lalu sisanya; dalam grup: kualitas lebih tinggi dulu
        val ordered = CANDIDATE_LOCALES.flatMap { want ->
            pool.filter { it.locale.toString().equals(want.toLanguageTag(), ignoreCase = true) }
                .sortedByDescending { it.quality }
        } + pool.filter { v -> CANDIDATE_LOCALES.none { it.toLanguageTag().equals(v.locale.toLanguageTag(), true) } }
                .sortedByDescending { it.quality }
        return ordered.firstOrNull()
    }

    interface Listener {
        fun onStatus(status: Status)
        fun onSpeakingChanged(speaking: Boolean)
        fun onError(message: String)
    }

    var listener: Listener? = null

    private val main = Handler(Looper.getMainLooper())
    private var tts: TextToSpeech? = null
    private var ready = false                       // D7: jangan speak() sebelum onInit SUCCESS
    private var pending: String? = null
    private var status: Status = Status(State.INITIALIZING)
    private var released = false

    // ---------- lifecycle ----------

    fun init() {
        if (tts != null) return
        tts = TextToSpeech(context) { code -> main.post { onInitResult(code) } }
    }

    /** D6 — panggil dari onResume layar: setelah user kembali dari pengaturan TTS. */
    fun refresh() {
        if (!ready) return
        evaluateVoicesAndApply(target = pending)   // baca ulang getVoices(); bisa saja baru dipasang
    }

    fun shutdown() {                                // D9
        released = true
        tts?.stop()
        tts?.shutdown()
        tts = null
        ready = false
        status = Status(State.SHUTDOWN, message = "TTS dimatikan")
        listener?.onStatus(status)
    }

    private fun onInitResult(code: Int) {
        if (released) return
        if (code != TextToSpeech.SUCCESS) {         // D10
            ready = false
            status = Status(State.ERROR, message = "Mesin TTS tidak tersedia. Pasang/pilih mesin TTS di pengaturan.")
            listener?.onStatus(status)
            return
        }
        ready = true
        val t = tts ?: return
        t.setOnUtteranceProgressListener(object : UtteranceProgressListener() {   // D8
            override fun onStart(utteranceId: String?) = main.post { listener?.onSpeakingChanged(true) }
            override fun onDone(utteranceId: String?) = main.post { listener?.onSpeakingChanged(false) }
            @Deprecated("Deprecated in Java")
            override fun onError(utteranceId: String?) = main.post {
                listener?.onSpeakingChanged(false); listener?.onError("Gagal membacakan ayat.")
            }
            override fun onError(utteranceId: String?, errorCode: Int) = main.post {
                listener?.onSpeakingChanged(false); listener?.onError("Gagal membacakan ayat.")
            }
        })
        val ok = evaluateVoicesAndApply(target = pending)
        pending = null
        if (!ok) {                                  // D13 — jujur: tidak ada voice Arab → jangan pakai default
            status = Status(State.READY_NO_ARABIC_VOICE, engine = t.defaultEngine,
                message = "Belum ada suara Arab di mesin TTS perangkat. Pasang data suara Arab.")
            listener?.onStatus(status)
        }
    }

    /**
     * Baca ulang getVoices(), pilih voice Arab terbaik, terapkan; bila ada target teks → baca.
     * @return true bila voice Arab berhasil diterapkan.
     */
    private fun evaluateVoicesAndApply(target: String?): Boolean {
        val t = tts ?: return false
        val v = pickBestArabicVoice(t.voices)      // bisa null: belum ada voice Arab
        if (v == null) {
            status = Status(State.READY_NO_ARABIC_VOICE, engine = t.defaultEngine,
                message = "Belum ada suara Arab di mesin TTS perangkat. Pasang data suara Arab.")
            listener?.onStatus(status)
            return false
        }
        t.setLanguage(v.locale)                    // D11: language/voice dulu
        val applied = t.setVoice(v)
        t.setSpeechRate(ARABIC_RATE.coerceAtLeast(MIN_SAFE_RATE))   // baru rate
        status = Status(
            state = State.READY_AR,
            engine = t.defaultEngine,
            voiceName = v.name,
            voiceLocale = v.locale.toLanguageTag(),
            needsNetwork = v.isNetworkConnectionRequired,
            message = if (v.isNetworkConnectionRequired) "Suara Arab (butuh internet)" else "Suara Arab siap"
        )
        listener?.onStatus(status)
        if (applied == TextToSpeech.SUCCESS && target != null) speakNow(target)
        return applied == TextToSpeech.SUCCESS
    }

    // ---------- bicara ----------

    fun speak(text: String) {
        if (released) return
        if (!ready) { pending = text; init(); return }     // D7: antre sampai onInit
        if (status.state == State.READY_NO_ARABIC_VOICE) {  // jangan baca dengan pelafalan default
            listener?.onError("Pasang dulu data suara Arab.")
            return
        }
        speakNow(text)
    }

    private fun speakNow(text: String) {
        val t = tts ?: return
        t.stop()
        t.speak(text, TextToSpeech.QUEUE_FLUSH, null, UUID.randomUUID().toString())
    }

    fun stop() { tts?.stop(); listener?.onSpeakingChanged(false) }

    fun currentStatus(): Status = status

    /** Intent pengaturan TTS. D10/K3: ACTION_TTS_SETTINGS tidak terdokumentasi stabil → fallback. */
    fun openTtsSettings(context: Context) {
        val candidates = listOf(
            Intent("com.android.settings.TTS_SETTINGS"),
            Intent(android.provider.Settings.ACTION_ACCESSIBILITY_SETTINGS),
            Intent(android.provider.Settings.ACTION_SETTINGS),
        )
        for (i in candidates) {
            try {
                context.startActivity(i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                return
            } catch (_: Exception) { /* coba berikutnya */ }
        }
        listener?.onError("Buka: Pengaturan → Aksesibilitas → Text-to-speech → pasang data suara Arab.")
    }
}
