package com.labelprint.app.ui

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.labelprint.app.AppViewModel
import com.labelprint.app.PrintState
import com.labelprint.app.R
import com.labelprint.app.data.PdfFileItem
import com.labelprint.app.data.PrinterSettings
import kotlinx.coroutines.launch

private enum class HomeContent { Loading, Empty, Files }

private enum class Screen { Home, Settings, About }

@Composable
fun App(model: AppViewModel) {
    val context = LocalContext.current
    val resources = LocalResources.current
    val scope = rememberCoroutineScope()
    val snackbar = remember { SnackbarHostState() }
    val picker = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenMultipleDocuments()
    ) { uris -> model.addFiles(uris) }
    val requestBluetooth = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (!granted) {
            scope.launch { snackbar.showSnackbar(resources.getString(R.string.error_bluetooth)) }
        }
    }
    fun ensureBluetooth(): Boolean {
        val granted = Build.VERSION.SDK_INT < Build.VERSION_CODES.S ||
            context.checkSelfPermission(Manifest.permission.BLUETOOTH_CONNECT) ==
            PackageManager.PERMISSION_GRANTED
        if (!granted) requestBluetooth.launch(Manifest.permission.BLUETOOTH_CONNECT)
        return granted
    }
    var screen by rememberSaveable { mutableStateOf(Screen.Home) }
    var pickingPrinter by rememberSaveable { mutableStateOf(false) }
    var showPrint by rememberSaveable { mutableStateOf(false) }
    val settings = model.settings

    LaunchedEffect(model.printState) {
        val state = model.printState
        when (state) {
            is PrintState.Success -> {
                snackbar.showSnackbar(resources.getString(R.string.print_success, state.labels))
                model.consumePrintMessage()
            }
            is PrintState.Failed -> {
                snackbar.showSnackbar(resources.getString(R.string.print_failed))
            }
            else -> { }
        }
    }
    LaunchedEffect(model.fileError) {
        model.fileError?.let {
            snackbar.showSnackbar(it)
            model.consumeFileError()
        }
    }

    val deleteFile: (Int, PdfFileItem) -> Unit = { index, file ->
        model.removeFile(file.id)
        scope.launch {
            val result = snackbar.showSnackbar(
                message = resources.getString(R.string.file_deleted),
                actionLabel = resources.getString(R.string.action_undo),
                duration = SnackbarDuration.Short,
            )
            if (result == SnackbarResult.ActionPerformed) {
                model.restoreFile(index, file)
            }
        }
    }

    val clearFiles: () -> Unit = {
        val snapshot = model.files.toList()
        model.clearFiles()
        scope.launch {
            val result = snackbar.showSnackbar(
                message = resources.getString(R.string.files_cleared),
                actionLabel = resources.getString(R.string.action_undo),
                duration = SnackbarDuration.Short,
            )
            if (result == SnackbarResult.ActionPerformed) {
                model.restoreFiles(snapshot)
            }
        }
    }

    val startPrint = {
        if (model.files.isEmpty()) {
            model.print(0)
        } else {
            showPrint = true
        }
    }

    val openPrinter: () -> Unit = {
        if (ensureBluetooth()) {
            model.refreshPrinters()
            pickingPrinter = true
        }
    }

    BackHandler(enabled = screen != Screen.Home && !pickingPrinter) {
        screen = Screen.Home
    }

    val motion = MaterialTheme.motionScheme
    AnimatedContent(
        targetState = screen,
        transitionSpec = {
            val forward = targetState.ordinal > initialState.ordinal
            val spatial = motion.defaultSpatialSpec<IntOffset>()
            val effects = motion.defaultEffectsSpec<Float>()
            if (forward) {
                (slideInHorizontally(spatial) { it / 3 } + fadeIn(effects)) togetherWith
                    (slideOutHorizontally(spatial) { -it / 8 } + fadeOut(effects))
            } else {
                (slideInHorizontally(spatial) { -it / 8 } + fadeIn(effects)) togetherWith
                    (slideOutHorizontally(spatial) { it / 3 } + fadeOut(effects))
            }
        },
        label = "mainScreen",
    ) { target ->
        when (target) {
            Screen.Home -> HomeScreen(
                model = model,
                snackbar = snackbar,
                onAddPdf = { picker.launch(arrayOf("application/pdf")) },
                onOpenSettings = { screen = Screen.Settings },
                onOpenAbout = { screen = Screen.About },
                onOpenPrinter = openPrinter,
                onDeleteFile = deleteFile,
                onClearFiles = clearFiles,
                onPrint = startPrint,
                onStop = model::cancelPrint,
            )

            Screen.Settings -> SettingsScreen(
                model = model,
                snackbar = snackbar,
                onBack = { screen = Screen.Home },
                onOpenPrinter = openPrinter,
                onAddPdf = { picker.launch(arrayOf("application/pdf")) },
            )

            Screen.About -> AboutScreen(onBack = { screen = Screen.Home })
        }
    }

    if (showPrint) {
        val resume = ((model.printState as? PrintState.Failed)?.printed ?: 0) + 1
        PrintStartSheet(
            total = model.labelTotal,
            initialStart = resume,
            onPrint = { startAt ->
                showPrint = false
                if (ensureBluetooth()) model.print(startAt)
            },
            onDismiss = { showPrint = false },
        )
    }

    if (pickingPrinter) {
        PrinterPickerSheet(
            printers = model.pairedPrinters,
            selectedAddress = settings.printerAddress,
            onApply = { option ->
                model.updateSettings(
                    model.settings.copy(
                        printerName = option.name,
                        printerAddress = option.address,
                    )
                )
                pickingPrinter = false
            },
            onDismiss = { pickingPrinter = false },
        )
    }
}

