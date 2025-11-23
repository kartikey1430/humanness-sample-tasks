package com.humanness.sampletasks.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.humanness.sampletasks.ui.RecordingState
import com.humanness.sampletasks.ui.components.HoldToRecordButton

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TextReadingTaskScreen(
    passage: String,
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
                text = "Read the passage aloud in your native language.",
                style = MaterialTheme.typography.titleMedium
            )
            Spacer(Modifier.height(16.dp))

            androidx.compose.material3.Card(
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = passage,
                    modifier = Modifier.padding(16.dp),
                    textAlign = TextAlign.Start
                )
            }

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
                Text("Recorded duration: ${recordingState.recordedDurationSec} sec")
                Spacer(Modifier.height(8.dp))
                LinearProgressIndicator(
                    progress = 0f,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                )
            }

            recordingState.error?.let {
                Spacer(Modifier.height(8.dp))
                Text(text = it, color = MaterialTheme.colorScheme.error)
            }

            Spacer(Modifier.height(16.dp))

            var c1 = remember { mutableStateOf(false) }
            var c2 = remember { mutableStateOf(false) }
            var c3 = remember { mutableStateOf(false) }

            ChecklistItem("This Audio has no background noise", c1.value) { c1.value = it }
            ChecklistItem("Passage has no mistakes in words and reading", c2.value) { c2.value = it }
            ChecklistItem("Beech me koi galti nahi h", c3.value) { c3.value = it }

            Spacer(Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                OutlinedButton(onClick = onPressStart) {
                    Text("Record again")
                }
                Button(
                    onClick = onSubmit,
                    enabled = c1.value && c2.value && c3.value &&
                            recordingState.error == null &&
                            recordingState.audioPath != null
                ) {
                    Text("Submit")
                }
            }
        }
    }
}

@Composable
private fun ChecklistItem(
    label: String,
    checked: Boolean,
    onChange: (Boolean) -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.padding(vertical = 4.dp)
    ) {
        Checkbox(checked = checked, onCheckedChange = onChange)
        Spacer(Modifier.width(8.dp))
        Text(label)
    }
}
