package com.marcofidalgo.auth.viewmodel

import com.marcofidalgo.designsystem.UiState
import com.marcofidalgo.network.data.remote.dto.UserResponse
import com.marcofidalgo.network.data.remote.util.NetworkResult
import com.marcofidalgo.network.data.repository.AuthRepository
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class RegisterViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private val authRepository: AuthRepository = mockk()
    private lateinit var viewModel: RegisterViewModel

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        viewModel = RegisterViewModel(authRepository)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `register with empty field sets error state`() = runTest {
        // Act
        viewModel.register("", "password123", "password123")

        // Assert
        assertTrue(viewModel.uiState.value is UiState.Error)
    }

    @Test
    fun `register with mismatched passwords sets error state`() = runTest {
        // Act
        viewModel.register("marco", "password123", "different123")

        // Assert
        assertTrue(viewModel.uiState.value is UiState.Error)
    }

    @Test
    fun `register with short password sets error state`() = runTest {
        // Act
        viewModel.register("marco", "short", "short")

        // Assert
        assertTrue(viewModel.uiState.value is UiState.Error)
    }

    @Test
    fun `register success sets success state`() = runTest {
        // Arrange
        coEvery { authRepository.register("marco", "password123") } returns NetworkResult.Success(
            UserResponse(id = "user-123", username = "marco", createdAt = "2025-02-17T12:00:00Z")
        )

        // Act
        viewModel.register("marco", "password123", "password123")
        testDispatcher.scheduler.advanceUntilIdle()

        // Assert
        assertTrue(viewModel.uiState.value is UiState.Success)
        assertEquals("user-123", (viewModel.uiState.value as UiState.Success).data.id)
    }
}