@Composable
private fun HomeScreen(
    model: AppViewModel,
    snackbar: SnackbarHostState,
    onAddPdf: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenAbout: () -> Unit,
    onOpenPrinter: () -> Unit,
    onDeleteFile: (Int, PdfFileItem) -> Unit,
    onClearFiles: () -> Unit,
    onPrint: () -> Unit,
    onStop: () -> Unit,
) {
    val settings = model.settings
    val labels = model.labelTotal
    val loadingFiles = model.filesLoading
    val running = model.printState as? PrintState.Running
    val motion = MaterialTheme.motionScheme
    val content = when {
        loadingFiles -> HomeContent.Loading
        model.files.isEmpty() -> HomeContent.Empty
        else -> HomeContent.Files
    }

    LaunchedEffect(Unit) {
        model.updateLabelCount()
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(snackbar) },
        bottomBar = {
            HomeDock(
                printing = running,
                labels = labels,
                labelCounting = model.labelCounting,
                loadingFiles = loadingFiles,
                hasFiles = model.files.isNotEmpty(),
                onPrint = onPrint,
                onStop = onStop,
                onAddPdf = onAddPdf,
                onClearFiles = onClearFiles,
                onOpenSettings = onOpenSettings,
                onOpenAbout = onOpenAbout,
            )
        },
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentAlignment = Alignment.TopCenter,
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 720.dp)
                    .fillMaxWidth()
                    .fillMaxSize(),
            ) {
                HomeHeader(
                    busy = loadingFiles || running != null,
                    onClick = onOpenPrinter,
                )

                AnimatedContent(
                    targetState = content,
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    transitionSpec = {
                        val spatial = motion.defaultSpatialSpec<Float>()
                        val effects = motion.defaultEffectsSpec<Float>()
                        (fadeIn(effects) + scaleIn(spatial, initialScale = 0.96f)) togetherWith
                            (fadeOut(effects) + scaleOut(spatial, targetScale = 0.98f))
                    },
                    label = "homeContent",
                ) { state ->
                    when (state) {
                        HomeContent.Loading -> LoadingPanel(
                            text = stringResource(R.string.loading_pdf),
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(start = 16.dp, end = 16.dp, bottom = 8.dp),
                        )

                        HomeContent.Empty -> EmptyPanel(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(start = 16.dp, end = 16.dp, bottom = 8.dp),
                        )

                        HomeContent.Files -> LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(
                                start = 16.dp,
                                end = 16.dp,
                                bottom = 8.dp,
                            ),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            itemsIndexed(model.files, key = { _, file -> file.id }) { index, file ->
                                FileCard(
                                    file = file,
                                    settings = settings,
                                    onCopies = { model.updateCopies(file.id, it) },
                                    onDelete = { onDeleteFile(index, file) },
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HomeHeader(
    busy: Boolean,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Surface(
            shape = groupShape(0, 2),
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            contentColor = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier
                .weight(1f)
                .height(64.dp),
        ) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = stringResource(R.string.home_header),
                    style = MaterialTheme.typography.headlineMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(horizontal = 16.dp),
                )
            }
        }
        Surface(
            onClick = onClick,
            enabled = !busy,
            shape = groupShape(1, 2),
            color = MaterialTheme.colorScheme.primaryContainer,
            contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
            modifier = Modifier.height(64.dp),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxHeight()
                    .padding(horizontal = 20.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_bluetooth),
                    contentDescription = null,
                    modifier = Modifier.size(20.dp),
                )
                Text(
                    text = stringResource(R.string.action_connect),
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                )
            }
        }
    }
}

