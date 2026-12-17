package com.labelprint.app.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.Crossfade
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.ShortNavigationBar
import androidx.compose.material3.ShortNavigationBarItem
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.labelprint.app.AppViewModel
import com.labelprint.app.R
import com.labelprint.app.data.BitmapMode
import com.labelprint.app.data.CropTemplate
import com.labelprint.app.data.PrinterSettings
import com.labelprint.app.data.ScaleMode
import kotlin.math.roundToInt

private enum class SettingsTab(val titleRes: Int, val iconRes: Int) {
    Label(R.string.settings_section_label, R.drawable.ic_description),
    Crop(R.string.settings_section_crop, R.drawable.ic_crop),
    Bitmap(R.string.settings_section_bitmap, R.drawable.ic_tune),
}

@Composable
fun SettingsScreen(
    model: AppViewModel,
    snackbar: SnackbarHostState,
    onBack: () -> Unit,
    onAddPdf: () -> Unit,
) {
    val settings = model.settings
    var tabIndex by rememberSaveable { mutableIntStateOf(0) }
    var showCrop by rememberSaveable { mutableStateOf(false) }
    var showTransform by rememberSaveable { mutableStateOf(false) }
    var showSaveTemplate by rememberSaveable { mutableStateOf(false) }
    val tab = SettingsTab.entries[tabIndex]
    val motion = MaterialTheme.motionScheme

    Scaffold(
        modifier = Modifier.imePadding(),
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(snackbar) },
        bottomBar = {
            ShortNavigationBar {
                SettingsTab.entries.forEachIndexed { index, item ->
                    ShortNavigationBarItem(
                        selected = index == tabIndex,
                        onClick = { tabIndex = index },
                        icon = {
                            Icon(
                                painter = painterResource(item.iconRes),
                                contentDescription = null,
                                modifier = Modifier.size(24.dp),
                            )
                        },
                        label = {
                            Text(
                                text = stringResource(item.titleRes),
                                style = MaterialTheme.typography.labelMedium,
                            )
                        },
                    )
                }
            }
        },
    ) { padding ->
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentAlignment = Alignment.TopCenter,
        ) {
            val wide = maxWidth >= 700.dp
            Column(
                modifier = Modifier
                    .widthIn(max = if (wide) 1080.dp else 640.dp)
                    .fillMaxWidth()
                    .fillMaxSize(),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 8.dp, end = 16.dp, top = 12.dp, bottom = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.action_back),
                            tint = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                    Text(
                        text = stringResource(R.string.action_settings),
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier
                            .weight(1f)
                            .padding(start = 4.dp),
                    )
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.primaryContainer,
                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    ) {
                        Text(
                            text = stringResource(
                                R.string.label_size_badge,
                                settings.labelWidthMm,
                                settings.labelHeightMm,
                            ),
                            style = MonoTextStyle,
                            maxLines = 1,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
                        )
                    }
                }

                if (wide) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                    ) {
                        PreviewCard(
                            model = model,
                            onAddPdf = onAddPdf,
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .padding(start = 16.dp),
                        )
                        SettingsTabContent(
                            tab = tab,
                            model = model,
                            motion = motion,
                            onOpenCrop = { showCrop = true },
                            onSaveTemplate = { showSaveTemplate = true },
                            onOpenTransform = { showTransform = true },
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .padding(end = 16.dp, bottom = 16.dp),
                        )
                    }
                } else {
                    PreviewCard(
                        model = model,
                        onAddPdf = onAddPdf,
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .padding(horizontal = 16.dp),
                    )
                    SettingsTabContent(
                        tab = tab,
                        model = model,
                        motion = motion,
                        onOpenCrop = { showCrop = true },
                        onSaveTemplate = { showSaveTemplate = true },
                        onOpenTransform = { showTransform = true },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 16.dp),
                    )
                }
            }
        }
    }

    if (showCrop) {
        CropSheet(
            settings = settings,
            onApply = {
                model.updateSettings(it)
                showCrop = false
            },
            onDismiss = { showCrop = false },
        )
    }
    if (showTransform) {
        TransformSheet(
            settings = settings,
            onApply = {
                model.updateSettings(it)
                showTransform = false
            },
            onDismiss = { showTransform = false },
        )
    }
    if (showSaveTemplate) {
        SaveTemplateDialog(
            initialName = stringResource(
                R.string.settings_template_default,
                model.cropTemplates.size + 1,
            ),
            onSave = {
                model.saveCropTemplate(it)
                showSaveTemplate = false
            },
            onDismiss = { showSaveTemplate = false },
        )
    }
}

