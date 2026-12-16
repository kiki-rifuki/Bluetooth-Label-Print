package com.labelprint.app.printer

import com.labelprint.app.data.CutMode
import com.labelprint.app.data.LabelItem
import com.labelprint.app.data.PrinterSettings
import org.junit.Assert.assertEquals
import org.junit.Test

class TsplTest {

    private val settings = PrinterSettings(
        labelWidthMm = 50,
        labelHeightMm = 40,
        gapMm = 2,
        marginXMm = 3,
        marginYMm = 4,
        density = 8,
        speed = 3,
        cutMode = CutMode.PerBatch,
    )

    @Test
    fun `job starts with label setup`() {
        val text = Tspl.job(settings, listOf(LabelItem(1, "Halo", 1))).toString(Charsets.ISO_8859_1)
        val header = text.lines().take(4)
        assertEquals("SIZE 50 mm,40 mm", header[0])
        assertEquals("GAP 2 mm,0 mm", header[1])
        assertEquals("SET CUTTER BATCH", header[2])
        assertEquals("DENSITY 8", header[3])
    }

    @Test
    fun `copies repeat the label block`() {
        val bytes = Tspl.job(settings, listOf(LabelItem(1, "Halo", 3)))
        val text = bytes.toString(Charsets.ISO_8859_1)
        assertEquals(3, Regex("PRINT 1,1").findAll(text).count())
        assertEquals(3, Regex("TEXT ").findAll(text).count())
    }

    @Test
    fun `per label cut does not set batch cutter`() {
        val text = Tspl.job(settings.copy(cutMode = CutMode.PerLabel), listOf(LabelItem(1, "A", 1)))
            .toString(Charsets.ISO_8859_1)
        assertEquals(false, text.contains("SET CUTTER"))
    }

    @Test
    fun `text is placed at margin and quotes are escaped`() {
        val text = Tspl.job(settings, listOf(LabelItem(1, "ukuran \"L\"", 1)))
            .toString(Charsets.ISO_8859_1)
        assertEquals(true, text.contains("TEXT 3 mm,4 mm,\"3\",0,1,1,\"ukuran 'L'\""))
    }

    @Test
    fun `blank and zero copy labels print nothing`() {
        val text = Tspl.job(settings, listOf(LabelItem(1, "", 2), LabelItem(2, "A", 0)))
            .toString(Charsets.ISO_8859_1)
        assertEquals(false, text.contains("PRINT"))
    }
}
