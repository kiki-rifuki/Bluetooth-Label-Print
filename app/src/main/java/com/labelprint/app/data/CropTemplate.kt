package com.labelprint.app.data

import java.net.URLDecoder
import java.net.URLEncoder

data class CropTemplate(
    val id: Long,
    val name: String,
    val gridCols: Int = 1,
    val gridRows: Int = 1,
    val cropMarginMm: Int = 0,
    val cropSpacingMm: Int = 0,
    val cropTopMm: Int = 0,
    val cropBottomMm: Int = 0,
    val cropLeftMm: Int = 0,
    val cropRightMm: Int = 0,
    val skipEmpty: Boolean = true,
) {
    fun applyTo(settings: PrinterSettings): PrinterSettings = settings.copy(
        gridCols = gridCols,
        gridRows = gridRows,
        cropMarginMm = cropMarginMm,
        cropSpacingMm = cropSpacingMm,
        cropTopMm = cropTopMm,
        cropBottomMm = cropBottomMm,
        cropLeftMm = cropLeftMm,
        cropRightMm = cropRightMm,
        skipEmpty = skipEmpty,
        autoCrop = false,
    )

    fun encode(): String = listOf(
        id.toString(),
        URLEncoder.encode(name, Charsets.UTF_8.name()),
        gridCols.toString(),
        gridRows.toString(),
        cropMarginMm.toString(),
        cropSpacingMm.toString(),
        cropTopMm.toString(),
        cropBottomMm.toString(),
        cropLeftMm.toString(),
        cropRightMm.toString(),
        if (skipEmpty) "1" else "0",
    ).joinToString(SEPARATOR)

    companion object {
        private const val SEPARATOR = "|"
        private const val FIELD_COUNT = 11

        fun fromSettings(settings: PrinterSettings, id: Long, name: String): CropTemplate = CropTemplate(
            id = id,
            name = name,
            gridCols = settings.gridCols,
            gridRows = settings.gridRows,
            cropMarginMm = settings.cropMarginMm,
            cropSpacingMm = settings.cropSpacingMm,
            cropTopMm = settings.cropTopMm,
            cropBottomMm = settings.cropBottomMm,
            cropLeftMm = settings.cropLeftMm,
            cropRightMm = settings.cropRightMm,
            skipEmpty = settings.skipEmpty,
        )

        fun decode(raw: String): CropTemplate? {
            val parts = raw.split(SEPARATOR)
            if (parts.size != FIELD_COUNT) return null
            val skip = when (parts[10]) {
                "1" -> true
                "0" -> false
                else -> return null
            }
            return runCatching {
                val template = CropTemplate(
                    id = parts[0].toLong(),
                    name = URLDecoder.decode(parts[1], Charsets.UTF_8.name()).trim(),
                    gridCols = parts[2].toInt(),
                    gridRows = parts[3].toInt(),
                    cropMarginMm = parts[4].toInt(),
                    cropSpacingMm = parts[5].toInt(),
                    cropTopMm = parts[6].toInt(),
                    cropBottomMm = parts[7].toInt(),
                    cropLeftMm = parts[8].toInt(),
                    cropRightMm = parts[9].toInt(),
                    skipEmpty = skip,
                )
                val valid = template.id > 0 &&
                    template.name.isNotBlank() &&
                    template.gridCols in PrinterSettings.GRID_RANGE &&
                    template.gridRows in PrinterSettings.GRID_RANGE &&
                    template.cropMarginMm in PrinterSettings.CROP_RANGE &&
                    template.cropSpacingMm in PrinterSettings.CROP_RANGE &&
                    template.cropTopMm in PrinterSettings.CROP_RANGE &&
                    template.cropBottomMm in PrinterSettings.CROP_RANGE &&
                    template.cropLeftMm in PrinterSettings.CROP_RANGE &&
                    template.cropRightMm in PrinterSettings.CROP_RANGE
                if (valid) template else null
            }.getOrNull()
        }

        fun encodeAll(templates: List<CropTemplate>): String =
            templates.joinToString("\n") { it.encode() }

        fun decodeAll(raw: String): List<CropTemplate> =
            raw.lineSequence()
                .filter { it.isNotBlank() }
                .mapNotNull(::decode)
                .toList()
    }
}
