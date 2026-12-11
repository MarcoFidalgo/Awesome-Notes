package com.marcofidalgo.notes.viewmodel

import androidx.lifecycle.SavedStateHandle
import com.marcofidalgo.network.data.remote.dto.NoteResponse
import com.marcofidalgo.network.data.remote.util.NetworkResult
import com.marcofidalgo.network.data.repository.NoteRepository
import com.marcofidalgo.notes.domain.location.LocationTracker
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
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class NoteDetailViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private val noteRepository: NoteRepository = mockk()
    private val locationTracker: LocationTracker = mockk(relaxed = true)

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `title change updates ui state`() = runTest {
        // Arrange
        val savedStateHandle = SavedStateHandle()
        val viewModel = NoteDetailViewModel("user-123", null, locationTracker, noteRepository, savedStateHandle)

        // Act
        viewModel.onTitleChanged("My New Note")

        // Assert
        assertEquals("My New Note", viewModel.uiState.value.title)
    }

    @Test
    fun `saveNote with blank title sets save error`() = runTest {
        // Arrange
        val savedStateHandle = SavedStateHandle()
        val viewModel = NoteDetailViewModel("user-123", null, locationTracker, noteRepository, savedStateHandle)

        // Act
        viewModel.onTitleChanged("")
        viewModel.saveNote()

        // Assert
        assertTrue(viewModel.uiState.value.saveError != null)
    }

    @Test
    fun `saveNote with valid title succeeds`() = runTest {
        // Arrange
        val savedStateHandle = SavedStateHandle()
        val viewModel = NoteDetailViewModel("user-123", null, locationTracker, noteRepository, savedStateHandle)
        val createdNote = NoteResponse(
            id = "new-note-1",
            title = "Valid Title",
            content = "Valid Content",
            createdAt = "2025-02-17T12:00:00Z",
            updatedAt = "2025-02-17T12:00:00Z"
        )
        coEvery { noteRepository.createNote(userId = "user-123", title = "Valid Title", content = "Valid Content", latitude = any(), longitude = any()) } returns NetworkResult.Success(createdNote)

        // Act
        viewModel.onTitleChanged("Valid Title")
        viewModel.onContentChanged("Valid Content")
        viewModel.saveNote()
        testDispatcher.scheduler.advanceUntilIdle()

        // Assert
        assertFalse(viewModel.uiState.value.isSaving)
        assertEquals("", viewModel.uiState.value.title)
        assertEquals("", viewModel.uiState.value.content)
        assertFalse(viewModel.uiState.value.useCurrentLocation)
        assertEquals(null, savedStateHandle.get<String>("title"))
    }

    @Test
    fun `onLocationToggled with permission fetches location and updates ui state`() = runTest {
        // Arrange
        val savedStateHandle = SavedStateHandle()
        coEvery { locationTracker.getCurrentLocation() } returns Pair(38.7167, -9.1333)
        val viewModel = NoteDetailViewModel("user-123", null, locationTracker, noteRepository, savedStateHandle)

        // Act
        viewModel.onLocationToggled(enabled = true, hasPermission = true)
        testDispatcher.scheduler.advanceUntilIdle()

        // Assert
        assertTrue(viewModel.uiState.value.useCurrentLocation)
        assertEquals(38.7167, viewModel.uiState.value.latitude)
        assertEquals(-9.1333, viewModel.uiState.value.longitude)
    }

    @Test
    fun `onLocationToggled disabled clears location in ui state`() = runTest {
        // Arrange
        val savedStateHandle = SavedStateHandle()
        val viewModel = NoteDetailViewModel("user-123", null, locationTracker, noteRepository, savedStateHandle)

        // Act
        viewModel.onLocationToggled(enabled = false, hasPermission = false)

        // Assert
        assertFalse(viewModel.uiState.value.useCurrentLocation)
        assertEquals(null, viewModel.uiState.value.latitude)
        assertEquals(null, viewModel.uiState.value.longitude)
    }

    @Test
    fun `onPermissionResult granted fetches location and updates ui state`() = runTest {
        // Arrange
        val savedStateHandle = SavedStateHandle()
        coEvery { locationTracker.getCurrentLocation() } returns Pair(38.7167, -9.1333)
        val viewModel = NoteDetailViewModel("user-123", null, locationTracker, noteRepository, savedStateHandle)

        // Act
        viewModel.onPermissionResult(isGranted = true)
        testDispatcher.scheduler.advanceUntilIdle()

        // Assert
        assertTrue(viewModel.uiState.value.useCurrentLocation)
        assertEquals(38.7167, viewModel.uiState.value.latitude)
        assertEquals(-9.1333, viewModel.uiState.value.longitude)
    }

    @Test
    fun `when noteId is provided loadNote fetches note details and updates ui state`() = runTest {
        // Arrange
        val savedStateHandle = SavedStateHandle()
        val existingNote = NoteResponse(
            id = "note-123",
            title = "Saved Note Title",
            content = "Saved Note Content",
            latitude = 38.71,
            longitude = -9.13,
            createdAt = "2025-02-17T12:00:00Z",
            updatedAt = "2025-02-17T12:00:00Z"
        )
        coEvery { noteRepository.getNoteById("note-123", "user-123") } returns NetworkResult.Success(existingNote)

        // Act
        val viewModel = NoteDetailViewModel("user-123", "note-123", locationTracker, noteRepository, savedStateHandle)
        testDispatcher.scheduler.advanceUntilIdle()

        // Assert
        assertTrue(viewModel.isEditing)
        assertFalse(viewModel.uiState.value.isLoading)
        assertEquals("Saved Note Title", viewModel.uiState.value.title)
        assertEquals("Saved Note Content", viewModel.uiState.value.content)
        assertTrue(viewModel.uiState.value.useCurrentLocation)
        assertEquals(38.71, viewModel.uiState.value.latitude)
        assertEquals(-9.13, viewModel.uiState.value.longitude)
        assertEquals("Saved Note Title", savedStateHandle.get<String>("title"))
    }

    @Test
    fun `when noteId is provided and loadNote fails, loadError is set in ui state`() = runTest {
        // Arrange
        val savedStateHandle = SavedStateHandle()
        coEvery { noteRepository.getNoteById("note-123", "user-123") } returns NetworkResult.Error(404, "Not Found")

        // Act
        val viewModel = NoteDetailViewModel("user-123", "note-123", locationTracker, noteRepository, savedStateHandle)
        testDispatcher.scheduler.advanceUntilIdle()

        // Assert
        assertFalse(viewModel.uiState.value.isLoading)
        assertTrue(viewModel.uiState.value.loadError != null)
    }

    @Test
    fun `saveNote with existing noteId updates note`() = runTest {
        // Arrange
        val savedStateHandle = SavedStateHandle()
        val existingNote = NoteResponse(
            id = "note-123",
            title = "Old Title",
            content = "Old Content",
            createdAt = "2025-02-17T12:00:00Z",
            updatedAt = "2025-02-17T12:00:00Z"
        )
        coEvery { noteRepository.getNoteById("note-123", "user-123") } returns NetworkResult.Success(existingNote)

        val updatedNote = existingNote.copy(title = "Updated Title", content = "Updated Content")
        coEvery { noteRepository.updateNote(id = "note-123", userId = "user-123", title = "Updated Title", content = "Updated Content", latitude = any(), longitude = any()) } returns NetworkResult.Success(updatedNote)

        val viewModel = NoteDetailViewModel("user-123", "note-123", locationTracker, noteRepository, savedStateHandle)
        testDispatcher.scheduler.advanceUntilIdle()

        // Act
        viewModel.onTitleChanged("Updated Title")
        viewModel.onContentChanged("Updated Content")
        viewModel.saveNote()
        testDispatcher.scheduler.advanceUntilIdle()

        // Assert
        assertFalse(viewModel.uiState.value.isSaving)
        assertEquals("", viewModel.uiState.value.title)
        assertEquals("", viewModel.uiState.value.content)
    }

    @Test
    fun `re-calling loadNote after save reloads updated note data`() = runTest {
        // Arrange
        val savedStateHandle = SavedStateHandle()
        val initialNote = NoteResponse(
            id = "note-123",
            title = "Initial Title",
            content = "Initial Content",
            createdAt = "2025-02-17T12:00:00Z",
            updatedAt = "2025-02-17T12:00:00Z"
        )
        val updatedNote = initialNote.copy(title = "Updated Title", content = "Updated Content")

        coEvery { noteRepository.getNoteById("note-123", "user-123") } returns NetworkResult.Success(initialNote) andThen NetworkResult.Success(updatedNote)
        coEvery { noteRepository.updateNote(id = "note-123", userId = "user-123", title = "Updated Title", content = "Updated Content", latitude = any(), longitude = any()) } returns NetworkResult.Success(updatedNote)

        val viewModel = NoteDetailViewModel("user-123", "note-123", locationTracker, noteRepository, savedStateHandle)
        testDispatcher.scheduler.advanceUntilIdle()

        // 1. Edit and save note first time
        viewModel.onTitleChanged("Updated Title")
        viewModel.onContentChanged("Updated Content")
        viewModel.saveNote()
        testDispatcher.scheduler.advanceUntilIdle()

        // 2. Simulate re-entering the screen for the second time (Approach 1: fresh ViewModel instance)
        val secondSavedStateHandle = SavedStateHandle()
        val secondViewModel = NoteDetailViewModel("user-123", "note-123", locationTracker, noteRepository, secondSavedStateHandle)
        testDispatcher.scheduler.advanceUntilIdle()

        // Assert: Note details are loaded properly on the second time
        assertEquals("Updated Title", secondViewModel.uiState.value.title)
        assertEquals("Updated Content", secondViewModel.uiState.value.content)
    }
}
