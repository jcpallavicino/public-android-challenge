package com.todoapp.feature.tasks.domain.model

/**
 * Domain model representing a Task.
 * This is the core business object used across all layers.
 */
data class Task(
    val id: String,
    val title: String,
    val description: String,
    val isCompleted: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)
