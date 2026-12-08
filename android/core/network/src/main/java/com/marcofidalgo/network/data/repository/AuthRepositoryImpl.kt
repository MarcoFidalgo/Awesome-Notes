package com.marcofidalgo.network.data.repository

import com.marcofidalgo.network.data.remote.api.AuthApi
import com.marcofidalgo.network.data.remote.dto.LoginRequest
import com.marcofidalgo.network.data.remote.dto.RegisterUserRequest
import com.marcofidalgo.network.data.remote.dto.UserResponse
import com.marcofidalgo.network.data.remote.util.NetworkResult
import com.marcofidalgo.network.data.remote.util.safeApiCall
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AuthRepositoryImpl @Inject constructor(
    private val authApi: AuthApi
) : AuthRepository {

    override suspend fun register(request: RegisterUserRequest): NetworkResult<UserResponse> {
        return safeApiCall { authApi.register(request) }
    }

    override suspend fun register(username: String, password: String): NetworkResult<UserResponse> {
        return register(RegisterUserRequest(username = username, password = password))
    }

    override suspend fun login(request: LoginRequest): NetworkResult<UserResponse> {
        return safeApiCall { authApi.login(request) }
    }

    override suspend fun login(username: String, password: String): NetworkResult<UserResponse> {
        return login(LoginRequest(username = username, password = password))
    }
}
