package com.marcofidalgo.notes.viewmodel

import com.marcofidalgo.designsystem.UiState
import com.marcofidalgo.network.data.remote.dto.NoteResponse
import com.marcofidalgo.network.data.remote.util.NetworkResult
import com.marcofidalgo.network.data.repository.NoteRepository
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
class NotesListViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private val noteRepository: NoteRepository = mockk()

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `loadNotes success sets success state with notes`() = runTest {
        // Arrange
        val notes = listOf(
            NoteResponse(
                id = "note-1",
                title = "Note 1",
                content = "Content 1",
                createdAt = "2025-02-17T12:00:00Z",
                updatedAt = "2025-02-17T12:00:00Z"
            )
        )
        coEvery { noteRepository.getNotes("user-123") } returns NetworkResult.Success(notes)

        // Act
        val viewModel = NotesListViewModel("user-123", noteRepository)
        testDispatcher.scheduler.advanceUntilIdle()

        // Assert
        assertTrue(viewModel.uiState.value is UiState.Success)
        assertEquals(1, (viewModel.uiState.value as UiState.Success).data.size)
    }

    @Test
    fun `loadNotes empty sets empty state`() = runTest {
        // Arrange
        coEvery { noteRepository.getNotes("user-123") } returns NetworkResult.Success(emptyList())

        // Act
        val viewModel = NotesListViewModel("user-123", noteRepository)
        testDispatcher.scheduler.advanceUntilIdle()

        // Assert
        assertTrue(viewModel.uiState.value is UiState.Empty)
    }

    @Test
    fun `loadNotes error sets error state`() = runTest {
        // Arrange
        coEvery { noteRepository.getNotes("user-123") } returns NetworkResult.Error(500, "Error")

        // Act
        val viewModel = NotesListViewModel("user-123", noteRepository)
        testDispatcher.scheduler.advanceUntilIdle()

        // Assert
        assertTrue(viewModel.uiState.value is UiState.Error)
    }

    @Test
    fun `onRequestDeleteNote sets noteToDelete`() = runTest {
        // Arrange
        coEvery { noteRepository.getNotes("user-123") } returns NetworkResult.Success(emptyList())
        val viewModel = NotesListViewModel("user-123", noteRepository)
        val note = NoteResponse(id = "note-1", title = "Test", content = "Test", createdAt = "", updatedAt = "")

        // Act
        viewModel.onRequestDeleteNote(note)

        // Assert
        assertEquals(note, viewModel.noteToDelete.value)
    }

    @Test
    fun `confirmDeleteNote success deletes note and reloads`() = runTest {
        // Arrange
        coEvery { noteRepository.getNotes("user-123") } returns NetworkResult.Success(emptyList())
        coEvery { noteRepository.deleteNote("note-1", "user-123") } returns NetworkResult.Success(Unit)
        val viewModel = NotesListViewModel("user-123", noteRepository)
        val note = NoteResponse(id = "note-1", title = "Test", content = "Test", createdAt = "", updatedAt = "")

        // Act
        viewModel.onRequestDeleteNote(note)
        viewModel.confirmDeleteNote()
        testDispatcher.scheduler.advanceUntilIdle()

        // Assert
        assertEquals(null, viewModel.noteToDelete.value)
        assertEquals(false, viewModel.isDeleting.value)
    }
}
