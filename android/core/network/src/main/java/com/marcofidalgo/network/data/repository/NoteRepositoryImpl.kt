package com.marcofidalgo.network.data.repository

import com.marcofidalgo.network.data.remote.api.NotesApi
import com.marcofidalgo.network.data.remote.dto.CreateNoteRequest
import com.marcofidalgo.network.data.remote.dto.NoteResponse
import com.marcofidalgo.network.data.remote.dto.UpdateNoteRequest
import com.marcofidalgo.network.data.remote.util.NetworkResult
import com.marcofidalgo.network.data.remote.util.safeApiCall
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class NoteRepositoryImpl @Inject constructor(
    private val notesApi: NotesApi
) : NoteRepository {

    override suspend fun createNote(
        userId: String,
        request: CreateNoteRequest
    ): NetworkResult<NoteResponse> {
        return safeApiCall { notesApi.createNote(userId = userId, request = request) }
    }

    override suspend fun createNote(
        userId: String,
        title: String,
        content: String?,
        latitude: Double?,
        longitude: Double?
    ): NetworkResult<NoteResponse> {
        return createNote(
            userId = userId,
            request = CreateNoteRequest(
                title = title,
                content = content,
                latitude = latitude,
                longitude = longitude
            )
        )
    }

    override suspend fun getNotes(userId: String): NetworkResult<List<NoteResponse>> {
        return safeApiCall { notesApi.getNotes(userId = userId) }
    }

    override suspend fun getNoteById(id: String, userId: String): NetworkResult<NoteResponse> {
        return safeApiCall { notesApi.getNoteById(id = id, userId = userId) }
    }

    override suspend fun updateNote(
        id: String,
        userId: String,
        request: UpdateNoteRequest
    ): NetworkResult<NoteResponse> {
        return safeApiCall { notesApi.updateNote(id = id, userId = userId, request = request) }
    }

    override suspend fun updateNote(
        id: String,
        userId: String,
        title: String,
        content: String?,
        latitude: Double?,
        longitude: Double?
    ): NetworkResult<NoteResponse> {
        return updateNote(
            id = id,
            userId = userId,
            request = UpdateNoteRequest(
                title = title,
                content = content,
                latitude = latitude,
                longitude = longitude
            )
        )
    }

    override suspend fun deleteNote(id: String, userId: String): NetworkResult<Unit> {
        return safeApiCall { notesApi.deleteNote(id = id, userId = userId) }
    }
}
