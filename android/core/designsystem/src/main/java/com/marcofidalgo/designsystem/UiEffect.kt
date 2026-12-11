package com.marcofidalgo.designsystem

sealed interface UiEffect {
    data object NavigateBack : UiEffect
    data class ShowSnackbar(val message: UiText) : UiEffect
}
