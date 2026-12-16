package com.labelprint.app

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.labelprint.app.data.LabelItem
import com.labelprint.app.data.PrinterOption
import com.labelprint.app.data.PrinterSettings
import com.labelprint.app.data.SettingsStore
import com.labelprint.app.printer.BluetoothPrinter
import com.labelprint.app.printer.Tspl
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

sealed interface PrintState {
    data object Idle : PrintState
    data object Sending : PrintState
    data class Success(val copies: Int) : PrintState
    data class Failed(val message: String) : PrintState
}

class AppViewModel(application: Application) : AndroidViewModel(application) {

    private val store = SettingsStore(application)

    var settings by mutableStateOf(store.load())
        private set

    var printState by mutableStateOf<PrintState>(PrintState.Idle)
        private set

    var pairedPrinters by mutableStateOf<List<PrinterOption>>(emptyList())
        private set

    val labels = mutableStateListOf<LabelItem>()
    private var nextId = 0L

    fun addLabel() {
        labels.add(LabelItem(nextId++, "", 1))
    }

    fun removeLabel(id: Long) {
        labels.removeAll { it.id == id }
    }

    fun updateLabel(id: Long, label: LabelItem) {
        val index = labels.indexOfFirst { it.id == id }
        if (index >= 0) labels[index] = label
    }

    fun updateSettings(value: PrinterSettings) {
        settings = value.validated()
        store.save(settings)
    }

    fun refreshPrinters() {
        pairedPrinters = BluetoothPrinter.pairedPrinters(getApplication())
    }

    fun print() {
        val job = Tspl.printable(labels)
        if (job.isEmpty()) {
            printState = PrintState.Failed(getString(R.string.error_no_labels))
            return
        }
        if (settings.printerAddress.isBlank()) {
            printState = PrintState.Failed(getString(R.string.error_no_printer))
            return
        }
        printState = PrintState.Sending
        viewModelScope.launch {
            val result = runCatching {
                val bytes = Tspl.job(settings, job)
                withContext(Dispatchers.IO) {
                    BluetoothPrinter.send(getApplication(), settings.printerAddress, bytes)
                }
            }
            printState = result.fold(
                onSuccess = { PrintState.Success(job.sumOf { it.copies }) },
                onFailure = { error ->
                    PrintState.Failed(
                        if (error is SecurityException) {
                            getString(R.string.error_bluetooth)
                        } else {
                            error.message ?: getString(R.string.error_bluetooth)
                        }
                    )
                },
            )
        }
    }

    private fun getString(id: Int): String = getApplication<Application>().getString(id)
}
