package com.todoapp.feature.tasks.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Room entity representing a task in the database.
 * This is separate from the domain model to keep database concerns isolated.
 */
@Entity(tableName = "tasks")
data class TaskEntity(
    @PrimaryKey
    val id: String,
    val title: String,
    val description: String,
    val isCompleted: Boolean,
    val createdAt: Long
)
