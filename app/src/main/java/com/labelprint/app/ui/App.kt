package com.labelprint.app.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.labelprint.app.AppViewModel
import com.labelprint.app.R

private enum class Screen(val titleRes: Int, val icon: ImageVector) {
    File(R.string.screen_file, Icons.Default.Add),
    Settings(R.string.screen_settings, Icons.Default.Settings),
    Print(R.string.screen_print, Icons.Default.PlayArrow),
}

@Composable
fun App(model: AppViewModel) {
    var screenName by rememberSaveable { mutableStateOf(Screen.File.name) }
    var expandedSection by rememberSaveable { mutableStateOf(SettingsSection.Label.name) }
    val screen = Screen.valueOf(screenName)
    val motion = rememberMotionEnabled()
    val shift = with(LocalDensity.current) { 24.dp.roundToPx() }
    val duration = if (motion) 250 else 0

    Scaffold(
        bottomBar = {
            NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                Screen.entries.forEach { item ->
                    val label = stringResource(item.titleRes)
                    NavigationBarItem(
                        selected = item == screen,
                        onClick = { screenName = item.name },
                        icon = { Icon(imageVector = item.icon, contentDescription = label) },
                        label = { Text(label) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = MaterialTheme.colorScheme.primary,
                            selectedTextColor = MaterialTheme.colorScheme.primary,
                            indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                        ),
                    )
                }
            }
        },
    ) { padding ->
        AnimatedContent(
            targetState = screen,
            transitionSpec = {
                val forward = targetState.ordinal > initialState.ordinal
                val enter = fadeIn(tween(duration)) +
                    slideInHorizontally(tween(duration)) { if (forward) shift else -shift }
                val exit = fadeOut(tween(duration)) +
                    slideOutHorizontally(tween(duration)) { if (forward) -shift else shift }
                enter togetherWith exit
            },
            label = "screen",
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
        ) { current ->
            when (current) {
                Screen.File -> FileScreen(
                    model = model,
                    onPrint = {
                        screenName = Screen.Print.name
                        model.print()
                    },
                    onOpenSettings = {
                        expandedSection = SettingsSection.Printer.name
                        screenName = Screen.Settings.name
                    },
                )

                Screen.Settings -> SettingsScreen(
                    model = model,
                    expanded = SettingsSection.entries.firstOrNull { it.name == expandedSection },
                    onExpand = { expandedSection = it?.name.orEmpty() },
                )
                Screen.Print -> PrintScreen(
                    model = model,
                    onOpenSettings = {
                        expandedSection = SettingsSection.Printer.name
                        screenName = Screen.Settings.name
                    },
                )
            }
        }
    }
}
