package com.kiki.labelprint.app.pdf

import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.roundToInt

data class Box(val left: Int, val top: Int, val right: Int, val bottom: Int) {
    val width: Int get() = right - left
    val height: Int get() = bottom - top
}

object Raster {

    private const val DITHER_GAMMA = 1.4

    fun cells(
        pageWidth: Int,
        pageHeight: Int,
        cols: Int,
        rows: Int,
        marginPx: Int,
        spacingPx: Int,
    ): List<Box> {
        val c = cols.coerceAtLeast(1)
        val r = rows.coerceAtLeast(1)
        val margin = marginPx.coerceIn(0, min(pageWidth, pageHeight) / 3)
        val usableWidth = (pageWidth - 2 * margin).coerceAtLeast(c)
        val usableHeight = (pageHeight - 2 * margin).coerceAtLeast(r)
        val maxSpacingWidth = ((usableWidth - c) / max(c - 1, 1)).coerceAtLeast(0)
        val maxSpacingHeight = ((usableHeight - r) / max(r - 1, 1)).coerceAtLeast(0)
        val spacingWidth = spacingPx.coerceIn(0, maxSpacingWidth)
        val spacingHeight = spacingPx.coerceIn(0, maxSpacingHeight)
        val cellWidth = ((usableWidth - (c - 1) * spacingWidth) / c).coerceAtLeast(1)
        val cellHeight = ((usableHeight - (r - 1) * spacingHeight) / r).coerceAtLeast(1)

        return buildList {
            for (row in 0 until r) {
                for (col in 0 until c) {
                    val left = margin + col * (cellWidth + spacingWidth)
                    val top = margin + row * (cellHeight + spacingHeight)
                    add(
                        Box(
                            left = left,
                            top = top,
                            right = left + cellWidth,
                            bottom = top + cellHeight,
                        )
                    )
                }
            }
        }
    }

    fun fit(
        srcWidth: Int,
        srcHeight: Int,
        dstWidth: Int,
        dstHeight: Int,
        fill: Boolean,
        padding: Int = 0,
    ): Box {
        val sourceWidth = srcWidth.coerceAtLeast(1)
        val sourceHeight = srcHeight.coerceAtLeast(1)
        val pad = padding.coerceAtLeast(0)
        val innerWidth = (dstWidth - 2 * pad).coerceAtLeast(1)
        val innerHeight = (dstHeight - 2 * pad).coerceAtLeast(1)
        val scaleX = innerWidth.toFloat() / sourceWidth
        val scaleY = innerHeight.toFloat() / sourceHeight
        val scale = if (fill) max(scaleX, scaleY) else min(scaleX, scaleY)
        val width = (sourceWidth * scale).roundToInt().coerceAtLeast(1)
        val height = (sourceHeight * scale).roundToInt().coerceAtLeast(1)
        val left = pad + (innerWidth - width) / 2
        val top = pad + (innerHeight - height) / 2
        return Box(left, top, left + width, top + height)
    }

    fun inset(box: Box, left: Int, top: Int, right: Int, bottom: Int): Box {
        val trimLeft = left.coerceIn(0, (box.width - 1).coerceAtLeast(0))
        val trimRight = right.coerceIn(0, (box.width - 1 - trimLeft).coerceAtLeast(0))
        val trimTop = top.coerceIn(0, (box.height - 1).coerceAtLeast(0))
        val trimBottom = bottom.coerceIn(0, (box.height - 1 - trimTop).coerceAtLeast(0))
        return Box(
            left = box.left + trimLeft,
            top = box.top + trimTop,
            right = box.right - trimRight,
            bottom = box.bottom - trimBottom,
        )
    }

    fun blank(pixels: IntArray, threshold: Int): Boolean {
        val level = threshold.coerceIn(0, 255)
        var dark = 0
        for (pixel in pixels) {
            if (luminance(pixel) < level) dark++
        }
        return dark * 1000 <= pixels.size
    }

    fun pack(
        pixels: IntArray,
        width: Int,
        height: Int,
        threshold: Int,
        dither: Boolean,
        invert: Boolean,
    ): ByteArray {
        val gray = IntArray(width * height) { luminance(pixels[it]) }
        val level = if (dither) 128 else threshold.coerceIn(0, 255)
        if (dither) {
            val lut = IntArray(256) { (255.0 * (it / 255.0).pow(DITHER_GAMMA)).roundToInt() }
            for (i in gray.indices) gray[i] = lut[gray[i]]
            floydSteinberg(gray, width, height, level)
        }

        val rowBytes = (width + 7) / 8
        val packed = ByteArray(rowBytes * height)
        for (y in 0 until height) {
            val rowStart = y * rowBytes
            for (x in 0 until width) {
                val darkPixel = gray[y * width + x] < level
                val white = if (invert) darkPixel else !darkPixel
                if (white) {
                    packed[rowStart + x / 8] =
                        (packed[rowStart + x / 8].toInt() or (0x80 ushr (x and 7))).toByte()
                }
            }
        }
        return packed
    }

    private fun luminance(argb: Int): Int {
        val red = (argb shr 16) and 0xFF
        val green = (argb shr 8) and 0xFF
        val blue = argb and 0xFF
        return (red * 299 + green * 587 + blue * 114) / 1000
    }

    private fun floydSteinberg(gray: IntArray, width: Int, height: Int, level: Int) {
        for (y in 0 until height) {
            for (x in 0 until width) {
                val index = y * width + x
                val old = gray[index]
                val new = if (old < level) 0 else 255
                gray[index] = new
                val error = old - new
                if (x + 1 < width) gray[index + 1] += error * 7 / 16
                if (y + 1 < height) {
                    if (x > 0) gray[index + width - 1] += error * 3 / 16
                    gray[index + width] += error * 5 / 16
                    if (x + 1 < width) gray[index + width + 1] += error / 16
                }
            }
        }
    }
}
