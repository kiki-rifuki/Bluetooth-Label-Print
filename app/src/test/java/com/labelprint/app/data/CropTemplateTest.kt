package com.labelprint.app.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CropTemplateTest {

    @Test
    fun encodeDecodeRoundTrip() {
        val templates = listOf(
            CropTemplate(
                id = 1,
                name = "Resi | 2x3\nbaru",
                gridCols = 2,
                gridRows = 3,
                cropMarginMm = 4,
                cropSpacingMm = 2,
                cropTopMm = 1,
                cropBottomMm = 2,
                cropLeftMm = 3,
                cropRightMm = 4,
                skipEmpty = false,
            ),
            CropTemplate(id = 2, name = "Default"),
        )

        val decoded = CropTemplate.decodeAll(CropTemplate.encodeAll(templates))

        assertEquals(templates, decoded)
    }

    @Test
    fun decodeIgnoresMalformedAndOutOfRangeLines() {
        val raw = listOf(
            "not-a-template",
            "1|rusak|1|1|0|0|0|0|0|0|1|x",
            "2|terlalu-besar|99|1|0|0|0|0|0|0|1",
            "3|valid|1|1|0|0|0|0|0|0|1",
        ).joinToString("\n")

        val decoded = CropTemplate.decodeAll(raw)

        assertEquals(listOf("valid"), decoded.map { it.name })
        assertTrue(decoded.first().skipEmpty)
    }

    @Test
    fun applyOnlyChangesCropFields() {
        val settings = PrinterSettings(
            labelWidthMm = 80,
            labelHeightMm = 120,
            bitmapMode = BitmapMode.Dither,
            threshold = 90,
            rotation = 90,
            autoCrop = true,
        )
        val template = CropTemplate(
            id = 1,
            name = "x",
            gridCols = 3,
            gridRows = 2,
            cropMarginMm = 5,
            cropSpacingMm = 2,
            cropTopMm = 1,
            cropBottomMm = 2,
            cropLeftMm = 3,
            cropRightMm = 4,
            skipEmpty = false,
        )

        val applied = template.applyTo(settings)

        assertEquals(80, applied.labelWidthMm)
        assertEquals(120, applied.labelHeightMm)
        assertEquals(BitmapMode.Dither, applied.bitmapMode)
        assertEquals(90, applied.threshold)
        assertEquals(90, applied.rotation)
        assertEquals(3, applied.gridCols)
        assertEquals(2, applied.gridRows)
        assertEquals(5, applied.cropMarginMm)
        assertEquals(2, applied.cropSpacingMm)
        assertEquals(1, applied.cropTopMm)
        assertEquals(2, applied.cropBottomMm)
        assertEquals(3, applied.cropLeftMm)
        assertEquals(4, applied.cropRightMm)
        assertEquals(false, applied.skipEmpty)
        assertEquals(false, applied.autoCrop)
    }
}
