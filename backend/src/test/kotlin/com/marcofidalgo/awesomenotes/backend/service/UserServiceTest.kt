package com.marcofidalgo.awesomenotes.backend.service

import com.marcofidalgo.awesomenotes.backend.entity.User
import com.marcofidalgo.awesomenotes.backend.exception.InvalidCredentialsException
import com.marcofidalgo.awesomenotes.backend.exception.UsernameAlreadyExistsException
import com.marcofidalgo.awesomenotes.backend.repository.UserRepository
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.assertNotNull
import org.junit.jupiter.api.assertNull
import org.junit.jupiter.api.assertThrows
import kotlin.test.Test
import kotlin.test.assertEquals

class UserServiceTest {

    private lateinit var userRepository: UserRepository
    private lateinit var userService: UserService

    @BeforeEach
    fun setup() {
        userRepository = mockk()
        userService = UserService(userRepository)
    }

    @Test
    fun `register should save and return user when username is available`() {
        // Arrange
        val username = "marco"
        val password = "password123" // TODO Hashing tests

        val savedUser = User(username = username, password = password)

        every {
            userRepository.existsByUsername(username)
        } returns false

        every {
            userRepository.save(any<User>())
        } returns savedUser

        // Act
        val result = userService.register(username, password)

        // Assert
        assertEquals(username, result.username)
        assertEquals(password, result.password)

        // Verify
        verify(exactly = 1) {
            userRepository.existsByUsername(username)
        }

        verify(exactly = 1) {
            userRepository.save(any<User>())
        }

    }

    @Test
    fun `register should throw exception when username already exists`() {
        // Arrange
        val username = "marco"
        val password = "password123" // TODO Hashing tests

        every {
            userRepository.existsByUsername(username)
        } returns true

        // Act & Assert
        assertThrows<UsernameAlreadyExistsException> {
            userService.register(username, password)
        }

        // Verify
        verify(exactly = 1) {
            userRepository.existsByUsername(username)
        }

        verify(exactly = 0) {
            userRepository.save(any<User>())
        }
    }

    @Test
    fun `findByUsername should return user when username exists`() {
        // Arrange
        val username = "marco"

        val user = User(
            username = username,
            password = "password123"
        )

        every {
            userRepository.findByUsername(username)
        } returns user

        // Act
        val result = userService.findByUsername(username)

        // Assert
        assertNotNull(result)
        assertEquals(username, result.username)

        // Verify
        verify(exactly = 1) {
            userRepository.findByUsername(username)
        }
    }

    @Test
    fun `findByUsername should return null when username does not exist`() {
        // Arrange
        val username = "marco"

        val user = User(
            username = username,
            password = "password123"
        )

        every {
            userRepository.findByUsername(username)
        } returns null

        // Act
        val result = userService.findByUsername(username)

        // Assert
        assertNull(result)

        // Verify
        verify(exactly = 1) {
            userRepository.findByUsername(username)
        }
    }

    @Test
    fun `login should return user when credentials are valid`() {
        // Arrange
        val username = "marco"
        val password = "password123"
        val user = User(username = username, password = password)

        every {
            userRepository.findByUsername(username)
        } returns user

        // Act
        val result = userService.login(username, password)

        // Assert
        assertEquals(user, result)

        // Verify
        verify(exactly = 1) {
            userRepository.findByUsername(username)
        }
    }

    @Test
    fun `login should throw InvalidCredentialsException when password is incorrect`() {
        // Arrange
        val username = "marco"
        val password = "wrongpassword"
        val user = User(username = username, password = "password123")

        every {
            userRepository.findByUsername(username)
        } returns user

        // Act & Assert
        assertThrows<InvalidCredentialsException> {
            userService.login(username, password)
        }

        // Verify
        verify(exactly = 1) {
            userRepository.findByUsername(username)
        }
    }

    @Test
    fun `login should throw InvalidCredentialsException when username does not exist`() {
        // Arrange
        val username = "unknown"

        every {
            userRepository.findByUsername(username)
        } returns null

        // Act & Assert
        assertThrows<InvalidCredentialsException> {
            userService.login(username, "password123")
        }

        // Verify
        verify(exactly = 1) {
            userRepository.findByUsername(username)
        }
    }
}