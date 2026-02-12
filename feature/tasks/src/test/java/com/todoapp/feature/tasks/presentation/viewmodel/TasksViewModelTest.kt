package com.todoapp.feature.tasks.presentation.viewmodel

import app.cash.turbine.test
import com.todoapp.core.common.Result
import com.todoapp.feature.tasks.domain.model.Task
import com.todoapp.feature.tasks.domain.repository.TasksRepository
import com.todoapp.feature.tasks.presentation.state.TasksUiEvent
import io.mockk.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.*
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class TasksViewModelTest {

    private lateinit var viewModel: TasksViewModel
    private lateinit var repository: TasksRepository
    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        repository = mockk()

        // Mock getTasks to return empty list by default
        every { repository.getTasks() } returns flowOf(emptyList())

        viewModel = TasksViewModel(repository)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
        clearAllMocks()
    }

    @Test
    fun `initial state is correct`() = runTest {
        val state = viewModel.uiState.value
        assertEquals(emptyList<Task>(), state.tasks)
        assertFalse(state.isLoading)
        assertFalse(state.isAddingTask)
        assertFalse(state.showAddDialog)
        assertNull(state.error)
    }

    @Test
    fun `loadTasks updates state with tasks from repository`() = runTest {
        // Given
        val mockTasks = listOf(
            Task(id = "1", title = "Task 1", description = "Description 1"),
            Task(id = "2", title = "Task 2", description = "Description 2")
        )
        every { repository.getTasks() } returns flowOf(mockTasks)

        // When
        val newViewModel = TasksViewModel(repository)
        testDispatcher.scheduler.advanceUntilIdle()

        // Then
        newViewModel.uiState.test {
            val state = awaitItem()
            assertEquals(mockTasks, state.tasks)
            assertFalse(state.isLoading)
        }
    }

    @Test
    fun `ShowAddDialog event updates state correctly`() = runTest {
        // When
        viewModel.onEvent(TasksUiEvent.ShowAddDialog)
        testDispatcher.scheduler.advanceUntilIdle()

        // Then
        val state = viewModel.uiState.value
        assertTrue(state.showAddDialog)
        assertEquals("", state.newTaskTitle)
        assertEquals("", state.newTaskDescription)
    }

    @Test
    fun `HideAddDialog event updates state correctly`() = runTest {
        // Given
        viewModel.onEvent(TasksUiEvent.ShowAddDialog)
        testDispatcher.scheduler.advanceUntilIdle()

        // When
        viewModel.onEvent(TasksUiEvent.HideAddDialog)
        testDispatcher.scheduler.advanceUntilIdle()

        // Then
        val state = viewModel.uiState.value
        assertFalse(state.showAddDialog)
    }

    @Test
    fun `UpdateTitle event updates title and validates`() = runTest {
        // When
        viewModel.onEvent(TasksUiEvent.UpdateTitle("Test Title"))
        testDispatcher.scheduler.advanceUntilIdle()

        // Then
        val state = viewModel.uiState.value
        assertEquals("Test Title", state.newTaskTitle)
        assertNull(state.titleError)
    }

    @Test
    fun `UpdateTitle truncates title to 50 characters`() = runTest {
        // Given
        val longTitle = "a".repeat(60)

        // When
        viewModel.onEvent(TasksUiEvent.UpdateTitle(longTitle))
        testDispatcher.scheduler.advanceUntilIdle()

        // Then
        val state = viewModel.uiState.value
        assertEquals(50, state.newTaskTitle.length)
    }

    @Test
    fun `UpdateTitle shows error for empty title`() = runTest {
        // When
        viewModel.onEvent(TasksUiEvent.UpdateTitle(""))
        testDispatcher.scheduler.advanceUntilIdle()

        // Then
        val state = viewModel.uiState.value
        assertNotNull(state.titleError)
    }

    @Test
    fun `UpdateDescription truncates to 200 characters`() = runTest {
        // Given
        val longDescription = "a".repeat(250)

        // When
        viewModel.onEvent(TasksUiEvent.UpdateDescription(longDescription))
        testDispatcher.scheduler.advanceUntilIdle()

        // Then
        val state = viewModel.uiState.value
        assertEquals(200, state.newTaskDescription.length)
    }

    @Test
    fun `SubmitTask calls repository and updates state on success`() = runTest {
        // Given
        val mockTask = Task(id = "1", title = "Test", description = "Desc")
        coEvery { repository.addTask(any(), any()) } returns Result.Success(mockTask)

        viewModel.onEvent(TasksUiEvent.ShowAddDialog)
        viewModel.onEvent(TasksUiEvent.UpdateTitle("Test"))
        viewModel.onEvent(TasksUiEvent.UpdateDescription("Desc"))
        testDispatcher.scheduler.advanceUntilIdle()

        // When
        viewModel.onEvent(TasksUiEvent.SubmitTask)
        testDispatcher.scheduler.advanceUntilIdle()

        // Then
        coVerify { repository.addTask("Test", "Desc") }
        val state = viewModel.uiState.value
        assertFalse(state.isAddingTask)
        assertFalse(state.showAddDialog)
        assertEquals("", state.newTaskTitle)
        assertEquals("", state.newTaskDescription)
        assertNotNull(state.successMessage)
    }

    @Test
    fun `SubmitTask updates state on error`() = runTest {
        // Given
        val errorMessage = "Network error"
        coEvery { repository.addTask(any(), any()) } returns
                Result.Error(Exception(errorMessage))

        viewModel.onEvent(TasksUiEvent.ShowAddDialog)
        viewModel.onEvent(TasksUiEvent.UpdateTitle("Test"))
        testDispatcher.scheduler.advanceUntilIdle()

        // When
        viewModel.onEvent(TasksUiEvent.SubmitTask)
        testDispatcher.scheduler.advanceUntilIdle()

        // Then
        val state = viewModel.uiState.value
        assertFalse(state.isAddingTask)
        assertTrue(state.showAddDialog)
        assertNotNull(state.error)
        assertTrue(state.error!!.contains(errorMessage))
    }

    @Test
    fun `ToggleTaskCompletion calls repository`() = runTest {
        // Given
        val taskId = "1"
        coEvery { repository.toggleTaskCompletion(taskId) } returns Result.Success(Unit)

        // When
        viewModel.onEvent(TasksUiEvent.ToggleTaskCompletion(taskId))
        testDispatcher.scheduler.advanceUntilIdle()

        // Then
        coVerify { repository.toggleTaskCompletion(taskId) }
    }

    @Test
    fun `DeleteTask calls repository and shows success message`() = runTest {
        // Given
        val taskId = "1"
        coEvery { repository.deleteTask(taskId) } returns Result.Success(Unit)

        // When
        viewModel.onEvent(TasksUiEvent.DeleteTask(taskId))
        testDispatcher.scheduler.advanceUntilIdle()

        // Then
        coVerify { repository.deleteTask(taskId) }
        val state = viewModel.uiState.value
        assertNotNull(state.successMessage)
    }

    @Test
    fun `ClearError clears error message`() = runTest {
        // Given - Set an error first
        coEvery { repository.addTask(any(), any()) } returns
                Result.Error(Exception("Test error"))
        viewModel.onEvent(TasksUiEvent.ShowAddDialog)
        viewModel.onEvent(TasksUiEvent.UpdateTitle("Test"))
        viewModel.onEvent(TasksUiEvent.SubmitTask)
        testDispatcher.scheduler.advanceUntilIdle()

        // When
        viewModel.onEvent(TasksUiEvent.ClearError)
        testDispatcher.scheduler.advanceUntilIdle()

        // Then
        val state = viewModel.uiState.value
        assertNull(state.error)
    }

    @Test
    fun `ClearSuccess clears success message`() = runTest {
        // Given - Set a success message first
        val mockTask = Task(id = "1", title = "Test", description = "")
        coEvery { repository.addTask(any(), any()) } returns Result.Success(mockTask)
        viewModel.onEvent(TasksUiEvent.ShowAddDialog)
        viewModel.onEvent(TasksUiEvent.UpdateTitle("Test"))
        viewModel.onEvent(TasksUiEvent.SubmitTask)
        testDispatcher.scheduler.advanceUntilIdle()

        // When
        viewModel.onEvent(TasksUiEvent.ClearSuccess)
        testDispatcher.scheduler.advanceUntilIdle()

        // Then
        val state = viewModel.uiState.value
        assertNull(state.successMessage)
    }
}