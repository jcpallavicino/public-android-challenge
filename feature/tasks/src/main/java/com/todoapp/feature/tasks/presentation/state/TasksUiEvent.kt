package com.todoapp.feature.tasks.presentation.state

/**
 * UI events for the tasks screen following MVI pattern.
 * Represents all possible user interactions.
 */
sealed class TasksUiEvent {
    data object ShowAddDialog : TasksUiEvent()
    data object HideAddDialog : TasksUiEvent()
    data class UpdateTitle(val title: String) : TasksUiEvent()
    data class UpdateDescription(val description: String) : TasksUiEvent()
    data object SubmitTask : TasksUiEvent()
    data class ToggleTaskCompletion(val taskId: String) : TasksUiEvent()
    data class DeleteTask(val taskId: String) : TasksUiEvent()
    data object ClearError : TasksUiEvent()
    data object ClearSuccess : TasksUiEvent()
}
