package com.marcofidalgo.auth.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.marcofidalgo.designsystem.UiState
import com.marcofidalgo.designsystem.UiText
import com.marcofidalgo.network.data.remote.dto.UserResponse
import com.marcofidalgo.network.data.remote.util.NetworkResult
import com.marcofidalgo.network.data.repository.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject
import com.marcofidalgo.localisation.R as LR

@HiltViewModel
class LoginViewModel @Inject constructor(
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<UiState<UserResponse>?>(null)
    val uiState: StateFlow<UiState<UserResponse>?> = _uiState.asStateFlow()

    fun login(username: String, password: String) {
        if (username.isBlank() || password.isBlank()) {
            _uiState.value = UiState.Error(UiText.Resource(LR.string.auth_empty_username_password))
            return
        }

        viewModelScope.launch {
            _uiState.value = UiState.Loading
            when (val result = authRepository.login(username, password)) {
                is NetworkResult.Success -> {
                    _uiState.value = UiState.Success(result.data)
                }

                is NetworkResult.Error -> {
                    val message = when (result.code) {
                        401 -> UiText.Resource(LR.string.auth_invalid_username_password)
                        else -> UiText.Resource(LR.string.auth_authentication_failed)
                    }
                    _uiState.value = UiState.Error(message)
                }

                is NetworkResult.Exception -> {
                    _uiState.value = UiState.Error(
                        UiText.Resource(LR.string.exception_network_connection_failed)
                    )
                }

                is NetworkResult.Loading -> {}
            }
        }
    }

    fun resetState() {
        _uiState.value = null
    }
}
