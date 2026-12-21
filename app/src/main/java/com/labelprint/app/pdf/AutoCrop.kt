package com.labelprint.app.pdf

import kotlin.math.max

object AutoCrop {

    private const val PAPER_PERCENTILE = 85
    private const val MIN_CONTRAST = 48

    fun detect(pixels: IntArray, width: Int, height: Int): Box? {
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
        val runs = columnRuns(cols, minCol)
        if (runs.isEmpty()) return null
        val totalMass = runs.sumOf { it.mass }
        val main = runs.maxByOrNull { it.mass }
        val kept = if (main != null && main.mass * 100 >= totalMass * 85) {
            runs.filter { it === main || it.mass * 100 >= totalMass * 2 }
        } else {
            runs
        }
        val left = kept.minOf { it.start }
        val right = kept.maxOf { it.end }
        val top = rows.indexOfFirst { it >= minRow }
        val bottom = rows.indexOfLast { it >= minRow }
        if (top < 0 || bottom < 0) return null
        return Box(left, top, right, bottom + 1)
    }

    private fun columnRuns(cols: IntArray, minCol: Int): List<ColRun> = buildList {
        var start = 0
        var mass = 0
        for (x in cols.indices) {
            if (cols[x] >= minCol) {
                if (mass == 0) start = x
                mass += cols[x]
            } else if (mass > 0) {
                add(ColRun(start, x, mass))
                mass = 0
            }
        }
        if (mass > 0) add(ColRun(start, cols.size, mass))
    }

    private data class ColRun(val start: Int, val end: Int, val mass: Int)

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
