package com.labelprint.app.data

import android.content.Context

class SettingsStore(context: Context) {

    private val prefs = context.getSharedPreferences("labelprint", Context.MODE_PRIVATE)

    fun load(): PrinterSettings {
        val defaults = PrinterSettings.DEFAULTS
        return PrinterSettings(
            labelWidthMm = prefs.getInt("width", defaults.labelWidthMm),
            labelHeightMm = prefs.getInt("height", defaults.labelHeightMm),
            gapMm = prefs.getInt("gap", defaults.gapMm),
            marginXMm = prefs.getInt("marginX", defaults.marginXMm),
            marginYMm = prefs.getInt("marginY", defaults.marginYMm),
            density = prefs.getInt("density", defaults.density),
            speed = prefs.getInt("speed", defaults.speed),
            cutMode = runCatching {
                CutMode.valueOf(prefs.getString("cutMode", defaults.cutMode.name).orEmpty())
            }.getOrDefault(defaults.cutMode),
            printerName = prefs.getString("printerName", "").orEmpty(),
            printerAddress = prefs.getString("printerAddress", "").orEmpty(),
        ).validated()
    }

    fun save(settings: PrinterSettings) {
        prefs.edit()
            .putInt("width", settings.labelWidthMm)
            .putInt("height", settings.labelHeightMm)
            .putInt("gap", settings.gapMm)
            .putInt("marginX", settings.marginXMm)
            .putInt("marginY", settings.marginYMm)
            .putInt("density", settings.density)
            .putInt("speed", settings.speed)
            .putString("cutMode", settings.cutMode.name)
            .putString("printerName", settings.printerName)
            .putString("printerAddress", settings.printerAddress)
            .apply()
    }
}
