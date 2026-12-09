package com.marcofidalgo.awesomenotes.backend.service

import com.marcofidalgo.awesomenotes.backend.entity.User
import com.marcofidalgo.awesomenotes.backend.exception.InvalidCredentialsException
import com.marcofidalgo.awesomenotes.backend.exception.UsernameAlreadyExistsException
import com.marcofidalgo.awesomenotes.backend.repository.UserRepository
import org.springframework.stereotype.Service

@Service
class UserService(
    private val userRepository: UserRepository
) {
    fun register(username: String, password: String): User { //TODO Hash BCrypt mayb?
        if (userRepository.existsByUsername(username)) {
            throw UsernameAlreadyExistsException("Username already exists")
        }

        val user = User(
            username = username,
            password = password
        )

        return userRepository.save(user)
    }

    fun login(username: String, password: String): User {
        val user = userRepository.findByUsername(username) ?: throw InvalidCredentialsException("Invalid Credentials")

        if (password != user.password) {
            throw InvalidCredentialsException("Invalid credentials")
        }
        return user
    }

    fun findByUsername(username: String): User? {
        return userRepository.findByUsername(username)
    }
}