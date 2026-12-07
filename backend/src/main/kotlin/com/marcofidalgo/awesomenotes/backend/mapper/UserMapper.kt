package com.marcofidalgo.awesomenotes.backend.mapper

import com.marcofidalgo.awesomenotes.backend.dto.user.UserResponse
import com.marcofidalgo.awesomenotes.backend.entity.User

fun User.toResponse() = UserResponse(
    id = id,
    username = username,
    createdAt = requireNotNull(createdAt)
)