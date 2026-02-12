package com.todoapp.feature.tasks.data.repository

import com.todoapp.core.common.Result
import com.todoapp.core.network.NetworkSimulator
import com.todoapp.feature.tasks.data.local.TaskDao
import com.todoapp.feature.tasks.data.mapper.toDomain
import com.todoapp.feature.tasks.data.mapper.toEntity
import com.todoapp.feature.tasks.domain.model.Task
import com.todoapp.feature.tasks.domain.repository.TasksRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Implementation of TasksRepository.
 * Handles data operations using Room and network simulation.
 */
@Singleton
class TasksRepositoryImpl @Inject constructor(
    private val taskDao: TaskDao,
    private val networkSimulator: NetworkSimulator
) : TasksRepository {

    override fun getTasks(): Flow<List<Task>> {
        return taskDao.getAllTasks().map { entities ->
            entities.toDomain()
        }
    }

    override suspend fun getTaskById(id: String): Task? {
        return taskDao.getTaskById(id)?.toDomain()
    }

    override suspend fun addTask(title: String, description: String): Result<Task> {
        return networkSimulator.simulateNetworkCall {
            val task = Task(
                id = UUID.randomUUID().toString(),
                title = title,
                description = description,
                isCompleted = false,
                createdAt = System.currentTimeMillis()
            )
            
            taskDao.insertTask(task.toEntity())
            task
        }
    }

    override suspend fun toggleTaskCompletion(id: String): Result<Unit> {
        return try {
            val task = taskDao.getTaskById(id)?.toDomain()
                ?: return Result.Error(Exception("Task not found"))
            
            val updatedTask = task.copy(isCompleted = !task.isCompleted)
            taskDao.updateTask(updatedTask.toEntity())
            
            Result.Success(Unit)
        } catch (e: Exception) {
            Result.Error(e)
        }
    }

    override suspend fun deleteTask(id: String): Result<Unit> {
        return try {
            taskDao.deleteTask(id)
            Result.Success(Unit)
        } catch (e: Exception) {
            Result.Error(e)
        }
    }
}
