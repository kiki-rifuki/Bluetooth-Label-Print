package com.labelprint.app.printer

import com.labelprint.app.data.CutMode
import com.labelprint.app.data.LabelItem
import com.labelprint.app.data.PrinterSettings
import org.junit.Assert.assertEquals
import org.junit.Test

class TsplTest {

    private val reference = PrinterSettings(
        labelWidthMm = 50,
        labelHeightMm = 30,
        gapMm = 3,
        marginXDots = 20,
        marginYDots = 20,
        density = 8,
        speed = 4,
        cutMode = CutMode.PerLabel,
    )

    private val referenceJob = listOf(
        LabelItem(1, "Label A", 2),
        LabelItem(2, "Label B", 1),
    )

    @Test
    fun `job matches TSPL reference example`() {
        val expected = listOf(
            "SIZE 50 mm,30 mm",
            "GAP 3 mm,0 mm",
            "DIRECTION 0",
            "DENSITY 8",
            "SPEED 4",
            "SET CUTTER 1",
            "CLS",
            "TEXT 20,20,\"3\",0,1,1,\"Label A\"",
            "PRINT 1,2",
            "CLS",
            "TEXT 20,20,\"3\",0,1,1,\"Label B\"",
            "PRINT 1,1",
            "",
        ).joinToString("\r\n")

        assertEquals(expected, Tspl.job(reference, referenceJob).toString(Charsets.US_ASCII))
    }

    @Test
    fun `cut mode picks the cutter command`() {
        val batch = Tspl.job(reference.copy(cutMode = CutMode.PerBatch), referenceJob)
            .toString(Charsets.US_ASCII)
        val off = Tspl.job(reference.copy(cutMode = CutMode.Off), referenceJob)
            .toString(Charsets.US_ASCII)

        assertEquals(true, batch.contains("\r\nSET CUTTER BATCH\r\n"))
        assertEquals(true, off.contains("\r\nSET CUTTER OFF\r\n"))
    }

    @Test
    fun `copies go to PRINT`() {
        val text = Tspl.job(reference, listOf(LabelItem(1, "A", 7))).toString(Charsets.US_ASCII)
        assertEquals(true, text.contains("PRINT 1,7"))
        assertEquals(1, Regex("CLS").findAll(text).count())
    }

    @Test
    fun `quotes in label text are escaped`() {
        val text = Tspl.job(reference, listOf(LabelItem(1, "ukuran \"L\"", 1)))
            .toString(Charsets.US_ASCII)
        assertEquals(true, text.contains("TEXT 20,20,\"3\",0,1,1,\"ukuran 'L'\""))
    }

    @Test
    fun `blank and zero copy labels are skipped`() {
        val text = Tspl.job(reference, listOf(LabelItem(1, "", 2), LabelItem(2, "A", 0)))
            .toString(Charsets.US_ASCII)
        assertEquals(false, text.contains("PRINT"))
    }
}
