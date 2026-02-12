package com.todoapp.feature.tasks.data.mapper

import com.todoapp.feature.tasks.data.local.TaskEntity
import com.todoapp.feature.tasks.domain.model.Task

/**
 * Mapper functions to convert between data and domain layers.
 * Keeps layers decoupled and allows for different representations.
 */

fun TaskEntity.toDomain(): Task {
    return Task(
        id = id,
        title = title,
        description = description,
        isCompleted = isCompleted,
        createdAt = createdAt
    )
}

fun Task.toEntity(): TaskEntity {
    return TaskEntity(
        id = id,
        title = title,
        description = description,
        isCompleted = isCompleted,
        createdAt = createdAt
    )
}

fun List<TaskEntity>.toDomain(): List<Task> {
    return map { it.toDomain() }
}
