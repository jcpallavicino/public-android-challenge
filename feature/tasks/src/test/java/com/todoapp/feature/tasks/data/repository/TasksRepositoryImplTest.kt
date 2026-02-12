package com.todoapp.feature.tasks.data.repository

import app.cash.turbine.test
import com.todoapp.core.common.Result
import com.todoapp.core.network.NetworkSimulator
import com.todoapp.feature.tasks.data.local.TaskDao
import com.todoapp.feature.tasks.data.local.TaskEntity
import com.todoapp.feature.tasks.domain.model.Task
import io.mockk.*
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

class TasksRepositoryImplTest {

    private lateinit var repository: TasksRepositoryImpl
    private lateinit var taskDao: TaskDao
    private lateinit var networkSimulator: NetworkSimulator

    @Before
    fun setup() {
        taskDao = mockk()
        networkSimulator = mockk()
        repository = TasksRepositoryImpl(taskDao, networkSimulator)
    }

    @After
    fun tearDown() {
        clearAllMocks()
    }

    @Test
    fun `getTasks returns mapped domain models`() = runTest {
        // Given
        val entities = listOf(
            TaskEntity("1", "Title 1", "Desc 1", false, 123L),
            TaskEntity("2", "Title 2", "Desc 2", true, 456L)
        )
        every { taskDao.getAllTasks() } returns flowOf(entities)

        // When & Then
        repository.getTasks().test {
            val tasks = awaitItem()
            assertEquals(2, tasks.size)
            assertEquals("1", tasks[0].id)
            assertEquals("Title 1", tasks[0].title)
            assertEquals("2", tasks[1].id)
            assertTrue(tasks[1].isCompleted)
            awaitComplete()
        }
    }

    @Test
    fun `getTaskById returns mapped domain model`() = runTest {
        // Given
        val entity = TaskEntity("1", "Title", "Desc", false, 123L)
        coEvery { taskDao.getTaskById("1") } returns entity

        // When
        val result = repository.getTaskById("1")

        // Then
        assertNotNull(result)
        assertEquals("1", result?.id)
        assertEquals("Title", result?.title)
    }

    @Test
    fun `getTaskById returns null when task not found`() = runTest {
        // Given
        coEvery { taskDao.getTaskById("999") } returns null

        // When
        val result = repository.getTaskById("999")

        // Then
        assertNull(result)
    }

    @Test
    fun `addTask returns Success when network call succeeds`() = runTest {
        // Given
        val title = "New Task"
        val description = "Description"
        coEvery { taskDao.insertTask(any()) } just Runs
        coEvery { 
            networkSimulator.simulateNetworkCall<Task>(any()) 
        } coAnswers {
            val operation = firstArg<suspend () -> Task>()
            Result.Success(operation())
        }

        // When
        val result = repository.addTask(title, description)

        // Then
        assertTrue(result is Result.Success)
        val task = (result as Result.Success).data
        assertEquals(title, task.title)
        assertEquals(description, task.description)
        assertFalse(task.isCompleted)
        
        coVerify { taskDao.insertTask(any()) }
    }

    @Test
    fun `addTask returns Error when network call fails`() = runTest {
        // Given
        val errorMessage = "Network failed"
        coEvery { 
            networkSimulator.simulateNetworkCall<Task>(any()) 
        } returns Result.Error(Exception(errorMessage))

        // When
        val result = repository.addTask("Title", "Desc")

        // Then
        assertTrue(result is Result.Error)
        val error = (result as Result.Error).exception
        assertEquals(errorMessage, error.message)
        
        coVerify(exactly = 0) { taskDao.insertTask(any()) }
    }

    @Test
    fun `toggleTaskCompletion toggles completion status`() = runTest {
        // Given
        val taskId = "1"
        val entity = TaskEntity("1", "Title", "Desc", false, 123L)
        coEvery { taskDao.getTaskById(taskId) } returns entity
        coEvery { taskDao.updateTask(any()) } just Runs

        // When
        val result = repository.toggleTaskCompletion(taskId)

        // Then
        assertTrue(result is Result.Success)
        
        coVerify {
            taskDao.updateTask(match { 
                it.id == taskId && it.isCompleted == true 
            })
        }
    }

    @Test
    fun `toggleTaskCompletion returns Error when task not found`() = runTest {
        // Given
        val taskId = "999"
        coEvery { taskDao.getTaskById(taskId) } returns null

        // When
        val result = repository.toggleTaskCompletion(taskId)

        // Then
        assertTrue(result is Result.Error)
        val error = (result as Result.Error).exception
        assertEquals("Task not found", error.message)
    }

    @Test
    fun `deleteTask deletes task successfully`() = runTest {
        // Given
        val taskId = "1"
        coEvery { taskDao.deleteTask(taskId) } just Runs

        // When
        val result = repository.deleteTask(taskId)

        // Then
        assertTrue(result is Result.Success)
        coVerify { taskDao.deleteTask(taskId) }
    }

    @Test
    fun `deleteTask returns Error when exception occurs`() = runTest {
        // Given
        val taskId = "1"
        val errorMessage = "Delete failed"
        coEvery { taskDao.deleteTask(taskId) } throws Exception(errorMessage)

        // When
        val result = repository.deleteTask(taskId)

        // Then
        assertTrue(result is Result.Error)
        val error = (result as Result.Error).exception
        assertEquals(errorMessage, error.message)
    }
}
