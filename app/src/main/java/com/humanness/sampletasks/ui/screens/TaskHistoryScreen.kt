package com.humanness.sampletasks.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.humanness.sampletasks.data.TaskEntity
import com.humanness.sampletasks.data.TaskType
import com.humanness.sampletasks.ui.TaskHistoryState
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TaskHistoryScreen(
    state: TaskHistoryState,
    onBack: () -> Unit
) {
    val formatter = remember {
        SimpleDateFormat("dd MMM, yyyy | HH:mm", Locale.getDefault())
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Task History") },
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
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                SummaryCard(
                    title = "Total Tasks",
                    value = state.tasks.size.toString(),
                    modifier = Modifier.weight(1f)
                )
                Spacer(Modifier.width(8.dp))
                SummaryCard(
                    title = "Duration Recorded",
                    value = formatDuration(state.totalDurationSec),
                    modifier = Modifier.weight(1f)
                )
            }

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp)
            ) {
                items(state.tasks) { task ->
                    TaskHistoryItem(task = task, formatter = formatter)
                    Spacer(Modifier.height(8.dp))
                }
            }
        }
    }
}

@Composable
private fun SummaryCard(
    title: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        elevation = CardDefaults.cardElevation(4.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(title, style = MaterialTheme.typography.labelMedium)
            Spacer(Modifier.height(4.dp))
            Text(value, style = MaterialTheme.typography.titleLarge)
        }
    }
}

@Composable
private fun TaskHistoryItem(
    task: TaskEntity,
    formatter: SimpleDateFormat
) {
    Card(
        elevation = CardDefaults.cardElevation(2.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text("Task - ${task.id}", style = MaterialTheme.typography.labelMedium)
            Text(task.taskType.prettyName(), style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(4.dp))
            Text(
                "${task.durationSec} sec  |  ${formatter.format(Date(task.timestamp))}",
                style = MaterialTheme.typography.bodySmall
            )
            task.text?.let {
                Spacer(Modifier.height(4.dp))
                Text(it.take(60) + if (it.length > 60) "..." else "")
            }
        }
    }
}

private fun TaskType.prettyName() = when (this) {
    TaskType.TEXT_READING -> "Text Reading"
    TaskType.IMAGE_DESCRIPTION -> "Image Description"
    TaskType.PHOTO_CAPTURE -> "Photo Capture"
}

private fun formatDuration(sec: Int): String {
    val minutes = sec / 60
    val seconds = sec % 60
    return if (minutes > 0) "${minutes}m ${seconds}s" else "${seconds}s"
}
