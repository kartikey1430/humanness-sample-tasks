package com.humanness.sampletasks.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.humanness.sampletasks.ui.NoiseTestState
import com.humanness.sampletasks.ui.components.PrimaryButton
import com.humanness.sampletasks.ui.components.ScreenTitle

@Composable
fun NoiseTestScreen(
    state: NoiseTestState,
    onStartTest: () -> Unit
) {
    Scaffold { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            ScreenTitle(
                title = "Test Ambient Noise Level",
                subtitle = "Before you can start the call we will have to check your ambient noise level."
            )

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                NoiseGauge(db = state.currentDb)
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "${state.currentDb} dB",
                    style = MaterialTheme.typography.headlineSmall
                )
                Spacer(Modifier.height(8.dp))

                state.resultText?.let {
                    Text(text = it)
                    Spacer(Modifier.height(8.dp))
                }

                PrimaryButton(
                    text = if (state.isTesting) "Testing..." else "Start Test",
                    enabled = !state.isTesting,
                    onClick = onStartTest
                )
            }
        }
    }
}

@Composable
private fun NoiseGauge(db: Int) {
    val primaryColor = MaterialTheme.colorScheme.primary
    val backgroundColor = primaryColor.copy(alpha = 0.25f)

    Canvas(modifier = Modifier.size(220.dp)) {

        val strokeWidth = 24f
        val radius = size.minDimension / 2f - strokeWidth

        val topLeft = Offset(
            x = (size.width - radius * 2) / 2f,
            y = (size.height - radius * 2) / 2f
        )

        // Background arc (full 180°)
        drawArc(
            color = backgroundColor,
            startAngle = 180f,
            sweepAngle = 180f,
            useCenter = false,
            style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
            size = Size(radius * 2, radius * 2),
            topLeft = topLeft
        )

        // Foreground arc based on dB (0–60 mapped to 0–180°)
        val clampedDb = db.coerceIn(0, 60)
        val sweep = (clampedDb / 60f) * 180f

        drawArc(
            color = primaryColor,
            startAngle = 180f,
            sweepAngle = sweep,
            useCenter = false,
            style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
            size = Size(radius * 2, radius * 2),
            topLeft = topLeft
        )
    }
}
