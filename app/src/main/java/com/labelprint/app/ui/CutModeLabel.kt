package com.labelprint.app.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.labelprint.app.R
import com.labelprint.app.data.CutMode

@Composable
fun cutModeLabel(mode: CutMode): String = stringResource(
    when (mode) {
        CutMode.PerLabel -> R.string.settings_cut_per_label
        CutMode.PerBatch -> R.string.settings_cut_per_batch
        CutMode.Off -> R.string.settings_cut_off
    }
)
