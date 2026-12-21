package com.labelprint.app

import android.app.Application
import android.graphics.Bitmap
import android.net.Uri
import android.provider.OpenableColumns
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.labelprint.app.data.BitmapMode
import com.labelprint.app.data.CropTemplate
import com.labelprint.app.data.PdfFileItem
import com.labelprint.app.data.PrinterOption
import com.labelprint.app.data.PrinterSettings
import com.labelprint.app.data.SettingsStore
import com.labelprint.app.data.labelCount
import com.labelprint.app.pdf.CropTooBig
import com.labelprint.app.pdf.PdfLabels
import com.labelprint.app.pdf.Raster
import com.labelprint.app.printer.BluetoothPrinter
import com.labelprint.app.printer.Tspl
import com.labelprint.app.printer.copiesForBlock
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

sealed interface PrintState {
    data object Idle : PrintState
    data class Running(val done: Int, val total: Int) : PrintState
    data class Success(val labels: Int) : PrintState
    data class Failed(val message: String, val printed: Int) : PrintState
}

private class PrintCancelled : Exception()

class AppViewModel(application: Application) : AndroidViewModel(application) {

    private val store = SettingsStore(application)

    var settings by mutableStateOf(store.load())
        private set

    var printState by mutableStateOf<PrintState>(PrintState.Idle)
        private set

    var pairedPrinters by mutableStateOf<List<PrinterOption>>(emptyList())
        private set

    var fileError by mutableStateOf<String?>(null)
        private set

    var preview by mutableStateOf<Bitmap?>(null)
        private set

    var originalPreview by mutableStateOf<Bitmap?>(null)
        private set

    var filesLoading by mutableStateOf(false)
        private set

    var previewLoading by mutableStateOf(false)
        private set

    var labelTotal by mutableStateOf(0)
        private set

    var labelCounting by mutableStateOf(false)
        private set

    val files = mutableStateListOf<PdfFileItem>()

    val cropTemplates = mutableStateListOf<CropTemplate>()

    private var nextId = 0L
    private var previewJob: Job? = null
    private var previewGeneration = 0
    private var countJob: Job? = null
    private var countGeneration = 0
    private var saveJob: Job? = null
    private var previewPage: Bitmap? = null
    private var previewPageUri: String? = null
    @Volatile
    private var originalPreviewUri: String? = null
    @Volatile
    private var cancelRequested = false

    init {
        cropTemplates.addAll(store.loadCropTemplates())
    }

    fun addFiles(uris: List<Uri>) {
        if (uris.isEmpty()) return
        fileError = null
        filesLoading = true
        viewModelScope.launch {
            try {
                var failed = 0
                val added = withContext(Dispatchers.IO) {
                    val items = mutableListOf<PdfFileItem>()
                    for (uri in uris) {
                        runCatching {
                            items.add(
                                PdfFileItem(
                                    id = nextId++,
                                    uri = uri.toString(),
                                    name = displayName(uri),
                                    pageCount = PdfLabels.pageCount(getApplication<Application>(), uri),
                                    copies = 1,
                                )
                            )
                        }.onFailure { failed++ }
                    }
                    items
                }
                files.addAll(added)
                if (failed > 0) fileError = getString(R.string.error_pdf)
                updatePreview()
                updateLabelCount()
            } finally {
                filesLoading = false
            }
        }
    }

    fun removeFile(id: Long) {
        files.removeAll { it.id == id }
        updatePreview()
        updateLabelCount()
    }

    fun restoreFile(index: Int, file: PdfFileItem) {
        files.add(index.coerceIn(0, files.size), file)
        updatePreview()
        updateLabelCount()
    }

    fun clearFiles() {
        files.clear()
        updatePreview()
        updateLabelCount()
    }

    fun restoreFiles(items: List<PdfFileItem>) {
        if (items.isEmpty()) return
        files.addAll(0, items)
        updatePreview()
        updateLabelCount()
    }

    fun updateCopies(id: Long, copies: Int) {
        val index = files.indexOfFirst { it.id == id }
        if (index >= 0) {
            files[index] = files[index].copy(copies = copies.coerceIn(PrinterSettings.COPIES_RANGE))
            updateLabelCount()
        }
    }

