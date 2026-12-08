package com.marcofidalgo.network

import com.marcofidalgo.network.data.remote.api.AuthApi
import com.marcofidalgo.network.data.remote.dto.LoginRequest
import com.marcofidalgo.network.data.remote.dto.RegisterUserRequest
import com.marcofidalgo.network.data.remote.dto.UserResponse
import com.marcofidalgo.network.data.remote.util.NetworkResult
import com.marcofidalgo.network.data.repository.AuthRepositoryImpl
import kotlinx.coroutines.runBlocking
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import retrofit2.Response

class AuthRepositoryTest {

    private val fakeAuthApi = object : AuthApi {
        override suspend fun register(request: RegisterUserRequest): Response<UserResponse> {
            if (request.username == "errorUser") {
                return Response.error(400, "Username already exists".toResponseBody(null))
            }
            return Response.success(
                UserResponse(
                    id = "user-uuid-123",
                    username = request.username,
                    createdAt = "2025-02-17T12:00:00Z"
                )
            )
        }

        override suspend fun login(request: LoginRequest): Response<UserResponse> {
            if (request.username == "invalidUser") {
                return Response.error(401, "Invalid credentials".toResponseBody(null))
            }
            return Response.success(
                UserResponse(
                    id = "user-uuid-123",
                    username = request.username,
                    createdAt = "2025-02-17T12:00:00Z"
                )
            )
        }
    }

    private val authRepository = AuthRepositoryImpl(fakeAuthApi)

    @Test
    fun `register_success - Validates 201 CREATED `() = runBlocking {
        // Arrange
        val username = "marco"
        val password = "password123"

        // Act
        val result = authRepository.register(username, password)

        // Assert
        assertTrue(result is NetworkResult.Success)
        val data = (result as NetworkResult.Success).data
        assertEquals("marco", data.username)
        assertEquals("user-uuid-123", data.id)
    }

    @Test
    fun `register_error - Validates 400 BAD REQUEST`() = runBlocking {
        // Arrange
        val username = "errorUser"
        val password = "password123"

        // Act
        val result = authRepository.register(username, password)

        // Assert
        assertTrue(result is NetworkResult.Error)
        val error = result as NetworkResult.Error
        assertEquals(400, error.code)
        assertEquals("Username already exists", error.message)
    }

    @Test
    fun login_success() = runBlocking {
        // Arrange
        val username = "marco"
        val password = "password123"

        // Act
        val result = authRepository.login(username, password)

        // Assert
        assertTrue(result is NetworkResult.Success)
        val data = (result as NetworkResult.Success).data
        assertEquals("marco", data.username)
        assertEquals("user-uuid-123", data.id)
    }

    @Test
    fun `login_error - Validates 401 UNAUTHORIZED`() = runBlocking {
        // Arrange
        val username = "invalidUser"
        val password = "wrongPassword"

        // Act
        val result = authRepository.login(username, password)

        // Assert
        assertTrue(result is NetworkResult.Error)
        val error = result as NetworkResult.Error
        assertEquals(401, error.code)
    }
}
