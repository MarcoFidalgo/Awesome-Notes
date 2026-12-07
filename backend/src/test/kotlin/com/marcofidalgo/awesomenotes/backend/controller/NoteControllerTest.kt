package com.marcofidalgo.awesomenotes.backend.controller

import com.marcofidalgo.awesomenotes.backend.entity.Note
import com.marcofidalgo.awesomenotes.backend.entity.User
import com.marcofidalgo.awesomenotes.backend.exception.GlobalExceptionHandler
import com.marcofidalgo.awesomenotes.backend.exception.NoteNotFoundException
import com.marcofidalgo.awesomenotes.backend.service.NoteService
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.springframework.http.MediaType
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.*
import org.springframework.test.web.servlet.setup.MockMvcBuilders
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean
import java.time.OffsetDateTime
import java.util.*

class NoteControllerTest {

    private val noteService = mockk<NoteService>()

    private lateinit var mockMvc: MockMvc

    @BeforeEach
    fun setup() {
        val controller = NoteController(noteService)
        val validator = LocalValidatorFactoryBean()
        validator.afterPropertiesSet()

        mockMvc = MockMvcBuilders
            .standaloneSetup(controller)
            .setControllerAdvice(GlobalExceptionHandler())
            .setValidator(validator)
            .build()
    }

    private fun createNote(
        id: UUID = UUID.randomUUID(),
        title: String = "Test Note",
        content: String = "Test Content"
    ): Note {
        return Note(
            id = id,
            title = title,
            content = content,
            latitude = 41.15,
            longitude = -8.61,
            createdAt = OffsetDateTime.now(),
            updatedAt = OffsetDateTime.now(),
            user = mockk<User>()
        )
    }

    @Test
    fun `should create note successfully`() {
        // Arrange
        val userId = UUID.randomUUID()
        val note = createNote()

        every {
            noteService.create(
                userId = userId,
                title = "Test Note",
                content = "Test Content",
                latitude = 41.15,
                longitude = -8.61
            )
        } returns note

        // Act & Assert
        mockMvc.perform(
            MockMvcRequestBuilders
                .post("/api/v1/notes")
                .header("X-User-Id", userId)
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                    """
                {
                    "title": "Test Note",
                    "content": "Test Content",
                    "latitude": 41.15,
                    "longitude": -8.61
                }
                """.trimIndent()
                )
        )
            .andExpect(status().isCreated) //HTTP 201;     200 or 400 = fail
            .andExpect(jsonPath("$.id").value(note.id.toString()))
            .andExpect(jsonPath("$.title").value("Test Note"))
            .andExpect(jsonPath("$.content").value("Test Content"))


