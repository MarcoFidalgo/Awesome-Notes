package com.marcofidalgo.awesomenotes.backend.dto.user

import java.time.OffsetDateTime
import java.util.UUID

data class UserResponse(
    val id: UUID,
    val username: String,
    val createdAt: OffsetDateTime
)