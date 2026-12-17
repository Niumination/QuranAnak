// file: TtsVoicePolicy.kt — logika MURNI pemilihan voice Arab (tanpa tipe Android).
// Dipisah dari TtsHelper agar bisa diuji unit test JVM biasa (TtsVoicePolicyTest).
package id.niumination.qurananak.audio

object TtsVoicePolicy {

    enum class Result { OK, NONE_WITH_OFFLINE, NONE_AT_ALL }

    /** Urutan preferensi locale Arab (D3): ar-SA → ar-EG → ar-XA → Arab lain. */
    val CANDIDATE_TAGS: List<String> = listOf("ar-sa", "ar-eg", "ar-xa")

    /**
     * D5 — apakah kandidat voice Arab layak dipakai: harus ada minimal satu yang offline.
     * Aplikasi tidak pernah memakai voice ber-jaringan (tidak mengirim teks ke TTS online).
     */
    fun policy(candidateLocales: List<String>, needsNetwork: List<Boolean>): Result {
        if (candidateLocales.isEmpty()) return Result.NONE_AT_ALL
        if (candidateLocales.size != needsNetwork.size) return Result.NONE_WITH_OFFLINE
        return if (needsNetwork.any { !it }) Result.OK else Result.NONE_WITH_OFFLINE
    }

    /**
     * Pilih indeks kandidat voice Arab terbaik dari daftar paralel
     * (localeTag, quality, needsNetwork). Aturan: hanya locale bahasa "ar";
     * HANYA voice offline yang boleh terpilih (D5) — bila semua butuh jaringan, -1;
     * urut preferensi ar-SA → ar-EG → ar-XA → locale Arab lain (D3);
     * kualitas tertinggi dulu; seri → tag lebih kecil (deterministik). -1 bila tidak ada.
     */
    fun pickIndex(localeTags: List<String>, qualities: List<Int>, needsNetwork: List<Boolean>): Int {
        if (localeTags.isEmpty() || localeTags.size != qualities.size || localeTags.size != needsNetwork.size) return -1
        val arabic = localeTags.indices.filter { i ->
            val tag = localeTags[i].lowercase()
            tag == "ar" || tag.startsWith("ar-") || tag.startsWith("ar_")
        }
        if (arabic.isEmpty()) return -1
        val pool = arabic.filter { !needsNetwork[it] }
        if (pool.isEmpty()) return -1                              // D5: TTS online tidak pernah dipakai
        return pool.sortedWith(
            compareBy(
                { i -> CANDIDATE_TAGS.indexOfFirst { it.equals(localeTags[i], ignoreCase = true) }.let { if (it == -1) Int.MAX_VALUE else it } },
                { i -> -qualities[i] },
                { i -> localeTags[i].lowercase() },
            )
        ).first()
    }
}
