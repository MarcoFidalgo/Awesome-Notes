package com.marcofidalgo.awesomenotes.backend.service

import com.marcofidalgo.awesomenotes.backend.entity.Note
import com.marcofidalgo.awesomenotes.backend.entity.User
import com.marcofidalgo.awesomenotes.backend.exception.NoteNotFoundException
import com.marcofidalgo.awesomenotes.backend.repository.NoteRepository
import com.marcofidalgo.awesomenotes.backend.repository.UserRepository
import io.mockk.*
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.assertThrows
import java.util.*
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull

class NoteServiceTest {
    private lateinit var noteRepository: NoteRepository
    private lateinit var noteService: NoteService
    private lateinit var userRepository: UserRepository


    @BeforeEach
    fun setup() {
        noteRepository = mockk()
        userRepository = mockk()
        noteService = NoteService(noteRepository, userRepository)
    }

    @Test
    fun `create should save and return note when the user exists`() {
        // Arrange
        val user = User(username = "marco", password = "password123")

        val title = "New note"
        val content = "Some content"
        val latitude = 40.0
        val longitude = -8.0

        val savedNote = Note(
            title = title,
            content = content,
            latitude = latitude,
            longitude = longitude,
            user = user
        )

        every {
            userRepository.findById(user.id)
        } returns Optional.of(user)

        every {
            noteRepository.save(any())
        } returns savedNote

        // Act
        val result = noteService.create(
            user.id, title, content, latitude, longitude
        )

        // Assert
        assertNotNull(result)
        assertEquals(title, result.title)
        assertEquals(content, result.content)
        assertEquals(latitude, result.latitude)
        assertEquals(longitude, result.longitude)
        assertEquals(user, result.user)

        // Verify
        verify(exactly = 1) {
            userRepository.findById(user.id)
        }

        verify(exactly = 1) {
            noteRepository.save(any<Note>())
        }
    }

    @Test
    fun `create should throw an exception when the user doesn't exist`() {
        // Arrange
        val userId = UUID.randomUUID()

        every {
            userRepository.findById(userId)
        } returns Optional.empty()

        // Act & Assert
        val exception = assertThrows<IllegalArgumentException> {
            noteService.create(
                userId,
                "New note",
                "Some content",
                null,
                null
            )
        }

        assertEquals("User Not Found", exception.message)

        // Verify
        verify(exactly = 1) {
            userRepository.findById(userId)
        }

        verify(exactly = 0) {
            noteRepository.save(any())
        }
    }

    @Test
    fun `findAllByUser should return all the notes belonging to a user`() {
        // Arrange
        val userId = UUID.randomUUID()
        val user = User(id = userId, username = "marco", password = "password123")

        val notes = listOf(
            Note(
                title = "Note 1",
                content = "Content 1",
                user = user
            ),
            Note(
                title = "Note 2",
                content = "Content 2",
                user = user
            )
        )

        every {
            noteRepository.findAllByUserId(userId)
        } returns notes

        // Act
        val result = noteService.findAllByUser(userId)

        // Assert
        assertEquals(2, result.size)
        assertEquals(notes, result)

        // Verify
        verify(exactly = 1) {
            noteRepository.findAllByUserId(userId)
        }
    }

    @Test
    fun `findAllByUser should return an empty list when the user has no notes`() {
        // Arrange
        val userId = UUID.randomUUID()

        every {
            noteRepository.findAllByUserId(userId)
        } returns emptyList()

        // Act
        val result = noteService.findAllByUser(userId)

        // Assert
        assertEquals(emptyList(), result)

        // Verify
        verify(exactly = 1) {
            noteRepository.findAllByUserId(userId)
        }
    }

    @Test
    fun `findById should return the note when it exists`() {
        // Arrange
        val noteId = UUID.randomUUID()
        val user = User(username = "marco", password = "password123")

        val note = Note(
            id = noteId,
            title = "New note",
            content = "Some content",
            user = user
        )

        every {
            noteRepository.findByIdAndUserId(noteId, user.id)
        } returns note

        // Act
        val result = noteService.findById(noteId, user.id)

        // Assert
        assertEquals(note, result)
        assertEquals("New note", result.title)

        // Verify
        verify(exactly = 1) {
            noteRepository.findByIdAndUserId(noteId, user.id)
        }
    }

    @Test
    fun `findById should throw an exception when the note doesn't exist`() {
        // Arrange
        val noteId = UUID.randomUUID()
        val userId = UUID.randomUUID()

        every {
            noteRepository.findByIdAndUserId(noteId, userId)
        } returns null

        // Act & Assert
        val exception = assertThrows<NoteNotFoundException> {
            noteService.findById(noteId, userId)
        }

        assertEquals("Note not found", exception.message)

        // Verify
        verify(exactly = 1) {
            noteRepository.findByIdAndUserId(noteId, userId)
        }
    }

    @Test
    fun `update should update and return the note`() {
        // Arrange
        val noteId = UUID.randomUUID()
        val user = User(username = "marco", password = "password123")

        val note = Note(
            id = noteId,
            title = "Old title",
            content = "Old content",
            user = user
        )

        every {
            noteRepository.findByIdAndUserId(noteId, user.id)
        } returns note

        every {
            noteRepository.save(note)
        } returns note

        val newTitle = "Updated title"
        val newContent = "Updated content"
        val newLatitude = 41.0
        val newLongitude = -7.0

        // Act
        val result = noteService.update(
            noteId,
            user.id,
            newTitle,
            newContent,
            newLatitude,
            newLongitude
        )

        // Assert
        assertEquals(newTitle, result.title)
        assertEquals(newContent, result.content)
        assertEquals(newLatitude, result.latitude)
        assertEquals(newLongitude, result.longitude)

        // Verify
        verify(exactly = 1) {
            noteRepository.findByIdAndUserId(noteId, user.id)
        }

        verify(exactly = 1) {
            noteRepository.save(note)
        }
    }

    @Test
    fun `delete should delete the note when it exists`() {
        // Arrange
        val noteId = UUID.randomUUID()
        val user = User(username = "marco", password = "password123")

        val note = Note(
            id = noteId,
            title = "Note to delete",
            content = "This note will be deleted",
            user = user
        )

        every {
            noteRepository.findByIdAndUserId(noteId, user.id)
        } returns note

        every {
            noteRepository.delete(note)
        } just Runs

        // Act
        noteService.delete(noteId, user.id)

        // Assert / Verify
        verify(exactly = 1) {
            noteRepository.findByIdAndUserId(noteId, user.id)
        }

        verify(exactly = 1) {
            noteRepository.delete(note)
        }
    }
}