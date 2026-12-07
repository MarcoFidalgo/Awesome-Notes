package com.marcofidalgo.awesomenotes.backend.service

import com.marcofidalgo.awesomenotes.backend.entity.Note
import com.marcofidalgo.awesomenotes.backend.entity.User
import com.marcofidalgo.awesomenotes.backend.repository.NoteRepository
import com.marcofidalgo.awesomenotes.backend.repository.UserRepository
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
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
        val user = User(username = "marco", password = "password123")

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
        val exception = assertThrows<IllegalArgumentException> {
            noteService.findById(noteId, userId)
        }

        assertEquals("Note not found", exception.message)

        // Verify
        verify(exactly = 1) {
            noteRepository.findByIdAndUserId(noteId, userId)
        }
    }
}