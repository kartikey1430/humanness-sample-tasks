package com.humanness.sampletasks.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.humanness.sampletasks.data.TaskDatabase
import com.humanness.sampletasks.data.TaskEntity
import com.humanness.sampletasks.data.TaskType
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.Instant

// -----------------------------
// NOISE TEST STATE
// -----------------------------
data class NoiseTestState(
    val isTesting: Boolean = false,
    val currentDb: Int = 0,
    val resultText: String? = null
)

// -----------------------------
// RECORDING STATE (SIMULATED)
// -----------------------------
data class RecordingState(
    val isRecording: Boolean = false,
    val recordedDurationSec: Int = 0,
    val error: String? = null,
    val audioPath: String? = null
)

// -----------------------------
// TASK HISTORY STATE
// -----------------------------
data class TaskHistoryState(
    val tasks: List<TaskEntity> = emptyList(),
    val totalDurationSec: Int = 0
)

// -----------------------------
// MAIN VIEWMODEL
// -----------------------------
class MainViewModel(app: Application) : AndroidViewModel(app) {

    private val dao = TaskDatabase.get(app).taskDao()

    // Current screen
    val currentDestination = MutableStateFlow<NavDestination>(NavDestination.Start)

    // Screen states
    private val _noiseState = MutableStateFlow(NoiseTestState())
    val noiseState: StateFlow<NoiseTestState> = _noiseState

    private val _recordingState = MutableStateFlow(RecordingState())
    val recordingState: StateFlow<RecordingState> = _recordingState

    // Task history (live loaded from Room DB)
    val historyState: StateFlow<TaskHistoryState> =
        combine(
            dao.getAllTasks(),
            dao.getTotalDuration()
        ) { tasks, totalDur ->
            TaskHistoryState(
                tasks = tasks,
                totalDurationSec = totalDur ?: 0
            )
        }.stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            TaskHistoryState()
        )

    // -----------------------------
    // NAVIGATION MANAGEMENT
    // -----------------------------
    fun navigate(dest: NavDestination) {
        currentDestination.value = dest

        if (dest == NavDestination.NoiseTest)
            _noiseState.value = NoiseTestState()

        if (dest in listOf(
                NavDestination.TextReading,
                NavDestination.ImageDescription,
                NavDestination.PhotoCapture
            )
        ) {
            _recordingState.value = RecordingState()
        }
    }

    // -----------------------------
    // NOISE LEVEL TEST SIMULATION
    // -----------------------------
    fun startNoiseTest() {
        viewModelScope.launch {
            _noiseState.value = NoiseTestState(isTesting = true, currentDb = 0)

            delay(1200)

            // Random simulated DB value
            val db = (25..55).random()

            _noiseState.value = NoiseTestState(
                isTesting = false,
                currentDb = db,
                resultText = if (db < 40) "Good to proceed" else "Please move to a quieter place"
            )

            if (db < 40) {
                delay(700)
                currentDestination.value = NavDestination.TaskSelection
            }
        }
    }

    // -----------------------------
    // SIMULATED RECORDING FUNCTIONS
    // -----------------------------
    fun startRecording() {
        _recordingState.value = RecordingState(isRecording = true, recordedDurationSec = 0)

        viewModelScope.launch {
            while (recordingState.value.isRecording) {
                delay(1000)
                _recordingState.value =
                    recordingState.value.copy(recordedDurationSec = recordingState.value.recordedDurationSec + 1)
            }
        }
    }

    fun stopRecording() {
        val sec = recordingState.value.recordedDurationSec
        var error: String? = null

        if (sec < 10) error = "Recording too short (min 10 sec)"
        else if (sec > 20) error = "Recording too long (max 20 sec)"

        _recordingState.value = recordingState.value.copy(
            isRecording = false,
            error = error,
            audioPath = if (error == null)
                "/local/audio_${Instant.now().toEpochMilli()}.mp3"
            else null
        )
    }

    // -----------------------------
    // SAVE TEXT READING TASK
    // -----------------------------
    fun submitTextReadingTask(text: String) {
        val rec = recordingState.value
        if (rec.error != null || rec.audioPath == null) return

        viewModelScope.launch {
            dao.insertTask(
                TaskEntity(
                    taskType = TaskType.TEXT_READING,
                    text = text,
                    imageUrl = null,
                    imagePath = null,
                    audioPath = rec.audioPath,
                    durationSec = rec.recordedDurationSec,
                    timestamp = Instant.now().toEpochMilli()
                )
            )
            currentDestination.value = NavDestination.TaskSelection
        }
    }

    // -----------------------------
    // SAVE IMAGE DESCRIPTION TASK
    // -----------------------------
    fun submitImageDescriptionTask(imageUrl: String) {
        val rec = recordingState.value
        if (rec.error != null || rec.audioPath == null) return

        viewModelScope.launch {
            dao.insertTask(
                TaskEntity(
                    taskType = TaskType.IMAGE_DESCRIPTION,
                    text = null,
                    imageUrl = imageUrl,
                    imagePath = null,
                    audioPath = rec.audioPath,
                    durationSec = rec.recordedDurationSec,
                    timestamp = Instant.now().toEpochMilli()
                )
            )
            currentDestination.value = NavDestination.TaskSelection
        }
    }

    // -----------------------------
    // SAVE PHOTO CAPTURE TASK
    // -----------------------------
    fun submitPhotoTask(photoPath: String, description: String?) {
        val rec = recordingState.value
        val dur = if (rec.error == null && rec.audioPath != null) rec.recordedDurationSec else 0

        viewModelScope.launch {
            dao.insertTask(
                TaskEntity(
                    taskType = TaskType.PHOTO_CAPTURE,
                    text = description,
                    imageUrl = null,
                    imagePath = photoPath,
                    audioPath = rec.audioPath,
                    durationSec = dur,
                    timestamp = Instant.now().toEpochMilli()
                )
            )
            currentDestination.value = NavDestination.TaskSelection
        }
    }
}
