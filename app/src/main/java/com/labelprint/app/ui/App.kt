package com.labelprint.app.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.selection.selectable
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.labelprint.app.AppViewModel
import com.labelprint.app.R

private enum class Screen(val titleRes: Int) {
    File(R.string.screen_file),
    Settings(R.string.screen_settings),
}

@Composable
fun App(model: AppViewModel) {
    var screenName by rememberSaveable { mutableStateOf(Screen.File.name) }
    var expandedSection by rememberSaveable { mutableStateOf(SettingsSection.Label.name) }
    var pickingPrinter by rememberSaveable { mutableStateOf(false) }
    var pendingPrint by rememberSaveable { mutableStateOf(false) }
    var overlayVisible by rememberSaveable { mutableStateOf(false) }
    val screen = Screen.valueOf(screenName)
    val motion = rememberMotionEnabled()
    val shift = with(LocalDensity.current) { 24.dp.roundToPx() }
    val duration = if (motion) 250 else 0
    val requestPrint = {
        if (model.settings.printerAddress.isBlank()) {
            model.refreshPrinters()
            pendingPrint = true
            pickingPrinter = true
        } else {
            overlayVisible = true
            model.print()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.systemBars),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(R.string.app_name),
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.weight(1f),
                )
                PrinterChip(
                    printerName = model.settings.printerName.takeIf { it.isNotBlank() },
                    onClick = {
                        model.refreshPrinters()
                        pickingPrinter = true
                    },
                )
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
            ) {
                Screen.entries.forEach { item ->
                    val selected = item == screen
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .selectable(
                                selected = selected,
                                role = Role.Tab,
                                onClick = { screenName = item.name },
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = stringResource(item.titleRes),
                            style = MaterialTheme.typography.labelLarge,
                            color = if (selected) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            },
                        )
                        Box(
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .fillMaxWidth()
                                .height(2.dp)
                                .background(
                                    if (selected) MaterialTheme.colorScheme.primary else Color.Transparent
                                ),
                        )
                    }
                }
            }
            DashedDivider()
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
                    .weight(1f)
                    .fillMaxWidth(),
            ) { current ->
                when (current) {
                    Screen.File -> FileScreen(
                        model = model,
                        onPrint = requestPrint,
                    )

                    Screen.Settings -> SettingsScreen(
                        model = model,
                        expanded = SettingsSection.entries.firstOrNull { it.name == expandedSection },
                        onExpand = { expandedSection = it?.name.orEmpty() },
                        onPickPrinter = {
                            pendingPrint = false
                            model.refreshPrinters()
                            pickingPrinter = true
                        },
                    )
                }
            }
        }
        if (pickingPrinter) {
            PrinterPickerDialog(
                printers = model.pairedPrinters,
                selectedAddress = model.settings.printerAddress,
                onSelect = { option ->
                    model.updateSettings(
                        model.settings.copy(
                            printerName = option.name,
                            printerAddress = option.address,
                        )
                    )
                    pickingPrinter = false
                    if (pendingPrint) {
                        pendingPrint = false
                        overlayVisible = true
                        model.print()
                    }
                },
                onDismiss = {
                    pickingPrinter = false
                    pendingPrint = false
                },
            )
        }
        if (overlayVisible) {
            PrintOverlay(
                model = model,
                onClose = { overlayVisible = false },
            )
        }
    }
}