@Composable
private fun EmptyPanel(modifier: Modifier = Modifier) {
    Surface(
        shape = CardShape,
        color = MaterialTheme.colorScheme.surfaceContainer,
        modifier = modifier,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_description),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.size(48.dp),
            )
            Text(
                text = stringResource(R.string.home_empty_title),
                style = MaterialTheme.typography.displaySmall,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(top = 16.dp),
            )
            Text(
                text = stringResource(R.string.home_empty_body),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 8.dp),
            )
        }
    }
}

@Composable
private fun FileCard(
    file: PdfFileItem,
    settings: PrinterSettings,
    onCopies: (Int) -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = CardShape,
        color = MaterialTheme.colorScheme.surfaceContainer,
        modifier = modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp)
                .height(160.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLowest,
                modifier = Modifier
                    .width(104.dp)
                    .fillMaxHeight(),
            ) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center,
                ) {
                    val thumbnail = rememberLabelThumbnail(file.uri, settings)
                    when {
                        thumbnail.image != null -> Image(
                            bitmap = thumbnail.image,
                            contentDescription = stringResource(R.string.file_thumbnail, file.name),
                            contentScale = ContentScale.Fit,
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(6.dp),
                        )

                        thumbnail.loading -> LoadingIndicator(
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(32.dp),
                        )

                        else -> Icon(
                            painter = painterResource(R.drawable.ic_picture_as_pdf),
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(32.dp),
                        )
                    }
                }
            }
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
                verticalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.Top,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = file.name,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = stringResource(R.string.page_count, file.pageCount),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(top = 4.dp),
                        )
                    }
                    IconButton(onClick = onDelete) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = stringResource(R.string.action_delete_file),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
                Stepper(
                    value = file.copies,
                    range = PrinterSettings.COPIES_RANGE,
                    onChange = onCopies,
                    modifier = Modifier.align(Alignment.End),
                )
            }
        }
    }
}

