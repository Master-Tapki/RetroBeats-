package com.retrobeats.app.ui.radio

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.retrobeats.app.data.model.RadioStation
import com.retrobeats.app.data.radio.RadioRepository
import com.retrobeats.app.player.PlayerManager
import kotlinx.coroutines.launch

@Composable
fun RadioScreen() {
    val repo = remember { RadioRepository() }
    var stations by remember { mutableStateOf<List<RadioStation>>(emptyList()) }
    var loading by remember { mutableStateOf(true) }
    var query by remember { mutableStateOf("") }
    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        loading = true
        stations = runCatching { repo.topStations() }.getOrDefault(emptyList())
        loading = false
    }

    Column(Modifier.fillMaxSize()) {
        Text(
            "Онлайн-радио",
            style = MaterialTheme.typography.headlineMedium,
            modifier = Modifier.padding(16.dp)
        )
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            label = { Text("Поиск станции") },
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)
        )
        Button(
            onClick = {
                scope.launch {
                    loading = true
                    stations = runCatching {
                        if (query.isBlank()) repo.topStations() else repo.search(query)
                    }.getOrDefault(emptyList())
                    loading = false
                }
            },
            modifier = Modifier.padding(16.dp)
        ) { Text("Найти") }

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
                        modifier = Modifier.clickable {
                            PlayerManager.playRadio(s)
                        }
                    )
                    HorizontalDivider()
                }
            }
        }
    }
}
