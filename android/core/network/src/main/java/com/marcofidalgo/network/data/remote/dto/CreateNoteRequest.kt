package com.marcofidalgo.network.data.remote.dto

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class CreateNoteRequest(
    @field:Json(name = "title")
    val title: String,
    @field:Json(name = "content")
    val content: String? = null,
    @field:Json(name = "latitude")
    val latitude: Double? = null,
    @field:Json(name = "longitude")
    val longitude: Double? = null
)