@Composable
private fun SettingsTabContent(
    tab: SettingsTab,
    model: AppViewModel,
    motion: androidx.compose.material3.MotionScheme,
    onOpenCrop: () -> Unit,
    onSaveTemplate: () -> Unit,
    onOpenTransform: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val settings = model.settings
    AnimatedContent(
        targetState = tab,
        modifier = modifier,
        transitionSpec = {
            val forward = targetState.ordinal > initialState.ordinal
            val spatial = motion.defaultSpatialSpec<IntOffset>()
            val effects = motion.defaultEffectsSpec<Float>()
            val enter = slideInHorizontally(spatial) { width ->
                if (forward) width / 4 else -width / 4
            } + fadeIn(effects)
            val exit = slideOutHorizontally(spatial) { width ->
                if (forward) -width / 4 else width / 4
            } + fadeOut(effects)
            enter togetherWith exit
        },
        label = "settingsTab",
    ) { current ->
        when (current) {
            SettingsTab.Label -> LabelSettings(settings) {
                model.updateSettings(it)
            }

            SettingsTab.Crop -> CropSettings(
                settings = settings,
                templates = model.cropTemplates,
                onOpenCrop = onOpenCrop,
                onSaveTemplate = onSaveTemplate,
                onApplyTemplate = model::applyCropTemplate,
                onDeleteTemplate = model::deleteCropTemplate,
            )

            SettingsTab.Bitmap -> BitmapSettings(
                settings = settings,
                onSettings = { model.updateSettings(it) },
                onOpenTransform = onOpenTransform,
            )
        }
    }
}

