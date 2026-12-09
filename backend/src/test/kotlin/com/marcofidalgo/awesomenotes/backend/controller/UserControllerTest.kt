package com.marcofidalgo.awesomenotes.backend.controller

import com.marcofidalgo.awesomenotes.backend.entity.User
import com.marcofidalgo.awesomenotes.backend.exception.GlobalExceptionHandler
import com.marcofidalgo.awesomenotes.backend.exception.InvalidCredentialsException
import com.marcofidalgo.awesomenotes.backend.exception.UsernameAlreadyExistsException
import com.marcofidalgo.awesomenotes.backend.service.UserService
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.springframework.http.MediaType
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.status
import org.springframework.test.web.servlet.setup.MockMvcBuilders
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean
import java.time.OffsetDateTime

class UserControllerTest {

    private val userService = mockk<UserService>()

    private lateinit var mockMvc: MockMvc

    @BeforeEach
    fun setup() {
        val controller = UserController(userService)
        val validator = LocalValidatorFactoryBean()
        validator.afterPropertiesSet()

        mockMvc = MockMvcBuilders
            .standaloneSetup(controller)
            .setControllerAdvice(GlobalExceptionHandler())
            .setValidator(validator)
            .build()
    }

    @Test
    fun `should register user successfully`() {
        // Arrange
        val username = "marco"
        val password = "password123"
        val user = User(username = username, password = password, createdAt = OffsetDateTime.now())

        every {
            userService.register(username, password)
        } returns user

        // Act & Assert
        mockMvc.perform(
            MockMvcRequestBuilders
                .post("/api/v1/users/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                    """
                    {
                        "username": "marco",
                        "password": "password123"
                    }
                    """.trimIndent()
                )
        )
            .andExpect(status().isCreated)
            .andExpect(jsonPath("$.id").value(user.id.toString()))
            .andExpect(jsonPath("$.username").value(username))
            .andExpect(jsonPath("$.password").doesNotExist()) // makes sure there's no leakage

        // Verify
        verify(exactly = 1) {
            userService.register(username, password)
        }
    }

    @Test
    fun `should login successfully`() {
        // Arrange
        val username = "marco"
        val password = "password123"
        val user = User(username = username, password = password, createdAt = OffsetDateTime.now())

        every {
            userService.login(username, password)
        } returns user

        // Act & Assert
        mockMvc.perform(
            MockMvcRequestBuilders
                .post("/api/v1/users/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                    """
                    {
                        "username": "marco",
                        "password": "password123"
                    }
                    """.trimIndent()
                )
        )
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.id").value(user.id.toString()))
            .andExpect(jsonPath("$.username").value(username))
            .andExpect(jsonPath("$.password").doesNotExist())

        // Verify
        verify(exactly = 1) {
            userService.login(username, password)
        }
    }

    @Test
    fun `should return 409 when username already exists`() {
        // Arrange
        val username = "marco"
        val password = "password123"

        every {
            userService.register(username, password)
        } throws UsernameAlreadyExistsException("Username already exists")

        // Act & Assert
        mockMvc.perform(
            MockMvcRequestBuilders
                .post("/api/v1/users/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                    """
                    {
                        "username": "marco",
                        "password": "password123"
                    }
                    """.trimIndent()
                )
        )
            .andExpect(status().isConflict)
            .andExpect(jsonPath("$.error").value("Username already exists"))

        // Verify
        verify(exactly = 1) {
            userService.register(username, password)
        }
    }

    @Test
    fun `should return 401 when login credentials are invalid`() {
        // Arrange
        val username = "marco"
        val password = "wrongpassword"

        every {
            userService.login(username, password)
        } throws InvalidCredentialsException("Invalid Credentials")

        // Act & Assert
        mockMvc.perform(
            MockMvcRequestBuilders
                .post("/api/v1/users/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                    """
                    {
                        "username": "marco",
                        "password": "wrongpassword"
                    }
                    """.trimIndent()
                )
        )
            .andExpect(status().isUnauthorized)
            .andExpect(jsonPath("$.error").value("Invalid Credentials"))

        // Verify
        verify(exactly = 1) {
            userService.login(username, password)
        }
    }

    @Test
    fun `should return 400 when registering with blank username`() {
        // Act & Assert
        mockMvc.perform(
            MockMvcRequestBuilders
                .post("/api/v1/users/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                    """
                    {
                        "username": "",
                        "password": "password123"
                    }
                    """.trimIndent()
                )
        )
            .andExpect(status().isBadRequest)

        // Verify
        verify(exactly = 0) {
            userService.register(any(), any())
        }
    }

    @Test
    fun `should return 400 when registering with password shorter than 8 characters`() {
        // Act & Assert
        mockMvc.perform(
            MockMvcRequestBuilders
                .post("/api/v1/users/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                    """
                    {
                        "username": "marco",
                        "password": "short"
                    }
                    """.trimIndent()
                )
        )
            .andExpect(status().isBadRequest)

        // Verify
        verify(exactly = 0) {
            userService.register(any(), any())
        }
    }

    @Test
    fun `should return 400 when logging in with blank username`() {
        // Act & Assert
        mockMvc.perform(
            MockMvcRequestBuilders
                .post("/api/v1/users/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                    """
                    {
                        "username": "",
                        "password": "password123"
                    }
                    """.trimIndent()
                )
        )
            .andExpect(status().isBadRequest)

        // Verify
        verify(exactly = 0) {
            userService.login(any(), any())
        }
    }

    @Test
    fun `should return 400 when logging in with blank password`() {
        // Act & Assert
        mockMvc.perform(
            MockMvcRequestBuilders
                .post("/api/v1/users/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                    """
                    {
                        "username": "marco",
                        "password": ""
                    }
                    """.trimIndent()
                )
        )
            .andExpect(status().isBadRequest)

        // Verify
        verify(exactly = 0) {
            userService.login(any(), any())
        }
    }
}
