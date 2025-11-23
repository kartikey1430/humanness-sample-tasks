package com.humanness.sampletasks.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import coil.compose.rememberAsyncImagePainter
import com.humanness.sampletasks.ui.RecordingState
import com.humanness.sampletasks.ui.components.HoldToRecordButton

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ImageDescriptionTaskScreen(
    imageUrl: String,
    recordingState: RecordingState,
    onPressStart: () -> Unit,
    onPressEnd: () -> Unit,
    onSubmit: () -> Unit,
    onBack: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Recording Tasks") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.Filled.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
        ) {
            Text(
                text = "Describe what you see in the image in your native language.",
                style = MaterialTheme.typography.titleMedium
            )

            Spacer(Modifier.height(16.dp))

            Image(
                painter = rememberAsyncImagePainter(model = imageUrl),
                contentDescription = "Task image",
                modifier = Modifier
                    .fillMaxWidth()
                    .height(220.dp),
                contentScale = ContentScale.Crop
            )

            Spacer(Modifier.height(24.dp))

            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                HoldToRecordButton(
                    isRecording = recordingState.isRecording,
                    onPressStart = onPressStart,
                    onPressEnd = onPressEnd
                )
            }

            Spacer(Modifier.height(12.dp))

            if (recordingState.audioPath != null && recordingState.error == null) {
                Text(
                    text = "Recorded duration: ${recordingState.recordedDurationSec} sec",
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            recordingState.error?.let {
                Spacer(Modifier.height(8.dp))
                Text(text = it, color = MaterialTheme.colorScheme.error)
            }

            Spacer(Modifier.height(24.dp))

            Button(
                onClick = onSubmit,
                enabled = recordingState.audioPath != null && recordingState.error == null,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Submit")
            }
        }
    }
}
