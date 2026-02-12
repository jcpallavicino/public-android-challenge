package com.todoapp.feature.tasks.presentation.state

import com.todoapp.feature.tasks.domain.model.Task

/**
 * UI state for the tasks screen following MVI pattern.
 * Represents the complete state of the UI at any given time.
 */
data class TasksUiState(
    val tasks: List<Task> = emptyList(),
    val isLoading: Boolean = false,
    val isAddingTask: Boolean = false,
    val error: String? = null,
    val showAddDialog: Boolean = false,
    val newTaskTitle: String = "",
    val newTaskDescription: String = "",
    val titleError: String? = null,
    val successMessage: String? = null
) {
    val isTitleValid: Boolean
        get() = newTaskTitle.isNotBlank() && newTaskTitle.length <= 50
    
    val isDescriptionValid: Boolean
        get() = newTaskDescription.length <= 200
    
    val canSubmit: Boolean
        get() = isTitleValid && isDescriptionValid && !isAddingTask
}
