package com.humanness.sampletasks.ui

sealed class NavDestination {
    data object Start : NavDestination()
    data object NoiseTest : NavDestination()
    data object TaskSelection : NavDestination()
    data object TextReading : NavDestination()
    data object ImageDescription : NavDestination()
    data object PhotoCapture : NavDestination()
    data object TaskHistory : NavDestination()
}
