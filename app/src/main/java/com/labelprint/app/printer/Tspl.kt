package com.labelprint.app.printer

import com.labelprint.app.data.CutMode
import com.labelprint.app.data.LabelItem
import com.labelprint.app.data.PrinterSettings

object Tspl {

    fun printable(labels: List<LabelItem>): List<LabelItem> =
        labels.filter { it.text.isNotBlank() && it.copies > 0 }

    fun job(settings: PrinterSettings, labels: List<LabelItem>): ByteArray {
        val command = StringBuilder()

        command.line("SIZE ${settings.labelWidthMm} mm,${settings.labelHeightMm} mm")
        command.line("GAP ${settings.gapMm} mm,0 mm")
        command.line("DIRECTION 0")
        command.line("DENSITY ${settings.density}")
        command.line("SPEED ${settings.speed}")
        command.line(
            when (settings.cutMode) {
                CutMode.PerLabel -> "SET CUTTER 1"
                CutMode.PerBatch -> "SET CUTTER BATCH"
                CutMode.Off -> "SET CUTTER OFF"
            }
        )

        printable(labels).forEach { label ->
            command.line("CLS")
            command.line(
                "TEXT ${settings.marginXDots},${settings.marginYDots},\"3\",0,1,1,\"${escape(label.text)}\""
            )
            command.line("PRINT 1,${label.copies}")
        }

        return command.toString().toByteArray(Charsets.US_ASCII)
    }

    private fun StringBuilder.line(value: String) {
        append(value).append("\r\n")
    }

    private fun escape(text: String): String =
        text.replace('\r', ' ').replace('\n', ' ').replace('"', '\'')
}
