package com.kiki.labelprint.app.pdf

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.pdf.PdfRenderer
import android.net.Uri
import com.kiki.labelprint.app.data.BitmapMode
import com.kiki.labelprint.app.data.PdfFileItem
import com.kiki.labelprint.app.data.PrinterSettings
import com.kiki.labelprint.app.data.ScaleMode

object PdfLabels {

    private const val POSTSCRIPT_DPI = 72f
    private const val DPI = 203f
    private const val AUTO_CROP_PADDING_MM = 2

    fun <T> withRenderer(context: Context, uri: Uri, block: (PdfRenderer) -> T): T {
        val descriptor = context.contentResolver.openFileDescriptor(uri, "r")
            ?: throw IllegalStateException("PDF tidak bisa dibuka")
        try {
            PdfRenderer(descriptor).use { renderer -> return block(renderer) }
        } finally {
            runCatching { descriptor.close() }
        }
    }

    fun pageCount(context: Context, uri: Uri): Int =
        withRenderer(context, uri) { it.pageCount }

    fun countLabels(context: Context, file: PdfFileItem, settings: PrinterSettings): Int =
        withRenderer(context, Uri.parse(file.uri)) { renderer ->
            var labels = 0
            for (index in 0 until renderer.pageCount) {
                val page = renderPage(renderer, index)
                try {
                    for (cell in cells(page.width, page.height, settings)) {
                        if (settings.skipEmpty &&
                            Raster.blank(labelPixels(page, cell, settings), settings.threshold)
                        ) {
                            continue
                        }
                        labels += file.copies
                    }
                } finally {
                    page.recycle()
                }
            }
            labels
        }

    fun renderPage(renderer: PdfRenderer, index: Int): Bitmap {
        renderer.openPage(index).use { page ->
            val width = (page.width / POSTSCRIPT_DPI * DPI).toInt().coerceAtLeast(1)
            val height = (page.height / POSTSCRIPT_DPI * DPI).toInt().coerceAtLeast(1)
            val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
            bitmap.eraseColor(Color.WHITE)
            page.render(bitmap, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
            return bitmap
        }
    }

    fun cells(page: Bitmap, settings: PrinterSettings): List<Box> {
        if (!settings.autoCrop) return cells(page.width, page.height, settings)
        val pixels = IntArray(page.width * page.height)
        page.getPixels(pixels, 0, page.width, 0, 0, page.width, page.height)
        val bounds = AutoCrop.detect(
            pixels = pixels,
            width = page.width,
            height = page.height,
        )
        return listOf(bounds ?: Box(0, 0, page.width, page.height))
    }

    fun cells(pageWidth: Int, pageHeight: Int, settings: PrinterSettings): List<Box> {
        val left = settings.cropLeftMm * PrinterSettings.DOTS_PER_MM
        val top = settings.cropTopMm * PrinterSettings.DOTS_PER_MM
        val right = settings.cropRightMm * PrinterSettings.DOTS_PER_MM
        val bottom = settings.cropBottomMm * PrinterSettings.DOTS_PER_MM
        return Raster.cells(
            pageWidth = pageWidth,
            pageHeight = pageHeight,
            cols = settings.gridCols,
            rows = settings.gridRows,
            marginPx = settings.cropMarginMm * PrinterSettings.DOTS_PER_MM,
            spacingPx = settings.cropSpacingMm * PrinterSettings.DOTS_PER_MM,
        ).map { cell ->
            if (cell.width - left - right < 1 || cell.height - top - bottom < 1) throw CropTooBig()
            Raster.inset(cell, left, top, right, bottom)
        }
    }

    fun labelPixels(page: Bitmap, cell: Box, settings: PrinterSettings): IntArray {
        val width = settings.labelWidthDots
        val height = settings.labelHeightDots
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        try {
            bitmap.eraseColor(Color.WHITE)
            val quarterTurn = settings.rotation == 90 || settings.rotation == 270
            val sourceWidth = if (quarterTurn) cell.height else cell.width
            val sourceHeight = if (quarterTurn) cell.width else cell.height
            val target = Raster.fit(
                srcWidth = sourceWidth,
                srcHeight = sourceHeight,
                dstWidth = width,
                dstHeight = height,
                fill = settings.scaleMode == ScaleMode.Fill,
                padding = if (settings.autoCrop) {
                    AUTO_CROP_PADDING_MM * PrinterSettings.DOTS_PER_MM
                } else {
                    0
                },
            )

            val canvas = Canvas(bitmap)
            canvas.translate(settings.offsetXDots.toFloat(), settings.offsetYDots.toFloat())
            canvas.rotate(settings.rotation.toFloat(), width / 2f, height / 2f)
            canvas.drawBitmap(
                page,
                Rect(cell.left, cell.top, cell.right, cell.bottom),
                Rect(target.left, target.top, target.right, target.bottom),
                Paint(Paint.FILTER_BITMAP_FLAG),
            )

            val pixels = IntArray(width * height)
            bitmap.getPixels(pixels, 0, width, 0, 0, width, height)
            return pixels
        } finally {
            bitmap.recycle()
        }
    }

    fun labelBytes(page: Bitmap, cell: Box, settings: PrinterSettings): ByteArray {
        val pixels = labelPixels(page, cell, settings)
        return Raster.pack(
            pixels = pixels,
            width = settings.labelWidthDots,
            height = settings.labelHeightDots,
            threshold = settings.threshold,
            dither = settings.bitmapMode == BitmapMode.Dither,
            invert = settings.invert,
        )
    }

    fun previewBitmap(bytes: ByteArray, width: Int, height: Int): Bitmap {
        val rowBytes = (width + 7) / 8
        val pixels = IntArray(width * height)
        for (y in 0 until height) {
            for (x in 0 until width) {
                val bit = (bytes[y * rowBytes + x / 8].toInt() ushr (7 - (x and 7))) and 1
                pixels[y * width + x] = if (bit == 0) Color.BLACK else Color.WHITE
            }
        }
        return Bitmap.createBitmap(pixels, width, height, Bitmap.Config.ARGB_8888)
    }
}

class CropTooBig : IllegalArgumentException()
