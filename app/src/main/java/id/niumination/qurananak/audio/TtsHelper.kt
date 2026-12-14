// file: TtsHelper.kt — text-to-speech perangkat untuk contoh sebutan.
// Catatan v0.1: kualitas TTS Arab bergantung mesin TTS HP. Contoh bacaan audio
// qari manusia adalah pekerjaan kurasi berikutnya; lihat docs/IDE-QURAN-ANAK.md.
package id.niumination.qurananak.audio

import android.content.Context
import android.speech.tts.TextToSpeech
import java.util.Locale

class TtsHelper(context: Context) : TextToSpeech.OnInitListener {
    private val tts: TextToSpeech = TextToSpeech(context.applicationContext, this)
    private var ready: Boolean = false

    override fun onInit(status: Int) {
        ready = status == TextToSpeech.SUCCESS
        if (ready) {
            tts.setSpeechRate(0.82f)
        }
    }

    private fun speakWith(text: String, locale: Locale, queueMode: Int, id: String) {
        if (!ready) return
        tts.language = locale
        tts.speak(text, queueMode, null, id)
    }

    fun speakArabic(text: String) =
        speakWith(text, Locale("ar"), TextToSpeech.QUEUE_FLUSH, "qa-ar")

    fun speakIndonesian(text: String) =
        speakWith(text, Locale("id", "ID"), TextToSpeech.QUEUE_FLUSH, "qa-id")

    /** Sebutan huruf Arab lalu namanya dalam Bahasa Indonesia. */
    fun speakLetter(glyph: String, name: String) {
        speakWith(glyph, Locale("ar"), TextToSpeech.QUEUE_FLUSH, "qa-letter-ar")
        speakWith(name, Locale("id", "ID"), TextToSpeech.QUEUE_ADD, "qa-letter-id")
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