@Composable
private fun LabelSettings(
    settings: PrinterSettings,
    onSettings: (PrinterSettings) -> Unit,
) {
    Surface(
        shape = MaterialTheme.shapes.extraLarge,
        color = MaterialTheme.colorScheme.surfaceContainer,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                NumberField(
                    label = stringResource(R.string.settings_width),
                    value = settings.labelWidthMm,
                    range = PrinterSettings.WIDTH_RANGE,
                    onValueChange = { onSettings(settings.copy(labelWidthMm = it)) },
                    modifier = Modifier.weight(1f),
                )
                NumberField(
                    label = stringResource(R.string.settings_height),
                    value = settings.labelHeightMm,
                    range = PrinterSettings.HEIGHT_RANGE,
                    onValueChange = { onSettings(settings.copy(labelHeightMm = it)) },
                    modifier = Modifier.weight(1f),
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                NumberField(
                    label = stringResource(R.string.settings_gap),
                    value = settings.gapMm,
                    range = PrinterSettings.GAP_RANGE,
                    onValueChange = { onSettings(settings.copy(gapMm = it)) },
                    modifier = Modifier.weight(1f),
                )
                NumberField(
                    label = stringResource(R.string.settings_density),
                    value = settings.density,
                    range = PrinterSettings.DENSITY_RANGE,
                    onValueChange = { onSettings(settings.copy(density = it)) },
                    modifier = Modifier.weight(1f),
                )
                NumberField(
                    label = stringResource(R.string.settings_speed),
                    value = settings.speed,
                    range = PrinterSettings.SPEED_RANGE,
                    onValueChange = { onSettings(settings.copy(speed = it)) },
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
private fun CropSettings(
    settings: PrinterSettings,
    templates: List<CropTemplate>,
    onOpenCrop: () -> Unit,
    onSaveTemplate: () -> Unit,
    onApplyTemplate: (CropTemplate) -> Unit,
    onDeleteTemplate: (Long) -> Unit,
) {
    Surface(
        shape = MaterialTheme.shapes.extraLarge,
        color = MaterialTheme.colorScheme.surfaceContainer,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.settings_crop_card_title),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = cropSummary(settings),
                        style = MaterialTheme.typography.bodySmall.merge(TabularTextStyle),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 4.dp),
                    )
                }
                PillButton(
                    onClick = onOpenCrop,
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_crop),
                        contentDescription = null,
                        modifier = Modifier.size(20.dp),
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = stringResource(R.string.settings_crop_action),
                        style = MaterialTheme.typography.labelLarge,
                    )
                }
            }
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                PillButton(
                    onClick = onSaveTemplate,
                    containerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                    contentColor = MaterialTheme.colorScheme.onSurface,
                ) {
                    Text(
                        text = stringResource(R.string.settings_template_save),
                        style = MaterialTheme.typography.labelLarge,
                        maxLines = 1,
                    )
                }
                if (templates.isEmpty()) {
                    Text(
                        text = stringResource(R.string.settings_template_empty),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(start = 4.dp),
                    )
                } else {
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        templates.forEach { template ->
                            TemplateChip(
                                template = template,
                                onApply = { onApplyTemplate(template) },
                                onDelete = { onDeleteTemplate(template.id) },
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TemplateChip(
    template: CropTemplate,
    onApply: () -> Unit,
    onDelete: () -> Unit,
) {
    Surface(
        shape = CircleShape,
        color = MaterialTheme.colorScheme.surfaceContainerHighest,
        contentColor = MaterialTheme.colorScheme.onSurface,
    ) {
        Row(
            modifier = Modifier.heightIn(min = 48.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Surface(
                onClick = onApply,
                shape = CircleShape,
                color = MaterialTheme.colorScheme.surfaceContainerHighest,
                contentColor = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.heightIn(min = 48.dp),
            ) {
                Text(
                    text = template.name,
                    style = MaterialTheme.typography.labelLarge,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier
                        .widthIn(max = 140.dp)
                        .padding(start = 16.dp, end = 4.dp),
                )
            }
            IconButton(
                onClick = onDelete,
                modifier = Modifier.size(48.dp),
            ) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = stringResource(R.string.settings_template_delete, template.name),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(18.dp),
                )
            }
        }
    }
}

@Composable
private fun SaveTemplateDialog(
    initialName: String,
    onSave: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    var name by rememberSaveable { mutableStateOf(initialName) }
    AlertDialog(
        onDismissRequest = onDismiss,
        shape = MaterialTheme.shapes.extraLarge,
        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        title = {
            Text(
                text = stringResource(R.string.settings_template_save),
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
            )
        },
        text = {
            TextField(
                value = name,
                onValueChange = { name = it.take(40) },
                label = { Text(stringResource(R.string.settings_template_name)) },
                singleLine = true,
                shape = MaterialTheme.shapes.large,
                textStyle = MaterialTheme.typography.bodyLarge,
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent,
                    cursorColor = MaterialTheme.colorScheme.primary,
                    focusedTextColor = MaterialTheme.colorScheme.onSurface,
                    unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
                ),
                modifier = Modifier.fillMaxWidth(),
            )
        },
        confirmButton = {
            PillButton(
                onClick = { onSave(name.trim()) },
                enabled = name.isNotBlank(),
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
            ) {
                Text(
                    text = stringResource(R.string.action_save),
                    style = MaterialTheme.typography.labelLarge,
                )
            }
        },
        dismissButton = {
            PillButton(
                onClick = onDismiss,
                containerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                contentColor = MaterialTheme.colorScheme.onSurface,
            ) {
                Text(
                    text = stringResource(R.string.action_cancel),
                    style = MaterialTheme.typography.labelLarge,
                )
            }
        },
    )
}

@Composable
private fun BitmapSettings(
    settings: PrinterSettings,
    onSettings: (PrinterSettings) -> Unit,
    onOpenTransform: () -> Unit,
) {
    Surface(
        shape = MaterialTheme.shapes.extraLarge,
        color = MaterialTheme.colorScheme.surfaceContainer,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = stringResource(R.string.settings_bitmap_mode),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Segmented(
                    options = BitmapMode.entries.map { it to bitmapModeLabel(it) },
                    selected = settings.bitmapMode,
                    onSelect = { onSettings(settings.copy(bitmapMode = it)) },
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = stringResource(R.string.settings_threshold),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.weight(1f),
                    )
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.primaryContainer,
                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    ) {
                        Text(
                            text = settings.threshold.toString(),
                            style = MonoTextStyle,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        )
                    }
                }
                Slider(
                    value = settings.threshold.toFloat(),
                    onValueChange = {
                        onSettings(settings.copy(threshold = it.roundToInt()))
                    },
                    valueRange = 0f..255f,
                    colors = SliderDefaults.colors(
                        thumbColor = MaterialTheme.colorScheme.primary,
                        activeTrackColor = MaterialTheme.colorScheme.primary,
                        inactiveTrackColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                        activeTickColor = Color.Transparent,
                        inactiveTickColor = Color.Transparent,
                    ),
                )
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            SettingSwitch(
                label = stringResource(R.string.settings_invert),
                checked = settings.invert,
                onCheckedChange = { onSettings(settings.copy(invert = it)) },
            )

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.settings_transform_title),
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = transformSummary(settings),
                        style = MaterialTheme.typography.bodySmall.merge(TabularTextStyle),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 4.dp),
                    )
                }
                PillButton(
                    onClick = onOpenTransform,
                    containerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                    contentColor = MaterialTheme.colorScheme.onSurface,
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_tune),
                        contentDescription = null,
                        modifier = Modifier.size(20.dp),
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = stringResource(R.string.settings_transform_action),
                        style = MaterialTheme.typography.labelLarge,
                    )
                }
            }
        }
    }
}

