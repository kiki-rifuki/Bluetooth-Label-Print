package com.labelprint.app.ui

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkVertically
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
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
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
    val scope = rememberCoroutineScope()
    val snackbar = remember { SnackbarHostState() }
    val picker = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenMultipleDocuments()
    ) { uris -> model.addFiles(uris) }
    val requestBluetooth = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (!granted) {
            scope.launch { snackbar.showSnackbar(context.getString(R.string.error_bluetooth)) }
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
    val settings = model.settings

    LaunchedEffect(model.printState) {
        val state = model.printState
        if (state is PrintState.Success) {
            snackbar.showSnackbar(context.getString(R.string.print_success, state.labels))
            model.consumePrintMessage()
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
                message = context.getString(R.string.file_deleted),
                actionLabel = context.getString(R.string.action_undo),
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
                message = context.getString(R.string.files_cleared),
                actionLabel = context.getString(R.string.action_undo),
            )
            if (result == SnackbarResult.ActionPerformed) {
                model.restoreFiles(snapshot)
            }
        }
    }

    val startPrint = {
        val resume = (model.printState as? PrintState.Failed)?.printed ?: 0
        if (ensureBluetooth()) model.print(resume)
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
                onOpenPrinter = {
                    if (ensureBluetooth()) {
                        model.refreshPrinters()
                        pickingPrinter = true
                    }
                },
                onDeleteFile = deleteFile,
                onClearFiles = clearFiles,
                onPrint = startPrint,
                onStop = model::cancelPrint,
            )

            Screen.Settings -> SettingsScreen(
                model = model,
                snackbar = snackbar,
                onBack = { screen = Screen.Home },
                onAddPdf = { picker.launch(arrayOf("application/pdf")) },
            )

            Screen.About -> AboutScreen(onBack = { screen = Screen.Home })
        }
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
    val printerSelected = settings.printerAddress.isNotBlank()
    val loadingFiles = model.filesLoading
    val running = model.printState as? PrintState.Running
    val busy = loadingFiles || running != null
    val reason = when {
        !printerSelected -> stringResource(R.string.printer_not_connected)
        model.files.isEmpty() -> stringResource(R.string.file_empty)
        model.labelCounting -> null
        labels == 0 -> stringResource(R.string.file_empty)
        else -> null
    }
    val motion = MaterialTheme.motionScheme
    val content = when {
        loadingFiles -> HomeContent.Loading
        model.files.isEmpty() -> HomeContent.Empty
        else -> HomeContent.Files
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(snackbar) },
        bottomBar = {
            PrintDock(
                printState = model.printState,
                labels = labels,
                labelCounting = model.labelCounting,
                printerSelected = printerSelected,
                loadingFiles = loadingFiles,
                reason = reason,
                onPrint = onPrint,
                onRetry = onPrint,
                onStop = onStop,
                onOpenAbout = onOpenAbout,
            )
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
        ) {
            HomeHeader(
                printerName = if (settings.printerName.isBlank()) {
                    stringResource(R.string.printer_none)
                } else {
                    settings.printerName
                },
                connected = printerSelected,
                enabled = !busy,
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

                    HomeContent.Empty -> EmptyState(
                        onAddPdf = onAddPdf,
                        onOpenSettings = onOpenSettings,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(start = 16.dp, end = 16.dp, bottom = 8.dp),
                    )

                    HomeContent.Files -> Column(modifier = Modifier.fillMaxSize()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            PillButton(
                                onClick = onAddPdf,
                                enabled = !busy,
                                containerColor = MaterialTheme.colorScheme.primary,
                                contentColor = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.weight(1f),
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Add,
                                    contentDescription = null,
                                    modifier = Modifier.size(20.dp),
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = stringResource(R.string.action_add_pdf),
                                    style = MaterialTheme.typography.labelLarge,
                                    maxLines = 1,
                                )
                            }
                            PillButton(
                                onClick = onOpenSettings,
                                enabled = !busy,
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
                                    text = stringResource(R.string.action_settings),
                                    style = MaterialTheme.typography.labelLarge,
                                    maxLines = 1,
                                )
                            }
                        }
                        AnimatedVisibility(
                            visible = model.files.isNotEmpty(),
                            enter = fadeIn(motion.defaultEffectsSpec()) +
                                expandVertically(motion.defaultSpatialSpec()),
                            exit = fadeOut(motion.fastEffectsSpec()) +
                                shrinkVertically(motion.fastSpatialSpec()),
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(start = 16.dp, end = 16.dp, top = 8.dp),
                                contentAlignment = Alignment.CenterEnd,
                            ) {
                                PillButton(
                                    onClick = onClearFiles,
                                    enabled = !busy,
                                    containerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                                    contentColor = MaterialTheme.colorScheme.error,
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Delete,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp),
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = stringResource(R.string.action_clear_all),
                                        style = MaterialTheme.typography.labelLarge,
                                        maxLines = 1,
                                    )
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        LazyVerticalGrid(
                            columns = GridCells.Fixed(2),
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f),
                            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            itemsIndexed(model.files, key = { _, file -> file.id }) { index, file ->
                                FileCard(
                                    file = file,
                                    settings = settings,
                                    onCopies = { model.updateCopies(file.id, it) },
                                    onDelete = { onDeleteFile(index, file) },
                                    modifier = Modifier.animateItem(
                                        fadeInSpec = motion.defaultEffectsSpec(),
                                        placementSpec = motion.defaultSpatialSpec(),
                                        fadeOutSpec = motion.fastEffectsSpec(),
                                    ),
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
    printerName: String,
    connected: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 16.dp, end = 16.dp, top = 24.dp, bottom = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(
            text = stringResource(R.string.app_name),
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )
        Surface(
            onClick = onClick,
            enabled = enabled,
            shape = CircleShape,
            color = MaterialTheme.colorScheme.surfaceContainer,
            contentColor = if (connected) {
                MaterialTheme.colorScheme.onSurface
            } else {
                MaterialTheme.colorScheme.error
            },
            modifier = Modifier
                .heightIn(min = 48.dp)
                .widthIn(max = 168.dp),
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(
                            if (connected) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.error
                            }
                        ),
                )
                Text(
                    text = printerName,
                    style = MaterialTheme.typography.labelMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
private fun EmptyState(
    onAddPdf: () -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = RoundedCornerShape(28.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        modifier = modifier,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
        ) {
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_picture_as_pdf),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.size(32.dp),
                )
            }
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    text = stringResource(R.string.file_empty),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center,
                )
                Text(
                    text = stringResource(R.string.file_empty_body),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )
            }
            PillButton(
                onClick = onAddPdf,
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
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
            PillButton(
                onClick = onOpenSettings,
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
                    text = stringResource(R.string.action_settings),
                    style = MaterialTheme.typography.labelLarge,
                )
            }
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
        shape = RoundedCornerShape(28.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        modifier = modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(140.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(MaterialTheme.colorScheme.surfaceContainerHighest),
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
                            .padding(4.dp),
                    )

                    thumbnail.loading -> LoadingIndicator(
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(40.dp),
                    )

                    else -> Icon(
                        painter = painterResource(R.drawable.ic_picture_as_pdf),
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(32.dp),
                    )
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = file.name,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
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
                modifier = Modifier.align(Alignment.CenterHorizontally),
            )
        }
    }
}

