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
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.BottomAppBar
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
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
        when (val state = model.printState) {
            is PrintState.Failed -> {
                snackbar.showSnackbar(state.message)
                model.consumePrintMessage()
            }

            is PrintState.Success -> {
                snackbar.showSnackbar(context.getString(R.string.print_success, state.labels))
                model.consumePrintMessage()
            }

            else -> Unit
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

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = stringResource(R.string.app_name),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                },
                actions = {
                    AssistChip(
                        onClick = { settingsOpen = true },
                        label = {
                            Text(
                                text = if (settings.printerName.isBlank()) {
                                    stringResource(R.string.printer_none)
                                } else {
                                    settings.printerName
                                },
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        },
                        leadingIcon = {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (printerSelected) {
                                            MaterialTheme.colorScheme.primary
                                        } else {
                                            MaterialTheme.colorScheme.error
                                        }
                                    ),
                            )
                        },
                        colors = AssistChipDefaults.assistChipColors(
                            labelColor = if (printerSelected) {
                                MaterialTheme.colorScheme.onSurface
                            } else {
                                MaterialTheme.colorScheme.error
                            },
                            leadingIconContentColor = if (printerSelected) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.error
                            },
                        ),
                        modifier = Modifier
                            .padding(end = 8.dp)
                            .widthIn(max = 220.dp),
                    )
                },
            )
        },
        bottomBar = {
            Column {
                if (running != null) {
                    LinearProgressIndicator(
                        progress = {
                            if (running.total <= 0) 0f else running.done.toFloat() / running.total
                        },
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Text(
                        text = stringResource(
                            R.string.printing_progress,
                            running.done,
                            running.total,
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 4.dp),
                    )
                    TextButton(
                        onClick = model::cancelPrint,
                        modifier = Modifier.padding(horizontal = 8.dp),
                    ) {
                        Text(stringResource(R.string.action_stop))
                    }
                }
                BottomAppBar {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            text = stringResource(R.string.label_total, labels),
                            style = MaterialTheme.typography.titleMedium,
                        )
                        Button(
                            onClick = { if (ensureBluetooth()) model.print() },
                            enabled = printerSelected && labels > 0 && running == null,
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
            EmptyState(modifier = Modifier.padding(padding))
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 88.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                itemsIndexed(model.files, key = { _, file -> file.id }) { index, file ->
                    FileCard(
                        file = file,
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
private fun EmptyState(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Icon(
            painter = painterResource(R.drawable.ic_description),
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(48.dp),
        )
        Text(
            text = stringResource(R.string.file_empty),
            style = MaterialTheme.typography.bodyLarge,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
            modifier = Modifier.padding(top = 8.dp),
        )
    }
}

@Composable
private fun FileCard(
    file: PdfFileItem,
    onCopies: (Int) -> Unit,
    onDelete: () -> Unit,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
    ) {
        Row(modifier = Modifier.padding(12.dp)) {
            Thumbnail(file = file)
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 12.dp),
            ) {
                Row(verticalAlignment = Alignment.Top) {
                    Text(
                        text = file.name,
                        style = MaterialTheme.typography.bodyLarge,
                        maxLines = 2,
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
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = stringResource(R.string.file_pages_short, file.pageCount),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(modifier = Modifier.weight(1f))
                    Stepper(
                        value = file.copies,
                        range = PrinterSettings.COPIES_RANGE,
                        onChange = onCopies,
                    )
                }
            }
        }
    }
}

@Composable
private fun Thumbnail(file: PdfFileItem) {
    val bitmap = rememberPdfThumbnail(file.uri)
    val description = stringResource(R.string.file_thumbnail, file.name)
    Card(
        modifier = Modifier
            .size(width = 48.dp, height = 72.dp)
            .semantics { contentDescription = description },
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    ) {
        if (bitmap == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.surfaceVariant),
            )
        } else {
            Image(
                bitmap = bitmap,
                contentDescription = null,
                contentScale = ContentScale.Fit,
                modifier = Modifier.fillMaxSize(),
            )
        }
    }
}
