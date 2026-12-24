package com.kiki.labelprint.app.printer

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.os.Handler
import android.os.Looper
import io.flutter.plugin.common.BinaryMessenger
import io.flutter.plugin.common.MethodCall
import io.flutter.plugin.common.MethodChannel

class PrinterChannel(
    private val activity: Activity,
    messenger: BinaryMessenger,
) : MethodChannel.MethodCallHandler {

    private val channel = MethodChannel(messenger, "com.kiki.labelprint.app/printer").also {
        it.setMethodCallHandler(this)
    }
    private val main = Handler(Looper.getMainLooper())
    private var permissionResult: MethodChannel.Result? = null

    override fun onMethodCall(call: MethodCall, result: MethodChannel.Result) {
        when (call.method) {
            "requestBluetoothPermission" -> requestPermission(result)
            "pairedPrinters" -> async(result) {
                BluetoothPrinter.pairedPrinters(activity).map {
                    mapOf("name" to it.name, "address" to it.address)
                }
            }
            "connect" -> {
                val address = call.argument<String>("address")
                if (address.isNullOrBlank()) {
                    result.error("bluetooth", "Alamat printer kosong", null)
                } else {
                    async(result) {
                        BluetoothPrinter.connectAndClose(activity, address)
                        true
                    }
                }
            }
            "send" -> {
                val address = call.argument<String>("address")
                val bytes = call.argument<ByteArray>("bytes")
                if (address.isNullOrBlank() || bytes == null) {
                    result.error("bluetooth", "Data cetak kosong", null)
                } else {
                    async(result) {
                        BluetoothPrinter.send(activity, address) { stream ->
                            BluetoothPrinter.write(stream, bytes)
                        }
                        true
                    }
                }
            }
            "loadPrinter" -> {
                val prefs = prefs()
                val address = prefs.getString("printerAddress", "").orEmpty()
                if (address.isBlank()) {
                    result.success(null)
                } else {
                    result.success(
                        mapOf(
                            "name" to prefs.getString("printerName", "").orEmpty(),
                            "address" to address,
                        )
                    )
                }
            }
            "savePrinter" -> {
                val name = call.argument<String>("name").orEmpty()
                val address = call.argument<String>("address").orEmpty()
                prefs().edit()
                    .putString("printerName", name)
                    .putString("printerAddress", address)
                    .apply()
                result.success(true)
            }
            else -> result.notImplemented()
        }
    }

    fun onRequestPermissionsResult(requestCode: Int, grantResults: IntArray) {
        if (requestCode != REQUEST_BLUETOOTH) return
        val granted = grantResults.isNotEmpty() &&
            grantResults[0] == PackageManager.PERMISSION_GRANTED
        permissionResult?.success(granted)
        permissionResult = null
    }

    private fun requestPermission(result: MethodChannel.Result) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S ||
            activity.checkSelfPermission(Manifest.permission.BLUETOOTH_CONNECT) ==
            PackageManager.PERMISSION_GRANTED
        ) {
            result.success(true)
            return
        }
        permissionResult?.success(false)
        permissionResult = result
        activity.requestPermissions(
            arrayOf(Manifest.permission.BLUETOOTH_CONNECT),
            REQUEST_BLUETOOTH,
        )
    }

    private fun async(result: MethodChannel.Result, block: () -> Any?) {
        Thread {
            try {
                val value = block()
                main.post { result.success(value) }
            } catch (error: Throwable) {
                main.post {
                    result.error(
                        "bluetooth",
                        error.message ?: "Gagal Bluetooth",
                        null,
                    )
                }
            }
        }.start()
    }

    private fun prefs() = activity.getSharedPreferences("labelprint", Context.MODE_PRIVATE)

    companion object {
        private const val REQUEST_BLUETOOTH = 4201
    }
}
