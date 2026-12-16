package com.labelprint.app.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import com.labelprint.app.AppViewModel
import com.labelprint.app.PrintState
import com.labelprint.app.R

@Composable
fun PrintScreen(model: AppViewModel) {
    val settings = model.settings
    val state = model.printState
    val pages = model.files.sumOf { it.pageCount }
    val estimate = pages * settings.cellCount

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(stringResource(R.string.print_summary_files, model.files.size, pages))
        Text(stringResource(R.string.print_summary_labels, estimate))
        Text(stringResource(R.string.print_summary_size, settings.labelWidthMm, settings.labelHeightMm))
        Text(stringResource(R.string.print_summary_gap, settings.gapMm))
        Text(stringResource(R.string.print_summary_density, settings.density))
        Text(stringResource(R.string.print_summary_speed, settings.speed))
        Text(
            stringResource(
                R.string.print_summary_printer,
                settings.printerName.ifBlank { stringResource(R.string.printer_none) },
            )
        )

        when (state) {
            PrintState.Idle -> Unit
            is PrintState.Running -> {
                LinearProgressIndicator(
                    progress = {
                        if (state.total <= 0) 1f else state.done.toFloat() / state.total
                    },
                    modifier = Modifier.fillMaxWidth(),
                )
                Text(stringResource(R.string.print_progress, state.done, state.total))
            }

            is PrintState.Success -> Text(stringResource(R.string.print_success, state.labels))
            is PrintState.Failed -> Text(
                text = stringResource(R.string.print_failed, state.message),
                color = MaterialTheme.colorScheme.error,
            )
        }

        if (model.printLog.isNotBlank()) {
            Text(
                text = stringResource(R.string.print_log),
                style = MaterialTheme.typography.titleSmall,
            )
            SelectionContainer {
                Text(
                    text = model.printLog,
                    style = MaterialTheme.typography.bodySmall,
                    fontFamily = FontFamily.Monospace,
                )
            }
        }

        Button(
            onClick = model::print,
            enabled = state !is PrintState.Running,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp),
        ) {
            Text(stringResource(R.string.action_print_again))
        }
    }
}
