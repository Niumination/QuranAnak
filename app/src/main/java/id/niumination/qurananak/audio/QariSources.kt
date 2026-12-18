// file: QariSources.kt — sumber audio qari gratis untuk streaming per ayat.
// EveryAyah.com dioperasikan Quran Foundation; audio boleh diputar/diunduh
// dengan kredit Quran Foundation + qari, tanpa rehost (lihat Developer Terms
// Quran Foundation dan docs/SUMBER-RESMI-QURAN-AUDIO.md). Nama berkas di
// EveryAyah: {surah:03d}{ayah:03d}.mp3, tanpa potongan per kata.
package id.niumination.qurananak.audio

object QariSources {

    /** Qari murattal lambat dan jelas — cocok untuk anak yang sedang meniru. */
    const val RECITER_NAME: String = "Muhammad Shiddiq Al-Minshawi (murattal)"

    private const val RECITER_DIR: String = "Minshawy_Murattal_128kbps"
    private const val BASE_URL: String = "https://everyayah.com/data"

    /** Kredit yang wajib tampil di aplikasi saat audio ini dipakai. */
    const val CREDIT: String = "Audio qari: EveryAyah.com / Quran Foundation"

    /** URL streaming satu ayat penuh. Tidak menyimpan berkas di perangkat. */
    fun ayahUrl(surah: Int, ayah: Int): String =
        "%s/%s/%03d%03d.mp3".format(BASE_URL, RECITER_DIR, surah, ayah)
}
