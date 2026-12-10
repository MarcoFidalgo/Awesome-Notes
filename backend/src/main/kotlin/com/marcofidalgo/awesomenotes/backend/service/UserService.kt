package com.marcofidalgo.awesomenotes.backend.service

import com.marcofidalgo.awesomenotes.backend.entity.User
import com.marcofidalgo.awesomenotes.backend.exception.InvalidCredentialsException
import com.marcofidalgo.awesomenotes.backend.exception.UsernameAlreadyExistsException
import com.marcofidalgo.awesomenotes.backend.repository.UserRepository
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.stereotype.Service

@Service
class UserService(
    private val userRepository: UserRepository,
    private val passwordEncoder: PasswordEncoder
) {
    fun register(username: String, password: String): User {
        if (userRepository.existsByUsername(username)) {
            throw UsernameAlreadyExistsException("Username already exists")
        }

        val user = User(
            username = username,
            password = passwordEncoder.encode(password) ?: throw IllegalStateException("Password encoding failed")
        )

        return userRepository.save(user)
    }

    fun login(username: String, password: String): User {
        val user = userRepository.findByUsername(username) ?: throw InvalidCredentialsException("Invalid Credentials")

        if (!passwordEncoder.matches(password, user.password)) {
            throw InvalidCredentialsException("Invalid Credentials")
        }
        return user
    }

    fun findByUsername(username: String): User? {
        return userRepository.findByUsername(username)
    }
}