package com.labelprint.app.ui

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.labelprint.app.AppViewModel
import com.labelprint.app.PrintState
import com.labelprint.app.R

private val OverlayBackground = Color(0xFF0B0B0C)
private val OverlayText = Color(0xFFF2F2F0)
private val OverlayMuted = Color(0xFF8E8E93)
private val OverlayAccent = Color(0xFFFF9F1C)
private val OverlayOnAccent = Color(0xFF1A1100)
private val OverlayBorder = Color(0xFF26262A)
private val OverlaySuccess = Color(0xFF3DDC84)
private val OverlayError = Color(0xFFFF5C5C)

@Composable
fun PrintOverlay(model: AppViewModel, onClose: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(OverlayBackground)
            .windowInsetsPadding(WindowInsets.systemBars)
            .padding(24.dp),
        contentAlignment = Alignment.Center,
    ) {
        when (val state = model.printState) {
            PrintState.Idle -> Unit
            is PrintState.Running -> RunningBlock(done = state.done, total = state.total)
            is PrintState.Success -> SuccessBlock(labels = state.labels, onClose = onClose)
            is PrintState.Failed -> FailedBlock(
                message = state.message,
                onRetry = model::print,
                onClose = onClose,
            )
        }
    }
}

@Composable
private fun RunningBlock(done: Int, total: Int) {
    val motion = rememberMotionEnabled()
    val target = if (total <= 0) 0f else done.toFloat() / total
    val progress by animateFloatAsState(
        targetValue = target,
        animationSpec = if (motion) tween(300) else snap(),
        label = "overlayProgress",
    )
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text(
            text = stringResource(R.string.print_counter, done, total),
            style = Tech.Display,
            color = OverlayText,
            textAlign = TextAlign.Center,
            maxLines = 1,
            softWrap = false,
        )
        LinearProgressIndicator(
            progress = { progress },
            color = OverlayAccent,
            trackColor = OverlayBorder,
            modifier = Modifier
                .width(220.dp)
                .height(3.dp),
        )
        Text(
            text = stringResource(R.string.print_sending),
            style = MaterialTheme.typography.bodyLarge,
            color = OverlayMuted,
        )
    }
}

@Composable
private fun SuccessBlock(labels: Int, onClose: () -> Unit) {
    val motion = rememberMotionEnabled()
    val haptics = LocalHapticFeedback.current
    var appeared by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        appeared = true
        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
    }
    val scale by animateFloatAsState(
        targetValue = if (appeared || !motion) 1f else 0f,
        animationSpec = if (motion) spring(dampingRatio = 0.8f, stiffness = Spring.StiffnessMediumLow) else snap(),
        label = "overlaySuccess",
    )
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Icon(
            imageVector = Icons.Default.CheckCircle,
            contentDescription = null,
            tint = OverlaySuccess,
            modifier = Modifier
                .size(72.dp)
                .graphicsLayer {
                    scaleX = scale
                    scaleY = scale
                },
        )
        Text(
            text = stringResource(R.string.print_done_title),
            style = MaterialTheme.typography.titleLarge,
            color = OverlayText,
        )
        Text(
            text = stringResource(R.string.print_sent, labels),
            style = MaterialTheme.typography.bodyLarge,
            color = OverlayMuted,
            textAlign = TextAlign.Center,
        )
        AccentButton(
            text = stringResource(R.string.action_close),
            onClick = onClose,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Composable
private fun FailedBlock(message: String, onRetry: () -> Unit, onClose: () -> Unit) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Icon(
            imageVector = Icons.Default.Warning,
            contentDescription = null,
            tint = OverlayError,
            modifier = Modifier.size(48.dp),
        )
        Text(
            text = stringResource(R.string.print_failed_title),
            style = MaterialTheme.typography.titleLarge,
            color = OverlayError,
        )
        Text(
            text = message,
            style = MaterialTheme.typography.bodyLarge,
            color = OverlayText,
            textAlign = TextAlign.Center,
        )
        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            AccentButton(
                text = stringResource(R.string.action_retry),
                onClick = onRetry,
                modifier = Modifier.weight(1f),
            )
            GhostButton(
                text = stringResource(R.string.action_close),
                onClick = onClose,
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun AccentButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Button(
        onClick = onClick,
        shape = CircleShape,
        colors = ButtonDefaults.buttonColors(
            containerColor = OverlayAccent,
            contentColor = OverlayOnAccent,
        ),
        contentPadding = PaddingValues(horizontal = 24.dp),
        modifier = modifier.heightIn(min = 52.dp),
    ) {
        Text(text = text, style = MaterialTheme.typography.labelLarge)
    }
}

@Composable
private fun GhostButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    OutlinedButton(
        onClick = onClick,
        shape = CircleShape,
        border = BorderStroke(1.dp, OverlayBorder),
        colors = ButtonDefaults.outlinedButtonColors(contentColor = OverlayText),
        contentPadding = PaddingValues(horizontal = 24.dp),
        modifier = modifier.heightIn(min = 52.dp),
    ) {
        Text(text = text, style = MaterialTheme.typography.labelLarge)
    }
}
