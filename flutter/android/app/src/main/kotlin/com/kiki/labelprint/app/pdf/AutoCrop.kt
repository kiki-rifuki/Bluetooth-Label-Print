package com.kiki.labelprint.app.pdf

import kotlin.math.max

object AutoCrop {

    private const val PAPER_PERCENTILE = 85
    private const val MIN_CONTRAST = 48
    private const val MIN_COMPONENT_AREA_DIVISOR = 200_000

    fun detect(pixels: IntArray, width: Int, height: Int): Box? {
        if (width <= 0 || height <= 0 || pixels.size < width * height) return null
        val total = width * height

        val histogram = IntArray(256)
        for (i in 0 until total) histogram[luminance(pixels[i])]++
        val paper = percentile(histogram, total, PAPER_PERCENTILE)
        val threshold = (paper - MIN_CONTRAST).coerceAtLeast(0)

        val ink = ByteArray(total)
        for (i in 0 until total) {
            if (luminance(pixels[i]) <= threshold) ink[i] = 1
        }

        val minArea = max(2, total / MIN_COMPONENT_AREA_DIVISOR)
        var left = Int.MAX_VALUE
        var top = Int.MAX_VALUE
        var right = -1
        var bottom = -1
        var stack = IntArray(64)

        for (start in 0 until total) {
            if (ink[start].toInt() == 0) continue
            ink[start] = 0
            var size = 1
            var head = 0
            stack[0] = start
            var minX = width
            var maxX = -1
            var minY = height
            var maxY = -1

            while (head < size) {
                val index = stack[head++]
                val y = index / width
                val x = index - y * width
                if (x < minX) minX = x
                if (x > maxX) maxX = x
                if (y < minY) minY = y
                if (y > maxY) maxY = y

                if (x > 0) {
                    val next = index - 1
                    if (ink[next].toInt() != 0) {
                        ink[next] = 0
                        if (size == stack.size) stack = stack.copyOf(stack.size * 2)
                        stack[size++] = next
                    }
                }
                if (x + 1 < width) {
                    val next = index + 1
                    if (ink[next].toInt() != 0) {
                        ink[next] = 0
                        if (size == stack.size) stack = stack.copyOf(stack.size * 2)
                        stack[size++] = next
                    }
                }
                if (y > 0) {
                    val next = index - width
                    if (ink[next].toInt() != 0) {
                        ink[next] = 0
                        if (size == stack.size) stack = stack.copyOf(stack.size * 2)
                        stack[size++] = next
                    }
                }
                if (y + 1 < height) {
                    val next = index + width
                    if (ink[next].toInt() != 0) {
                        ink[next] = 0
                        if (size == stack.size) stack = stack.copyOf(stack.size * 2)
                        stack[size++] = next
                    }
                }
            }

            if (size >= minArea) {
                if (minX < left) left = minX
                if (minY < top) top = minY
                if (maxX > right) right = maxX
                if (maxY > bottom) bottom = maxY
            }
        }

        if (right < 0) return null
        return Box(left, top, right + 1, bottom + 1)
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
