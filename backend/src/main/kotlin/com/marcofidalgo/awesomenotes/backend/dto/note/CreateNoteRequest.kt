package com.marcofidalgo.awesomenotes.backend.dto.note

import jakarta.validation.constraints.NotBlank

data class CreateNoteRequest(
    @field:NotBlank
    val title: String,
    val content: String?,
    val latitude: Double?,
    val longitude: Double?
)