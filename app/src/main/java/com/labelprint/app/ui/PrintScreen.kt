package com.labelprint.app.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.labelprint.app.AppViewModel
import com.labelprint.app.PrintState
import com.labelprint.app.R
import com.labelprint.app.printer.Tspl

@Composable
fun PrintScreen(model: AppViewModel) {
    val settings = model.settings
    val job = Tspl.printable(model.labels)
    val state = model.printState

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(stringResource(R.string.print_summary_labels, job.size))
        Text(stringResource(R.string.print_summary_copies, job.sumOf { it.copies }))
        Text(stringResource(R.string.print_summary_size, settings.labelWidthMm, settings.labelHeightMm))
        Text(stringResource(R.string.print_summary_gap, settings.gapMm))
        Text(stringResource(R.string.print_summary_density, settings.density))
        Text(stringResource(R.string.print_summary_speed, settings.speed))
        Text(stringResource(R.string.print_summary_cut, cutModeLabel(settings.cutMode)))
        Text(
            stringResource(
                R.string.print_summary_printer,
                settings.printerName.ifBlank { stringResource(R.string.printer_none) },
            )
        )

        when (state) {
            PrintState.Idle -> Unit
            PrintState.Sending -> {
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                Text(stringResource(R.string.print_sending))
            }

            is PrintState.Success -> Text(stringResource(R.string.print_success, state.copies))
            is PrintState.Failed -> Text(
                text = stringResource(R.string.print_failed, state.message),
                color = MaterialTheme.colorScheme.error,
            )
        }

        Button(
            onClick = model::print,
            enabled = state !is PrintState.Sending,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp),
        ) {
            Text(stringResource(R.string.action_print_again))
        }
    }
}
