package com.marcofidalgo.designsystem

sealed interface UiEffect {
    data class ShowSnackbar(val message: UiText) : UiEffect
}