    fun updateSettings(value: PrinterSettings) {
        settings = value.validated()
        saveJob?.cancel()
        saveJob = viewModelScope.launch {
            delay(250)
            store.save(settings)
        }
        updatePreview()
    }

    fun saveCropTemplate(name: String) {
        val trimmed = name.trim().take(40)
        if (trimmed.isEmpty()) return
        val id = (cropTemplates.maxOfOrNull { it.id } ?: 0L) + 1
        val template = CropTemplate.fromSettings(settings, id, trimmed)
        val existing = cropTemplates.indexOfFirst { it.name.equals(trimmed, ignoreCase = true) }
        if (existing >= 0) {
            cropTemplates[existing] = template.copy(id = cropTemplates[existing].id)
        } else {
            cropTemplates.add(template)
        }
        store.saveCropTemplates(cropTemplates)
    }

    fun applyCropTemplate(template: CropTemplate) {
        updateSettings(template.applyTo(settings))
    }

    fun deleteCropTemplate(id: Long) {
        if (cropTemplates.removeAll { it.id == id }) {
            store.saveCropTemplates(cropTemplates)
        }
    }

    override fun onCleared() {
        saveJob?.cancel()
        store.save(settings)
        super.onCleared()
    }

    fun refreshPrinters() {
        pairedPrinters = BluetoothPrinter.pairedPrinters(getApplication<Application>())
    }

    fun consumePrintMessage() {
        printState = PrintState.Idle
    }

    fun consumeFileError() {
        fileError = null
    }

    fun updatePreview() {
        previewJob?.cancel()
        val generation = ++previewGeneration
        val file = files.firstOrNull()
        if (file == null) {
            preview = null
            previewLoading = false
            previewPage?.recycle()
            previewPage = null
            previewPageUri = null
            originalPreview?.recycle()
            originalPreview = null
            originalPreviewUri = null
            return
        }
        val current = settings
        val uri = Uri.parse(file.uri)
        previewLoading = true
        previewJob = viewModelScope.launch {
            try {
                delay(350)
                if (generation != previewGeneration) return@launch
                val next = withContext(Dispatchers.IO) {
                    runCatching {
                        val page = renderPreviewPage(uri) ?: return@runCatching null
                        val cell = PdfLabels.cells(page, current).firstOrNull()
                            ?: return@runCatching null
                        val bytes = PdfLabels.labelBytes(page, cell, current)
                        val processed = PdfLabels.previewBitmap(bytes, current.labelWidthDots, current.labelHeightDots)
                        val original = if (originalPreviewUri != uri.toString()) {
                            page.copy(Bitmap.Config.ARGB_8888, false)
                        } else {
                            null
                        }
                        processed to original
                    }.getOrNull()
                }
                if (generation == previewGeneration) {
                    preview = next?.first
                    next?.second?.let { original ->
                        val previous = originalPreview
                        originalPreview = original
                        originalPreviewUri = uri.toString()
                        previous?.recycle()
                    }
                }
            } finally {
                if (generation == previewGeneration) previewLoading = false
            }
        }
    }

    fun updateLabelCount() {
        countJob?.cancel()
        val generation = ++countGeneration
        val batch = files.toList()
        val current = settings
        if (batch.isEmpty()) {
            labelTotal = 0
            labelCounting = false
            return
        }
        labelCounting = true
        countJob = viewModelScope.launch {
            try {
                delay(200)
                if (generation != countGeneration) return@launch
                val total = withContext(Dispatchers.IO) {
                    computeLabelCount(batch, current)
                }
                if (generation == countGeneration) labelTotal = total
            } finally {
                if (generation == countGeneration) labelCounting = false
            }
        }
    }

    private fun computeLabelCount(batch: List<PdfFileItem>, current: PrinterSettings): Int {
        if (!current.skipEmpty) return labelCount(batch, current)
        val app = getApplication<Application>()
        return runCatching {
            batch.sumOf { file -> PdfLabels.countLabels(app, file, current) }
        }.getOrElse { labelCount(batch, current) }
    }

