package com.example.socmed.shared

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class Post(
    @SerialName("id") val id: Int? = null,
    @SerialName("text") val text: String
)

@Serializable
data class ApiResponse<T>(
    @SerialName("message") val message: String,
    @SerialName("data") val data: T? = null
)
