package com.marcofidalgo.auth.navigation

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

@Serializable
sealed interface AuthRoute : NavKey {
    @Serializable
    data object Login : NavKey

    @Serializable
    data object Register : NavKey
}