package com.labelprint.app.data

import android.content.Context

class SettingsStore(context: Context) {

    private val prefs = context.getSharedPreferences("labelprint", Context.MODE_PRIVATE)

    fun loadCropTemplates(): List<CropTemplate> =
        CropTemplate.decodeAll(prefs.getString("cropTemplates", "").orEmpty())

    fun saveCropTemplates(templates: List<CropTemplate>) {
        prefs.edit()
            .putString("cropTemplates", CropTemplate.encodeAll(templates))
            .apply()
    }

    fun load(): PrinterSettings {
        val defaults = PrinterSettings.DEFAULTS
        return PrinterSettings(
            labelWidthMm = prefs.getInt("width", defaults.labelWidthMm),
            labelHeightMm = prefs.getInt("height", defaults.labelHeightMm),
            gapMm = prefs.getInt("gap", defaults.gapMm),
            density = prefs.getInt("density", defaults.density),
            speed = prefs.getInt("speed", defaults.speed),
            printerName = prefs.getString("printerName", "").orEmpty(),
            printerAddress = prefs.getString("printerAddress", "").orEmpty(),
            gridCols = prefs.getInt("gridCols", defaults.gridCols),
            gridRows = prefs.getInt("gridRows", defaults.gridRows),
            cropMarginMm = prefs.getInt("cropMarginMm", defaults.cropMarginMm),
            cropSpacingMm = prefs.getInt("cropSpacingMm", defaults.cropSpacingMm),
            cropTopMm = prefs.getInt("cropTopMm", defaults.cropTopMm),
            cropBottomMm = prefs.getInt("cropBottomMm", defaults.cropBottomMm),
            cropLeftMm = prefs.getInt("cropLeftMm", defaults.cropLeftMm),
            cropRightMm = prefs.getInt("cropRightMm", defaults.cropRightMm),
            skipEmpty = prefs.getBoolean("skipEmpty", defaults.skipEmpty),
            autoCrop = prefs.getBoolean("autoCrop", defaults.autoCrop),
            bitmapMode = runCatching {
                BitmapMode.valueOf(prefs.getString("bitmapMode", defaults.bitmapMode.name).orEmpty())
            }.getOrDefault(defaults.bitmapMode),
            threshold = prefs.getInt("threshold", defaults.threshold),
            invert = prefs.getBoolean("invert", defaults.invert),
            rotation = prefs.getInt("rotation", defaults.rotation),
            scaleMode = runCatching {
                ScaleMode.valueOf(prefs.getString("scaleMode", defaults.scaleMode.name).orEmpty())
            }.getOrDefault(defaults.scaleMode),
            offsetXDots = prefs.getInt("offsetXDots", defaults.offsetXDots),
            offsetYDots = prefs.getInt("offsetYDots", defaults.offsetYDots),
        ).validated()
    }

    fun save(settings: PrinterSettings) {
        prefs.edit()
            .putInt("width", settings.labelWidthMm)
            .putInt("height", settings.labelHeightMm)
            .putInt("gap", settings.gapMm)
            .putInt("density", settings.density)
            .putInt("speed", settings.speed)
            .putString("printerName", settings.printerName)
            .putString("printerAddress", settings.printerAddress)
            .putInt("gridCols", settings.gridCols)
            .putInt("gridRows", settings.gridRows)
            .putInt("cropMarginMm", settings.cropMarginMm)
            .putInt("cropSpacingMm", settings.cropSpacingMm)
            .putInt("cropTopMm", settings.cropTopMm)
            .putInt("cropBottomMm", settings.cropBottomMm)
            .putInt("cropLeftMm", settings.cropLeftMm)
            .putInt("cropRightMm", settings.cropRightMm)
            .putBoolean("skipEmpty", settings.skipEmpty)
            .putBoolean("autoCrop", settings.autoCrop)
            .putString("bitmapMode", settings.bitmapMode.name)
            .putInt("threshold", settings.threshold)
            .putBoolean("invert", settings.invert)
            .putInt("rotation", settings.rotation)
            .putString("scaleMode", settings.scaleMode.name)
            .putInt("offsetXDots", settings.offsetXDots)
            .putInt("offsetYDots", settings.offsetYDots)
            .apply()
    }
}
