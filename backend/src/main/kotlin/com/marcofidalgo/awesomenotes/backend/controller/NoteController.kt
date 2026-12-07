package com.marcofidalgo.awesomenotes.backend.controller

import com.marcofidalgo.awesomenotes.backend.dto.note.CreateNoteRequest
import com.marcofidalgo.awesomenotes.backend.dto.note.NoteResponse
import com.marcofidalgo.awesomenotes.backend.dto.note.UpdateNoteRequest
import com.marcofidalgo.awesomenotes.backend.mapper.toResponse
import com.marcofidalgo.awesomenotes.backend.service.NoteService
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*
import java.util.*

@RestController
@RequestMapping("/api/v1/notes")
class NoteController(
    private val noteService: NoteService
) {

    @PostMapping
    fun create(
        @RequestHeader("X-User-Id") userId: UUID,
        @Valid @RequestBody request: CreateNoteRequest
    ): ResponseEntity<NoteResponse> {

        val note = noteService.create(
            userId = userId,
            title = request.title,
            content = request.content,
            latitude = request.latitude,
            longitude = request.longitude
        )

        return ResponseEntity.status(HttpStatus.CREATED)
            .body(note.toResponse())
    }

    @GetMapping
    fun findAll(
        @RequestHeader("X-User-Id") userId: UUID
    ): ResponseEntity<List<NoteResponse>> {

        val notes = noteService.findAllByUser(userId)

        return ResponseEntity.ok(notes.map { it.toResponse() })
    }

    @GetMapping("/{id}")
    fun findById(
        @PathVariable id: UUID,
        @RequestHeader("X-User-Id") userId: UUID
    ): ResponseEntity<NoteResponse> {

        val note = noteService.findById(id, userId)

        return ResponseEntity.ok(note.toResponse())
    }

    @PutMapping("/{id}")
    fun update(
        @PathVariable id: UUID,
        @RequestHeader("X-User-Id") userId: UUID,
        @Valid @RequestBody request: UpdateNoteRequest
    ): ResponseEntity<NoteResponse> {

        val note = noteService.update(
            noteId = id,
            userId = userId,
            title = request.title,
            content = request.content,
            latitude = request.latitude,
            longitude = request.longitude
        )

        return ResponseEntity.ok(note.toResponse())
    }

    @DeleteMapping("/{id}")
    fun delete(
        @PathVariable id: UUID,
        @RequestHeader("X-User-Id") userId: UUID
    ): ResponseEntity<Void> {

        noteService.delete(id, userId)

        return ResponseEntity.noContent().build()
    }
}