// file: ProgressModels.kt — model badge & setoran QuranAnak.
// Semua label berbahasa Indonesia; id badge stabil karena disimpan di Room.
package id.niumination.qurananak.data

/** Satu badge pencapaian anak. [id] tidak boleh berubah setelah rilis. */
data class Badge(
    val id: String,
    val label: String,
    val emoji: String,
)

/** Satu baris setoran (hafalan) beserta status validasinya. */
data class SetoranEntry(
    val ayahId: String,
    val validated: Boolean,
)

/** Katalog badge dalam urutan tampil. */
val BADGES: List<Badge> = listOf(
    Badge("first-letter", "Huruf Pertama", "🔤"),
    Badge("letters-10", "Sepuluh Huruf", "🌟"),
    Badge("first-ayah", "Ayat Pertama", "📖"),
    Badge("surah-master", "Jagoan Surah", "🏆"),
    Badge("quiz-5", "Lima Kuis", "🧠"),
    Badge("stars-10", "Sepuluh Bintang", "⭐"),
)
