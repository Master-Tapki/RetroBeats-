package com.retrobeats.app

import android.Manifest
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

class MainActivity : ComponentActivity() {

    private val permLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        PlayerManager.init(this)
        requestPermissions()
        setContent { AppUi() }
    }

    private fun requestPermissions() {
        val perms = mutableListOf<String>()
        if (Build.VERSION.SDK_INT >= 33) {
            perms.add(Manifest.permission.READ_MEDIA_AUDIO)
            perms.add(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            perms.add(Manifest.permission.READ_EXTERNAL_STORAGE)
        }
        permLauncher.launch(perms.toTypedArray())
    }
}

@Composable
fun AppUi() {
    val context = LocalContext.current
    var tab by remember { mutableStateOf(0) }

    Scaffold(
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    selected = tab == 0,
                    onClick = { tab = 0 },
                    icon = { Icon(Icons.Default.PlayArrow, null) },
                    label = { Text("Музыка") }
                )
                NavigationBarItem(
                    selected = tab == 1,
                    onClick = { tab = 1 },
                    icon = { Icon(Icons.Default.PlayArrow, null) },
                    label = { Text("Радио") }
                )
            }
        }
    ) { padding ->
        Column(Modifier.padding(padding).fillMaxSize()) {
            NowPlayingBar()
            when (tab) {
                0 -> LibraryTab(context)
                1 -> RadioTab()
            }
        }
    }
}

@Composable
private fun NowPlayingBar() {
    val np by PlayerManager.state.collectAsState()
    Surface(color = MaterialTheme.colorScheme.surfaceVariant) {
        Row(
            Modifier.fillMaxWidth().padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f)) {
                Text(np.title.ifBlank { "Ничего не играет" }, maxLines = 1)
                if (np.artist.isNotBlank())
                    Text(np.artist, style = MaterialTheme.typography.bodySmall, maxLines = 1)
            }
            IconButton(onClick = { PlayerManager.togglePlay() }) {
                Icon(
                    if (np.isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                    contentDescription = "Play/Pause"
                )
            }
        }
    }
}

@Composable
private fun LibraryTab(context: android.content.Context) {
    var tracks by remember { mutableStateOf<List<Track>>(emptyList()) }
    var loading by remember { mutableStateOf(true) }

    LaunchedEffect(Unit) {
        loading = true
        tracks = runCatching { MusicScanner(context).scan() }.getOrDefault(emptyList())
        loading = false
    }

    when {
        loading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        tracks.isEmpty() -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("Музыка не найдена")
        }
        else -> LazyColumn(Modifier.fillMaxSize()) {
            items(tracks, key = { it.id }) { t ->
                ListItem(
                    headlineContent = { Text(t.title, maxLines = 1) },
                    supportingContent = { Text(t.artist, maxLines = 1) },
                    modifier = Modifier.clickable { PlayerManager.playTrack(t) }
                )
                HorizontalDivider()
            }
        }
    }
}

@Composable
private fun RadioTab() {
    val repo = remember { RadioRepository() }
    var stations by remember { mutableStateOf<List<Station>>(emptyList()) }
    var loading by remember { mutableStateOf(true) }
    var query by remember { mutableStateOf("") }
    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        loading = true
        stations = runCatching { repo.top() }.getOrDefault(emptyList())
        loading = false
    }

    Column(Modifier.fillMaxSize()) {
        Row(Modifier.padding(8.dp)) {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                label = { Text("Поиск") },
                modifier = Modifier.weight(1f)
            )
            Spacer(Modifier.width(8.dp))
            Button(onClick = {
                scope.launch {
                    loading = true
                    stations = runCatching {
                        if (query.isBlank()) repo.top() else repo.search(query)
                    }.getOrDefault(emptyList())
                    loading = false
                }
            }) { Text("Найти") }
        }
        if (loading) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        } else {
            LazyColumn(Modifier.fillMaxSize()) {
                items(stations, key = { it.id }) { s ->
                    ListItem(
                        headlineContent = { Text(s.name, maxLines = 1) },
                        supportingContent = { Text(s.country ?: "", maxLines = 1) },
                        modifier = Modifier.clickable { PlayerManager.playStation(s) }
                    )
                    HorizontalDivider()
                }
            }
        }
    }
}
