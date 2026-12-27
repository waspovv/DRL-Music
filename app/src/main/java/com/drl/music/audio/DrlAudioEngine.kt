package com.drl.music.audio

import android.content.Context
import android.media.audiofx.BassBoost
import android.media.audiofx.LoudnessEnhancer
import androidx.annotation.OptIn
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer

class DrlAudioEngine(context: Context) {
    val player: ExoPlayer = ExoPlayer.Builder(context).build()
    private var bassBoost: BassBoost? = null
    private var loudnessEnhancer: LoudnessEnhancer? = null

    init {
        player.addListener(object : Player.Listener {
            @OptIn(UnstableApi::class)
            override fun onAudioSessionIdChanged(audioSessionId: Int) {
                if (audioSessionId != 0) {
                    runCatching {
                        bassBoost?.release()
                        loudnessEnhancer?.release()
                        bassBoost = BassBoost(0, audioSessionId).apply { enabled = true }
                        loudnessEnhancer = LoudnessEnhancer(audioSessionId).apply { enabled = true }
                    }
                }
            }
        })
    }

    fun playTrack(track: LocalTrack) {
        player.setMediaItem(MediaItem.fromUri(track.uri))
        player.prepare()
        player.play()
    }

    fun setBassStrength(strength: Short) {
        runCatching { bassBoost?.setStrength(strength) }
    }

    fun setGainDecibels(millibels: Int) {
        runCatching { loudnessEnhancer?.setTargetGain(millibels) }
    }

    fun release() {
        bassBoost?.release()
        loudnessEnhancer?.release()
        player.release()
    }
}
