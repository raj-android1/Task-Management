package com.android.taskmanagement.data

import androidx.room.Entity
import androidx.room.PrimaryKey

// task entity for room database
@Entity(tableName = "tasks")
data class Task(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val description: String
)
