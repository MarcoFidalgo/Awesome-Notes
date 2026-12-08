package com.marcofidalgo.auth.ui.screens.register

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.marcofidalgo.designsystem.UiState
import com.marcofidalgo.network.data.remote.dto.UserResponse
import com.marcofidalgo.network.data.remote.util.NetworkResult
import com.marcofidalgo.network.data.repository.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class RegisterViewModel @Inject constructor(
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<UiState<UserResponse>?>(null)
    val uiState: StateFlow<UiState<UserResponse>?> = _uiState.asStateFlow()

    fun register(username: String, password: String) {
        if (username.isBlank() || password.isBlank()) {
            _uiState.value = UiState.Error("Username and password cannot be empty")
            return
        }
        if (password.length < 8) {
            _uiState.value = UiState.Error("Password must be at least 8 characters")
            return
        }

        viewModelScope.launch {
            _uiState.value = UiState.Loading
            when (val result = authRepository.register(username, password)) {
                is NetworkResult.Success -> {
                    _uiState.value = UiState.Success(result.data)
                }
                is NetworkResult.Error -> {
                    _uiState.value = UiState.Error(result.message ?: "Registration failed")
                }
                is NetworkResult.Exception -> {
                    _uiState.value = UiState.Error(result.throwable.localizedMessage ?: "Network connection failed")
                }
                is NetworkResult.Loading -> {
                    _uiState.value = UiState.Loading
                }
            }
        }
    }

    fun resetState() {
        _uiState.value = null
    }
}
