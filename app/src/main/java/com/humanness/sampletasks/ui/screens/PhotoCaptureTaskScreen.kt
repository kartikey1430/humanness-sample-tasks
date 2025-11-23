package com.humanness.sampletasks.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import com.humanness.sampletasks.ui.RecordingState
import com.humanness.sampletasks.ui.components.HoldToRecordButton

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PhotoCaptureTaskScreen(
    recordingState: RecordingState,
    onPressStart: () -> Unit,
    onPressEnd: () -> Unit,
    onSubmit: (photoPath: String, description: String?) -> Unit,
    onBack: () -> Unit
) {
    var photoCapturedState = remember { mutableStateOf(false) }
    var descriptionState = remember { mutableStateOf(TextFieldValue("")) }

    val fakePhotoPath = "/local/path/photo.jpg"

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Photo Capture Task") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.Default.ArrowBack,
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
                text = "Capture an image and describe it in your language.",
                style = MaterialTheme.typography.titleMedium
            )
            Spacer(Modifier.height(16.dp))

            // Fake captured image preview box
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp)
                    .background(Color(0xFFE0E0E0)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = if (photoCapturedState.value) "Captured Photo Preview"
                    else "No photo captured yet"
                )
            }

            Spacer(Modifier.height(12.dp))

            OutlinedButton(
                onClick = { photoCapturedState.value = true },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(if (photoCapturedState.value) "Retake Photo" else "Capture Image")
            }

            Spacer(Modifier.height(16.dp))

            OutlinedTextField(
                value = descriptionState.value,
                onValueChange = { descriptionState.value = it },
                label = { Text("Describe the photo in your language") },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(16.dp))

            Text(
                text = "Optional audio description:",
                style = MaterialTheme.typography.labelLarge
            )
            Spacer(Modifier.height(8.dp))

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

            recordingState.error?.let {
                Text(text = it, color = MaterialTheme.colorScheme.error)
                Spacer(Modifier.height(8.dp))
            }

            Spacer(Modifier.height(12.dp))

            Button(
                onClick = {
                    if (photoCapturedState.value) {
                        val desc = descriptionState.value.text.ifBlank { null }
                        onSubmit(fakePhotoPath, desc)
                    }
                },
                enabled = photoCapturedState.value,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Submit")
            }
        }
    }
}
