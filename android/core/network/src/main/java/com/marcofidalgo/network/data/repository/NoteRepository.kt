package com.marcofidalgo.network.data.repository

import com.marcofidalgo.network.data.remote.dto.CreateNoteRequest
import com.marcofidalgo.network.data.remote.dto.NoteResponse
import com.marcofidalgo.network.data.remote.dto.UpdateNoteRequest
import com.marcofidalgo.network.data.remote.util.NetworkResult

interface NoteRepository {
    suspend fun createNote(
        userId: String,
        request: CreateNoteRequest
    ): NetworkResult<NoteResponse>

    suspend fun createNote(
        userId: String,
        title: String,
        content: String? = null,
        latitude: Double? = null,
        longitude: Double? = null
    ): NetworkResult<NoteResponse>

    suspend fun getNotes(userId: String): NetworkResult<List<NoteResponse>>

    suspend fun getNoteById(id: String, userId: String): NetworkResult<NoteResponse>

    suspend fun updateNote(
        id: String,
        userId: String,
        request: UpdateNoteRequest
    ): NetworkResult<NoteResponse>

    suspend fun updateNote(
        id: String,
        userId: String,
        title: String,
        content: String? = null,
        latitude: Double? = null,
        longitude: Double? = null
    ): NetworkResult<NoteResponse>

    suspend fun deleteNote(id: String, userId: String): NetworkResult<Unit>
}
