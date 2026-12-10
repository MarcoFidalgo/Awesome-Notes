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
import org.springframework.security.crypto.password.PasswordEncoder
import kotlin.test.Test
import kotlin.test.assertEquals

class UserServiceTest {

    private lateinit var userRepository: UserRepository
    private lateinit var userService: UserService
    private lateinit var passwordEncoder: PasswordEncoder

    @BeforeEach
    fun setup() {
        userRepository = mockk()
        passwordEncoder = mockk()
        userService = UserService(userRepository, passwordEncoder)
    }

    @Test
    fun `register should save and return user when username is available`() {
        // Arrange
        val username = "marco"
        val password = "password123"
        val hashedPassword = "hashedPassword"

        val savedUser = User(
            username = username,
            password = hashedPassword
        )

        every {
            userRepository.existsByUsername(username)
        } returns false

        every {
            passwordEncoder.encode(password)
        } returns hashedPassword

        every {
            userRepository.save(any<User>())
        } returns savedUser

        // Act
        val result = userService.register(username, password)

        // Assert
        assertEquals(username, result.username)
        assertEquals(hashedPassword, result.password)

        // Verify
        verify(exactly = 1) {
            userRepository.existsByUsername(username)
        }

        verify(exactly = 1) {
            passwordEncoder.encode(password)
        }

        verify(exactly = 1) {
            userRepository.save(match {
                it.username == username &&
                        it.password == hashedPassword
            })
        }
    }

    @Test
    fun `register should throw exception when username already exists`() {
        // Arrange
        val username = "marco"
        val password = "password123"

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
            passwordEncoder.encode(any())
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
            password = "hashedPassword"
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
        val hashedPassword = "hashedPassword"

        val user = User(
            username = username,
            password = hashedPassword
        )

        every {
            userRepository.findByUsername(username)
        } returns user

        every {
            passwordEncoder.matches(password, hashedPassword)
        } returns true

        // Act
        val result = userService.login(username, password)

        // Assert
        assertEquals(user, result)

        // Verify
        verify(exactly = 1) {
            userRepository.findByUsername(username)
        }

        verify(exactly = 1) {
            passwordEncoder.matches(password, hashedPassword)
        }
    }

    @Test
    fun `login should throw InvalidCredentialsException when password is incorrect`() {
        // Arrange
        val username = "marco"
        val password = "wrongpassword"
        val hashedPassword = "hashedPassword"

        val user = User(
            username = username,
            password = hashedPassword
        )

        every {
            userRepository.findByUsername(username)
        } returns user

        every {
            passwordEncoder.matches(password, hashedPassword)
        } returns false

        // Act & Assert
        assertThrows<InvalidCredentialsException> {
            userService.login(username, password)
        }

        // Verify
        verify(exactly = 1) {
            userRepository.findByUsername(username)
        }

        verify(exactly = 1) {
            passwordEncoder.matches(password, hashedPassword)
        }
    }

    @Test
    fun `login should throw InvalidCredentialsException when username does not exist`() {
        // Arrange
        val username = "unknown"
        val password = "password123"

        every {
            userRepository.findByUsername(username)
        } returns null

        // Act & Assert
        assertThrows<InvalidCredentialsException> {
            userService.login(username, password)
        }

        // Verify
        verify(exactly = 1) {
            userRepository.findByUsername(username)
        }

        verify(exactly = 0) {
            passwordEncoder.matches(any(), any())
        }
    }
}
