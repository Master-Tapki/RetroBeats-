package com.retrobeats.app.ui

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Radio
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.retrobeats.app.ui.library.LibraryScreen
import com.retrobeats.app.ui.player.PlayerScreen
import com.retrobeats.app.ui.radio.RadioScreen

sealed class Destination(val route: String, val label: String, val icon: ImageVector) {
    data object Library : Destination("library", "Библиотека", Icons.Default.MusicNote)
    data object Radio : Destination("radio", "Радио", Icons.Default.Radio)
}

@Composable
fun AppNav() {
    val nav = rememberNavController()
    val items = listOf(Destination.Library, Destination.Radio)

    Scaffold(
        bottomBar = {
            NavigationBar {
                val backStackEntry by nav.currentBackStackEntryAsState()
                val current = backStackEntry?.destination?.route
                items.forEach { d ->
                    NavigationBarItem(
                        selected = current == d.route,
                        onClick = { nav.navigate(d.route) { launchSingleTop = true } },
                        icon = { Icon(d.icon, contentDescription = d.label) },
                        label = { Text(d.label) }
                    )
                }
            }
        }
    ) { padding ->
        NavHost(
            navController = nav,
            startDestination = Destination.Library.route,
            modifier = Modifier.padding(padding)
        ) {
            composable(Destination.Library.route) {
                LibraryScreen(onOpenPlayer = { nav.navigate("player") })
            }
            composable(Destination.Radio.route) { RadioScreen() }
            composable("player") { PlayerScreen() }
        }
    }
}
