package com.labelprint.app.data

import org.junit.Assert.assertEquals
import org.junit.Test

class PrinterSettingsTest {

    @Test
    fun `label width is capped at printer maximum`() {
        assertEquals(104, PrinterSettings(labelWidthMm = 104).validated().labelWidthMm)
        assertEquals(104, PrinterSettings(labelWidthMm = 105).validated().labelWidthMm)
        assertEquals(832, PrinterSettings(labelWidthMm = 104).validated().labelWidthDots)
    }
}
