// file: AudioRepository.kt — katalog + unduhan audio qari (lokal, atomik).
// Kontrak nama berkas (sama dengan tools/audio/ dan dokumen handoff):
//   ayat  : s{surah:03d}_a{ayah:03d}.mp3
//   potongan: s{surah:03d}_a{ayah:03d}_c{chunk}.mp3   (chunk mulai dari 1)
// Semua audio disimpan di filesDir/audio/. Tidak ada audio di APK; mode offline
// murni berarti folder kosong dan pemutar jatuh ke TTS.
package id.niumination.qurananak.audio

import android.content.Context
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.net.HttpURLConnection
import java.net.URL

class AudioRepository(context: Context) {

    private val appContext: Context = context.applicationContext
    private val audioDir: File = File(appContext.filesDir, "audio")

    /** Nama berkas kanonik. chunk == null untuk audio satu ayat penuh. */
    fun fileName(surah: Int, ayah: Int, chunk: Int? = null): String {
        require(surah >= 1) { "surah harus >= 1" }
        require(ayah >= 1) { "ayah harus >= 1" }
        if (chunk == null) return "s%03d_a%03d.mp3".format(surah, ayah)
        require(chunk >= 1) { "chunk mulai dari 1" }
        return "s%03d_a%03d_c%d.mp3".format(surah, ayah, chunk)
    }

    /**
     * Berkas lokal bila ada. Nama divalidasi: tanpa pemisah path dan tanpa ".."
     * supaya pemanggil tidak bisa keluar dari filesDir/audio.
     */
    fun localFile(fileName: String): File? {
        if (fileName.isBlank()) return null
        if (fileName.contains('/') || fileName.contains('\\') || fileName.contains("..")) return null
        val file = File(audioDir, fileName)
        return if (file.isFile) file else null
    }

    fun hasAyahAudio(surah: Int, ayah: Int): Boolean =
        localFile(fileName(surah, ayah)) != null

    fun hasChunkAudio(surah: Int, ayah: Int, chunk: Int): Boolean =
        localFile(fileName(surah, ayah, chunk)) != null

    /**
     * Unduh berkas yang belum ada untuk satu surah.
     *
     * [chunkCounts] diindeks per ayat: chunkCounts[ayah - 1] = jumlah potongan ayat itu
     * (0 bila audio ayat tidak dipecah). Daftar boleh lebih pendek dari [ayahCount].
     *
     * Mengembalikan jumlah berkas yang berhasil diunduh. baseUrl kosong = mode offline,
     * langsung 0. Kegagalan satu berkas diabaikan dan tidak menghentikan sisanya.
     *
     * Catatan: pemanggil wajib memegang izin INTERNET; tanpa izin itu setiap koneksi
     * gagal dan fungsi ini hanya mengembalikan 0.
     */
    suspend fun downloadSurah(
        surah: Int,
        ayahCount: Int,
        chunkCounts: List<Int>,
        baseUrl: String
    ): Int = withContext(Dispatchers.IO) {
        if (baseUrl.isBlank() || ayahCount < 1) return@withContext 0
        if (!audioDir.isDirectory && !audioDir.mkdirs()) return@withContext 0

        val base = baseUrl.trimEnd('/')
        var downloaded = 0

        for (ayah in 1..ayahCount) {
            val ayahName = fileName(surah, ayah)
            if (localFile(ayahName) == null) {
                if (fetch("$base/$ayahName", File(audioDir, ayahName))) downloaded++
            }

            val chunkCount = chunkCounts.getOrElse(ayah - 1) { 0 }
            for (chunk in 1..chunkCount) {
                val chunkName = fileName(surah, ayah, chunk)
                if (localFile(chunkName) == null) {
                    if (fetch("$base/$chunkName", File(audioDir, chunkName))) downloaded++
                }
            }
        }
        downloaded
    }

    /** Satu berkas: unduh ke .tmp di folder yang sama, lalu rename atomik. */
    private fun fetch(url: String, target: File): Boolean {
        val tmp = File(target.parentFile, target.name + ".tmp")
        var connection: HttpURLConnection? = null
        try {
            connection = (URL(url).openConnection() as HttpURLConnection).apply {
                connectTimeout = TIMEOUT_MS
                readTimeout = TIMEOUT_MS
                instanceFollowRedirects = true
                requestMethod = "GET"
                setRequestProperty("Accept", "audio/*")
                setRequestProperty("User-Agent", "QuranAnak/0.2")
            }
            val code = connection.responseCode
            if (code !in 200..299) return false

            connection.inputStream.use { input ->
                tmp.outputStream().use { output -> input.copyTo(output) }
            }
            if (tmp.length() == 0L) {
                tmp.delete()
                return false
            }
            if (!tmp.renameTo(target)) {
                // Target bisa muncul karena balapan unduhan lain; coba sekali lagi.
                target.delete()
                if (!tmp.renameTo(target)) {
                    tmp.delete()
                    return false
                }
            }
            return true
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            tmp.delete()
            return false
        } finally {
            connection?.disconnect()
        }
    }

    private companion object {
        const val TIMEOUT_MS = 15_000
    }
}
