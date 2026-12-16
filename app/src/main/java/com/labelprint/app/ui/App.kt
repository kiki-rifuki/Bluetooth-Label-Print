package com.labelprint.app.ui

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.labelprint.app.AppViewModel
import com.labelprint.app.PrintState
import com.labelprint.app.R
import com.labelprint.app.data.PdfFileItem
import com.labelprint.app.data.PrinterSettings
import com.labelprint.app.data.labelCount
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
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
    var menuOpen by rememberSaveable { mutableStateOf(false) }
    var settingsOpen by rememberSaveable { mutableStateOf(false) }
    var pickingPrinter by rememberSaveable { mutableStateOf(false) }
    val settings = model.settings
    val labels = labelCount(model.files, settings)
    val printerSelected = settings.printerAddress.isNotBlank()
    val running = model.printState as? PrintState.Running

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
                model.files.add(index.coerceIn(0, model.files.size), file)
                model.updatePreview()
            }
        }
    }

    val reason = when {
        !printerSelected -> stringResource(R.string.printer_not_connected)
        labels == 0 -> stringResource(R.string.file_empty)
        else -> null
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = stringResource(R.string.app_name),
                        style = MaterialTheme.typography.headlineSmall,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                },
                actions = {
                    PrinterChip(
                        name = if (settings.printerName.isBlank()) {
                            stringResource(R.string.printer_none)
                        } else {
                            settings.printerName
                        },
                        connected = printerSelected,
                        onClick = { settingsOpen = true },
                        modifier = Modifier.padding(end = 16.dp),
                    )
                },
            )
        },
        bottomBar = {
            Surface(color = MaterialTheme.colorScheme.surface) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    when (val state = model.printState) {
                        is PrintState.Running -> {
                            LinearProgressIndicator(
                                progress = {
                                    if (state.total <= 0) {
                                        0f
                                    } else {
                                        state.done.toFloat() / state.total
                                    }
                                },
                                modifier = Modifier.fillMaxWidth(),
                            )
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = stringResource(
                                        R.string.printing_progress,
                                        state.done,
                                        state.total,
                                    ),
                                    style = MaterialTheme.typography.bodyMedium,
                                    modifier = Modifier.weight(1f),
                                )
                                TextButton(onClick = model::cancelPrint) {
                                    Text(stringResource(R.string.action_stop))
                                }
                            }
                        }

                        is PrintState.Failed -> {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = state.message,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.error,
                                    modifier = Modifier.weight(1f),
                                )
                                TextButton(
                                    onClick = {
                                        if (ensureBluetooth()) model.print(state.printed)
                                    },
                                ) {
                                    Text(stringResource(R.string.action_retry))
                                }
                            }
                        }

                        else -> reason?.let {
                            Text(
                                text = it,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                    ) {
                        Text(
                            text = stringResource(R.string.label_total, labels),
                            style = MaterialTheme.typography.titleMedium,
                        )
                        Button(
                            onClick = {
                                val resume = (model.printState as? PrintState.Failed)?.printed ?: 0
                                if (ensureBluetooth()) model.print(resume)
                            },
                            enabled = printerSelected && labels > 0 && running == null,
                            modifier = Modifier
                                .weight(1f)
                                .height(56.dp),
                        ) {
                            Text(stringResource(R.string.action_print))
                        }
                    }
                }
            }
        },
        floatingActionButton = {
            Box {
                FloatingActionButton(onClick = { menuOpen = !menuOpen }) {
                    Icon(
                        imageVector = if (menuOpen) Icons.Default.Close else Icons.Default.Add,
                        contentDescription = stringResource(
                            if (menuOpen) R.string.action_menu_close else R.string.action_menu_open
                        ),
                    )
                }
                DropdownMenu(
                    expanded = menuOpen,
                    onDismissRequest = { menuOpen = false },
                ) {
                    DropdownMenuItem(
                        text = { Text(stringResource(R.string.action_add_pdf)) },
                        leadingIcon = {
                            Icon(
                                painter = painterResource(R.drawable.ic_description),
                                contentDescription = null,
                            )
                        },
                        onClick = {
                            menuOpen = false
                            picker.launch(arrayOf("application/pdf"))
                        },
                    )
                    DropdownMenuItem(
                        text = { Text(stringResource(R.string.action_settings)) },
                        leadingIcon = {
                            Icon(
                                painter = painterResource(R.drawable.ic_tune),
                                contentDescription = null,
                            )
                        },
                        onClick = {
                            menuOpen = false
                            settingsOpen = true
                        },
                    )
                }
            }
        },
        snackbarHost = { SnackbarHost(snackbar) },
    ) { padding ->
        if (model.files.isEmpty()) {
            EmptyState(
                onAdd = { picker.launch(arrayOf("application/pdf")) },
                modifier = Modifier.padding(padding),
            )
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 88.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                itemsIndexed(model.files, key = { _, file -> file.id }) { index, file ->
                    FileCard(
                        file = file,
                        settings = settings,
                        onCopies = { model.updateCopies(file.id, it) },
                        onDelete = { deleteFile(index, file) },
                    )
                }
            }
        }
    }

    if (settingsOpen) {
        SettingsSheet(
            model = model,
            onDismiss = { settingsOpen = false },
            onPickPrinter = {
                if (ensureBluetooth()) {
                    model.refreshPrinters()
                    pickingPrinter = true
                }
            },
        )
    }
    if (pickingPrinter) {
        PrinterPickerDialog(
            printers = model.pairedPrinters,
            selectedAddress = settings.printerAddress,
            onSelect = { option ->
                model.updateSettings(
                    settings.copy(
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
private fun EmptyState(
    onAdd: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text(
            text = stringResource(R.string.file_empty),
            style = MaterialTheme.typography.titleMedium,
            textAlign = TextAlign.Center,
        )
        Button(
            onClick = onAdd,
            modifier = Modifier.padding(top = 24.dp),
        ) {
            Text(stringResource(R.string.action_add_pdf))
        }
    }
}

@Composable
private fun FileCard(
    file: PdfFileItem,
    settings: PrinterSettings,
    onCopies: (Int) -> Unit,
    onDelete: () -> Unit,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainer,
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(140.dp)
                    .background(
                        MaterialTheme.colorScheme.surface,
                        MaterialTheme.shapes.small,
                    ),
                contentAlignment = Alignment.Center,
            ) {
                val thumbnail = rememberLabelThumbnail(file.uri, settings)
                if (thumbnail != null) {
                    Image(
                        bitmap = thumbnail,
                        contentDescription = stringResource(R.string.file_thumbnail, file.name),
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.fillMaxSize(),
                    )
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = file.name,
                    style = MaterialTheme.typography.bodyLarge,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                IconButton(onClick = onDelete) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = stringResource(R.string.action_delete_file),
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
