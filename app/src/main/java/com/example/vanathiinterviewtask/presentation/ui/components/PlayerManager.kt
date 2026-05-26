package com.example.vanathiinterviewtask.presentation.ui.components

import android.content.Context
import android.os.Handler
import android.os.Looper
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer

/**
 * Manages a single [ExoPlayer] instance for the video feed.
 *
 * Only one player is kept alive at a time to minimise memory usage.
 * The caller (Composable screen) is responsible for calling [release] when done.
 */
class PlayerManager(context: Context) {

    val player: ExoPlayer = ExoPlayer.Builder(context).build().apply {
        repeatMode = Player.REPEAT_MODE_ONE
        playWhenReady = true
    }

    var onProgressUpdate: ((positionMs: Long, durationMs: Long, bufferedFraction: Float) -> Unit)? = null
    var onBufferingChanged: ((Boolean) -> Unit)? = null
    var onPlaybackError: ((String) -> Unit)? = null

    private val handler = Handler(Looper.getMainLooper())
    private val progressTicker = object : Runnable {
        override fun run() {
            if (player.isPlaying) {
                emitProgress()
            }
            handler.postDelayed(this, 200) // Update every 200ms
        }
    }

    private val listener = object : Player.Listener {
        override fun onPlaybackStateChanged(playbackState: Int) {
            when (playbackState) {
                Player.STATE_BUFFERING -> onBufferingChanged?.invoke(true)
                Player.STATE_READY -> {
                    onBufferingChanged?.invoke(false)
                    emitProgress()
                }
                else -> Unit
            }
        }

        override fun onIsPlayingChanged(isPlaying: Boolean) {
            if (isPlaying) {
                emitProgress()
                handler.post(progressTicker)
            } else {
                handler.removeCallbacks(progressTicker)
            }
        }

        override fun onPlayerError(error: PlaybackException) {
            onPlaybackError?.invoke(error.message ?: "Playback error")
        }
    }

    init {
        player.addListener(listener)
    }

    fun loadVideo(url: String) {
        player.setMediaItem(MediaItem.fromUri(url))
        player.prepare()
        player.playWhenReady = true
    }

    fun play() {
        player.play()
    }

    fun pause() {
        player.pause()
    }

    fun seekTo(positionMs: Long) {
        player.seekTo(positionMs)
    }

    fun emitProgress() {
        val position = player.currentPosition
        val duration = player.duration.takeIf { it != C.TIME_UNSET } ?: 0L
        val buffered = player.bufferedPercentage / 100f
        if (duration > 0L) {
            onProgressUpdate?.invoke(position, duration, buffered)
        }
    }

    fun release() {
        handler.removeCallbacks(progressTicker)
        player.removeListener(listener)
        player.release()
    }
}