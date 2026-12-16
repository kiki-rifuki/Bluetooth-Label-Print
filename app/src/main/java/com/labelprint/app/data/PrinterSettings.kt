package com.labelprint.app.data

data class LabelItem(
    val id: Long,
    val text: String,
    val copies: Int,
)

enum class CutMode {
    PerLabel,
    PerBatch,
    Off,
}

data class PrinterSettings(
    val labelWidthMm: Int = 50,
    val labelHeightMm: Int = 30,
    val gapMm: Int = 3,
    val marginXDots: Int = 16,
    val marginYDots: Int = 16,
    val density: Int = 8,
    val speed: Int = 4,
    val cutMode: CutMode = CutMode.PerLabel,
    val printerName: String = "",
    val printerAddress: String = "",
) {
    fun validated(): PrinterSettings = copy(
        labelWidthMm = labelWidthMm.coerceIn(WIDTH_RANGE),
        labelHeightMm = labelHeightMm.coerceIn(HEIGHT_RANGE),
        gapMm = gapMm.coerceIn(GAP_RANGE),
        marginXDots = marginXDots.coerceIn(MARGIN_RANGE),
        marginYDots = marginYDots.coerceIn(MARGIN_RANGE),
        density = density.coerceIn(DENSITY_RANGE),
        speed = speed.coerceIn(SPEED_RANGE),
    )

    companion object {
        val WIDTH_RANGE = 10..108
        val HEIGHT_RANGE = 10..200
        val GAP_RANGE = 0..10
        val MARGIN_RANGE = 0..800
        val DENSITY_RANGE = 0..15
        val SPEED_RANGE = 1..6
        val COPIES_RANGE = 1..999

        val DEFAULTS = PrinterSettings()
    }
}

data class PrinterOption(
    val name: String,
    val address: String,
)
