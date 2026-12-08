package com.marcofidalgo.notes.navigation

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

@Serializable
sealed interface NotesRoute : NavKey {
    @Serializable
    data object NotesList : NavKey

    @Serializable
    data class NoteDetail(val noteId: String? = null) : NavKey
}