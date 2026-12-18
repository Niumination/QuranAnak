// file: QariPlayer.kt — pemutar audio qari di atas ExoPlayer (media3 1.4.1).
// Semua akses ExoPlayer dipindahkan ke main thread lewat Handler; pemanggil boleh
// dari thread mana pun. play() mengembalikan false bila berkas tidak ada sehingga
// pemanggil bisa jatuh ke TtsHelper.
package id.niumination.qurananak.audio

import android.content.Context
import android.net.Uri
import android.os.Handler
import android.os.Looper
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import java.io.File

class QariPlayer(context: Context) {

    private val appContext: Context = context.applicationContext
    private val repository = AudioRepository(appContext)
    private val mainHandler = Handler(Looper.getMainLooper())

    // Hanya disentuh dari main thread.
    private var player: ExoPlayer? = null
    private var pendingComplete: (() -> Unit)? = null
    private var pendingError: (() -> Unit)? = null
    private var repeatRemaining: Int = 0 // sisa pemutaran; 0 = tidak mengulang

    @Volatile private var released = false
    @Volatile private var playing = false
    private var volume: Float = 1f

    private val listener = object : Player.Listener {
        override fun onPlaybackStateChanged(playbackState: Int) {
            if (playbackState != Player.STATE_ENDED) return
            val exo = player ?: return
            if (repeatRemaining > 0) {
                repeatRemaining--
                if (repeatRemaining > 0) {
                    exo.seekToDefaultPosition()
                    exo.play()
                    return
                }
            }
            playing = false
            val callback = pendingComplete
            pendingComplete = null
            callback?.invoke()
        }

        override fun onIsPlayingChanged(isPlaying: Boolean) {
            playing = isPlaying
        }

        override fun onPlayerError(error: PlaybackException) {
            playing = false
            repeatRemaining = 0
            pendingComplete = null
            val callback = pendingError
            pendingError = null
            callback?.invoke()
        }
    }

    /**
     * Putar satu berkas. Mengembalikan false bila berkas tidak ada/tidak terbaca
     * (atau pemutar sudah di-release); true berarti pemutaran sudah dijadwalkan.
     */
    fun playFile(file: File, onComplete: (() -> Unit)? = null): Boolean {
        if (released) return false
        if (!file.isFile || !file.canRead()) return false
        runOnMain {
            if (released) return@runOnMain
            start(file, onComplete, repeatTimes = 1)
        }
        return true
    }

    /** Resolusi nama lewat AudioRepository; false bila berkas belum diunduh. */
    fun play(fileName: String, onComplete: (() -> Unit)? = null): Boolean {
        val file = repository.localFile(fileName) ?: return false
        return playFile(file, onComplete)
    }

    /**
     * Putar audio qari dari URL (streaming, tanpa menyimpan berkas).
     * [onError] dipanggil di main thread bila pemutaran gagal (mis. tanpa internet)
     * sehingga pemanggil bisa jatuh ke TTS. false bila URL kosong/pemutar di-release.
     */
    fun playUrl(url: String, onComplete: (() -> Unit)? = null, onError: (() -> Unit)? = null): Boolean {
        if (released || url.isBlank()) return false
        runOnMain {
            if (released) return@runOnMain
            startUri(Uri.parse(url), onComplete, onError, repeatTimes = 1)
        }
        return true
    }

    /** Ulangi streaming [times] kali (3/5), atau -1 untuk tanpa henti. stop() membatalkan. */
    fun playUrlRepeating(url: String, times: Int, onError: (() -> Unit)? = null): Boolean {
        if (released || url.isBlank()) return false
        val effective = if (times < 0) -1 else times.coerceAtLeast(1)
        runOnMain {
            if (released) return@runOnMain
            startUri(Uri.parse(url), onComplete = null, onError = onError, repeatTimes = effective)
        }
        return true
    }

    /**
     * Ulangi berkas [times] kali (3 atau 5 sesuai desain), atau -1 untuk tanpa henti.
     * Nilai negatif lain diperlakukan sama dengan -1; 0 diperlakukan sebagai sekali.
     * stop() membatalkan pengulangan.
     */
    fun playRepeating(file: File, times: Int) {
        if (released) return
        if (!file.isFile || !file.canRead()) return
        val effective = if (times < 0) -1 else times.coerceAtLeast(1)
        runOnMain {
            if (released) return@runOnMain
            start(file, onComplete = null, repeatTimes = effective)
        }
    }

    fun stop() {
        runOnMain {
            pendingComplete = null
            pendingError = null
            repeatRemaining = 0
            playing = false
            player?.let { exo ->
                exo.repeatMode = Player.REPEAT_MODE_OFF
                exo.playWhenReady = false
                exo.stop()
            }
        }
    }

    fun release() {
        if (released) return
        released = true
        runOnMain {
            pendingComplete = null
            pendingError = null
            repeatRemaining = 0
            playing = false
            player?.let { exo ->
                exo.removeListener(listener)
                exo.release()
            }
            player = null
        }
    }

    val isPlaying: Boolean
        get() = !released && playing

    fun setVolume(volume: Float) {
        this.volume = volume.coerceIn(0f, 1f)
        runOnMain { player?.volume = this.volume }
    }

    // --- internal, main thread ---

    private fun start(file: File, onComplete: (() -> Unit)?, repeatTimes: Int) {
        startUri(Uri.fromFile(file), onComplete, onError = null, repeatTimes = repeatTimes)
    }

    private fun startUri(uri: Uri, onComplete: (() -> Unit)?, onError: (() -> Unit)?, repeatTimes: Int) {
        val exo = ensurePlayer() ?: run { onError?.invoke(); return }
        exo.pause()
        exo.stop()
        exo.repeatMode = if (repeatTimes < 0) Player.REPEAT_MODE_ONE else Player.REPEAT_MODE_OFF
        repeatRemaining = if (repeatTimes > 0) repeatTimes else 0
        pendingComplete = onComplete
        pendingError = onError
        exo.setMediaItem(MediaItem.fromUri(uri))
        exo.prepare()
        exo.playWhenReady = true
    }

    private fun ensurePlayer(): ExoPlayer? {
        if (released) return null
        player?.let { return it }
        val created = ExoPlayer.Builder(appContext).build().apply {
            volume = this@QariPlayer.volume
            addListener(listener)
        }
        player = created
        return created
    }

    private fun runOnMain(block: () -> Unit) {
        if (Looper.myLooper() == Looper.getMainLooper()) block() else mainHandler.post(block)
    }
}
