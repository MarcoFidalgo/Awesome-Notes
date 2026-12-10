package com.marcofidalgo.auth.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.marcofidalgo.designsystem.UiEffect
import com.marcofidalgo.designsystem.UiState
import com.marcofidalgo.designsystem.UiText
import com.marcofidalgo.network.data.remote.dto.UserResponse
import com.marcofidalgo.network.data.remote.util.NetworkResult
import com.marcofidalgo.network.data.repository.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import javax.inject.Inject
import com.marcofidalgo.localisation.R as LR

@HiltViewModel
class RegisterViewModel @Inject constructor(
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<UiState<UserResponse>?>(null)
    val uiState: StateFlow<UiState<UserResponse>?> = _uiState.asStateFlow()

    private val _effect = Channel<UiEffect>(Channel.BUFFERED)
    val effect = _effect.receiveAsFlow()

    fun register(username: String, password: String, confirmPassword: String) {
        if (username.isBlank() || password.isBlank() || confirmPassword.isBlank()) {
            _uiState.value = UiState.Error(UiText.Resource(LR.string.auth_empty_fields))
            return
        }
        if (password != confirmPassword) {
            _uiState.value = UiState.Error(UiText.Resource(LR.string.auth_passwords_do_not_match))
            return
        }
        if (password.length < 8) {
            _uiState.value = UiState.Error(UiText.Resource(LR.string.auth_password_min_chars))
            return
        }

        viewModelScope.launch {
            _uiState.value = UiState.Loading
            when (val result = authRepository.register(username, password)) {
                is NetworkResult.Success -> {
                    _effect.send(UiEffect.ShowSnackbar(UiText.Resource(LR.string.registration_success)))
                    _uiState.value = UiState.Success(result.data)
                }

                is NetworkResult.Error -> {
                    _uiState.value = UiState.Error(UiText.Resource(LR.string.registration_failed))
                }

                is NetworkResult.Exception -> {
                    _uiState.value =
                        UiState.Error(UiText.Resource(LR.string.exception_network_connection_failed))
                }

                is NetworkResult.Loading -> {}
            }
        }
    }

    fun resetState() {
        _uiState.value = null
    }
}
