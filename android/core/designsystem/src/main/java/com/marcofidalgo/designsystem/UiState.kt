package com.marcofidalgo.designsystem

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data object Empty : UiState<Nothing>
    data class Error(val message: UiText) : UiState<Nothing> {
        constructor(message: String) : this(UiText.Dynamic(message))
    }
}
