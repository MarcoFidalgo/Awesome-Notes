package com.marcofidalgo.notes.navigation

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

@Serializable
sealed interface NotesRoute : NavKey {
    @Serializable
    data class NotesList(val userId: String) : NavKey

    @Serializable
    data class NoteDetail(val noteId: String? = null, val userId: String) : NavKey
}
