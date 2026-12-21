package com.labelprint.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.labelprint.app.R

@Composable
fun NumberField(
    label: String,
    value: Int,
    range: IntRange,
    onValueChange: (Int) -> Unit,
    onValidityChange: (Boolean) -> Unit = {},
    modifier: Modifier = Modifier,
    keyboardType: KeyboardType = KeyboardType.Number,
    height: Dp = 72.dp,
    shape: Shape = RoundedCornerShape(GroupOuter),
    valueInLabel: Boolean = false,
) {
    var text by rememberSaveable { mutableStateOf(value.toString()) }
    val parsed = text.toIntOrNull()
    val valid = parsed != null && parsed in range
    val interaction = remember { MutableInteractionSource() }
    val focused by interaction.collectIsFocusedAsState()
    val colors = MaterialTheme.colorScheme
    val labelStyle = MaterialTheme.typography.titleMedium

    Column(modifier = modifier.fillMaxWidth()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(height)
                .clip(shape)
                .background(colors.secondaryContainer)
                .then(
                    if (valid) {
                        Modifier
                    } else {
                        Modifier.border(2.dp, colors.error, shape)
                    },
                ),
            contentAlignment = Alignment.Center,
        ) {
            BasicTextField(
                value = text,
                onValueChange = { input ->
                    text = input
                    val parsedInput = input.toIntOrNull()
                    val inputValid = parsedInput != null && parsedInput in range
                    onValidityChange(inputValid)
                    if (inputValid) onValueChange(parsedInput!!)
                },
                textStyle = labelStyle.copy(
                    color = when {
                        !valid -> colors.error
                        focused -> colors.onSecondaryContainer
                        else -> Color.Transparent
                    },
                    textAlign = TextAlign.Center,
                    fontFeatureSettings = "tnum",
                ),
                keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
                singleLine = true,
                cursorBrush = SolidColor(colors.primary),
                interactionSource = interaction,
                modifier = Modifier.fillMaxSize(),
                decorationBox = { inner ->
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center,
                    ) {
                        inner()
                    }
                },
            )
            if (!focused && valid) {
                Text(
                    text = if (valueInLabel) "$label: $value" else label,
                    style = labelStyle,
                    color = colors.onSecondaryContainer,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 8.dp),
                )
            }
        }
        if (!valid) {
            Text(
                text = stringResource(R.string.error_range, range.first, range.last),
                style = MaterialTheme.typography.labelSmall,
                color = colors.error,
                modifier = Modifier.padding(start = 8.dp, top = 4.dp),
            )
        }
    }
}
