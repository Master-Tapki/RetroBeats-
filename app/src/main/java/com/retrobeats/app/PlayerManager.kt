package com.retrobeats.app

import android.content.ComponentName
import android.content.Context
import android.net.Uri
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import com.google.common.util.concurrent.ListenableFuture
import com.google.common.util.concurrent.MoreExecutors
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

data class NowPlaying(
    val title: String = "",
    val artist: String = "",
    val isPlaying: Boolean = false,
    val isRadio: Boolean = false
)

object PlayerManager {

    private var controllerFuture: ListenableFuture<MediaController>? = null
    private var controller: MediaController? = null
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)

    private val _state = MutableStateFlow(NowPlaying())
    val state: StateFlow<NowPlaying> = _state

    fun init(context: Context) {
        if (controllerFuture != null) return

        val token = SessionToken(
            context,
            ComponentName(context, PlaybackService::class.java)
        )
        val future = MediaController.Builder(context, token).buildAsync()
        controllerFuture = future

        future.addListener({
            val c = future.get()
            controller = c
            c.addListener(object : Player.Listener {
                override fun onIsPlayingChanged(isPlaying: Boolean) {
                    _state.value = _state.value.copy(isPlaying = isPlaying)
                }
            })
        }, MoreExecutors.directExecutor())
    }

    private fun withController(block: (MediaController) -> Unit) {
        val c = controller
        if (c != null) {
            block(c)
        } else {
            scope.launch {
                val ready = try {
                    controllerFuture?.get()
                } catch (t: Throwable) {
                    null
                }
                if (ready != null) {
                    controller = ready
                    block(ready)
                }
            }
        }
    }

    fun playTrack(t: Track) {
        withController { c ->
            c.setMediaItem(MediaItem.fromUri(t.uri))
            c.prepare()
            c.play()
            _state.value = NowPlaying(title = t.title, artist = t.artist, isRadio = false)
        }
    }

    fun playStation(s: Station) {
        withController { c ->
            c.setMediaItem(MediaItem.fromUri(Uri.parse(s.url)))
            c.prepare()
            c.play()
            _state.value = NowPlaying(title = s.name, artist = "Online Radio", isRadio = true)
        }
    }

    fun togglePlay() {
        withController { c ->
            if (c.isPlaying) c.pause() else c.play()
        }
    }

    fun release() {
        controller?.release()
        controller = null
        controllerFuture = null
    }
}