        // Verify
        verify(exactly = 1) {
            noteService.create(
                userId,
                "Test Note",
                "Test Content",
                41.15,
                -8.61
            )
        }
    }

    @Test
    fun `should return all notes for a user`() {
        // Arrange
        val userId = UUID.randomUUID()
        val notes = listOf(createNote(title = "First Title"), createNote(title = "Second Title"))

        every {
            noteService.findAllByUser(userId)
        } returns notes

        // Act & Assert
        mockMvc.perform(
            MockMvcRequestBuilders
                .get("/api/v1/notes")
                .header("X-User-Id", userId)
        )
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.length()").value(2)) // $ is the root, in this case, the array <=> (array.length())
            .andExpect(jsonPath("$[0].id").value(notes[0].id.toString()))
            .andExpect(jsonPath("$[1].id").value(notes[1].id.toString()))
            .andExpect(jsonPath("$[0].title").value("First Title"))
            .andExpect(jsonPath("$[1].title").value("Second Title")) // tests for elem. order, if one is missing or duplicated

        // Verify
        verify(exactly = 1) {
            noteService.findAllByUser(userId)
        }
    }

    @Test
    fun `should return note by id`() {
        // Arrange
        val userId = UUID.randomUUID()
        val note = createNote()

        every {
            noteService.findById(note.id, userId)
        } returns note

        // Act & Assert
        mockMvc.perform(
            MockMvcRequestBuilders
                .get("/api/v1/notes/${note.id}")
                .header("X-User-Id", userId)
        )
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.id").value(note.id.toString()))
            .andExpect(jsonPath("$.title").value("Test Note"))
            .andExpect(jsonPath("$.content").value("Test Content"))

        // Verify
        verify(exactly = 1) {
            noteService.findById(note.id, userId)
        }
    }

    @Test
    fun `should update note successfully`() {
        // Arrange
        val userId = UUID.randomUUID()
        val noteId = UUID.randomUUID()
        val updatedNote = createNote(
            id = noteId,
            title = "Updated Title",
            content = "Updated Content"
        )

        every {
            noteService.update(
                noteId = noteId,
                userId = userId,
                title = "Updated Title",
                content = "Updated Content",
                latitude = 40.0,
                longitude = -8.0
            )
        } returns updatedNote

        // Act & Assert
        mockMvc.perform(
            MockMvcRequestBuilders
                .put("/api/v1/notes/$noteId")
                .header("X-User-Id", userId)
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                    """
            {
                "title": "Updated Title",
                "content": "Updated Content",
                "latitude": 40.0,
                "longitude": -8.0
            }
            """.trimIndent()
                )
        )
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.id").value(noteId.toString()))
            .andExpect(jsonPath("$.title").value("Updated Title"))
            .andExpect(jsonPath("$.content").value("Updated Content"))

        // Verify
        verify(exactly = 1) {
            noteService.update(
                noteId,
                userId,
                "Updated Title",
                "Updated Content",
                40.0,
                -8.0
            )
        }
    }

    @Test
    fun `should return 404 when note does not exist`() {
        // Arrange
        val userId = UUID.randomUUID()
        val noteId = UUID.randomUUID()

        every {
            noteService.findById(noteId, userId)
        } throws NoteNotFoundException("Note not found")

        // Act & Assert
        mockMvc.perform(
            MockMvcRequestBuilders
                .get("/api/v1/notes/$noteId")
                .header("X-User-Id", userId)
        )
            .andExpect(status().isNotFound)
            .andExpect(jsonPath("$.error").value("Note not found"))

        // Verify
        verify(exactly = 1) {
            noteService.findById(noteId, userId)
        }
    }

    @Test
    fun `should delete note successfully`() {
        // Arrange
        val userId = UUID.randomUUID()
        val noteId = UUID.randomUUID()

        every {
            noteService.delete(noteId, userId)
        } returns Unit

        // Act & Assert
        mockMvc.perform(
            MockMvcRequestBuilders
                .delete("/api/v1/notes/$noteId")
                .header("X-User-Id", userId)
        )
            .andExpect(status().isNoContent)
            .andExpect(content().string(""))

        // Verify
        verify(exactly = 1) {
            noteService.delete(noteId, userId)
        }
    }

    @Test
    fun `should return 400 when title is blank`() {
        // Arrange
        val userId = UUID.randomUUID()

        // Act & Assert
        mockMvc.perform(
            MockMvcRequestBuilders
                .post("/api/v1/notes")
                .header("X-User-Id", userId)
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                    """
                {
                    "title": "",
                    "content": "Test Content",
                    "latitude": 41.15,
                    "longitude": -8.61
                }
                """.trimIndent()
                )
        )
            .andExpect(status().isBadRequest)

        // Verify
        verify(exactly = 0) {
            noteService.create(any(), any(), any(), any(), any())
        }
    }

    @Test
    fun `should return 400 when updating note with blank title`() {
        // Arrange
        val userId = UUID.randomUUID()
        val noteId = UUID.randomUUID()

        // Act & Assert
        mockMvc.perform(
            MockMvcRequestBuilders
                .put("/api/v1/notes/$noteId")
                .header("X-User-Id", userId)
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                    """
                {
                    "title": "",
                    "content": "Updated Content",
                    "latitude": 40.0,
                    "longitude": -8.0
                }
                """.trimIndent()
                )
        )
            .andExpect(status().isBadRequest)

        // Verify
        verify(exactly = 0) {
            noteService.update(any(), any(), any(), any(), any(), any())
        }
    }
}