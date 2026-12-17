package id.niumination.qurananak.tts

/*
 * REFERENSI G1 — unit test untuk logika pemilihan voice (tanpa engine TTS nyata).
 * `android.speech.tts.Voice` tidak bisa diinstansiasi di unit test JVM biasa (butuh android.jar
 * stub yang melempar "not mocked"). Karena itu logika murni di TtsHelper dipisah ke fungsi top-level
 * yang menerima daftar sederhana `CandidateVoice(localeTag, quality, needsNetwork)` — TtsHelper
 * memetakan Voice → CandidateVoice sebelum memanggilnya.
 *
 * Kalau di repo kamu TtsHelper sudah mengembalikan `Voice`, buat adapter kecil:
 *   fun Voice.toCandidate() = CandidateVoice(locale.toLanguageTag(), quality, isNetworkConnectionRequired)
 */

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

// --- Kontrak murni yang direkomendasikan (taruh di TtsHelper.kt atau file terpisah) ---
data class CandidateVoice(val localeTag: String, val quality: Int, val needsNetwork: Boolean)

object TtsVoicePolicy {
    private val ORDER = listOf("ar-SA", "ar-EG", "ar-XA")

    fun pick(voices: List<CandidateVoice>): CandidateVoice? {
        val arabic = voices.filter { it.localeTag.startsWith("ar", ignoreCase = true) }
        if (arabic.isEmpty()) return null
        val offline = arabic.filter { !it.needsNetwork }
        val pool = offline.ifEmpty { arabic }
        // 1) sesuai urutan kandidat, 2) kualitas tertinggi, 3) stabil by tag
        return pool.sortedWith(
            compareBy(
                { v -> ORDER.indexOfFirst { it.equals(v.localeTag, true) }.let { if (it == -1) Int.MAX_VALUE else it } },
                { v -> -v.quality },
                { v -> v.localeTag.lowercase() }
            )
        ).firstOrNull()
    }
}

class TtsVoiceSelectionTest {

    @Test fun `prefers ar-SA when all present`() {
        val v = TtsVoicePolicy.pick(listOf(
            CandidateVoice("ar-EG", 400, false),
            CandidateVoice("ar-SA", 300, false),
            CandidateVoice("ar-XA", 500, false),
        ))
        assertEquals("ar-SA", v?.localeTag)
    }

    @Test fun `falls back to ar-EG when ar-SA missing`() {
        val v = TtsVoicePolicy.pick(listOf(
            CandidateVoice("en-US", 500, false),
            CandidateVoice("ar-EG", 300, false),
        ))
        assertEquals("ar-EG", v?.localeTag)
    }

    @Test fun `accepts generic ar-XA when no region is available`() {
        val v = TtsVoicePolicy.pick(listOf(CandidateVoice("ar-XA", 300, false)))
        assertEquals("ar-XA", v?.localeTag)
    }

    @Test fun `offline voice beats online even if candidate order says otherwise`() {
        // ar-SA online saja, ar-EG offline tersedia → pilih offline
        val v = TtsVoicePolicy.pick(listOf(
            CandidateVoice("ar-SA", 500, true),
            CandidateVoice("ar-EG", 300, false),
        ))
        assertEquals("ar-EG", v?.localeTag)
    }

    @Test fun `uses network voice only when nothing offline exists`() {
        val v = TtsVoicePolicy.pick(listOf(CandidateVoice("ar-SA", 300, true)))
        assertEquals("ar-SA", v?.localeTag)
    }

    @Test fun `other arabic locale is accepted`() {
        val v = TtsVoicePolicy.pick(listOf(
            CandidateVoice("fr-FR", 500, false),
            CandidateVoice("ar-MA", 300, false),
        ))
        assertEquals("ar-MA", v?.localeTag)
    }

    @Test fun `returns null when no arabic voice exists — never falls back silently`() {
        assertNull(TtsVoicePolicy.pick(listOf(
            CandidateVoice("en-US", 500, false),
            CandidateVoice("id-ID", 500, false),
        )))
    }

    @Test fun `returns null for empty or missing voice list`() {
        assertNull(TtsVoicePolicy.pick(emptyList()))
    }
}
