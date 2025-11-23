package com.humanness.sampletasks.data

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class TaskType {
    TEXT_READING,
    IMAGE_DESCRIPTION,
    PHOTO_CAPTURE
}

@Entity(tableName = "tasks")
data class TaskEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val taskType: TaskType,
    val text: String?,           // passage or description text
    val imageUrl: String?,       // remote image
    val imagePath: String?,      // captured photo path
    val audioPath: String?,      // local audio path (simulated)
    val durationSec: Int,
    val timestamp: Long          // epoch millis
)
