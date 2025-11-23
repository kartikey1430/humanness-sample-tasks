package com.humanness.sampletasks.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.humanness.sampletasks.ui.components.PrimaryButton
import com.humanness.sampletasks.ui.components.ScreenTitle

@Composable
fun StartScreen(onStart: () -> Unit) {
    Scaffold { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxHeight()
            ) {
                Spacer(Modifier.height(48.dp))

                ScreenTitle(
                    title = "Let's Start with a\nSample Task\nfor practice!",
                    subtitle = "Pehele hum ek sample task karte hain"
                )

                Spacer(Modifier.weight(1f))

                PrimaryButton(
                    text = "Start Sample Task",
                    onClick = onStart
                )

                Spacer(Modifier.height(32.dp))
            }
        }
    }
}
