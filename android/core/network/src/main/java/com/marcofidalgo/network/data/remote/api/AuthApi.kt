package com.marcofidalgo.network.data.remote.api

import com.marcofidalgo.network.data.remote.dto.LoginRequest
import com.marcofidalgo.network.data.remote.dto.RegisterUserRequest
import com.marcofidalgo.network.data.remote.dto.UserResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST

interface AuthApi {

    @POST("api/v1/users/register")
    suspend fun register(
        @Body request: RegisterUserRequest
    ): Response<UserResponse>

    @POST("api/v1/users/login")
    suspend fun login(
        @Body request: LoginRequest
    ): Response<UserResponse>
}