@Composable
private fun HomeDock(
    printing: PrintState.Running?,
    labels: Int,
    labelCounting: Boolean,
    loadingFiles: Boolean,
    hasFiles: Boolean,
    onPrint: () -> Unit,
    onStop: () -> Unit,
    onAddPdf: () -> Unit,
    onClearFiles: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenAbout: () -> Unit,
) {
    val motion = MaterialTheme.motionScheme
    val actionsEnabled = !loadingFiles && printing == null
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.background)
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Row(
            modifier = Modifier
                .widthIn(max = 720.dp)
                .fillMaxWidth()
                .align(Alignment.CenterHorizontally),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            DockIconButton(
                onClick = onClearFiles,
                enabled = actionsEnabled && hasFiles,
                label = stringResource(R.string.action_clear_all),
                shape = groupShape(0, 3),
                containerColor = MaterialTheme.colorScheme.errorContainer,
                contentColor = MaterialTheme.colorScheme.onErrorContainer,
            ) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = null,
                    modifier = Modifier.size(24.dp),
                )
            }
            DockIconButton(
                onClick = onOpenSettings,
                enabled = actionsEnabled,
                label = stringResource(R.string.action_settings),
                shape = groupShape(1, 3),
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
            ) {
                Icon(
                    imageVector = Icons.Default.Settings,
                    contentDescription = null,
                    modifier = Modifier.size(24.dp),
                )
            }
            Surface(
                onClick = onAddPdf,
                enabled = actionsEnabled,
                shape = groupShape(2, 3),
                color = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier
                    .weight(1f)
                    .height(64.dp),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 20.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = null,
                        modifier = Modifier.size(24.dp),
                    )
                    Text(
                        text = stringResource(R.string.action_add),
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 1,
                        modifier = Modifier.padding(start = 8.dp),
                    )
                }
            }
        }

        Row(
            modifier = Modifier
                .widthIn(max = 720.dp)
                .fillMaxWidth()
                .align(Alignment.CenterHorizontally),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            TotalLabelCard(
                printing = printing,
                labels = labels,
                labelCounting = labelCounting,
                enabled = !loadingFiles && !labelCounting,
                onPrint = onPrint,
                onStop = onStop,
                shape = groupShape(0, 2),
                modifier = Modifier.weight(1.6f),
            )
            AboutDockCard(
                printing = printing != null,
                enabled = !loadingFiles && printing == null,
                onOpenAbout = onOpenAbout,
                shape = groupShape(1, 2),
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun TotalLabelCard(
    printing: PrintState.Running?,
    labels: Int,
    labelCounting: Boolean,
    enabled: Boolean,
    onPrint: () -> Unit,
    onStop: () -> Unit,
    shape: RoundedCornerShape,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = if (printing != null) onStop else onPrint,
        enabled = enabled,
        shape = shape,
        color = MaterialTheme.colorScheme.secondaryContainer,
        contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
        modifier = modifier.height(88.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (printing != null) {
                CircularProgressIndicator(
                    progress = {
                        if (printing.total <= 0) 0f else printing.done.toFloat() / printing.total
                    },
                    modifier = Modifier.size(36.dp),
                    color = MaterialTheme.colorScheme.primary,
                    trackColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                    strokeWidth = 4.dp,
                    strokeCap = StrokeCap.Round,
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(
                            R.string.printing_progress,
                            printing.done,
                            printing.total,
                        ),
                        style = MaterialTheme.typography.titleSmall,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = stringResource(R.string.action_stop),
                        style = MaterialTheme.typography.labelMedium,
                    )
                }
            } else {
                Text(
                    text = if (labelCounting) "…" else labels.toString(),
                    style = MaterialTheme.typography.displaySmall,
                    maxLines = 1,
                )
                Text(
                    text = stringResource(R.string.home_total_label),
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 2,
                )
            }
        }
    }
}

@Composable
private fun DockIconButton(
    onClick: () -> Unit,
    enabled: Boolean,
    label: String,
    shape: RoundedCornerShape,
    containerColor: Color,
    contentColor: Color,
    content: @Composable () -> Unit,
) {
    Surface(
        onClick = onClick,
        enabled = enabled,
        shape = shape,
        color = if (enabled) containerColor else MaterialTheme.colorScheme.surfaceContainerHigh,
        contentColor = if (enabled) contentColor else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f),
        modifier = Modifier
            .size(64.dp)
            .semantics { contentDescription = label },
    ) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center,
        ) {
            content()
        }
    }
}

@Composable
private fun AboutDockCard(
    printing: Boolean,
    enabled: Boolean,
    onOpenAbout: () -> Unit,
    shape: RoundedCornerShape,
    modifier: Modifier = Modifier,
) {
    val motion = MaterialTheme.motionScheme
    Surface(
        onClick = onOpenAbout,
        enabled = enabled,
        shape = shape,
        color = MaterialTheme.colorScheme.primaryContainer,
        contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
        modifier = modifier.height(88.dp),
    ) {
        AnimatedContent(
            targetState = printing,
            transitionSpec = {
                val spatial = motion.defaultSpatialSpec<Float>()
                val effects = motion.defaultEffectsSpec<Float>()
                (fadeIn(effects) + scaleIn(spatial, initialScale = 0.9f)) togetherWith
                    (fadeOut(effects) + scaleOut(spatial, targetScale = 0.9f))
            },
            label = "aboutDock",
        ) { active ->
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center,
            ) {
                if (active) {
                    val description = stringResource(R.string.about_printing)
                    LoadingIndicator(
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier
                            .size(28.dp)
                            .semantics { contentDescription = description },
                    )
                } else {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Default.Info,
                            contentDescription = null,
                            modifier = Modifier.size(24.dp),
                        )
                        Text(
                            text = stringResource(R.string.action_about),
                            style = MaterialTheme.typography.titleMedium,
                            maxLines = 1,
                        )
                    }
                }
            }
        }
    }
}
