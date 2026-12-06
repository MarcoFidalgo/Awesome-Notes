package com.marcofidalgo.awesomenotes.backend.repository

import com.marcofidalgo.awesomenotes.backend.entity.User
import org.springframework.data.jpa.repository.JpaRepository
import java.util.*

interface UserRepository : JpaRepository<User, UUID> {
    fun findByUsername(username: String): User?
    fun existsByUsername(username: String): Boolean
}