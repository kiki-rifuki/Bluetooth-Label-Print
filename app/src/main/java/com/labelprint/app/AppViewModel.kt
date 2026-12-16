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
import com.labelprint.app.data.PdfFileItem
import com.labelprint.app.data.PrinterOption
import com.labelprint.app.data.PrinterSettings
import com.labelprint.app.data.SettingsStore
import com.labelprint.app.data.labelCount
import com.labelprint.app.pdf.Box
import com.labelprint.app.pdf.PdfLabels
import com.labelprint.app.pdf.Raster
import com.labelprint.app.printer.BluetoothPrinter
import com.labelprint.app.printer.Tspl
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

sealed interface PrintState {
    data object Idle : PrintState
    data class Running(val done: Int, val total: Int) : PrintState
    data class Success(val labels: Int) : PrintState
    data class Failed(val message: String) : PrintState
}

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

    var printLog by mutableStateOf("")
        private set

    val files = mutableStateListOf<PdfFileItem>()

    private var nextId = 0L
    private var previewJob: Job? = null

    fun addFiles(uris: List<Uri>) {
        if (uris.isEmpty()) return
        fileError = null
        viewModelScope.launch {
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
        }
    }

    fun removeFile(id: Long) {
        files.removeAll { it.id == id }
        updatePreview()
    }

    fun updateCopies(id: Long, copies: Int) {
        val index = files.indexOfFirst { it.id == id }
        if (index >= 0) {
            files[index] = files[index].copy(copies = copies.coerceIn(PrinterSettings.COPIES_RANGE))
        }
    }

    fun updateSettings(value: PrinterSettings) {
        settings = value.validated()
        store.save(settings)
        updatePreview()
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
        val file = files.firstOrNull()
        if (file == null) {
            preview = null
            return
        }
        val current = settings
        previewJob = viewModelScope.launch {
            delay(150)
            preview = withContext(Dispatchers.IO) {
                runCatching {
                    PdfLabels.withRenderer(getApplication<Application>(), Uri.parse(file.uri)) { renderer ->
                        if (renderer.pageCount == 0) return@withRenderer null
                        val page = PdfLabels.renderPage(renderer, 0)
                        try {
                            val cell = pageCells(page, current).firstOrNull()
                                ?: return@withRenderer null
                            val bytes = PdfLabels.labelBytes(page, cell, current)
                            PdfLabels.previewBitmap(bytes, current.labelWidthDots, current.labelHeightDots)
                        } finally {
                            page.recycle()
                        }
                    }
                }.getOrNull()
            }
        }
    }

    fun print() {
        if (printState is PrintState.Running) return
        if (files.isEmpty()) {
            printState = PrintState.Failed(getString(R.string.error_no_files))
            return
        }
        if (settings.printerAddress.isBlank()) {
            printState = PrintState.Failed(getString(R.string.error_no_printer))
            return
        }

        val current = settings
        val batch = files.toList()
        val planned = labelCount(batch, current)
        printState = PrintState.Running(0, planned)
        val log = StringBuilder()
        log.append("printer: ").append(current.printerName)
            .append(" (").append(current.printerAddress).append(")\n")
        log.append("label: ").append(current.labelWidthMm).append(" x ")
            .append(current.labelHeightMm).append(" mm, grid ")
            .append(current.gridCols).append(" x ").append(current.gridRows).append("\n")
        printLog = ""

        viewModelScope.launch {
            val result = runCatching {
                withContext(Dispatchers.IO) {
                    var printed = 0
                    var total = planned
                    BluetoothPrinter.send(getApplication<Application>(), current.printerAddress) { stream ->
                        log.append("koneksi: ok\n")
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
                                        for (cell in pageCells(page, current)) {
                                            val pixels = PdfLabels.labelPixels(page, cell, current)
                                            if (current.skipEmpty && Raster.blank(pixels)) {
                                                total -= file.copies
                                                printState = PrintState.Running(printed, total)
                                                continue
                                            }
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
                                                Tspl.label(width, height, data, file.copies),
                                            )
                                            printed += file.copies
                                            printState = PrintState.Running(printed, total)
                                        }
                                    } finally {
                                        page.recycle()
                                    }
                                }
                            }
                        }
                    }
                    printed
                }
            }
            printState = result.fold(
                onSuccess = { PrintState.Success(it) },
                onFailure = { PrintState.Failed(describe(it)) },
            )
            result.fold(
                onSuccess = { log.append("selesai: ").append(it).append(" label\n") },
                onFailure = { log.append("gagal: ").append(it.stackTraceToString()) },
            )
            printLog = log.toString()
        }
    }

    private fun pageCells(page: Bitmap, value: PrinterSettings): List<Box> {
        val left = value.cropLeftMm * PrinterSettings.DOTS_PER_MM
        val top = value.cropTopMm * PrinterSettings.DOTS_PER_MM
        val right = value.cropRightMm * PrinterSettings.DOTS_PER_MM
        val bottom = value.cropBottomMm * PrinterSettings.DOTS_PER_MM
        return Raster.cells(
            pageWidth = page.width,
            pageHeight = page.height,
            cols = value.gridCols,
            rows = value.gridRows,
            marginPx = value.cropMarginMm * PrinterSettings.DOTS_PER_MM,
            spacingPx = value.cropSpacingMm * PrinterSettings.DOTS_PER_MM,
        ).map { cell ->
            if (cell.width - left - right < 1 || cell.height - top - bottom < 1) {
                throw IllegalArgumentException(getString(R.string.error_crop_too_big))
            }
            Raster.inset(cell, left, top, right, bottom)
        }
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

    private fun describe(error: Throwable): String =
        if (error is SecurityException) {
            getString(R.string.error_bluetooth)
        } else {
            error.message ?: getString(R.string.error_bluetooth)
        }

    private fun getString(id: Int): String = getApplication<Application>().getString(id)
}
