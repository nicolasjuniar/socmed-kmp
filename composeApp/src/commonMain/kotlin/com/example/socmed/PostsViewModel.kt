package com.example.socmed

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.socmed.shared.Post
import com.example.socmed.shared.PostApiService
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class PostsViewModel(
    private val apiService: PostApiService = PostApiService()
) : ViewModel() {

    private val _state = MutableStateFlow(PostsState())
    val state: StateFlow<PostsState> = _state.asStateFlow()

    private val _effect = MutableSharedFlow<PostsEffect>()
    val effect: SharedFlow<PostsEffect> = _effect.asSharedFlow()

    init {
        onEvent(PostsEvent.LoadPosts)
    }

    fun onEvent(event: PostsEvent) {
        when (event) {
            is PostsEvent.LoadPosts -> loadPosts()
            is PostsEvent.CreatePost -> createPost(event.text)
            is PostsEvent.UpdatePost -> updatePost(event.id, event.text)
            is PostsEvent.DeletePost -> deletePost(event.id)
            is PostsEvent.OpenCreateSheet -> {
                _state.update { it.copy(editingPost = null, textInput = "", showBottomSheet = true) }
            }
            is PostsEvent.OpenEditSheet -> {
                _state.update { it.copy(editingPost = event.post, textInput = event.post.text, showBottomSheet = true) }
            }
            is PostsEvent.CloseSheet -> {
                _state.update { it.copy(showBottomSheet = false, editingPost = null, textInput = "") }
            }
            is PostsEvent.UpdateTextInput -> {
                _state.update { it.copy(textInput = event.text) }
            }
            is PostsEvent.RequestDeletePost -> {
                _state.update { it.copy(postToDelete = event.post) }
            }
            is PostsEvent.DismissError -> {
                _state.update { it.copy(errorMessage = null) }
            }
        }
    }

    private fun loadPosts() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, errorMessage = null) }
            try {
                val fetched = apiService.getPosts()
                _state.update { it.copy(posts = fetched, isLoading = false) }
            } catch (e: Exception) {
                _state.update { it.copy(errorMessage = e.localizedMessage ?: "Failed to connect to API", isLoading = false) }
            }
        }
    }

    private fun createPost(text: String) {
        if (text.isBlank()) return
        viewModelScope.launch {
            try {
                val created = apiService.createPost(text)
                _state.update {
                    it.copy(
                        posts = it.posts + created,
                        showBottomSheet = false,
                        textInput = "",
                        editingPost = null
                    )
                }
            } catch (e: Exception) {
                _state.update { it.copy(errorMessage = e.localizedMessage ?: "Failed to create post") }
            }
        }
    }

    private fun updatePost(id: Int, text: String) {
        if (text.isBlank()) return
        viewModelScope.launch {
            try {
                val updated = apiService.updatePost(id, text)
                _state.update { currentState ->
                    currentState.copy(
                        posts = currentState.posts.map { if (it.id == id) updated else it },
                        showBottomSheet = false,
                        textInput = "",
                        editingPost = null
                    )
                }
            } catch (e: Exception) {
                _state.update { it.copy(errorMessage = e.localizedMessage ?: "Failed to update post") }
            }
        }
    }

    private fun deletePost(id: Int) {
        viewModelScope.launch {
            try {
                apiService.deletePost(id)
                _state.update { currentState ->
                    currentState.copy(
                        posts = currentState.posts.filter { it.id != id },
                        postToDelete = null
                    )
                }
            } catch (e: Exception) {
                _state.update { it.copy(errorMessage = e.localizedMessage ?: "Failed to delete post", postToDelete = null) }
            }
        }
    }
}
