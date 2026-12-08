package com.marcofidalgo.network.data.remote.util

import retrofit2.Response

sealed interface NetworkResult<out T> {
    object Loading : NetworkResult<Nothing>
    data class Success<out T>(val data: T) : NetworkResult<T>
    data class Error(val code: Int? = null, val message: String? = null) : NetworkResult<Nothing>
    data class Exception(val throwable: Throwable) : NetworkResult<Nothing>
}

inline fun <T> NetworkResult<T>.onSuccess(action: (T) -> Unit): NetworkResult<T> {
    if (this is NetworkResult.Success) {
        action(data)
    }
    return this
}

// Reached the server, but the server returned 401, 404 i.e.
inline fun <T> NetworkResult<T>.onError(action: (code: Int?, message: String?) -> Unit): NetworkResult<T> {
    if (this is NetworkResult.Error) {
        action(code, message)
    }
    return this
}

// Never reached the server
inline fun <T> NetworkResult<T>.onException(action: (Throwable) -> Unit): NetworkResult<T> {
    if (this is NetworkResult.Exception) {
        action(throwable)
    }
    return this
}

suspend inline fun <reified T> safeApiCall(crossinline apiCall: suspend () -> Response<T>): NetworkResult<T> {
    return try {
        val response = apiCall()
        if (response.isSuccessful) {
            val body = response.body()
            if (body != null) {
                NetworkResult.Success(body)
            } else if (Unit is T) {
                @Suppress("UNCHECKED_CAST")
                NetworkResult.Success(Unit as T)
            } else {
                NetworkResult.Error(code = response.code(), message = "Empty response body")
            }
        } else {
            val errorBody = response.errorBody()?.string()
            NetworkResult.Error(
                code = response.code(),
                message = errorBody?.takeIf { it.isNotBlank() } ?: response.message()
            )
        }
    } catch (e: Exception) {
        NetworkResult.Exception(e)
    }
}