@Composable
private fun PrintDock(
    printState: PrintState,
    labels: Int,
    labelCounting: Boolean,
    printerSelected: Boolean,
    loadingFiles: Boolean,
    reason: String?,
    onPrint: () -> Unit,
    onRetry: () -> Unit,
    onStop: () -> Unit,
    onOpenAbout: () -> Unit,
) {
    val motion = MaterialTheme.motionScheme
    val running = printState is PrintState.Running
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface)
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 12.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Surface(
                shape = RoundedCornerShape(28.dp),
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                modifier = Modifier.weight(1f),
            ) {
                AnimatedContent(
                    targetState = printState,
                    contentKey = { state ->
                        when (state) {
                            is PrintState.Running -> 0
                            is PrintState.Failed -> 1
                            else -> 2
                        }
                    },
                    transitionSpec = {
                        val spatial = motion.defaultSpatialSpec<Float>()
                        val effects = motion.defaultEffectsSpec<Float>()
                        (fadeIn(effects) + scaleIn(spatial, initialScale = 0.96f)) togetherWith
                            (fadeOut(effects) + scaleOut(spatial, targetScale = 0.96f))
                    },
                    label = "printDock",
                ) { state ->
                when (state) {
                    is PrintState.Running -> {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            CircularProgressIndicator(
                                progress = {
                                    if (state.total <= 0) {
                                        0f
                                    } else {
                                        state.done.toFloat() / state.total
                                    }
                                },
                                modifier = Modifier.size(40.dp),
                                color = MaterialTheme.colorScheme.primary,
                                trackColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                                strokeWidth = 4.dp,
                                strokeCap = StrokeCap.Round,
                            )
                            Text(
                                text = stringResource(
                                    R.string.printing_progress,
                                    state.done,
                                    state.total,
                                ),
                                style = MaterialTheme.typography.bodyMedium.merge(TabularTextStyle),
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f),
                            )
                            PillButton(
                                onClick = onStop,
                                containerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                                contentColor = MaterialTheme.colorScheme.onSurface,
                            ) {
                                Text(
                                    text = stringResource(R.string.action_stop),
                                    style = MaterialTheme.typography.labelLarge,
                                    maxLines = 1,
                                )
                            }
                        }
                    }

                    is PrintState.Failed -> {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Row(
                                verticalAlignment = Alignment.Top,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .padding(top = 5.dp)
                                        .size(10.dp)
                                        .clip(CircleShape)
                                        .background(MaterialTheme.colorScheme.error),
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = stringResource(R.string.print_failed),
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MaterialTheme.colorScheme.error,
                                    )
                                    Text(
                                        text = state.message,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.error,
                                    )
                                }
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.End,
                            ) {
                                PillButton(
                                    onClick = onRetry,
                                    containerColor = MaterialTheme.colorScheme.primary,
                                    contentColor = MaterialTheme.colorScheme.onPrimary,
                                ) {
                                    Text(
                                        text = stringResource(R.string.action_retry),
                                        style = MaterialTheme.typography.labelLarge,
                                    )
                                }
                            }
                        }
                    }

                    else -> {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(16.dp),
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (labelCounting) {
                                        stringResource(R.string.label_counting)
                                    } else {
                                        stringResource(R.string.label_total, labels)
                                    },
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                if (!labelCounting && !loadingFiles && reason != null) {
                                    Text(
                                        text = reason,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.padding(top = 2.dp),
                                    )
                                }
                            }
                            PillButton(
                                onClick = onPrint,
                                enabled = printerSelected && labels > 0 &&
                                    !loadingFiles && !labelCounting,
                                containerColor = MaterialTheme.colorScheme.primary,
                                contentColor = MaterialTheme.colorScheme.onPrimary,
                            ) {
                                Text(
                                    text = stringResource(R.string.action_print),
                                    style = MaterialTheme.typography.labelLarge,
                                    maxLines = 1,
                                )
                            }
                        }
                    }
                }
                }
            }
            AboutDockCard(
                running = running,
                onOpenAbout = onOpenAbout,
            )
        }
    }
}

