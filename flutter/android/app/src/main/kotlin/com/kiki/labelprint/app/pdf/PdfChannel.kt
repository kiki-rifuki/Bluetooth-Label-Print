package com.kiki.labelprint.app.pdf

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import android.os.Handler
import android.os.Looper
import android.provider.OpenableColumns
import com.kiki.labelprint.app.data.BitmapMode
import com.kiki.labelprint.app.data.PdfFileItem
import com.kiki.labelprint.app.data.PrinterSettings
import com.kiki.labelprint.app.data.ScaleMode
import com.kiki.labelprint.app.data.SettingsStore
import com.kiki.labelprint.app.data.labelCount
import com.kiki.labelprint.app.printer.BluetoothPrinter
import com.kiki.labelprint.app.printer.Tspl
import io.flutter.plugin.common.BinaryMessenger
import io.flutter.plugin.common.MethodCall
import io.flutter.plugin.common.MethodChannel
import java.io.ByteArrayOutputStream

class PdfChannel(
    private val activity: Activity,
    messenger: BinaryMessenger,
) : MethodChannel.MethodCallHandler {

    private val channel = MethodChannel(messenger, "com.kiki.labelprint.app/pdf").also {
        it.setMethodCallHandler(this)
    }
    private val main = Handler(Looper.getMainLooper())
    private var pendingPick: MethodChannel.Result? = null

    override fun onMethodCall(call: MethodCall, result: MethodChannel.Result) {
        when (call.method) {
            "pickPdfs" -> pickPdfs(result)
            "renderPreview" -> {
                val uri = call.argument<String>("uri")
                val settings = readSettings(call.argument<Any>("settings"))
                val original = call.argument<Boolean>("original") ?: false
                if (uri.isNullOrBlank()) {
                    result.error("pdf", "PDF tidak bisa dibuka", null)
                } else {
                    async(result, "pdf") {
                        renderPreview(activity, uri, settings, original)
                    }
                }
            }
            "countLabels" -> {
                val files = readFiles(call.argument<Any>("files"))
                val settings = readSettings(call.argument<Any>("settings"))
                async(result, "pdf") {
                    computeLabelCount(activity, files, settings)
                }
            }
            "printBatch" -> {
                val files = readFiles(call.argument<Any>("files"))
                val settings = readSettings(call.argument<Any>("settings"))
                if (files.isEmpty()) {
                    result.error("print", "Pilih PDF dulu.", null)
                } else if (settings.printerAddress.isBlank()) {
                    result.error("print", "Pilih printer di layar Pengaturan.", null)
                } else {
                    async(result, "print") {
                        printBatch(activity, files, settings)
                    }
                }
            }
            "loadSettings" -> {
                result.success(SettingsStore(activity).load().asMap())
            }
            "saveSettings" -> {
                val settings = readSettings(call.argument<Any>("settings"))
                SettingsStore(activity).save(settings)
                result.success(true)
            }
            else -> result.notImplemented()
        }
    }

    private fun pickPdfs(result: MethodChannel.Result) {
        if (pendingPick != null) {
            result.error("pdf", "Pemilih file masih terbuka", null)
            return
        }
        pendingPick = result
        val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
            addCategory(Intent.CATEGORY_OPENABLE)
            type = "application/pdf"
            putExtra(Intent.EXTRA_ALLOW_MULTIPLE, true)
            addFlags(
                Intent.FLAG_GRANT_READ_URI_PERMISSION or
                    Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION
            )
        }
        try {
            activity.startActivityForResult(intent, REQUEST_PICK_PDF)
        } catch (error: Exception) {
            pendingPick = null
            result.error("pdf", error.message ?: "Gagal membuka pemilih file", null)
        }
    }

    fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?): Boolean {
        if (requestCode != REQUEST_PICK_PDF) return false
        val result = pendingPick ?: return true
        pendingPick = null
        if (resultCode != Activity.RESULT_OK || data == null) {
            result.success(mapOf("files" to emptyList<Map<String, Any>>(), "failed" to 0))
            return true
        }
        val uris = mutableListOf<Uri>()
        val clip = data.clipData
        if (clip != null) {
            for (index in 0 until clip.itemCount) {
                clip.getItemAt(index).uri?.let(uris::add)
            }
        } else {
            data.data?.let(uris::add)
        }
        for (uri in uris) {
            runCatching {
                activity.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION,
                )
            }
        }
        async(result, "pdf") {
            var failed = 0
            val files = mutableListOf<Map<String, Any>>()
            for (uri in uris) {
                runCatching {
                    files += mapOf(
                        "uri" to uri.toString(),
                        "name" to displayName(activity, uri),
                        "pageCount" to PdfLabels.pageCount(activity, uri),
                    )
                }.onFailure { failed++ }
            }
            mapOf("files" to files, "failed" to failed)
        }
        return true
    }

    private fun renderPreview(
        context: Context,
        uri: String,
        settings: PrinterSettings,
        original: Boolean,
    ): ByteArray? = PdfLabels.withRenderer(context, Uri.parse(uri)) { renderer ->
        if (renderer.pageCount == 0) return@withRenderer null
        val page = PdfLabels.renderPage(renderer, 0)
        try {
            if (original) return@withRenderer encodePng(page)
            val cell = PdfLabels.cells(page, settings).firstOrNull()
                ?: return@withRenderer null
            val preview = PdfLabels.previewBitmap(
                PdfLabels.labelBytes(page, cell, settings),
                settings.labelWidthDots,
                settings.labelHeightDots,
            )
            try {
                encodePng(preview)
            } finally {
                preview.recycle()
            }
        } finally {
            page.recycle()
        }
    }

    private fun printBatch(
        context: Context,
        files: List<PdfFileItem>,
        settings: PrinterSettings,
    ): Int {
        var sent = 0
        BluetoothPrinter.send(context, settings.printerAddress) { stream ->
            BluetoothPrinter.write(
                stream,
                Tspl.header(settings).toByteArray(Charsets.US_ASCII),
            )
            val width = settings.labelWidthDots
            val height = settings.labelHeightDots
            for (file in files) {
                PdfLabels.withRenderer(context, Uri.parse(file.uri)) { renderer ->
                    for (index in 0 until renderer.pageCount) {
                        val page = PdfLabels.renderPage(renderer, index)
                        try {
                            for (cell in PdfLabels.cells(page, settings)) {
                                val pixels = PdfLabels.labelPixels(page, cell, settings)
                                if (settings.skipEmpty &&
                                    Raster.blank(pixels, settings.threshold)
                                ) {
                                    continue
                                }
                                val data = Raster.pack(
                                    pixels = pixels,
                                    width = width,
                                    height = height,
                                    threshold = settings.threshold,
                                    dither = settings.bitmapMode == BitmapMode.Dither,
                                    invert = settings.invert,
                                )
                                BluetoothPrinter.write(
                                    stream,
                                    Tspl.label(width, height, data, file.copies),
                                )
                                sent += file.copies
                            }
                        } finally {
                            page.recycle()
                        }
                    }
                }
            }
        }
        if (sent == 0) throw IllegalStateException("Tidak ada label untuk dicetak.")
        return sent
    }

    private fun computeLabelCount(
        context: Context,
        files: List<PdfFileItem>,
        settings: PrinterSettings,
    ): Int {
        if (!settings.skipEmpty) return labelCount(files, settings)
        return runCatching {
            files.sumOf { PdfLabels.countLabels(context, it, settings) }
        }.getOrElse { labelCount(files, settings) }
    }

    private fun encodePng(bitmap: Bitmap): ByteArray {
        val stream = ByteArrayOutputStream()
        bitmap.compress(Bitmap.CompressFormat.PNG, 100, stream)
        return stream.toByteArray()
    }

    private fun readFiles(raw: Any?): List<PdfFileItem> {
        val list = raw as? List<*> ?: return emptyList()
        return list.mapNotNull { item ->
            val map = item as? Map<*, *> ?: return@mapNotNull null
            val uri = map["uri"] as? String ?: return@mapNotNull null
            val copies = ((map["copies"] as? Number)?.toInt() ?: 1)
                .coerceIn(PrinterSettings.COPIES_RANGE)
            PdfFileItem(
                id = (map["id"] as? Number)?.toLong() ?: 0L,
                uri = uri,
                name = map["name"] as? String ?: uri,
                pageCount = (map["pageCount"] as? Number)?.toInt() ?: 0,
                copies = copies,
            )
        }
    }

    private fun readSettings(raw: Any?): PrinterSettings {
        val map = raw as? Map<*, *> ?: return PrinterSettings.DEFAULTS.validated()
        val defaults = PrinterSettings.DEFAULTS
        fun int(key: String, fallback: Int): Int =
            (map[key] as? Number)?.toInt() ?: fallback
        val bitmapMode = when ((map["bitmapMode"] as? String)?.lowercase()) {
            "threshold" -> BitmapMode.Threshold
            "dither" -> BitmapMode.Dither
            else -> defaults.bitmapMode
        }
        val scaleMode = when ((map["scaleMode"] as? String)?.lowercase()) {
            "fill" -> ScaleMode.Fill
            "fit" -> ScaleMode.Fit
            else -> defaults.scaleMode
        }
        return PrinterSettings(
            labelWidthMm = int("labelWidthMm", defaults.labelWidthMm),
            labelHeightMm = int("labelHeightMm", defaults.labelHeightMm),
            gapMm = int("gapMm", defaults.gapMm),
            density = int("density", defaults.density),
            speed = int("speed", defaults.speed),
            printerName = map["printerName"] as? String ?: "",
            printerAddress = map["printerAddress"] as? String ?: "",
            gridCols = int("gridCols", defaults.gridCols),
            gridRows = int("gridRows", defaults.gridRows),
            cropMarginMm = int("cropMarginMm", defaults.cropMarginMm),
            cropSpacingMm = int("cropSpacingMm", defaults.cropSpacingMm),
            cropTopMm = int("cropTopMm", defaults.cropTopMm),
            cropBottomMm = int("cropBottomMm", defaults.cropBottomMm),
            cropLeftMm = int("cropLeftMm", defaults.cropLeftMm),
            cropRightMm = int("cropRightMm", defaults.cropRightMm),
            skipEmpty = map["skipEmpty"] as? Boolean ?: defaults.skipEmpty,
            autoCrop = map["autoCrop"] as? Boolean ?: defaults.autoCrop,
            bitmapMode = bitmapMode,
            threshold = int("threshold", defaults.threshold),
            invert = map["invert"] as? Boolean ?: defaults.invert,
            rotation = int("rotation", defaults.rotation),
            scaleMode = scaleMode,
            offsetXDots = int("offsetXDots", defaults.offsetXDots),
            offsetYDots = int("offsetYDots", defaults.offsetYDots),
        ).validated()
    }

    private fun PrinterSettings.asMap(): Map<String, Any> = mapOf(
        "labelWidthMm" to labelWidthMm,
        "labelHeightMm" to labelHeightMm,
        "gapMm" to gapMm,
        "density" to density,
        "speed" to speed,
        "printerName" to printerName,
        "printerAddress" to printerAddress,
        "gridCols" to gridCols,
        "gridRows" to gridRows,
        "cropMarginMm" to cropMarginMm,
        "cropSpacingMm" to cropSpacingMm,
        "cropTopMm" to cropTopMm,
        "cropBottomMm" to cropBottomMm,
        "cropLeftMm" to cropLeftMm,
        "cropRightMm" to cropRightMm,
        "skipEmpty" to skipEmpty,
        "autoCrop" to autoCrop,
        "bitmapMode" to bitmapMode.name.lowercase(),
        "threshold" to threshold,
        "invert" to invert,
        "rotation" to rotation,
        "scaleMode" to scaleMode.name.lowercase(),
        "offsetXDots" to offsetXDots,
        "offsetYDots" to offsetYDots,
    )

    private fun displayName(context: Context, uri: Uri): String {
        val resolver = context.contentResolver
        runCatching {
            resolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)
        }.getOrNull()?.use { cursor ->
            if (cursor.moveToFirst()) {
                cursor.getString(0)?.let { return it }
            }
        }
        return uri.lastPathSegment.orEmpty()
    }

    private fun async(
        result: MethodChannel.Result,
        code: String,
        block: () -> Any?,
    ) {
        Thread {
            try {
                val value = block()
                main.post { result.success(value) }
            } catch (error: Throwable) {
                main.post {
                    result.error(code, describe(error), null)
                }
            }
        }.start()
    }

    private fun describe(error: Throwable): String = when (error) {
        is CropTooBig -> "Potong PDF terlalu besar, sel label jadi kosong."
        is SecurityException -> "Bluetooth tidak aktif atau izin Bluetooth ditolak."
        else -> error.message ?: "Gagal memproses PDF"
    }

    companion object {
        private const val REQUEST_PICK_PDF = 4202
    }
}
