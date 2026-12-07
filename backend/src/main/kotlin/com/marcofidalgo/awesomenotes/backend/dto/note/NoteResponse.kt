package com.marcofidalgo.awesomenotes.backend.dto.note

import java.time.OffsetDateTime
import java.util.*

data class NoteResponse(
    val id: UUID,
    val title: String,
    val content: String?,
    val latitude: Double?,
    val longitude: Double?,
    val createdAt: OffsetDateTime,
    val updatedAt: OffsetDateTime
)