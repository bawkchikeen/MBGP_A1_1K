
package com.nyp.scaffoldingapp.ui.forum

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import androidx.lifecycle.viewmodel.compose.viewModel

@Preview(showBackground = true)
@Composable
fun ForumScreen(
    modifier: Modifier = Modifier,
    viewModel: ForumViewModel = viewModel(),
) {
    // Observe the ViewModel's states.
    val state by viewModel.state.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val selectedTag by viewModel.selectedTag.collectAsState()
    val sortOrder by viewModel.sortOrder.collectAsState()
    val pendingLikeTarget by viewModel.pendingLikeTarget.collectAsState()
    val pendingCommentPostId by viewModel.pendingCommentPostId.collectAsState()
    val actionError by viewModel.actionError.collectAsState()
    var showCreatePostDialog by rememberSaveable {mutableStateOf(false)}
    val validationErrors by viewModel.validationErrors.collectAsState()
    val isSubmittingPost by viewModel.isSubmittingPost.collectAsState()

    // These functions read the latest values from the ViewModel.
    val availableTags = viewModel.getAvailableTags()
    val posts = viewModel.getFilteredPosts()

    val forumData = when (state) {
        is ForumUiState.Ready ->
            (state as ForumUiState.Ready).data
        is ForumUiState.Loading ->
            (state as ForumUiState.Loading).previousData
        is ForumUiState.Failed ->
            (state as ForumUiState.Failed).previousData
    }

    val likedPostIds = forumData?.likedPostIds ?: emptySet()

    val hasPreviousData = when (state) {
        is ForumUiState.Ready -> true
        is ForumUiState.Loading ->
            (state as ForumUiState.Loading).previousData != null
        is ForumUiState.Failed ->
            (state as ForumUiState.Failed).previousData != null
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Button(
            onClick = {
                showCreatePostDialog = true
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("＋ Create discussion")
        }

        Spacer(modifier = Modifier.height(4.dp))
        HorizontalDivider()

        // Search discussions.
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { viewModel.updateSearchQuery(it) },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Search discussions") },
            singleLine = true
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Filter by tag.
        Text(
            text = "Categories",
            style = MaterialTheme.typography.titleSmall
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            availableTags.forEach { tag ->
                FilterChip(
                    selected = selectedTag == tag,
                    onClick = { viewModel.selectTag(tag) },
                    label = { Text(tag) }
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Sort discussions.
        Row(modifier.zIndex(5f),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text("Sort by:")

            FilterChip(
                selected = sortOrder == ForumSortOrder.NEWEST,
                onClick = {
                    viewModel.updateSortOrder(ForumSortOrder.NEWEST)
                },
                label = { Text("Newest") }
            )

            FilterChip(
                selected = sortOrder == ForumSortOrder.POPULAR,
                onClick = {
                    viewModel.updateSortOrder(ForumSortOrder.POPULAR)
                },
                label = { Text("Popular") }
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Show loading or error information when appropriate.
        when (state) {
            is ForumUiState.Loading -> {
                if (!hasPreviousData) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                } else {
                    LinearProgressIndicator(
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            is ForumUiState.Failed -> {
                val error = state as ForumUiState.Failed

                Column {
                    Text(
                        text = error.message,
                        color = MaterialTheme.colorScheme.error
                    )

                    TextButton(
                        onClick = { viewModel.load() }
                    ) {
                        Text("Retry")
                    }
                }
            }

            is ForumUiState.Ready -> Unit
        }

        // Display the discussions.
        if (hasPreviousData) {
            if (posts.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Text("No discussions found.")
                }
            } else {
                if (actionError != null) {
                    Text(
                        text = actionError?:"null",
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(vertical = 8.dp)
                    )
                }
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(
                        items = posts,
                        key = { post -> post.id }
                    ) { post ->
                        ForumPostCard(
                            // Animate when Sorted
                            modifier = Modifier.animateItem(
                                fadeInSpec = null,
                                fadeOutSpec = null,
                            ).zIndex(-1f),
                            post = post,

                            // Post likes
                            isLiked = post.id in likedPostIds,
                            isLikePending = pendingLikeTarget == "post_${post.id}",

                            // Comment likes
                            likedCommentIds = forumData?.likedCommentIds ?: emptySet(),
                            pendingLikeTarget = pendingLikeTarget,

                            // Submission state
                            isCommentSubmitting = pendingCommentPostId == post.id,
                            actionError = actionError,

                            // Disable like buttons while another like request is running.
                            likeEnabled = pendingLikeTarget == null,

                            onLikeClick = {
                                viewModel.likePost(post.id)
                            },

                            onCommentLikeClick = { commentId ->
                                viewModel.likeComment(commentId)
                            },

                            onCommentSubmit = { text, parentCommentId ->
                                viewModel.addComment(
                                    postId = post.id,
                                    text = text,
                                    parentCommentId = parentCommentId
                                )
                            }
                        )
                    }
                }
            }
        } else if (state is ForumUiState.Failed) {
            // No previous data is available, so the error and retry
            // controls above are the only content to display.
            Spacer(modifier = Modifier.weight(1f))
        }
        if (showCreatePostDialog) {
            CreatePostDialog(
                availableTags = availableTags.filter { it != "All" },
                validationErrors = validationErrors,
                isSubmitting = isSubmittingPost,
                actionError = actionError,

                onTitleChange = { title ->
                    viewModel.validatePostTitle(title)
                },

                onDescriptionChange = { description ->
                    viewModel.validatePostDescription(description)
                },

                onTagChange = { tag ->
                    viewModel.validatePostTag(tag)
                },

                onSubmit = { title, description, tag ->
                    if (viewModel.isPostValid(title, description, tag)) {
                        viewModel.createPost(
                            title = title,
                            description = description,
                            tag = tag
                        )
                    }
                },

                onDismiss = {
                    showCreatePostDialog = false
                }
            )
        }
    }
}
