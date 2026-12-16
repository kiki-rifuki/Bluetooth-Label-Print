package com.labelprint.app.printer

import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothManager
import android.content.Context
import com.labelprint.app.data.PrinterOption
import java.io.OutputStream
import java.util.UUID

object BluetoothPrinter {

    // shortcut: Bluetooth saja, tambah USB/LAN kalau Kiki minta
    private val SPP_UUID: UUID = UUID.fromString("00001101-0000-1000-8000-00805F9B34FB")
    private const val CHUNK = 512

    fun pairedPrinters(context: Context): List<PrinterOption> {
        val adapter = adapter(context) ?: return emptyList()
        return try {
            adapter.bondedDevices.orEmpty().map { PrinterOption(it.name ?: it.address, it.address) }
        } catch (e: SecurityException) {
            emptyList()
        }
    }

    fun send(context: Context, address: String, write: (OutputStream) -> Unit) {
        val adapter = adapter(context) ?: throw IllegalStateException("Bluetooth tidak tersedia")
        if (!adapter.isEnabled) throw IllegalStateException("Bluetooth mati")
        val device = adapter.getRemoteDevice(address)
        // shortcut: discovery tidak dibatalkan, tambah BLUETOOTH_SCAN kalau koneksi lambat saat app lain sedang scan
        val socket = device.createRfcommSocketToServiceRecord(SPP_UUID)
        try {
            socket.connect()
            socket.outputStream.use { stream ->
                write(stream)
                stream.flush()
            }
        } finally {
            runCatching { socket.close() }
        }
    }

    fun write(stream: OutputStream, bytes: ByteArray) {
        var offset = 0
        while (offset < bytes.size) {
            val length = minOf(CHUNK, bytes.size - offset)
            stream.write(bytes, offset, length)
            offset += length
        }
    }

    private fun adapter(context: Context): BluetoothAdapter? =
        (context.getSystemService(Context.BLUETOOTH_SERVICE) as? BluetoothManager)?.adapter
}
