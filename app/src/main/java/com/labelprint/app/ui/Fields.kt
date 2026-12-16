package com.labelprint.app.ui

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import com.labelprint.app.R

@Composable
fun NumberField(
    label: String,
    value: Int,
    range: IntRange,
    onValueChange: (Int) -> Unit,
    modifier: Modifier = Modifier,
    keyboardType: KeyboardType = KeyboardType.Number,
) {
    var text by rememberSaveable { mutableStateOf(value.toString()) }
    val parsed = text.toIntOrNull()
    val valid = parsed != null && parsed in range
    val container = MaterialTheme.colorScheme.surfaceContainer
    val colors = TextFieldDefaults.colors(
        focusedContainerColor = container,
        unfocusedContainerColor = container,
        disabledContainerColor = container,
        errorContainerColor = container,
        focusedIndicatorColor = container,
        unfocusedIndicatorColor = container,
        disabledIndicatorColor = container,
        errorIndicatorColor = container,
    )

    TextField(
        value = text,
        onValueChange = { input ->
            text = input
            input.toIntOrNull()?.takeIf { it in range }?.let(onValueChange)
        },
        label = { Text(label) },
        isError = !valid,
        supportingText = if (valid) {
            null
        } else {
            { Text(stringResource(R.string.error_range, range.first, range.last)) }
        },
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        singleLine = true,
        shape = MaterialTheme.shapes.small,
        colors = colors,
        modifier = modifier.fillMaxWidth(),
    )
}
