package com.marcofidalgo.network.data.repository

import com.marcofidalgo.network.data.remote.dto.LoginRequest
import com.marcofidalgo.network.data.remote.dto.RegisterUserRequest
import com.marcofidalgo.network.data.remote.dto.UserResponse
import com.marcofidalgo.network.data.remote.util.NetworkResult

interface AuthRepository {
    suspend fun register(request: RegisterUserRequest): NetworkResult<UserResponse>
    suspend fun register(username: String, password: String): NetworkResult<UserResponse>
    suspend fun login(request: LoginRequest): NetworkResult<UserResponse>
    suspend fun login(username: String, password: String): NetworkResult<UserResponse>
}
