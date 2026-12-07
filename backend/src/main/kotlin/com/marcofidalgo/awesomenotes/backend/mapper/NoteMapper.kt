package com.marcofidalgo.awesomenotes.backend.mapper

import com.marcofidalgo.awesomenotes.backend.dto.note.NoteResponse
import com.marcofidalgo.awesomenotes.backend.entity.Note

fun Note.toResponse() = NoteResponse(
    id = id,
    title = title,
    content = content,
    latitude = latitude,
    longitude = longitude,
    createdAt = requireNotNull(createdAt),
    updatedAt = requireNotNull(updatedAt)
)