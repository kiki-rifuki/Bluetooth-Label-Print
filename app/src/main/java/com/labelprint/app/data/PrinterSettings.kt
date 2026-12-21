package com.labelprint.app.data

import kotlin.math.abs

enum class BitmapMode {
    Threshold,
    Dither,
}

enum class ScaleMode {
    Fit,
    Fill,
}

data class PdfFileItem(
    val id: Long,
    val uri: String,
    val name: String,
    val pageCount: Int,
    val copies: Int,
)

data class PrinterOption(
    val name: String,
    val address: String,
)

data class PrinterSettings(
    val labelWidthMm: Int = 100,
    val labelHeightMm: Int = 150,
    val gapMm: Int = 3,
    val density: Int = 8,
    val speed: Int = 4,
    val printerName: String = "",
    val printerAddress: String = "",
    val gridCols: Int = 1,
    val gridRows: Int = 1,
    val cropMarginMm: Int = 0,
    val cropSpacingMm: Int = 0,
    val cropTopMm: Int = 0,
    val cropBottomMm: Int = 0,
    val cropLeftMm: Int = 0,
    val cropRightMm: Int = 0,
    val skipEmpty: Boolean = true,
    val autoCrop: Boolean = false,
    val bitmapMode: BitmapMode = BitmapMode.Threshold,
    val threshold: Int = 128,
    val invert: Boolean = false,
    val rotation: Int = 0,
    val scaleMode: ScaleMode = ScaleMode.Fit,
    val offsetXDots: Int = 0,
    val offsetYDots: Int = 0,
) {
    val labelWidthDots: Int get() = labelWidthMm * DOTS_PER_MM
    val labelHeightDots: Int get() = labelHeightMm * DOTS_PER_MM
    val cellCount: Int get() = if (autoCrop) 1 else gridCols * gridRows

    fun validated(): PrinterSettings = copy(
        labelWidthMm = labelWidthMm.coerceIn(WIDTH_RANGE),
        labelHeightMm = labelHeightMm.coerceIn(HEIGHT_RANGE),
        gapMm = gapMm.coerceIn(GAP_RANGE),
        density = density.coerceIn(DENSITY_RANGE),
        speed = speed.coerceIn(SPEED_RANGE),
        gridCols = gridCols.coerceIn(GRID_RANGE),
        gridRows = gridRows.coerceIn(GRID_RANGE),
        cropMarginMm = cropMarginMm.coerceIn(CROP_RANGE),
        cropSpacingMm = cropSpacingMm.coerceIn(CROP_RANGE),
        cropTopMm = cropTopMm.coerceIn(CROP_RANGE),
        cropBottomMm = cropBottomMm.coerceIn(CROP_RANGE),
        cropLeftMm = cropLeftMm.coerceIn(CROP_RANGE),
        cropRightMm = cropRightMm.coerceIn(CROP_RANGE),
        threshold = threshold.coerceIn(THRESHOLD_RANGE),
        rotation = ROTATIONS.minBy { abs(it - rotation) },
        offsetXDots = offsetXDots.coerceIn(OFFSET_RANGE),
        offsetYDots = offsetYDots.coerceIn(OFFSET_RANGE),
    )

    companion object {
        const val DOTS_PER_MM = 8

        val WIDTH_RANGE = 10..104
        val HEIGHT_RANGE = 10..300
        val GAP_RANGE = 0..10
        val DENSITY_RANGE = 0..15
        val SPEED_RANGE = 1..6
        val GRID_RANGE = 1..10
        val CROP_RANGE = 0..50
        val THRESHOLD_RANGE = 0..255
        val OFFSET_RANGE = -200..200
        val COPIES_RANGE = 1..99

        val ROTATIONS = listOf(0, 90, 180, 270)

        val DEFAULTS = PrinterSettings()
    }
}

fun labelCount(files: List<PdfFileItem>, settings: PrinterSettings): Int =
    files.sumOf { it.pageCount * it.copies } * settings.cellCount
