package com.todoapp.feature.tasks.domain.repository

import com.todoapp.core.common.Result
import com.todoapp.feature.tasks.domain.model.Task
import kotlinx.coroutines.flow.Flow

/**
 * Repository interface for tasks operations.
 * Defines the contract that data layer must implement.
 */
interface TasksRepository {
    
    /**
     * Get all tasks as a Flow for reactive updates
     */
    fun getTasks(): Flow<List<Task>>
    
    /**
     * Get a single task by ID
     */
    suspend fun getTaskById(id: String): Task?
    
    /**
     * Add a new task with network simulation
     * @return Result wrapping the created task or error
     */
    suspend fun addTask(title: String, description: String): Result<Task>
    
    /**
     * Mark a task as completed or uncompleted
     */
    suspend fun toggleTaskCompletion(id: String): Result<Unit>
    
    /**
     * Delete a task
     */
    suspend fun deleteTask(id: String): Result<Unit>
}
