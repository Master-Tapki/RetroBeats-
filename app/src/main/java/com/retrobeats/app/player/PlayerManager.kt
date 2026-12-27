package com.retrobeats.app.player

import android.content.Context
import android.net.Uri
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import com.retrobeats.app.data.model.RadioStation
import com.retrobeats.app.data.model.Track
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

data class NowPlaying(
    val title: String = "",
    val artist: String = "",
    val artUri: String? = null,
    val isPlaying: Boolean = false,
    val isRadio: Boolean = false
)

object PlayerManager {
    private var player: ExoPlayer? = null

    private val _nowPlaying = MutableStateFlow(NowPlaying())
    val nowPlaying: StateFlow<NowPlaying> = _nowPlaying

    fun init(context: Context) {
        if (player != null) return
        val p = ExoPlayer.Builder(context.applicationContext).build()
        p.addListener(object : Player.Listener {
            override fun onIsPlayingChanged(isPlaying: Boolean) {
                _nowPlaying.value = _nowPlaying.value.copy(isPlaying = isPlaying)
            }
        })
        player = p
    }

    fun playTrack(track: Track) {
        val p = player ?: return
        val item = MediaItem.Builder()
            .setUri(track.uri)
            .setMediaMetadata(
                MediaMetadata.Builder()
                    .setTitle(track.title)
                    .setArtist(track.artist)
                    .setArtworkUri(track.albumArtUri)
                    .build()
            )
            .build()
        p.setMediaItem(item)
        p.prepare()
        p.play()
        _nowPlaying.value = NowPlaying(
            title = track.title,
            artist = track.artist,
            artUri = track.albumArtUri?.toString(),
            isRadio = false
        )
    }

    fun playRadio(station: RadioStation) {
        val p = player ?: return
        val item = MediaItem.Builder()
            .setUri(Uri.parse(station.url))
            .setMediaMetadata(
                MediaMetadata.Builder()
                    .setTitle(station.name)
                    .setArtist("Radio")
                    .setArtworkUri(station.favicon?.let { Uri.parse(it) })
                    .build()
            )
            .build()
        p.setMediaItem(item)
        p.prepare()
        p.play()
        _nowPlaying.value = NowPlaying(
            title = station.name,
            artist = "Online Radio",
            artUri = station.favicon,
            isRadio = true
        )
    }

    fun togglePlay() {
        val p = player ?: return
        if (p.isPlaying) p.pause() else p.play()
    }

    fun next() { player?.seekToNextMediaItem() }
    fun previous() { player?.seekToPreviousMediaItem() }
    fun seekTo(ms: Long) { player?.seekTo(ms) }
    fun positionMs(): Long = player?.currentPosition ?: 0
    fun durationMs(): Long = player?.duration?.takeIf { it > 0 } ?: 0
    fun release() { player?.release(); player = null }
}
