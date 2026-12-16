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
        if (settings.cutMode == CutMode.PerBatch) {
            // shortcut: SET CUTTER BATCH belum dicek ke manual XP-D4601B, ganti kalau potong tidak jalan
            command.line("SET CUTTER BATCH")
        }
        command.line("DENSITY ${settings.density}")
        command.line("SPEED ${settings.speed}")

        printable(labels).forEach { label ->
            repeat(label.copies) {
                command.line("CLS")
                command.line(
                    "TEXT ${settings.marginXMm} mm,${settings.marginYMm} mm,\"3\",0,1,1,\"${escape(label.text)}\""
                )
                command.line("PRINT 1,1")
            }
        }

        return command.toString().toByteArray(Charsets.ISO_8859_1)
    }

    private fun StringBuilder.line(value: String) {
        append(value).append("\r\n")
    }

    private fun escape(text: String): String =
        text.replace('\r', ' ').replace('\n', ' ').replace('"', '\'')
}
