package com.marcofidalgo.awesomenotes.backend.service

import com.marcofidalgo.awesomenotes.backend.entity.User
import com.marcofidalgo.awesomenotes.backend.repository.UserRepository
import org.springframework.stereotype.Service

@Service
class UserService(
    private val userRepository: UserRepository
) {
    fun register(username: String, password: String): User { //TODO Hash BCrypt mayb?
        if (userRepository.existsByUsername(username)) {
            throw IllegalArgumentException("Username already exists") // TODO proper HTTP Error Handling
        }

        val user = User(
            username = username,
            password = password
        )

        return userRepository.save(user)
    }

    fun findByUsername(username: String): User? {
        return userRepository.findByUsername(username)
    }
}