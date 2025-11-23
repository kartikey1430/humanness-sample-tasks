package com.humanness.sampletasks

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.humanness.sampletasks.ui.MainViewModel
import com.humanness.sampletasks.ui.NavDestination
import com.humanness.sampletasks.ui.TaskHistoryState
import com.humanness.sampletasks.ui.screens.ImageDescriptionTaskScreen
import com.humanness.sampletasks.ui.screens.NoiseTestScreen
import com.humanness.sampletasks.ui.screens.PhotoCaptureTaskScreen
import com.humanness.sampletasks.ui.screens.StartScreen
import com.humanness.sampletasks.ui.screens.TaskHistoryScreen
import com.humanness.sampletasks.ui.screens.TaskSelectionScreen
import com.humanness.sampletasks.ui.screens.TextReadingTaskScreen
import com.humanness.sampletasks.ui.theme.HumannessSampleTasksTheme   // 🔴 see note below

class MainActivity : ComponentActivity() {

    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            // ⬇️ If this gives red error, change the name to your app's theme (see note below)
            HumannessSampleTasksTheme {
                val dest by viewModel.currentDestination.collectAsState()
                val noiseState by viewModel.noiseState.collectAsState()
                val recordingState by viewModel.recordingState.collectAsState()
                val historyState by viewModel.historyState.collectAsState(initial = TaskHistoryState())

                when (dest) {
                    NavDestination.Start -> StartScreen(
                        onStart = { viewModel.navigate(NavDestination.NoiseTest) }
                    )

                    NavDestination.NoiseTest -> NoiseTestScreen(
                        state = noiseState,
                        onStartTest = { viewModel.startNoiseTest() }
                    )

                    NavDestination.TaskSelection -> TaskSelectionScreen(
                        onTextReading = { viewModel.navigate(NavDestination.TextReading) },
                        onImageDescription = { viewModel.navigate(NavDestination.ImageDescription) },
                        onPhotoCapture = { viewModel.navigate(NavDestination.PhotoCapture) },
                        onHistory = { viewModel.navigate(NavDestination.TaskHistory) }
                    )

                    NavDestination.TextReading -> TextReadingTaskScreen(
                        passage = SAMPLE_PASSAGE,
                        recordingState = recordingState,
                        onPressStart = { viewModel.startRecording() },
                        onPressEnd = { viewModel.stopRecording() },
                        onSubmit = { viewModel.submitTextReadingTask(SAMPLE_PASSAGE) },
                        onBack = { viewModel.navigate(NavDestination.TaskSelection) }
                    )

                    NavDestination.ImageDescription -> ImageDescriptionTaskScreen(
                        imageUrl = SAMPLE_IMAGE_URL,
                        recordingState = recordingState,
                        onPressStart = { viewModel.startRecording() },
                        onPressEnd = { viewModel.stopRecording() },
                        onSubmit = { viewModel.submitImageDescriptionTask(SAMPLE_IMAGE_URL) },
                        onBack = { viewModel.navigate(NavDestination.TaskSelection) }
                    )

                    NavDestination.PhotoCapture -> PhotoCaptureTaskScreen(
                        recordingState = recordingState,
                        onPressStart = { viewModel.startRecording() },
                        onPressEnd = { viewModel.stopRecording() },
                        onSubmit = { path, desc -> viewModel.submitPhotoTask(path, desc) },
                        onBack = { viewModel.navigate(NavDestination.TaskSelection) }
                    )

                    NavDestination.TaskHistory -> TaskHistoryScreen(
                        state = historyState,
                        onBack = { viewModel.navigate(NavDestination.TaskSelection) }
                    )
                }
            }
        }
    }

    companion object {
        private const val SAMPLE_PASSAGE =
            "Lorem ipsum dolor sit amet consectetur. Ultrices viverra aliquet egestas neque amet. Pulvinar tellus diam enim nibh est habitant habitasse nec. Sagittis tortor venenatis orci urna."

        private const val SAMPLE_IMAGE_URL =
            "https://cdn.dummyjson.com/product-images/14/2.jpg"
    }
}
