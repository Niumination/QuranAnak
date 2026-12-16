// file: TtsHelper.kt — text-to-speech perangkat untuk contoh sebutan (fallback).
// Jalur utama suara adalah berkas qari (AudioRepository + QariPlayer). TTS hanya
// dipakai bila audio qari belum tersedia. Kualitas TTS Arab SEPENUHNYA bergantung
// pada data suara Arab yang terpasang di mesin TTS HP: tanpa data itu, teks Arab
// dibaca dengan pelafalan yang salah. UI menampilkan peringatan + tombol pasang.
package id.niumination.qurananak.audio

import android.content.Context
import android.speech.tts.TextToSpeech
import android.speech.tts.Voice
import java.util.Locale

class TtsHelper(context: Context) : TextToSpeech.OnInitListener {
    private val tts: TextToSpeech = TextToSpeech(context.applicationContext, this)

    @Volatile
    private var ready: Boolean = false

    /** Suara Arab terpilih, null bila tidak ada suara Arab sama sekali. */
    @Volatile
    private var arabicVoice: Voice? = null

    @Volatile
    private var arabicMissingData: Boolean = false

    override fun onInit(status: Int) {
        ready = status == TextToSpeech.SUCCESS
        if (!ready) return
        tts.setSpeechRate(0.78f)
        tts.setPitch(1.0f)
        pickArabicVoice()
    }

    /**
     * Pilih suara Arab terbaik yang ada di perangkat: utamakan ar-SA, lalu ar-EG,
     * lalu suara Arab lain yang tidak butuh jaringan. Tanpa data suara Arab,
     * teks Arab akan dibaca dengan pelafalan Indonesia yang keliru.
     */
    private fun pickArabicVoice() {
        val voices = runCatching { tts.voices }.getOrNull().orEmpty()
        val arabic = voices.filter { it.locale.language == "ar" && !it.isNetworkConnectionRequired }
        arabicVoice = arabic.firstOrNull { it.locale.country == "SA" }
            ?: arabic.firstOrNull { it.locale.country == "EG" }
            ?: arabic.firstOrNull()
        arabicVoice?.let { runCatching { tts.voice = it } }
        arabicMissingData = runCatching { tts.isLanguageAvailable(Locale("ar")) }
            .getOrDefault(TextToSpeech.LANG_NOT_SUPPORTED) == TextToSpeech.LANG_MISSING_DATA
    }

    /** Ada suara Arab terpasang? Bila false, UI menampilkan tombol pasang suara. */
    fun arabicVoiceAvailable(): Boolean = arabicVoice != null

    /** Nama suara Arab yang dipakai, untuk ditampilkan di dasbor orang tua. */
    fun arabicVoiceName(): String? = arabicVoice?.let { "${it.name} (${it.locale})" }

    /** True bila mesin TTS melaporkan data suara Arab belum terpasang. */
    fun arabicMissingData(): Boolean = arabicMissingData

    private fun speakWith(text: String, locale: Locale, queueMode: Int, id: String) {
        if (!ready) return
        tts.language = locale
        tts.speak(text, queueMode, null, id)
    }

    fun speakArabic(text: String) {
        if (!ready) return
        val voice = arabicVoice
        if (voice != null) runCatching { tts.voice = voice }
        tts.setSpeechRate(0.78f)
        tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, "qa-ar")
    }

    fun speakIndonesian(text: String) {
        if (!ready) return
        tts.setSpeechRate(0.95f)
        speakWith(text, Locale("id", "ID"), TextToSpeech.QUEUE_FLUSH, "qa-id")
    }

    /** Sebutan huruf Arab lalu namanya dalam Bahasa Indonesia. */
    fun speakLetter(glyph: String, name: String) {
        if (!ready) return
        arabicVoice?.let { runCatching { tts.voice = it } }
        tts.setSpeechRate(0.7f)
        tts.speak(glyph, TextToSpeech.QUEUE_FLUSH, null, "qa-letter-ar")
        tts.setSpeechRate(0.95f)
        tts.language = Locale("id", "ID")
        tts.speak(name, TextToSpeech.QUEUE_ADD, null, "qa-letter-id")
    }

    fun stop() {
        if (ready) tts.stop()
    }

    fun shutdown() {
        if (ready) {
            tts.stop()
            tts.shutdown()
        }
    }
}
