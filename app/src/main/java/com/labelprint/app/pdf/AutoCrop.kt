package com.labelprint.app.pdf

import kotlin.math.max

object AutoCrop {

    private const val PAPER_PERCENTILE = 85
    private const val MIN_CONTRAST = 48

    fun detect(pixels: IntArray, width: Int, height: Int, paddingPx: Int): Box? {
        if (width <= 0 || height <= 0 || pixels.size < width * height) return null

        val gray = ByteArray(width * height) { luminance(pixels[it]).toByte() }
        val histogram = IntArray(256)
        for (value in gray) histogram[value.toInt() and 0xFF]++
        val paper = percentile(histogram, width * height, PAPER_PERCENTILE)
        val threshold = (paper - MIN_CONTRAST).coerceAtLeast(0)

        val cols = IntArray(width)
        val rows = IntArray(height)
        for (y in 0 until height) {
            val rowStart = y * width
            for (x in 0 until width) {
                if ((gray[rowStart + x].toInt() and 0xFF) <= threshold) {
                    cols[x]++
                    rows[y]++
                }
            }
        }

        val minCol = max(2, height / 300)
        val minRow = max(2, width / 300)
        val left = cols.indexOfFirst { it >= minCol }
        if (left < 0) return null
        val right = cols.indexOfLast { it >= minCol }
        val top = rows.indexOfFirst { it >= minRow }
        val bottom = rows.indexOfLast { it >= minRow }
        if (top < 0 || bottom < 0) return null

        val pad = paddingPx.coerceAtLeast(0)
        return Box(
            left = (left - pad).coerceAtLeast(0),
            top = (top - pad).coerceAtLeast(0),
            right = (right + 1 + pad).coerceAtMost(width),
            bottom = (bottom + 1 + pad).coerceAtMost(height),
        )
    }

    private fun percentile(histogram: IntArray, total: Int, percent: Int): Int {
        val target = total * percent / 100
        var seen = 0
        for (value in histogram.indices) {
            seen += histogram[value]
            if (seen >= target) return value
        }
        return histogram.indices.last()
    }

    private fun luminance(argb: Int): Int {
        val red = (argb shr 16) and 0xFF
        val green = (argb shr 8) and 0xFF
        val blue = argb and 0xFF
        return (red * 299 + green * 587 + blue * 114) / 1000
    }
}
