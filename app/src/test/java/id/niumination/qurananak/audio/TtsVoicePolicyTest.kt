package id.niumination.qurananak.audio

import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * v0.2.1 (G1) — unit test logika murni pemilihan voice Arab (TtsVoicePolicy).
 * Tanpa tipe Android → berjalan di JVM biasa (testDebugUnitTest).
 */
class TtsVoicePolicyTest {

    private fun pick(
        tags: List<String>,
        quality: List<Int> = tags.map { 300 },
        net: List<Boolean> = tags.map { false },
    ): String? = TtsVoicePolicy.pickIndex(tags, quality, net).let { if (it < 0) null else tags[it] }

    @Test
    fun prefersArSaWhenAllCandidatesPresent() {
        assertEquals("ar-SA", pick(listOf("ar-EG", "ar-SA", "ar-XA")))
    }

    @Test
    fun fallsBackToArEgWhenArSaMissing() {
        assertEquals("ar-EG", pick(listOf("en-US", "ar-EG")))
    }

    @Test
    fun acceptsArXaWhenNoRegionalVoiceAvailable() {
        assertEquals("ar-XA", pick(listOf("ar-XA")))
    }

    @Test
    fun offlineVoiceBeatsOnlineCandidateEvenWhenOrderSaysOtherwise() {
        // ar-SA online, ar-EG offline → pilih ar-EG (D5)
        assertEquals("ar-EG", pick(listOf("ar-SA", "ar-EG"), net = listOf(true, false)))
    }

    @Test
    fun higherQualityWinsWithinSameLocale() {
        // dua voice ar-SA, kualitas 300 vs 500 → indeks 1 yang dipilih
        assertEquals(1, TtsVoicePolicy.pickIndex(listOf("ar-SA", "ar-SA"), listOf(300, 500), listOf(false, false)))
        // seri kualitas & tag sama → indeks pertama (deterministik)
        assertEquals(0, TtsVoicePolicy.pickIndex(listOf("ar-EG", "ar-EG"), listOf(400, 400), listOf(false, false)))
        // locale lain (ar-MA) kalah dari kandidat ar-EG meski kualitasnya lebih tinggi
        assertEquals("ar-EG", pick(listOf("ar-MA", "ar-EG"), quality = listOf(500, 300)))
    }

    @Test
    fun otherArabicLocaleAcceptedAfterCandidates() {
        assertEquals("ar-MA", pick(listOf("fr-FR", "ar-MA")))
    }

    @Test
    fun noArabicVoiceReturnsNullNeverFallsBackSilently() {
        assertEquals(null, pick(listOf("en-US", "id-ID")))
        assertEquals(null, pick(emptyList()))
    }

    @Test
    fun arabicPrefixEdgeCases() {
        // "arq" bukan bahasa Arab; "ar" dan "ar_EG" adalah Arab
        assertEquals(null, pick(listOf("arq-DZ")))
        assertEquals("ar", pick(listOf("ar")))
        assertEquals("ar_EG", pick(listOf("ar_EG")))
    }

    @Test
    fun allArabicVoicesRequiringNetworkAreNeverPicked() {
        // Semua voice Arab butuh jaringan → tidak ada yang boleh dipilih (D5).
        assertEquals(null, pick(listOf("ar-SA", "ar-EG"), net = listOf(true, true)))
        assertEquals(-1, TtsVoicePolicy.pickIndex(listOf("ar-SA"), listOf(300), listOf(true)))
        // policy() melaporkan kondisi yang sama supaya pemanggil menampilkan pesan pasang data.
        assertEquals(
            TtsVoicePolicy.Result.NONE_WITH_OFFLINE,
            TtsVoicePolicy.policy(listOf("ar-SA"), listOf(true)),
        )
    }

    @Test
    fun policyReportsOfflineAvailability() {
        assertEquals(
            TtsVoicePolicy.Result.OK,
            TtsVoicePolicy.policy(listOf("ar-SA", "ar-EG"), listOf(true, false)),
        )
        assertEquals(
            TtsVoicePolicy.Result.NONE_WITH_OFFLINE,
            TtsVoicePolicy.policy(listOf("ar-SA"), listOf(true)),
        )
        assertEquals(
            TtsVoicePolicy.Result.NONE_AT_ALL,
            TtsVoicePolicy.policy(emptyList(), emptyList()),
        )
    }
}
