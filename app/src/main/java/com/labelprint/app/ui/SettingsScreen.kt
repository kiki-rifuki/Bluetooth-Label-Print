package com.labelprint.app.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.labelprint.app.AppViewModel
import com.labelprint.app.R
import com.labelprint.app.data.BitmapMode
import com.labelprint.app.data.PrinterSettings
import com.labelprint.app.data.ScaleMode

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
        SectionTitle(stringResource(R.string.settings_section_preview))
        val preview = model.preview
        if (preview == null) {
            Text(stringResource(R.string.settings_preview_empty))
        } else {
            Image(
                bitmap = preview.asImageBitmap(),
                contentDescription = stringResource(R.string.settings_preview),
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(settings.labelWidthMm.toFloat() / settings.labelHeightMm),
            )
        }

        SectionTitle(stringResource(R.string.settings_section_label))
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

        SectionTitle(stringResource(R.string.settings_section_crop))
        NumberField(
            label = stringResource(R.string.settings_grid_cols),
            value = settings.gridCols,
            range = PrinterSettings.GRID_RANGE,
            onValueChange = { model.updateSettings(settings.copy(gridCols = it)) },
        )
        NumberField(
            label = stringResource(R.string.settings_grid_rows),
            value = settings.gridRows,
            range = PrinterSettings.GRID_RANGE,
            onValueChange = { model.updateSettings(settings.copy(gridRows = it)) },
        )
        NumberField(
            label = stringResource(R.string.settings_margin_mm),
            value = settings.cropMarginMm,
            range = PrinterSettings.CROP_RANGE,
            onValueChange = { model.updateSettings(settings.copy(cropMarginMm = it)) },
        )
        NumberField(
            label = stringResource(R.string.settings_spacing_mm),
            value = settings.cropSpacingMm,
            range = PrinterSettings.CROP_RANGE,
            onValueChange = { model.updateSettings(settings.copy(cropSpacingMm = it)) },
        )
        NumberField(
            label = stringResource(R.string.settings_crop_top),
            value = settings.cropTopMm,
            range = PrinterSettings.CROP_RANGE,
            onValueChange = { model.updateSettings(settings.copy(cropTopMm = it)) },
        )
        NumberField(
            label = stringResource(R.string.settings_crop_bottom),
            value = settings.cropBottomMm,
            range = PrinterSettings.CROP_RANGE,
            onValueChange = { model.updateSettings(settings.copy(cropBottomMm = it)) },
        )
        NumberField(
            label = stringResource(R.string.settings_crop_left),
            value = settings.cropLeftMm,
            range = PrinterSettings.CROP_RANGE,
            onValueChange = { model.updateSettings(settings.copy(cropLeftMm = it)) },
        )
        NumberField(
            label = stringResource(R.string.settings_crop_right),
            value = settings.cropRightMm,
            range = PrinterSettings.CROP_RANGE,
            onValueChange = { model.updateSettings(settings.copy(cropRightMm = it)) },
        )
        SwitchRow(
            label = stringResource(R.string.settings_skip_empty),
            checked = settings.skipEmpty,
            onCheckedChange = { model.updateSettings(settings.copy(skipEmpty = it)) },
        )

        SectionTitle(stringResource(R.string.settings_section_bitmap))
        Text(stringResource(R.string.settings_bitmap_mode))
        BitmapMode.entries.forEach { mode ->
            RadioRow(
                selected = settings.bitmapMode == mode,
                label = bitmapModeLabel(mode),
                onSelect = { model.updateSettings(settings.copy(bitmapMode = mode)) },
            )
        }
        NumberField(
            label = stringResource(R.string.settings_threshold),
            value = settings.threshold,
            range = PrinterSettings.THRESHOLD_RANGE,
            onValueChange = { model.updateSettings(settings.copy(threshold = it)) },
        )
        SwitchRow(
            label = stringResource(R.string.settings_invert),
            checked = settings.invert,
            onCheckedChange = { model.updateSettings(settings.copy(invert = it)) },
        )
        Text(stringResource(R.string.settings_rotation))
        PrinterSettings.ROTATIONS.forEach { degrees ->
            RadioRow(
                selected = settings.rotation == degrees,
                label = stringResource(R.string.settings_rotation_value, degrees),
                onSelect = { model.updateSettings(settings.copy(rotation = degrees)) },
            )
        }
        Text(stringResource(R.string.settings_scale))
        ScaleMode.entries.forEach { mode ->
            RadioRow(
                selected = settings.scaleMode == mode,
                label = scaleModeLabel(mode),
                onSelect = { model.updateSettings(settings.copy(scaleMode = mode)) },
            )
        }
        NumberField(
            label = stringResource(R.string.settings_offset_x),
            value = settings.offsetXDots,
            range = PrinterSettings.OFFSET_RANGE,
            onValueChange = { model.updateSettings(settings.copy(offsetXDots = it)) },
            keyboardType = KeyboardType.Text,
        )
        NumberField(
            label = stringResource(R.string.settings_offset_y),
            value = settings.offsetYDots,
            range = PrinterSettings.OFFSET_RANGE,
            onValueChange = { model.updateSettings(settings.copy(offsetYDots = it)) },
            keyboardType = KeyboardType.Text,
        )

        SectionTitle(stringResource(R.string.settings_section_printer))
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

@Composable
private fun SectionTitle(text: String) {
    Text(text = text, style = MaterialTheme.typography.titleMedium)
}

@Composable
private fun RadioRow(selected: Boolean, label: String, onSelect: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .selectable(selected = selected, role = Role.RadioButton, onClick = onSelect)
            .heightIn(min = 48.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        RadioButton(selected = selected, onClick = null)
        Text(text = label, modifier = Modifier.padding(start = 8.dp))
    }
}

@Composable
private fun SwitchRow(label: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .toggleable(value = checked, role = Role.Switch, onValueChange = onCheckedChange)
            .heightIn(min = 48.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(text = label, modifier = Modifier.weight(1f))
        Switch(checked = checked, onCheckedChange = null)
    }
}

@Composable
private fun bitmapModeLabel(mode: BitmapMode): String = stringResource(
    when (mode) {
        BitmapMode.Threshold -> R.string.settings_mode_threshold
        BitmapMode.Dither -> R.string.settings_mode_dither
    }
)

@Composable
private fun scaleModeLabel(mode: ScaleMode): String = stringResource(
    when (mode) {
        ScaleMode.Fit -> R.string.settings_scale_fit
        ScaleMode.Fill -> R.string.settings_scale_fill
    }
)
