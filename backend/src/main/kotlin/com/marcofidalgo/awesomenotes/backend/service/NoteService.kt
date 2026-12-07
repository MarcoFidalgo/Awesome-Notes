package com.marcofidalgo.awesomenotes.backend.service

import com.marcofidalgo.awesomenotes.backend.entity.Note
import com.marcofidalgo.awesomenotes.backend.exception.NoteNotFoundException
import com.marcofidalgo.awesomenotes.backend.repository.NoteRepository
import com.marcofidalgo.awesomenotes.backend.repository.UserRepository
import org.springframework.stereotype.Service
import java.util.*

@Service
class NoteService(
    private val noteRepository: NoteRepository,
    private val userRepository: UserRepository
) {
    fun create(
        userId: UUID,
        title: String,
        content: String?,
        latitude: Double?,
        longitude: Double?
    ): Note {
        val user = userRepository.findById(userId)
            .orElseThrow { IllegalArgumentException("User Not Found") }

        val note = Note(
            title = title,
            content = content,
            latitude = latitude,
            longitude = longitude,
            user = user
        )
        return noteRepository.save(note)
    }

    fun findAllByUser(userId: UUID): List<Note> {
        return noteRepository.findAllByUserId(userId)
    }

    fun findById(noteId: UUID, userId: UUID): Note {
        return noteRepository.findByIdAndUserId(noteId, userId) ?: throw NoteNotFoundException("Note not found")
    }

    fun update(
        noteId: UUID,
        userId: UUID,
        title: String,
        content: String?,
        latitude: Double?,
        longitude: Double?
    ): Note {
        val note = findById(noteId, userId)

        note.title = title
        note.content = content
        note.latitude = latitude
        note.longitude = longitude

        return noteRepository.save(note)
    }

    fun delete(
        noteId: UUID,
        userId: UUID
    ) {
        val note = findById(noteId, userId)

        noteRepository.delete(note)
    }
}