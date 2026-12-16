package com.labelprint.app.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.labelprint.app.AppViewModel
import com.labelprint.app.R
import com.labelprint.app.data.CutMode
import com.labelprint.app.data.PrinterSettings

@Composable
fun SettingsScreen(model: AppViewModel) {
    val settings = model.settings
    var picking by rememberSaveable { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        NumberField(
            label = stringResource(R.string.settings_width),
            value = settings.labelWidthMm,
            range = PrinterSettings.WIDTH_RANGE,
            onValueChange = { model.updateSettings(settings.copy(labelWidthMm = it)) },
        )
        NumberField(
            label = stringResource(R.string.settings_height),
            value = settings.labelHeightMm,
            range = PrinterSettings.HEIGHT_RANGE,
            onValueChange = { model.updateSettings(settings.copy(labelHeightMm = it)) },
        )
        NumberField(
            label = stringResource(R.string.settings_gap),
            value = settings.gapMm,
            range = PrinterSettings.GAP_RANGE,
            onValueChange = { model.updateSettings(settings.copy(gapMm = it)) },
        )
        NumberField(
            label = stringResource(R.string.settings_margin_x),
            value = settings.marginXMm,
            range = PrinterSettings.MARGIN_RANGE,
            onValueChange = { model.updateSettings(settings.copy(marginXMm = it)) },
        )
        NumberField(
            label = stringResource(R.string.settings_margin_y),
            value = settings.marginYMm,
            range = PrinterSettings.MARGIN_RANGE,
            onValueChange = { model.updateSettings(settings.copy(marginYMm = it)) },
        )
        NumberField(
            label = stringResource(R.string.settings_density),
            value = settings.density,
            range = PrinterSettings.DENSITY_RANGE,
            onValueChange = { model.updateSettings(settings.copy(density = it)) },
        )
        NumberField(
            label = stringResource(R.string.settings_speed),
            value = settings.speed,
            range = PrinterSettings.SPEED_RANGE,
            onValueChange = { model.updateSettings(settings.copy(speed = it)) },
        )

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = stringResource(R.string.settings_printer),
                modifier = Modifier.weight(1f),
            )
            OutlinedButton(
                onClick = {
                    model.refreshPrinters()
                    picking = true
                },
                modifier = Modifier.heightIn(min = 48.dp),
            ) {
                Text(settings.printerName.ifBlank { stringResource(R.string.printer_none) })
            }
        }

        Text(
            text = stringResource(R.string.settings_cut_mode),
            style = MaterialTheme.typography.titleSmall,
        )
        CutMode.entries.forEach { mode ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .selectable(
                        selected = settings.cutMode == mode,
                        role = Role.RadioButton,
                        onClick = { model.updateSettings(settings.copy(cutMode = mode)) },
                    )
                    .heightIn(min = 48.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                RadioButton(selected = settings.cutMode == mode, onClick = null)
                Text(
                    text = cutModeLabel(mode),
                    modifier = Modifier.padding(start = 8.dp),
                )
            }
        }
    }

    if (picking) {
        AlertDialog(
            onDismissRequest = { picking = false },
            title = { Text(stringResource(R.string.printer_pick)) },
            text = {
                if (model.pairedPrinters.isEmpty()) {
                    Text(stringResource(R.string.printer_empty))
                } else {
                    Column {
                        model.pairedPrinters.forEach { option ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .selectable(
                                        selected = option.address == settings.printerAddress,
                                        role = Role.RadioButton,
                                        onClick = {
                                            model.updateSettings(
                                                settings.copy(
                                                    printerName = option.name,
                                                    printerAddress = option.address,
                                                )
                                            )
                                            picking = false
                                        },
                                    )
                                    .heightIn(min = 48.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                RadioButton(
                                    selected = option.address == settings.printerAddress,
                                    onClick = null,
                                )
                                Text(
                                    text = "${option.name} (${option.address})",
                                    modifier = Modifier.padding(start = 8.dp),
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { picking = false }) {
                    Text(stringResource(R.string.action_close))
                }
            },
        )
    }
}
