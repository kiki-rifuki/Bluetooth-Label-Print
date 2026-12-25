package com.kiki.labelprint.app.pdf

import com.kiki.labelprint.app.data.PrinterSettings
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class PdfLabelsTest {

    @Test
    fun cellsApplyCropInsets() {
        val settings = PrinterSettings(
            cropTopMm = 1,
            cropBottomMm = 1,
            cropLeftMm = 1,
            cropRightMm = 1,
        )
        val cells = PdfLabels.cells(pageWidth = 800, pageHeight = 1200, settings = settings)
        assertEquals(1, cells.size)
        assertEquals(Box(8, 8, 792, 1192), cells[0])
    }

    @Test
    fun cropBiggerThanCellIsRejected() {
        val settings = PrinterSettings(
            gridCols = 10,
            gridRows = 10,
            cropLeftMm = 50,
        )
        assertThrows(CropTooBig::class.java) {
            PdfLabels.cells(pageWidth = 800, pageHeight = 1200, settings = settings)
        }
    }
}
