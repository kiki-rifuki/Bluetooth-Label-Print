package com.labelprint.app.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.labelprint.app.AppViewModel
import com.labelprint.app.R

private enum class Screen(val titleRes: Int) {
    Label(R.string.screen_label),
    Settings(R.string.screen_settings),
    Print(R.string.screen_print),
}

@Composable
fun App(model: AppViewModel) {
    var screenName by rememberSaveable { mutableStateOf(Screen.Label.name) }
    val screen = Screen.valueOf(screenName)

    Scaffold { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
        ) {
            Text(
                text = stringResource(R.string.app_name),
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.padding(start = 16.dp, top = 16.dp, end = 16.dp),
            )
            TabRow(selectedTabIndex = screen.ordinal) {
                Screen.entries.forEach { item ->
                    Tab(
                        selected = item == screen,
                        onClick = { screenName = item.name },
                        text = { Text(stringResource(item.titleRes)) },
                        modifier = Modifier.heightIn(min = 48.dp),
                    )
                }
            }
            when (screen) {
                Screen.Label -> LabelScreen(
                    model = model,
                    onPrint = {
                        screenName = Screen.Print.name
                        model.print()
                    },
                )

                Screen.Settings -> SettingsScreen(model)
                Screen.Print -> PrintScreen(model)
            }
        }
    }
}
