package com.kiki.labelprint.app.data

import org.junit.Assert.assertEquals
import org.junit.Test

class PrinterSettingsTest {

    @Test
    fun `label width is capped at printer maximum`() {
        assertEquals(104, PrinterSettings(labelWidthMm = 104).validated().labelWidthMm)
        assertEquals(104, PrinterSettings(labelWidthMm = 105).validated().labelWidthMm)
        assertEquals(832, PrinterSettings(labelWidthMm = 104).validated().labelWidthDots)
    }

    @Test
    fun `auto crop uses one cell per page`() {
        val settings = PrinterSettings(gridCols = 3, gridRows = 2, autoCrop = true)

        assertEquals(1, settings.cellCount)
    }

    @Test
    fun `label count multiplies pages copies and cells`() {
        val files = listOf(
            PdfFileItem(id = 0, uri = "", name = "a", pageCount = 2, copies = 3),
            PdfFileItem(id = 1, uri = "", name = "b", pageCount = 1, copies = 1),
        )

        assertEquals(7, labelCount(files, PrinterSettings()))
        assertEquals(21, labelCount(files, PrinterSettings(gridCols = 3, gridRows = 1)))
    }
}
