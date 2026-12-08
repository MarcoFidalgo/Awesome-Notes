package com.marcofidalgo.network.data.remote.api

import com.marcofidalgo.network.data.remote.dto.CreateNoteRequest
import com.marcofidalgo.network.data.remote.dto.NoteResponse
import com.marcofidalgo.network.data.remote.dto.UpdateNoteRequest
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

interface NotesApi {

    @POST("api/v1/notes")
    suspend fun createNote(
        @Header("X-User-Id") userId: String,
        @Body request: CreateNoteRequest
    ): Response<NoteResponse>

    @GET("api/v1/notes")
    suspend fun getNotes(
        @Header("X-User-Id") userId: String
    ): Response<List<NoteResponse>>

    @GET("api/v1/notes/{id}")
    suspend fun getNoteById(
        @Path("id") id: String,
        @Header("X-User-Id") userId: String
    ): Response<NoteResponse>

    @PUT("api/v1/notes/{id}")
    suspend fun updateNote(
        @Path("id") id: String,
        @Header("X-User-Id") userId: String,
        @Body request: UpdateNoteRequest
    ): Response<NoteResponse>

    @DELETE("api/v1/notes/{id}")
    suspend fun deleteNote(
        @Path("id") id: String,
        @Header("X-User-Id") userId: String
    ): Response<Unit>
}