@Composable
private fun AboutDockCard(
    running: Boolean,
    onOpenAbout: () -> Unit,
) {
    val motion = MaterialTheme.motionScheme
    Surface(
        onClick = onOpenAbout,
        enabled = !running,
        shape = RoundedCornerShape(28.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        contentColor = MaterialTheme.colorScheme.onSurface,
        modifier = Modifier.size(64.dp),
    ) {
        AnimatedContent(
            targetState = running,
            transitionSpec = {
                val spatial = motion.defaultSpatialSpec<Float>()
                val effects = motion.defaultEffectsSpec<Float>()
                (fadeIn(effects) + scaleIn(spatial, initialScale = 0.9f)) togetherWith
                    (fadeOut(effects) + scaleOut(spatial, targetScale = 0.9f))
            },
            label = "aboutDock",
        ) { printing ->
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center,
            ) {
                if (printing) {
                    val description = stringResource(R.string.about_printing)
                    LoadingIndicator(
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier
                            .size(24.dp)
                            .semantics { contentDescription = description },
                    )
                } else {
                    Icon(
                        painter = painterResource(R.drawable.ic_github),
                        contentDescription = stringResource(R.string.about_open),
                        modifier = Modifier.size(24.dp),
                    )
                }
            }
        }
    }
}
