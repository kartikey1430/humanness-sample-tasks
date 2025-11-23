package com.humanness.sampletasks.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.humanness.sampletasks.ui.components.ScreenTitle

@Composable
fun TaskSelectionScreen(
    onTextReading: () -> Unit,
    onImageDescription: () -> Unit,
    onPhotoCapture: () -> Unit,
    onHistory: () -> Unit
) {
    Scaffold { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            ScreenTitle(
                title = "Sample Task",
                subtitle = "Choose a task type to practice"
            )

            Spacer(Modifier.height(24.dp))

            TaskOptionCard("Text Reading Task", onTextReading)
            TaskOptionCard("Image Description Task", onImageDescription)
            TaskOptionCard("Photo Capture Task", onPhotoCapture)

            Spacer(Modifier.weight(1f))

            TextButton(
                onClick = onHistory,
                modifier = Modifier.padding(16.dp)
            ) {
                Text("View Task History")
            }
        }
    }
}

@Composable
private fun TaskOptionCard(
    title: String,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 8.dp)
            .clickable(onClick = onClick),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium
            )
        }
    }
}
