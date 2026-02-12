package com.todoapp.feature.tasks.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.todoapp.core.common.Result
import com.todoapp.feature.tasks.domain.repository.TasksRepository
import com.todoapp.feature.tasks.presentation.state.TasksUiEvent
import com.todoapp.feature.tasks.presentation.state.TasksUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * ViewModel for tasks screen following MVI pattern.
 * Handles state management and business logic by calling Repository directly (no Use Cases).
 */
@HiltViewModel
class TasksViewModel @Inject constructor(
    private val repository: TasksRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(TasksUiState())
    val uiState: StateFlow<TasksUiState> = _uiState.asStateFlow()

    init {
        loadTasks()
    }

    /**
     * Handle UI events from the view
     */
    fun onEvent(event: TasksUiEvent) {
        when (event) {
            is TasksUiEvent.ShowAddDialog -> showAddDialog()
            is TasksUiEvent.HideAddDialog -> hideAddDialog()
            is TasksUiEvent.UpdateTitle -> updateTitle(event.title)
            is TasksUiEvent.UpdateDescription -> updateDescription(event.description)
            is TasksUiEvent.SubmitTask -> submitTask()
            is TasksUiEvent.ToggleTaskCompletion -> toggleTaskCompletion(event.taskId)
            is TasksUiEvent.DeleteTask -> deleteTask(event.taskId)
            is TasksUiEvent.ClearError -> clearError()
            is TasksUiEvent.ClearSuccess -> clearSuccess()
        }
    }

    private fun loadTasks() {
        viewModelScope.launch {
            repository.getTasks()
                .catch { exception ->
                    _uiState.update { it.copy(
                        error = "Failed to load tasks: ${exception.message}",
                        isLoading = false
                    )}
                }
                .collect { tasks ->
                    _uiState.update { it.copy(
                        tasks = tasks,
                        isLoading = false
                    )}
                }
        }
    }

    private fun showAddDialog() {
        _uiState.update { it.copy(
            showAddDialog = true,
            newTaskTitle = "",
            newTaskDescription = "",
            titleError = null
        )}
    }

    private fun hideAddDialog() {
        _uiState.update { it.copy(
            showAddDialog = false,
            newTaskTitle = "",
            newTaskDescription = "",
            titleError = null
        )}
    }

    private fun updateTitle(title: String) {
        val truncated = title.take(50)
        _uiState.update { it.copy(
            newTaskTitle = truncated,
            titleError = when {
                truncated.isBlank() -> "Title cannot be empty"
                truncated.length > 50 -> "Title must be 50 characters or less"
                else -> null
            }
        )}
    }

    private fun updateDescription(description: String) {
        val truncated = description.take(200)
        _uiState.update { it.copy(newTaskDescription = truncated) }
    }

    private fun submitTask() {
        val currentState = _uiState.value
        
        if (!currentState.canSubmit) return
        
        viewModelScope.launch {
            _uiState.update { it.copy(isAddingTask = true, error = null) }
            
            when (val result = repository.addTask(
                title = currentState.newTaskTitle.trim(),
                description = currentState.newTaskDescription.trim()
            )) {
                is Result.Success -> {
                    _uiState.update { it.copy(
                        isAddingTask = false,
                        showAddDialog = false,
                        newTaskTitle = "",
                        newTaskDescription = "",
                        successMessage = "Task added successfully!"
                    )}
                }
                is Result.Error -> {
                    _uiState.update { it.copy(
                        isAddingTask = false,
                        error = "Failed to add task: ${result.exception.message}. Please try again."
                    )}
                }
                is Result.Loading -> { /* Handled by isAddingTask */ }
            }
        }
    }

    private fun toggleTaskCompletion(taskId: String) {
        viewModelScope.launch {
            when (val result = repository.toggleTaskCompletion(taskId)) {
                is Result.Success -> {
                    // State updates automatically through Flow
                }
                is Result.Error -> {
                    _uiState.update { it.copy(
                        error = "Failed to update task: ${result.exception.message}"
                    )}
                }
                is Result.Loading -> { /* No loading state needed for instant operations */ }
            }
        }
    }

    private fun deleteTask(taskId: String) {
        viewModelScope.launch {
            when (val result = repository.deleteTask(taskId)) {
                is Result.Success -> {
                    _uiState.update { it.copy(
                        successMessage = "Task deleted successfully"
                    )}
                }
                is Result.Error -> {
                    _uiState.update { it.copy(
                        error = "Failed to delete task: ${result.exception.message}"
                    )}
                }
                is Result.Loading -> { /* No loading state needed */ }
            }
        }
    }

    private fun clearError() {
        _uiState.update { it.copy(error = null) }
    }

    private fun clearSuccess() {
        _uiState.update { it.copy(successMessage = null) }
    }
}
