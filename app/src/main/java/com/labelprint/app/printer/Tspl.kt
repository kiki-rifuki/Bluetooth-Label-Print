package com.labelprint.app.printer

import com.labelprint.app.data.CutMode
import com.labelprint.app.data.PrinterSettings

object Tspl {

    fun header(settings: PrinterSettings): String = buildString {
        line("SIZE ${settings.labelWidthMm} mm,${settings.labelHeightMm} mm")
        line("GAP ${settings.gapMm} mm,0 mm")
        line("DIRECTION 0")
        line("DENSITY ${settings.density}")
        line("SPEED ${settings.speed}")
        line(
            when (settings.cutMode) {
                CutMode.PerLabel -> "SET CUTTER 1"
                CutMode.PerBatch -> "SET CUTTER BATCH"
                CutMode.Off -> "SET CUTTER OFF"
            }
        )
    }

    fun label(widthDots: Int, heightDots: Int, data: ByteArray, copies: Int): ByteArray {
        val prefix = "CLS\r\nBITMAP 0,0,${(widthDots + 7) / 8},$heightDots,0,"
            .toByteArray(Charsets.US_ASCII)
        val suffix = "\r\nPRINT 1,$copies\r\n".toByteArray(Charsets.US_ASCII)
        return prefix + data + suffix
    }

    private fun StringBuilder.line(value: String) {
        append(value).append("\r\n")
    }
}
