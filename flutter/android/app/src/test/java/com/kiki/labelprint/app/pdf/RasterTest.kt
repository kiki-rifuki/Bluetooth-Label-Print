package com.kiki.labelprint.app.pdf

import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Test

class RasterTest {

    private val black = 0xFF000000.toInt()
    private val white = 0xFFFFFFFF.toInt()

    @Test
    fun `cells split page row major`() {
        val cells = Raster.cells(
            pageWidth = 400,
            pageHeight = 600,
            cols = 2,
            rows = 2,
            marginPx = 20,
            spacingPx = 0,
        )

        assertEquals(
            listOf(
                Box(20, 20, 200, 300),
                Box(200, 20, 380, 300),
                Box(20, 300, 200, 580),
                Box(200, 300, 380, 580),
            ),
            cells,
        )
    }

    @Test
    fun `cells apply spacing`() {
        val cells = Raster.cells(
            pageWidth = 400,
            pageHeight = 600,
            cols = 2,
            rows = 1,
            marginPx = 20,
            spacingPx = 20,
        )

        assertEquals(Box(20, 20, 190, 580), cells[0])
        assertEquals(Box(210, 20, 380, 580), cells[1])
    }

    @Test
    fun `pack black white and invert`() {
        val pixels = intArrayOf(
            black, black, white, white, black, black, white, white,
            white, white, white, white, white, white, white, white,
        )

        assertArrayEquals(
            byteArrayOf(0x33, 0xFF.toByte()),
            Raster.pack(pixels, 8, 2, 128, false, false),
        )
        assertArrayEquals(
            byteArrayOf(0xCC.toByte(), 0x00),
            Raster.pack(pixels, 8, 2, 128, false, true),
        )
    }

    @Test
    fun `packed rows are padded to whole bytes`() {
        val pixels = IntArray(9) { white }

        assertArrayEquals(
            byteArrayOf(0xFF.toByte(), 0x80.toByte()),
            Raster.pack(pixels, 9, 1, 128, false, false),
        )
    }

    @Test
    fun `inset trims each side and keeps one pixel`() {
        val cell = Box(20, 20, 220, 320)

        assertEquals(Box(36, 44, 196, 292), Raster.inset(cell, left = 16, top = 24, right = 24, bottom = 28))
        assertEquals(Box(219, 20, 220, 320), Raster.inset(cell, left = 1000, top = 0, right = 0, bottom = 0))
    }

    @Test
    fun `fit keeps aspect and fill covers`() {
        assertEquals(Box(0, 0, 800, 1200), Raster.fit(400, 600, 800, 1200, false))
        assertEquals(Box(-400, 0, 1200, 1200), Raster.fit(800, 600, 800, 1200, true))
    }

    @Test
    fun `fit with padding leaves equal margins`() {
        assertEquals(
            Box(16, 16, 784, 1184),
            Raster.fit(384, 584, 800, 1200, false, padding = 16),
        )
    }

    @Test
    fun `dither ignores threshold setting`() {
        val pixels = IntArray(64) { 0xFF808080.toInt() }

        assertArrayEquals(
            Raster.pack(pixels, 8, 8, 40, true, false),
            Raster.pack(pixels, 8, 8, 200, true, false),
        )
    }

    @Test
    fun `dither boosts dark pixels`() {
        val packed = Raster.pack(IntArray(256) { 0xFF808080.toInt() }, 16, 16, 128, true, false)
        val whites = packed.sumOf { Integer.bitCount(it.toInt() and 0xFF) }
        val total = 16 * 16
        val dark = total - whites

        assert(dark * 100 > total * 55) { "dark=$dark total=$total" }
    }

    @Test
    fun `blank follows the threshold setting`() {
        val pixels = IntArray(8) { 0xFF969696.toInt() }

        assertEquals(true, Raster.blank(pixels, 128))
        assertEquals(false, Raster.blank(pixels, 200))
    }
}
