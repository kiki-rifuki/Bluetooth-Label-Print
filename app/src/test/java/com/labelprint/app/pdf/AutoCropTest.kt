package com.labelprint.app.pdf

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.Assert.assertNotNull

class AutoCropTest {

    private val black = 0xFF000000.toInt()
    private val white = 0xFFFFFFFF.toInt()
    private val gray = 0xFFE6E6E6.toInt()

    @Test
    fun `finds tight ink bounds`() {
        val width = 100
        val height = 100
        val pixels = IntArray(width * height) { white }
        for (y in 20 until 50) {
            for (x in 10 until 30) pixels[y * width + x] = black
        }

        val bounds = AutoCrop.detect(pixels, width, height)

        assertEquals(Box(10, 20, 30, 50), bounds)
    }

    @Test
    fun `ignores gray paper and isolated specks`() {
        val width = 80
        val height = 80
        val pixels = IntArray(width * height) { gray }
        pixels[0] = black
        for (y in 30..60) {
            for (x in 20..40) pixels[y * width + x] = black
        }

        val bounds = AutoCrop.detect(pixels, width, height)

        assertEquals(Box(20, 30, 41, 61), bounds)
    }

    @Test
    fun `ignores detached guide line to the right of the label`() {
        val width = 200
        val height = 200
        val pixels = IntArray(width * height) { white }
        for (y in 20 until 120) {
            for (x in 20 until 120) pixels[y * width + x] = black
        }
        for (y in 0 until height step 4) pixels[y * width + 150] = black

        val bounds = AutoCrop.detect(pixels, width, height)

        assertNotNull(bounds)
        assertEquals(Box(20, 20, 120, 120), bounds)
    }

    @Test
    fun `blank page has no bounds`() {
        val pixels = IntArray(40 * 40) { white }

        assertNull(AutoCrop.detect(pixels, 40, 40))
    }
}
