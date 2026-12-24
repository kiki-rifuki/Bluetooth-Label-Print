package com.kiki.labelprint.app.printer

import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothManager
import android.bluetooth.BluetoothSocket
import android.content.Context
import java.io.IOException
import java.io.OutputStream
import java.util.UUID

data class PrinterOption(val name: String, val address: String)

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

    fun connectAndClose(context: Context, address: String) {
        send(context, address) {}
    }

    fun send(context: Context, address: String, write: (OutputStream) -> Unit) {
        val adapter = adapter(context) ?: throw IllegalStateException("Bluetooth tidak tersedia")
        if (!adapter.isEnabled) throw IllegalStateException("Bluetooth mati")
        val device = adapter.getRemoteDevice(address)
        connect(device).use { socket ->
            val stream = socket.outputStream
            write(stream)
            stream.flush()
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

    private fun connect(device: BluetoothDevice): BluetoothSocket {
        // shortcut: cancelDiscovery butuh BLUETOOTH_SCAN di Android 12+, izin belum diminta
        runCatching { BluetoothAdapter.getDefaultAdapter()?.cancelDiscovery() }
        runCatching { device.fetchUuidsWithSdp() }
        val failures = mutableListOf<String>()
        for (insecure in listOf(true, false)) {
            var socket: BluetoothSocket? = null
            try {
                socket = if (insecure) {
                    device.createInsecureRfcommSocketToServiceRecord(SPP_UUID)
                } else {
                    device.createRfcommSocketToServiceRecord(SPP_UUID)
                }
                socket.connect()
                return socket
            } catch (e: IOException) {
                failures += "${if (insecure) "insecure" else "secure"} ${e::class.java.simpleName}: ${e.message}"
            } finally {
                if (socket?.isConnected != true) runCatching { socket?.close() }
            }
        }
        var fallback: BluetoothSocket? = null
        try {
            fallback = device.javaClass
                .getMethod("createRfcommSocket", Int::class.javaPrimitiveType)
                .invoke(device, 1) as BluetoothSocket
            fallback.connect()
            return fallback
        } catch (e: Throwable) {
            val cause = if (e is java.lang.reflect.InvocationTargetException) e.targetException else e
            failures += "channel1 ${cause::class.java.simpleName}: ${cause.message}"
        } finally {
            if (fallback?.isConnected != true) runCatching { fallback?.close() }
        }
        val details = try {
            val uuids = device.uuids?.joinToString(",") { it.uuid.toString() } ?: "kosong"
            " | tipe=${device.type} bond=${device.bondState} spp=${device.uuids?.any { it.uuid == SPP_UUID } ?: "tidak diketahui"} uuids=$uuids"
        } catch (e: SecurityException) {
            " | detail tidak tersedia"
        }
        throw IOException(failures.joinToString("; ") + details)
    }

    private fun adapter(context: Context): BluetoothAdapter? =
        (context.getSystemService(Context.BLUETOOTH_SERVICE) as? BluetoothManager)?.adapter
}
