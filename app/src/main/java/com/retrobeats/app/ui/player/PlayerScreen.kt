package com.retrobeats.app.ui.player

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.retrobeats.app.player.NowPlaying
import com.retrobeats.app.player.PlayerManager
import kotlinx.coroutines.delay

@Composable
fun PlayerScreen() {
    val np: NowPlaying by PlayerManager.nowPlaying.collectAsState()
    var pos by remember { mutableStateOf(0L) }

    LaunchedEffect(Unit) {
        while (true) {
            pos = PlayerManager.positionMs()
            delay(1000)
        }
    }

    Column(
        Modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = np.title.ifBlank { "Ничего не играет" },
            style = MaterialTheme.typography.headlineMedium,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = np.artist,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.secondary
        )

        Spacer(Modifier.height(24.dp))

        if (!np.isRadio) {
            val dur = PlayerManager.durationMs().coerceAtLeast(1L)
            Slider(
                value = pos.toFloat(),
                onValueChange = { PlayerManager.seekTo(it.toLong()) },
                valueRange = 0f..dur.toFloat(),
                modifier = Modifier.fillMaxWidth()
            )
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(formatTime(pos), fontSize = 12.sp)
                Text(formatTime(dur), fontSize = 12.sp)
            }
        } else {
            Text("• LIVE", color = MaterialTheme.colorScheme.primary)
        }

        Spacer(Modifier.height(24.dp))

        Row(
            horizontalArrangement = Arrangement.spacedBy(24.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = { PlayerManager.previous() }) {
                Icon(Icons.Default.SkipPrevious, null, Modifier.size(48.dp))
            }
            FloatingActionButton(onClick = { PlayerManager.togglePlay() }) {
                Icon(
                    if (np.isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                    null,
                    Modifier.size(36.dp)
                )
            }
            IconButton(onClick = { PlayerManager.next() }) {
                Icon(Icons.Default.SkipNext, null, Modifier.size(48.dp))
            }
        }
    }
}

private fun formatTime(ms: Long): String {
    val s = (ms / 1000) % 60
    val m = (ms / 60000) % 60
    return "%d:%02d".format(m, s)
}
