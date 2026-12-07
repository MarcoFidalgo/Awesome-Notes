package com.marcofidalgo.awesomenotes.navigation

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

@Serializable
sealed interface AppRoute : NavKey {

    @Serializable
    data object Login : AppRoute

    @Serializable
    data object Register : AppRoute

    @Serializable
    data object NotesList : AppRoute

    @Serializable
    data class NoteDetail(val noteId: String? = null) : AppRoute
}
