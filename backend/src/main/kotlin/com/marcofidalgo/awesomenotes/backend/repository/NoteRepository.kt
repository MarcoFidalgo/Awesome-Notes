package com.marcofidalgo.awesomenotes.backend.repository

import com.marcofidalgo.awesomenotes.backend.entity.Note
import org.springframework.data.jpa.repository.JpaRepository
import java.util.*

interface NoteRepository : JpaRepository<Note, UUID> {
    fun findAllByUserId(userId: UUID): List<Note>
    fun findByIdAndUserId(id: UUID, userId: UUID): Note?
}