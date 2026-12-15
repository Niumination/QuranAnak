// file: VoiceRecorder.kt — rekaman suara anak untuk setoran hafalan (F4).
// Output: filesDir/recordings/rec_<epoch>.m4a (AAC, 44.1 kHz, mono).
// Rekaman murni lokal: tidak ada unggahan, tidak ada jaringan.
// Izin RECORD_AUDIO harus sudah diberikan lewat dialog runtime orang tua;
// start() mengembalikan false bila izin belum ada.
package id.niumination.qurananak.audio

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.media.MediaRecorder
import android.os.Build
import androidx.core.content.ContextCompat
import java.io.File

class VoiceRecorder(context: Context) {

    private val appContext: Context = context.applicationContext
    private val recordingsDir = File(appContext.filesDir, "recordings")

    private var recorder: MediaRecorder? = null
    private var target: File? = null

    @Volatile private var recording = false

    val isRecording: Boolean
        get() = recording

    /** Mulai rekaman baru. False bila sudah merekam, izin kurang, atau recorder gagal. */
    fun start(): Boolean {
        if (recording) return false
        if (!hasMicrophonePermission()) return false
        if (!recordingsDir.isDirectory && !recordingsDir.mkdirs()) return false

        val output = nextFile()
        val newRecorder = try {
            createRecorder(output)
        } catch (e: Exception) {
            return false
        }

        return try {
            newRecorder.prepare()
            newRecorder.start()
            recorder = newRecorder
            target = output
            recording = true
            true
        } catch (e: IllegalStateException) {
            newRecorder.release()
            output.delete()
            false
        } catch (e: RuntimeException) {
            newRecorder.release()
            output.delete()
            false
        } catch (e: Exception) {
            newRecorder.release()
            output.delete()
            false
        }
    }

    /** Hentikan rekaman. Mengembalikan berkas jadi, atau null bila tidak ada data valid. */
    fun stop(): File? {
        val active = recorder ?: return null
        val output = target
        recorder = null
        target = null
        recording = false

        val ok = try {
            active.stop()
            true
        } catch (e: RuntimeException) {
            // MediaRecorder.stop() melempar bila durasi terlalu pendek / tanpa data.
            false
        }

        try {
            active.reset()
            active.release()
        } catch (e: Exception) {
            // release() yang gagal tidak boleh menutupi hasil rekaman.
        }

        return if (ok && output != null && output.isFile && output.length() > 0L) {
            output
        } else {
            output?.delete()
            null
        }
    }

    private fun hasMicrophonePermission(): Boolean =
        ContextCompat.checkSelfPermission(
            appContext, Manifest.permission.RECORD_AUDIO
        ) == PackageManager.PERMISSION_GRANTED

    private fun createRecorder(output: File): MediaRecorder {
        // Konstruktor context wajib sejak Android 12 (S); di bawahnya pakai yang lama.
        val recorder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            MediaRecorder(appContext)
        } else {
            @Suppress("DEPRECATION")
            MediaRecorder()
        }
        return recorder.apply {
            setAudioSource(MediaRecorder.AudioSource.MIC)
            setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
            setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
            setAudioSamplingRate(44_100)
            setAudioChannels(1)
            setAudioEncodingBitRate(96_000)
            setOutputFile(output.absolutePath)
        }
    }

    private fun nextFile(): File {
        var stamp = System.currentTimeMillis()
        var candidate = File(recordingsDir, "rec_$stamp.m4a")
        while (candidate.exists()) {
            stamp++
            candidate = File(recordingsDir, "rec_$stamp.m4a")
        }
        return candidate
    }
}
