package com.labelprint.app.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.labelprint.app.AppViewModel
import com.labelprint.app.R
import com.labelprint.app.data.BitmapMode
import com.labelprint.app.data.PrinterSettings
import com.labelprint.app.data.ScaleMode
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.math.roundToInt

enum class SettingsSection {
    Label,
    Crop,
    Bitmap,
    Printer,
}

@Composable
fun SettingsScreen(
    model: AppViewModel,
    expanded: SettingsSection?,
    onExpand: (SettingsSection?) -> Unit,
) {
    val settings = model.settings
    var picking by rememberSaveable { mutableStateOf(false) }
    val rendering by produceState(initialValue = false, key1 = settings) {
        if (model.files.isEmpty()) {
            value = false
            return@produceState
        }
        value = true
        withTimeoutOrNull(800) {
            snapshotFlow { model.preview }.drop(1).first()
        }
        value = false
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val previewMax = maxHeight * 0.38f
        Column(modifier = Modifier.fillMaxSize()) {
            PreviewPane(
                model = model,
                settings = settings,
                maxPaneHeight = previewMax,
            )
            if (rendering) {
                LinearProgressIndicator(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(2.dp),
                )
            }
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                SectionCard(
                    title = stringResource(R.string.settings_section_label),
                    summary = "${settings.labelWidthMm} x ${settings.labelHeightMm}",
                    expanded = expanded == SettingsSection.Label,
                    onToggle = {
                        onExpand(if (expanded == SettingsSection.Label) null else SettingsSection.Label)
                    },
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.Top,
                    ) {
                        NumberField(
                            label = stringResource(R.string.settings_width),
                            value = settings.labelWidthMm,
                            range = PrinterSettings.WIDTH_RANGE,
                            onValueChange = { model.updateSettings(settings.copy(labelWidthMm = it)) },
                            modifier = Modifier.weight(1f),
                        )
                        NumberField(
                            label = stringResource(R.string.settings_height),
                            value = settings.labelHeightMm,
                            range = PrinterSettings.HEIGHT_RANGE,
                            onValueChange = { model.updateSettings(settings.copy(labelHeightMm = it)) },
                            modifier = Modifier.weight(1f),
                        )
                    }
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.Top,
                    ) {
                        NumberField(
                            label = stringResource(R.string.settings_gap),
                            value = settings.gapMm,
                            range = PrinterSettings.GAP_RANGE,
                            onValueChange = { model.updateSettings(settings.copy(gapMm = it)) },
                            modifier = Modifier.weight(1f),
                        )
                        NumberField(
                            label = stringResource(R.string.settings_density),
                            value = settings.density,
                            range = PrinterSettings.DENSITY_RANGE,
                            onValueChange = { model.updateSettings(settings.copy(density = it)) },
                            modifier = Modifier.weight(1f),
                        )
                        NumberField(
                            label = stringResource(R.string.settings_speed),
                            value = settings.speed,
                            range = PrinterSettings.SPEED_RANGE,
                            onValueChange = { model.updateSettings(settings.copy(speed = it)) },
                            modifier = Modifier.weight(1f),
                        )
                    }
                }

                SectionCard(
                    title = stringResource(R.string.settings_section_crop),
                    summary = "${settings.gridCols} x ${settings.gridRows}",
                    expanded = expanded == SettingsSection.Crop,
                    onToggle = {
                        onExpand(if (expanded == SettingsSection.Crop) null else SettingsSection.Crop)
                    },
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.Top,
                    ) {
                        NumberField(
                            label = stringResource(R.string.settings_grid_cols),
                            value = settings.gridCols,
                            range = PrinterSettings.GRID_RANGE,
                            onValueChange = { model.updateSettings(settings.copy(gridCols = it)) },
                            modifier = Modifier.weight(1f),
                        )
                        NumberField(
                            label = stringResource(R.string.settings_grid_rows),
                            value = settings.gridRows,
                            range = PrinterSettings.GRID_RANGE,
                            onValueChange = { model.updateSettings(settings.copy(gridRows = it)) },
                            modifier = Modifier.weight(1f),
                        )
                    }
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.Top,
                    ) {
                        NumberField(
                            label = stringResource(R.string.settings_margin_mm),
                            value = settings.cropMarginMm,
                            range = PrinterSettings.CROP_RANGE,
                            onValueChange = { model.updateSettings(settings.copy(cropMarginMm = it)) },
                            modifier = Modifier.weight(1f),
                        )
                        NumberField(
                            label = stringResource(R.string.settings_spacing_mm),
                            value = settings.cropSpacingMm,
                            range = PrinterSettings.CROP_RANGE,
                            onValueChange = { model.updateSettings(settings.copy(cropSpacingMm = it)) },
                            modifier = Modifier.weight(1f),
                        )
                    }
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.Top,
                    ) {
                        NumberField(
                            label = stringResource(R.string.settings_crop_top),
                            value = settings.cropTopMm,
                            range = PrinterSettings.CROP_RANGE,
                            onValueChange = { model.updateSettings(settings.copy(cropTopMm = it)) },
                            modifier = Modifier.weight(1f),
                        )
                        NumberField(
                            label = stringResource(R.string.settings_crop_bottom),
                            value = settings.cropBottomMm,
                            range = PrinterSettings.CROP_RANGE,
                            onValueChange = { model.updateSettings(settings.copy(cropBottomMm = it)) },
                            modifier = Modifier.weight(1f),
                        )
                    }
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.Top,
                    ) {
                        NumberField(
                            label = stringResource(R.string.settings_crop_left),
                            value = settings.cropLeftMm,
                            range = PrinterSettings.CROP_RANGE,
                            onValueChange = { model.updateSettings(settings.copy(cropLeftMm = it)) },
                            modifier = Modifier.weight(1f),
                        )
                        NumberField(
                            label = stringResource(R.string.settings_crop_right),
                            value = settings.cropRightMm,
                            range = PrinterSettings.CROP_RANGE,
                            onValueChange = { model.updateSettings(settings.copy(cropRightMm = it)) },
                            modifier = Modifier.weight(1f),
                        )
                    }
                    SwitchRow(
                        label = stringResource(R.string.settings_skip_empty),
                        checked = settings.skipEmpty,
                        onCheckedChange = { model.updateSettings(settings.copy(skipEmpty = it)) },
                    )
                }

                SectionCard(
                    title = stringResource(R.string.settings_section_bitmap),
                    summary = bitmapModeLabel(settings.bitmapMode),
                    expanded = expanded == SettingsSection.Bitmap,
                    onToggle = {
                        onExpand(if (expanded == SettingsSection.Bitmap) null else SettingsSection.Bitmap)
                    },
                ) {
                    SectionLabel(stringResource(R.string.settings_bitmap_mode))
                    Segmented(
                        options = BitmapMode.entries.map { it to bitmapModeLabel(it) },
                        selected = settings.bitmapMode,
                        onSelect = { model.updateSettings(settings.copy(bitmapMode = it)) },
                    )
                    SectionLabel(stringResource(R.string.settings_threshold))
                    val thresholdLabel = stringResource(R.string.settings_threshold)
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Slider(
                            value = settings.threshold.toFloat(),
                            onValueChange = {
                                model.updateSettings(settings.copy(threshold = it.roundToInt()))
                            },
                            valueRange = 0f..255f,
                            modifier = Modifier
                                .weight(1f)
                                .semantics { contentDescription = thresholdLabel },
                        )
                        Text(
                            text = settings.threshold.toString(),
                            style = MaterialTheme.typography.titleMedium,
                            textAlign = TextAlign.End,
                            modifier = Modifier.widthIn(min = 36.dp),
                        )
                    }
                    SwitchRow(
                        label = stringResource(R.string.settings_invert),
                        checked = settings.invert,
                        onCheckedChange = { model.updateSettings(settings.copy(invert = it)) },
                    )
                    SectionLabel(stringResource(R.string.settings_rotation))
                    Segmented(
                        options = PrinterSettings.ROTATIONS.map {
                            it to stringResource(R.string.settings_rotation_value, it)
                        },
                        selected = settings.rotation,
                        onSelect = { model.updateSettings(settings.copy(rotation = it)) },
                    )
                    SectionLabel(stringResource(R.string.settings_scale))
                    Segmented(
                        options = ScaleMode.entries.map { it to scaleModeLabel(it) },
                        selected = settings.scaleMode,
                        onSelect = { model.updateSettings(settings.copy(scaleMode = it)) },
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.Top,
                    ) {
                        NumberField(
                            label = stringResource(R.string.settings_offset_x),
                            value = settings.offsetXDots,
                            range = PrinterSettings.OFFSET_RANGE,
                            onValueChange = { model.updateSettings(settings.copy(offsetXDots = it)) },
                            keyboardType = KeyboardType.Text,
                            modifier = Modifier.weight(1f),
                        )
                        NumberField(
                            label = stringResource(R.string.settings_offset_y),
                            value = settings.offsetYDots,
                            range = PrinterSettings.OFFSET_RANGE,
                            onValueChange = { model.updateSettings(settings.copy(offsetYDots = it)) },
                            keyboardType = KeyboardType.Text,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }

                SectionCard(
                    title = stringResource(R.string.settings_section_printer),
                    summary = settings.printerName.ifBlank { stringResource(R.string.printer_none) },
                    expanded = expanded == SettingsSection.Printer,
                    onToggle = {
                        onExpand(if (expanded == SettingsSection.Printer) null else SettingsSection.Printer)
                    },
                ) {
                    val selected = settings.printerAddress.isNotBlank()
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(
                                    if (selected) successColor() else MaterialTheme.colorScheme.onSurfaceVariant
                                ),
                        )
                        Text(
                            text = stringResource(
                                if (selected) R.string.printer_connected else R.string.printer_none
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Text(
                        text = settings.printerName.ifBlank { stringResource(R.string.printer_none) },
                        style = MaterialTheme.typography.titleMedium,
                    )
                    FilledTonalButton(
                        onClick = {
                            model.refreshPrinters()
                            picking = true
                        },
                        modifier = Modifier.heightIn(min = 48.dp),
                    ) {
                        Text(stringResource(R.string.action_choose_printer))
                    }
                }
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
private fun PreviewPane(
    model: AppViewModel,
    settings: PrinterSettings,
    maxPaneHeight: Dp,
) {
    BoxWithConstraints(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(max = maxPaneHeight)
            .padding(horizontal = 20.dp, vertical = 8.dp),
    ) {
        val preview = model.preview
        if (preview == null) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(120.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(MaterialTheme.colorScheme.surfaceContainer),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = stringResource(R.string.settings_preview_empty),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(16.dp),
                )
            }
            return@BoxWithConstraints
        }
        val ratio = settings.labelWidthMm.toFloat() / settings.labelHeightMm
        val paperWidth: Dp
        val paperHeight: Dp
        if (maxWidth / ratio <= maxHeight) {
            paperWidth = maxWidth
            paperHeight = maxWidth / ratio
        } else {
            paperHeight = maxHeight
            paperWidth = maxHeight * ratio
        }
        Surface(
            modifier = Modifier
                .align(Alignment.Center)
                .size(paperWidth, paperHeight),
            shape = RoundedCornerShape(20.dp),
            color = Color.White,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            shadowElevation = 10.dp,
        ) {
            Image(
                bitmap = preview.asImageBitmap(),
                contentDescription = stringResource(R.string.settings_preview),
                contentScale = ContentScale.Fit,
                modifier = Modifier.fillMaxSize(),
            )
        }
        PreviewChip(
            text = stringResource(
                R.string.preview_size,
                settings.labelWidthMm,
                settings.labelHeightMm,
            ),
            modifier = Modifier.align(Alignment.TopStart),
        )
        PreviewChip(
            text = stringResource(R.string.preview_count, settings.cellCount),
            modifier = Modifier.align(Alignment.TopEnd),
        )
    }
}

@Composable
private fun PreviewChip(text: String, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.bodySmall,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun <T> Segmented(
    options: List<Pair<T, String>>,
    selected: T,
    onSelect: (T) -> Unit,
) {
    SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
        options.forEachIndexed { index, (value, label) ->
            SegmentedButton(
                selected = value == selected,
                onClick = { onSelect(value) },
                shape = SegmentedButtonDefaults.itemShape(index = index, count = options.size),
                modifier = Modifier.heightIn(min = 48.dp),
                label = { Text(label, maxLines = 1) },
            )
        }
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
        Text(text = label, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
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
