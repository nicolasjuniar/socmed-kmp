package com.example.socmed.shared

import io.ktor.client.*
import io.ktor.client.call.*
import io.ktor.client.plugins.contentnegotiation.*
import io.ktor.client.request.*
import io.ktor.http.*
import io.ktor.serialization.kotlinx.json.*
import kotlinx.serialization.json.Json

class PostApiService {
    private val client = HttpClient {
        install(ContentNegotiation) {
            json(Json {
                ignoreUnknownKeys = true
                isLenient = true
            })
        }
    }

    private val baseUrl = "http://10.233.68.237:8080/posts"

    suspend fun getPosts(): List<Post> {
        val response: ApiResponse<List<Post>> = client.get(baseUrl).body()
        return response.data ?: emptyList()
    }

    suspend fun createPost(text: String): Post {
        val response: ApiResponse<Post> = client.post(baseUrl) {
            contentType(ContentType.Application.Json)
            setBody(Post(text = text))
        }.body()
        return response.data ?: throw IllegalStateException("Data is null")
    }

    suspend fun updatePost(id: Int, text: String): Post {
        val response: ApiResponse<Post> = client.put("$baseUrl/$id") {
            contentType(ContentType.Application.Json)
            setBody(Post(id = id, text = text))
        }.body()
        return response.data ?: throw IllegalStateException("Data is null")
    }

    suspend fun deletePost(id: Int) {
        client.delete("$baseUrl/$id")
    }
}