@Composable
private fun PreviewCard(
    model: AppViewModel,
    onAddPdf: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val bitmap = model.preview
    val file = model.files.firstOrNull()
    val motion = MaterialTheme.motionScheme
    Surface(
        shape = MaterialTheme.shapes.extraLarge,
        color = MaterialTheme.colorScheme.surfaceContainer,
        modifier = modifier.dashedBorder(MaterialTheme.colorScheme.outlineVariant),
    ) {
        when {
            model.filesLoading -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(vertical = 24.dp, horizontal = 24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    LoadingIndicator(color = MaterialTheme.colorScheme.primary)
                    Text(
                        text = stringResource(R.string.loading_pdf),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(top = 16.dp),
                    )
                }
            }

            file == null -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    Box(
                        modifier = Modifier
                            .size(56.dp)
                            .clip(MaterialTheme.shapes.large)
                            .background(MaterialTheme.colorScheme.primaryContainer),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.ic_picture_as_pdf),
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.size(28.dp),
                        )
                    }
                    Text(
                        text = stringResource(R.string.settings_preview_empty),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(top = 16.dp, bottom = 16.dp),
                    )
                    PillButton(
                        onClick = onAddPdf,
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.ic_upload_file),
                            contentDescription = null,
                            modifier = Modifier.size(20.dp),
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = stringResource(R.string.action_pick_pdf),
                            style = MaterialTheme.typography.labelLarge,
                        )
                    }
                }
            }

            bitmap == null && model.previewLoading -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(vertical = 24.dp, horizontal = 24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    LoadingIndicator(color = MaterialTheme.colorScheme.primary)
                    Text(
                        text = stringResource(R.string.preview_loading),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(top = 16.dp),
                    )
                }
            }

            bitmap != null -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .clip(MaterialTheme.shapes.large)
                            .background(MaterialTheme.colorScheme.surfaceContainerHighest),
                        contentAlignment = Alignment.Center,
                    ) {
                        Crossfade(
                            targetState = bitmap,
                            modifier = Modifier.fillMaxSize(),
                            animationSpec = motion.defaultEffectsSpec(),
                            label = "previewImage",
                        ) { frame ->
                            Image(
                                bitmap = frame.asImageBitmap(),
                                contentDescription = stringResource(R.string.settings_preview),
                                contentScale = ContentScale.Fit,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(8.dp),
                            )
                        }
                        if (model.previewLoading) {
                            LoadingIndicator(
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(12.dp)
                                    .size(24.dp),
                            )
                        }
                    }
                    Text(
                        text = stringResource(
                            R.string.preview_file_info,
                            file.name,
                            stringResource(R.string.page_count, file.pageCount),
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }

            else -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = stringResource(R.string.preview_unavailable),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CropSheet(
    settings: PrinterSettings,
    onApply: (PrinterSettings) -> Unit,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var draft by remember { mutableStateOf(settings) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = MaterialTheme.shapes.extraLarge,
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        tonalElevation = 2.dp,
        scrimColor = MaterialTheme.colorScheme.scrim.copy(alpha = 0.6f),
        dragHandle = null,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .imePadding()
                .padding(start = 24.dp, end = 24.dp, top = 12.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            SheetHandle()
            SheetHeader(
                title = stringResource(R.string.settings_section_crop),
                description = stringResource(R.string.settings_crop_desc),
                onClose = onDismiss,
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                NumberField(
                    label = stringResource(R.string.settings_grid_cols),
                    value = draft.gridCols,
                    range = PrinterSettings.GRID_RANGE,
                    onValueChange = { draft = draft.copy(gridCols = it) },
                    modifier = Modifier.weight(1f),
                )
                NumberField(
                    label = stringResource(R.string.settings_grid_rows),
                    value = draft.gridRows,
                    range = PrinterSettings.GRID_RANGE,
                    onValueChange = { draft = draft.copy(gridRows = it) },
                    modifier = Modifier.weight(1f),
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                NumberField(
                    label = stringResource(R.string.settings_margin_mm),
                    value = draft.cropMarginMm,
                    range = PrinterSettings.CROP_RANGE,
                    onValueChange = { draft = draft.copy(cropMarginMm = it) },
                    modifier = Modifier.weight(1f),
                )
                NumberField(
                    label = stringResource(R.string.settings_spacing_mm),
                    value = draft.cropSpacingMm,
                    range = PrinterSettings.CROP_RANGE,
                    onValueChange = { draft = draft.copy(cropSpacingMm = it) },
                    modifier = Modifier.weight(1f),
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                NumberField(
                    label = stringResource(R.string.settings_crop_top),
                    value = draft.cropTopMm,
                    range = PrinterSettings.CROP_RANGE,
                    onValueChange = { draft = draft.copy(cropTopMm = it) },
                    modifier = Modifier.weight(1f),
                )
                NumberField(
                    label = stringResource(R.string.settings_crop_bottom),
                    value = draft.cropBottomMm,
                    range = PrinterSettings.CROP_RANGE,
                    onValueChange = { draft = draft.copy(cropBottomMm = it) },
                    modifier = Modifier.weight(1f),
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                NumberField(
                    label = stringResource(R.string.settings_crop_left),
                    value = draft.cropLeftMm,
                    range = PrinterSettings.CROP_RANGE,
                    onValueChange = { draft = draft.copy(cropLeftMm = it) },
                    modifier = Modifier.weight(1f),
                )
                NumberField(
                    label = stringResource(R.string.settings_crop_right),
                    value = draft.cropRightMm,
                    range = PrinterSettings.CROP_RANGE,
                    onValueChange = { draft = draft.copy(cropRightMm = it) },
                    modifier = Modifier.weight(1f),
                )
            }
            SettingSwitch(
                label = stringResource(R.string.settings_skip_empty),
                checked = draft.skipEmpty,
                onCheckedChange = { draft = draft.copy(skipEmpty = it) },
            )
            SheetActions(
                onCancel = onDismiss,
                onApply = { onApply(draft) },
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TransformSheet(
    settings: PrinterSettings,
    onApply: (PrinterSettings) -> Unit,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var draft by remember { mutableStateOf(settings) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = MaterialTheme.shapes.extraLarge,
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        tonalElevation = 2.dp,
        scrimColor = MaterialTheme.colorScheme.scrim.copy(alpha = 0.6f),
        dragHandle = null,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .imePadding()
                .padding(start = 24.dp, end = 24.dp, top = 12.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            SheetHandle()
            SheetHeader(
                title = stringResource(R.string.settings_transform_title),
                description = stringResource(R.string.settings_transform_desc),
                onClose = onDismiss,
            )

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = stringResource(R.string.settings_rotation),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Segmented(
                    options = PrinterSettings.ROTATIONS.map {
                        it to stringResource(R.string.settings_rotation_value, it)
                    },
                    selected = draft.rotation,
                    onSelect = { draft = draft.copy(rotation = it) },
                    textStyle = MonoTextStyle,
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = stringResource(R.string.settings_scale),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Segmented(
                    options = ScaleMode.entries.map { it to scaleModeLabel(it) },
                    selected = draft.scaleMode,
                    onSelect = { draft = draft.copy(scaleMode = it) },
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                NumberField(
                    label = stringResource(R.string.settings_offset_x),
                    value = draft.offsetXDots,
                    range = PrinterSettings.OFFSET_RANGE,
                    onValueChange = { draft = draft.copy(offsetXDots = it) },
                    keyboardType = KeyboardType.Text,
                    modifier = Modifier.weight(1f),
                )
                NumberField(
                    label = stringResource(R.string.settings_offset_y),
                    value = draft.offsetYDots,
                    range = PrinterSettings.OFFSET_RANGE,
                    onValueChange = { draft = draft.copy(offsetYDots = it) },
                    keyboardType = KeyboardType.Text,
                    modifier = Modifier.weight(1f),
                )
            }

            SheetActions(
                onCancel = onDismiss,
                onApply = { onApply(draft) },
            )
        }
    }
}

@Composable
private fun cropSummary(settings: PrinterSettings): String {
    val base = stringResource(
        R.string.settings_crop_summary,
        settings.gridCols,
        settings.gridRows,
        settings.cropMarginMm,
    )
    return if (settings.skipEmpty) {
        base + " · " + stringResource(R.string.settings_skip_empty)
    } else {
        base
    }
}

@Composable
private fun transformSummary(settings: PrinterSettings): String = stringResource(
    R.string.settings_transform_summary,
    settings.rotation,
    scaleModeLabel(settings.scaleMode),
    settings.offsetXDots,
    settings.offsetYDots,
)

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

private fun Modifier.dashedBorder(color: Color, radius: Dp = 28.dp): Modifier = drawBehind {
    drawRoundRect(
        color = color,
        cornerRadius = CornerRadius(radius.toPx()),
        style = Stroke(
            width = 1.dp.toPx(),
            pathEffect = PathEffect.dashPathEffect(
                floatArrayOf(8.dp.toPx(), 6.dp.toPx()),
            ),
        ),
    )
}
