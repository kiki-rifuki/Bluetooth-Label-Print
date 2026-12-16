package com.labelprint.app.printer

import com.labelprint.app.data.CutMode
import com.labelprint.app.data.PrinterSettings
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Test

class TsplTest {

    private val reference = PrinterSettings(
        labelWidthMm = 100,
        labelHeightMm = 150,
        gapMm = 3,
        density = 8,
        speed = 4,
        cutMode = CutMode.PerLabel,
    )

    @Test
    fun `header matches TSPL reference`() {
        val expected = "SIZE 100 mm,150 mm\r\n" +
            "GAP 3 mm,0 mm\r\n" +
            "DIRECTION 0\r\n" +
            "DENSITY 8\r\n" +
            "SPEED 4\r\n" +
            "SET CUTTER 1\r\n"

        assertEquals(expected, Tspl.header(reference))
    }

    @Test
    fun `cut mode picks the cutter command`() {
        val perBatch = Tspl.header(reference.copy(cutMode = CutMode.PerBatch))
        val off = Tspl.header(reference.copy(cutMode = CutMode.Off))

        assertEquals(true, perBatch.endsWith("SET CUTTER BATCH\r\n"))
        assertEquals(true, off.endsWith("SET CUTTER OFF\r\n"))
    }

    @Test
    fun `label block wraps bitmap data`() {
        val data = byteArrayOf(0x33, 0xFF.toByte())
        val expected = "CLS\r\nBITMAP 0,0,1,2,0,".toByteArray(Charsets.US_ASCII) +
            data +
            "\r\nPRINT 1,2\r\n".toByteArray(Charsets.US_ASCII)

        assertArrayEquals(expected, Tspl.label(8, 2, data, 2))
    }

    @Test
    fun `bitmap width is rounded to whole bytes`() {
        val block = Tspl.label(100, 1200, ByteArray(13 * 1200), 1).toString(Charsets.US_ASCII)

        assertEquals(true, block.startsWith("CLS\r\nBITMAP 0,0,13,1200,0,"))
        assertEquals(true, block.endsWith("\r\nPRINT 1,1\r\n"))
    }
}
