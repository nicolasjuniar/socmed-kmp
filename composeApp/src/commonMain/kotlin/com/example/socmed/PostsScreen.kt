package com.example.socmed

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PostsScreen(
    viewModel: PostsViewModel = viewModel { PostsViewModel() }
) {
    val state by viewModel.state.collectAsState()

    val sheetState = rememberModalBottomSheetState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Ktor API Posts CRUD (MVI)") }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = {
                viewModel.onEvent(PostsEvent.OpenCreateSheet)
            }) {
                Text("+", style = MaterialTheme.typography.headlineMedium)
            }
        }
    ) { paddingValues ->
        Box(modifier = Modifier.fillMaxSize().padding(paddingValues)) {
            when {
                state.isLoading -> {
                    CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                }
                state.errorMessage != null -> {
                    Column(
                        modifier = Modifier.align(Alignment.Center).padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(text = "Error: ${state.errorMessage}", color = MaterialTheme.colorScheme.error)
                        Spacer(modifier = Modifier.height(8.dp))
                        Button(onClick = {
                            viewModel.onEvent(PostsEvent.LoadPosts)
                        }) {
                            Text("Retry")
                        }
                    }
                }
                state.posts.isEmpty() -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text(text = "No posts found. Tap + to add one!", style = MaterialTheme.typography.bodyLarge)
                    }
                }
                else -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize().padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(state.posts, key = { it.id ?: it.hashCode() }) { post ->
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                elevation = CardDefaults.cardElevation(2.dp)
                            ) {
                                Column(
                                    modifier = Modifier.fillMaxWidth().padding(16.dp)
                                ) {
                                    Text(
                                        text = post.text,
                                        style = MaterialTheme.typography.bodyLarge
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.End
                                    ) {
                                        TextButton(onClick = {
                                            viewModel.onEvent(PostsEvent.OpenEditSheet(post))
                                        }) {
                                            Text("Edit")
                                        }
                                        Spacer(modifier = Modifier.width(8.dp))
                                        TextButton(
                                            onClick = { viewModel.onEvent(PostsEvent.RequestDeletePost(post)) },
                                            colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)
                                        ) {
                                            Text("Delete")
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            if (state.showBottomSheet) {
                ModalBottomSheet(
                    onDismissRequest = { viewModel.onEvent(PostsEvent.CloseSheet) },
                    sheetState = sheetState
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp)
                            .navigationBarsPadding()
                            .imePadding(),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Text(
                            text = if (state.editingPost == null) "Create New Post" else "Update Post",
                            style = MaterialTheme.typography.titleLarge
                        )

                        OutlinedTextField(
                            value = state.textInput,
                            onValueChange = { viewModel.onEvent(PostsEvent.UpdateTextInput(it)) },
                            label = { Text("Post text") },
                            modifier = Modifier.fillMaxWidth(),
                            maxLines = 5
                        )

                        Button(
                            onClick = {
                                if (state.textInput.isNotBlank()) {
                                    if (state.editingPost == null) {
                                        viewModel.onEvent(PostsEvent.CreatePost(state.textInput.trim()))
                                    } else {
                                        state.editingPost?.id?.let { id ->
                                            viewModel.onEvent(PostsEvent.UpdatePost(id, state.textInput.trim()))
                                        }
                                    }
                                }
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(if (state.editingPost == null) "Publish" else "Save Changes")
                        }

                        Spacer(modifier = Modifier.height(16.dp))
                    }
                }
            }

            if (state.postToDelete != null) {
                AlertDialog(
                    onDismissRequest = { viewModel.onEvent(PostsEvent.RequestDeletePost(null)) },
                    title = { Text("Delete Post") },
                    text = { Text("Are you sure you want to delete this post?") },
                    confirmButton = {
                        TextButton(
                            onClick = {
                                state.postToDelete?.id?.let { id ->
                                    viewModel.onEvent(PostsEvent.DeletePost(id))
                                }
                            },
                            colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)
                        ) {
                            Text("Delete")
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = { viewModel.onEvent(PostsEvent.RequestDeletePost(null)) }) {
                            Text("Cancel")
                        }
                    }
                )
            }
        }
    }
}
