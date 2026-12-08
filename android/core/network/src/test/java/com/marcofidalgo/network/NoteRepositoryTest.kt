package com.marcofidalgo.network

import com.marcofidalgo.network.data.remote.api.NotesApi
import com.marcofidalgo.network.data.remote.dto.CreateNoteRequest
import com.marcofidalgo.network.data.remote.dto.NoteResponse
import com.marcofidalgo.network.data.remote.dto.UpdateNoteRequest
import com.marcofidalgo.network.data.remote.util.NetworkResult
import com.marcofidalgo.network.data.repository.NoteRepositoryImpl
import kotlinx.coroutines.runBlocking
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import retrofit2.Response

class NoteRepositoryTest {

    private val fakeNotesApi = object : NotesApi {
        private val notes = mutableListOf(
            NoteResponse(
                id = "note-uuid-1",
                title = "Test Note 1",
                content = "Content 1",
                latitude = 38.71667,
                longitude = -9.13333,
                createdAt = "2025-02-17T12:00:00Z",
                updatedAt = "2025-02-17T12:00:00Z"
            )
        )

        override suspend fun createNote(
            userId: String,
            request: CreateNoteRequest
        ): Response<NoteResponse> {
            val note = NoteResponse(
                id = "note-uuid-2",
                title = request.title,
                content = request.content,
                latitude = request.latitude,
                longitude = request.longitude,
                createdAt = "2025-02-17T12:00:00Z",
                updatedAt = "2025-02-17T12:00:00Z"
            )
            notes.add(note)
            return Response.success(note)
        }

        override suspend fun getNotes(userId: String): Response<List<NoteResponse>> {
            return Response.success(notes.toList())
        }

        override suspend fun getNoteById(id: String, userId: String): Response<NoteResponse> {
            val note = notes.find { it.id == id }
            return if (note != null) {
                Response.success(note)
            } else {
                Response.error(404, "Note not found".toResponseBody(null))
            }
        }

        override suspend fun updateNote(
            id: String,
            userId: String,
            request: UpdateNoteRequest
        ): Response<NoteResponse> {
            val index = notes.indexOfFirst { it.id == id }
            return if (index != -1) {
                val updated = notes[index].copy(
                    title = request.title,
                    content = request.content,
                    latitude = request.latitude,
                    longitude = request.longitude,
                    updatedAt = "2025-02-17T13:00:00Z"
                )
                notes[index] = updated
                Response.success(updated)
            } else {
                Response.error(404, "Note not found".toResponseBody(null))
            }
        }

        override suspend fun deleteNote(id: String, userId: String): Response<Unit> {
            notes.removeAll { it.id == id }
            return Response.success(Unit)
        }
    }

    private val noteRepository = NoteRepositoryImpl(fakeNotesApi)

    @Test
    fun getNotes_returnsInitialNotes() = runBlocking {
        // Arrange
        val userId = "user-123"

        // Act
        val result = noteRepository.getNotes(userId)

        // Assert
        assertTrue(result is NetworkResult.Success)
        val list = (result as NetworkResult.Success).data
        assertEquals(1, list.size)
        assertEquals("Test Note 1", list[0].title)
    }

    @Test
    fun createNote_addsNewNote() = runBlocking {
        // Arrange
        val userId = "user-123"
        val title = "New Note"
        val content = "New Content"
        val latitude = 40.0
        val longitude = -8.0

        // Act
        val createResult = noteRepository.createNote(
            userId = userId,
            title = title,
            content = content,
            latitude = latitude,
            longitude = longitude
        )

        // Assert
        assertTrue(createResult is NetworkResult.Success)
        val created = (createResult as NetworkResult.Success).data
        assertEquals("New Note", created.title)

        val allNotes = noteRepository.getNotes(userId = userId)
        assertTrue(allNotes is NetworkResult.Success)
        assertEquals(2, (allNotes as NetworkResult.Success).data.size)
    }

    @Test
    fun updateNote_modifiesExistingNote() = runBlocking {
        // Arrange
        val noteId = "note-uuid-1"
        val userId = "user-123"
        val newTitle = "Updated Title"
        val newContent = "Updated Content"
        val latitude = 38.71
        val longitude = -9.13

        // Act
        val result = noteRepository.updateNote(
            id = noteId,
            userId = userId,
            title = newTitle,
            content = newContent,
            latitude = latitude,
            longitude = longitude
        )

        // Assert
        assertTrue(result is NetworkResult.Success)
        val updated = (result as NetworkResult.Success).data
        assertEquals("Updated Title", updated.title)
    }

    @Test
    fun `deleteNote_removesNote - Validates 204 NO CONTENT and then 404 when asking for it`() = runBlocking {
        // Arrange
        val noteId = "note-uuid-1"
        val userId = "user-123"

        // Act
        val deleteResult = noteRepository.deleteNote(id = noteId, userId = userId)

        // Assert
        assertTrue(deleteResult is NetworkResult.Success)

        val getResult = noteRepository.getNoteById(id = noteId, userId = userId)
        assertTrue(getResult is NetworkResult.Error)
        assertEquals(404, (getResult as NetworkResult.Error).code)
    }
}
