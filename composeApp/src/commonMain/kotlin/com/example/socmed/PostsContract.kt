package com.example.socmed

import com.example.socmed.shared.Post

sealed interface PostsEvent {
    data object LoadPosts : PostsEvent
    data class CreatePost(val text: String) : PostsEvent
    data class UpdatePost(val id: Int, val text: String) : PostsEvent
    data class DeletePost(val id: Int) : PostsEvent
    data object OpenCreateSheet : PostsEvent
    data class OpenEditSheet(val post: Post) : PostsEvent
    data object CloseSheet : PostsEvent
    data class UpdateTextInput(val text: String) : PostsEvent
    data class RequestDeletePost(val post: Post?) : PostsEvent
    data object DismissError : PostsEvent
}

data class PostsState(
    val posts: List<Post> = emptyList(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val showBottomSheet: Boolean = false,
    val editingPost: Post? = null,
    val textInput: String = "",
    val postToDelete: Post? = null
)

sealed interface PostsEffect {
    data class ShowToast(val message: String) : PostsEffect
}
