package com.labelprint.app.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.labelprint.app.AppViewModel
import com.labelprint.app.R
import com.labelprint.app.data.BitmapMode
import com.labelprint.app.data.PrinterSettings
import com.labelprint.app.data.ScaleMode
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsSheet(
    model: AppViewModel,
    onDismiss: () -> Unit,
    onPickPrinter: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val settings = model.settings

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
                .navigationBarsPadding()
                .imePadding()
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = stringResource(R.string.action_settings),
                style = MaterialTheme.typography.titleLarge,
            )

            SectionTitle(stringResource(R.string.settings_section_preview))
            Preview(model = model)

            SectionTitle(stringResource(R.string.settings_section_label))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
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
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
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

            SectionTitle(stringResource(R.string.settings_section_crop))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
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
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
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
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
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
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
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

            SectionTitle(stringResource(R.string.settings_section_bitmap))
            Text(
                text = stringResource(R.string.settings_bitmap_mode),
                style = MaterialTheme.typography.bodyMedium,
            )
            Segmented(
                options = BitmapMode.entries.map { it to bitmapModeLabel(it) },
                selected = settings.bitmapMode,
                onSelect = { model.updateSettings(settings.copy(bitmapMode = it)) },
            )
            val thresholdLabel = stringResource(R.string.settings_threshold)
            Text(
                text = thresholdLabel,
                style = MaterialTheme.typography.bodyMedium,
            )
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
                    modifier = Modifier.weight(1f),
                )
                Text(
                    text = settings.threshold.toString(),
                    style = MaterialTheme.typography.bodyLarge,
                    textAlign = TextAlign.End,
                    modifier = Modifier.widthIn(min = 32.dp),
                )
            }
            SwitchRow(
                label = stringResource(R.string.settings_invert),
                checked = settings.invert,
                onCheckedChange = { model.updateSettings(settings.copy(invert = it)) },
            )
            Text(
                text = stringResource(R.string.settings_rotation),
                style = MaterialTheme.typography.bodyMedium,
            )
            Segmented(
                options = PrinterSettings.ROTATIONS.map {
                    it to stringResource(R.string.settings_rotation_value, it)
                },
                selected = settings.rotation,
                onSelect = { model.updateSettings(settings.copy(rotation = it)) },
            )
            Text(
                text = stringResource(R.string.settings_scale),
                style = MaterialTheme.typography.bodyMedium,
            )
            Segmented(
                options = ScaleMode.entries.map { it to scaleModeLabel(it) },
                selected = settings.scaleMode,
                onSelect = { model.updateSettings(settings.copy(scaleMode = it)) },
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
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

            SectionTitle(stringResource(R.string.settings_section_printer))
            val selected = settings.printerAddress.isNotBlank()
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(
                            if (selected) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.error
                            }
                        ),
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (settings.printerName.isBlank()) {
                            stringResource(R.string.printer_none)
                        } else {
                            settings.printerName
                        },
                    )
                    if (selected) {
                        Text(
                            text = stringResource(R.string.printer_connected),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                OutlinedButton(onClick = onPickPrinter) {
                    Text(stringResource(R.string.action_choose_printer))
                }
            }
        }
    }
}

@Composable
private fun Preview(model: AppViewModel) {
    val bitmap = model.preview
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(180.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant,
        ),
    ) {
        if (bitmap == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = stringResource(R.string.settings_preview_empty),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )
            }
        } else {
            Image(
                bitmap = bitmap.asImageBitmap(),
                contentDescription = stringResource(R.string.settings_preview),
                contentScale = ContentScale.Fit,
                modifier = Modifier.fillMaxSize(),
            )
        }
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleMedium,
        modifier = Modifier.padding(top = 8.dp),
    )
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
