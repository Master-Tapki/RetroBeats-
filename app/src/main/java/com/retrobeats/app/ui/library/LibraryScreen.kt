package com.retrobeats.app.ui.library

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.retrobeats.app.data.local.MusicScanner
import com.retrobeats.app.data.model.Track
import com.retrobeats.app.player.PlayerManager

@Composable
fun LibraryScreen(onOpenPlayer: () -> Unit) {
    val context = LocalContext.current
    var tracks by remember { mutableStateOf<List<Track>>(emptyList()) }
    var loading by remember { mutableStateOf(true) }

    LaunchedEffect(Unit) {
        loading = true
        tracks = MusicScanner(context).scan()
        loading = false
    }

    Column(Modifier.fillMaxSize()) {
        Text(
            "Библиотека",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(16.dp)
        )
        if (loading) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        } else if (tracks.isEmpty()) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("Музыка не найдена. Дайте разрешение на чтение.")
            }
        } else {
            LazyColumn(Modifier.fillMaxSize()) {
                items(tracks, key = { it.id }) { t ->
                    ListItem(
                        headlineContent = { Text(t.title, maxLines = 1) },
                        supportingContent = { Text("${t.artist} • ${t.album}", maxLines = 1) },
                        modifier = Modifier.clickable {
                            PlayerManager.playTrack(t)
                            onOpenPlayer()
                        }
                    )
                    HorizontalDivider()
                }
            }
        }
    }
}