    private fun renderPreviewPage(uri: Uri): Bitmap? {
        val key = uri.toString()
        previewPage?.takeIf { previewPageUri == key && !it.isRecycled }?.let { return it }
        previewPage?.recycle()
        previewPage = null
        previewPageUri = null
        return PdfLabels.withRenderer(getApplication<Application>(), uri) { renderer ->
            if (renderer.pageCount == 0) null else PdfLabels.renderPage(renderer, 0)
        }?.also {
            previewPage = it
            previewPageUri = key
        }
    }

    fun print(startAt: Int = 0) {
        if (printState is PrintState.Running) return
        if (files.isEmpty()) {
            printState = PrintState.Failed(getString(R.string.error_no_files), 0)
            return
        }
        if (settings.printerAddress.isBlank()) {
            printState = PrintState.Failed(getString(R.string.error_no_printer), 0)
            return
        }

        val current = settings
        if (current.skipEmpty && labelCounting) return
        val batch = files.toList()
        val planned = if (current.skipEmpty) labelTotal else labelCount(batch, current)
        if (planned <= 0) {
            printState = PrintState.Failed(getString(R.string.error_no_labels), 0)
            return
        }
        if (startAt !in 0 until planned) {
            printState = PrintState.Failed(getString(R.string.error_start_label, planned), 0)
            return
        }
        val from = startAt
        printState = PrintState.Running(from, planned)
        cancelRequested = false

        viewModelScope.launch {
            var processed = 0
            val result = runCatching {
                withContext(Dispatchers.IO) {
                    var sent = 0
                    BluetoothPrinter.send(getApplication<Application>(), current.printerAddress) { stream ->
                        BluetoothPrinter.write(stream, Tspl.header(current).toByteArray(Charsets.US_ASCII))
                        val width = current.labelWidthDots
                        val height = current.labelHeightDots
                        for (file in batch) {
                            PdfLabels.withRenderer(
                                getApplication<Application>(),
                                Uri.parse(file.uri),
                            ) { renderer ->
                                for (index in 0 until renderer.pageCount) {
                                    val page = PdfLabels.renderPage(renderer, index)
                                    try {
                                        for (cell in PdfLabels.cells(page, current)) {
                                            if (cancelRequested) throw PrintCancelled()
                                            val units = file.copies
                                            val pixels = PdfLabels.labelPixels(page, cell, current)
                                            if (current.skipEmpty && Raster.blank(pixels, current.threshold)) {
                                                continue
                                            }
                                            val emit = copiesForBlock(processed, units, from)
                                            processed += units
                                            if (emit == 0) continue
                                            val data = Raster.pack(
                                                pixels = pixels,
                                                width = width,
                                                height = height,
                                                threshold = current.threshold,
                                                dither = current.bitmapMode == BitmapMode.Dither,
                                                invert = current.invert,
                                            )
                                            BluetoothPrinter.write(
                                                stream,
                                                Tspl.label(width, height, data, emit),
                                            )
                                            sent += emit
                                            printState = PrintState.Running(processed, planned)
                                        }
                                    } finally {
                                        page.recycle()
                                    }
                                }
                            }
                        }
                    }
                    sent
                }
            }
            printState = result.fold(
                onSuccess = { PrintState.Success(it) },
                onFailure = {
                    if (it is PrintCancelled) {
                        PrintState.Idle
                    } else {
                        PrintState.Failed(describe(it), maxOf(from, processed))
                    }
                },
            )
        }
    }

    fun cancelPrint() {
        cancelRequested = true
    }

    private fun displayName(uri: Uri): String {
        val resolver = getApplication<Application>().contentResolver
        runCatching {
            resolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)
        }.getOrNull()?.use { cursor ->
            if (cursor.moveToFirst()) {
                cursor.getString(0)?.let { return it }
            }
        }
        return uri.lastPathSegment.orEmpty()
    }

    private fun describe(error: Throwable): String = when (error) {
        is CropTooBig -> getString(R.string.error_crop_too_big)
        is SecurityException -> getString(R.string.error_bluetooth)
        else -> error.message ?: getString(R.string.error_bluetooth)
    }

    private fun getString(id: Int, vararg args: Any): String =
        getApplication<Application>().getString(id, *args)
}
