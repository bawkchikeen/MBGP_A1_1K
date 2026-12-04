package com.nyp.scaffoldingapp.ui.forum

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.nyp.scaffoldingapp.data.ForumPost

@Composable
fun ForumPostCard(
    post: ForumPost,
    isLiked: Boolean,
    isLikePending: Boolean,
    likeEnabled: Boolean,
    likedCommentIds: Set<Int>,
    pendingLikeTarget: String?,
    isCommentSubmitting: Boolean,
    onLikeClick: () -> Unit,
    onCommentLikeClick: (Int) -> Unit,
    onCommentSubmit: (String, Int?) -> Unit,
    actionError: String?,
    modifier: Modifier = Modifier
) {
    var commentsExpanded by remember(post.id) {
        mutableStateOf(false)
    }

    var commentText by remember(post.id) {
        mutableStateOf("")
    }

    var replyToCommentId by remember(post.id) {
        mutableStateOf<Int?>(null)
    }

    var commentError by remember(post.id) {
        mutableStateOf<String?>(null)
    }

    // Clear the input only after a successful submission.
    var wasSubmitting by remember(post.id) {
        mutableStateOf(false)
    }

    LaunchedEffect(isCommentSubmitting, actionError) {
        if (wasSubmitting && !isCommentSubmitting && actionError == null) {
            commentText = ""
            replyToCommentId = null
            commentError = null
        }

        wasSubmitting = isCommentSubmitting
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .animateContentSize()
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = post.title,
                style = MaterialTheme.typography.titleMedium
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = "By ${post.username} • ${post.tag}",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = post.description,
                style = MaterialTheme.typography.bodyMedium
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Post like and comment controls.
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                TextButton(
                    onClick = onLikeClick,
                    enabled = likeEnabled
                ) {
                    if (isLikePending) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            strokeWidth = 2.dp
                        )
                    } else {
                        Text(
                            text = if (isLiked) "♥" else "♡",
                            color = if (isLiked) {
                                MaterialTheme.colorScheme.error
                            } else {
                                MaterialTheme.colorScheme.onSurface
                            }
                        )
                    }

                    Spacer(modifier = Modifier.width(6.dp))
                    Text("${post.likes}")
                }

                TextButton(
                    onClick = {
                        commentsExpanded = !commentsExpanded
                    }
                ) {
                    Text(
                        if (commentsExpanded) {
                            "Hide comments (${post.comments.size})"
                        } else {
                            "Comments (${post.comments.size})"
                        }
                    )
                }
            }

            AnimatedVisibility(visible = commentsExpanded) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp)
                ) {
                    HorizontalDivider()

                    if (post.comments.isEmpty()) {
                        Text(
                            text = "No comments yet.",
                            modifier = Modifier.padding(vertical = 12.dp),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    // Display existing comments.
                    post.comments.forEach { comment ->
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(
                                    start = if (comment.parentCommentId != null) {
                                        20.dp
                                    } else {
                                        0.dp
                                    },
                                    top = 8.dp,
                                    bottom = 8.dp
                                )
                        ) {
                            Text(
                                text = comment.username,
                                style = MaterialTheme.typography.labelMedium
                            )

                            Text(
                                text = comment.text,
                                style = MaterialTheme.typography.bodyMedium
                            )

                            Row(
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                val commentIsLiked =
                                    comment.id in likedCommentIds

                                val commentLikeIsPending =
                                    pendingLikeTarget == "comment_${comment.id}"

                                TextButton(
                                    onClick = {
                                        onCommentLikeClick(comment.id)
                                    },
                                    enabled = likeEnabled
                                ) {
                                    if (commentLikeIsPending) {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(14.dp),
                                            strokeWidth = 2.dp
                                        )
                                    } else {
                                        Text(
                                            text = if (commentIsLiked) "♥" else "♡",
                                            color = if (commentIsLiked) {
                                                MaterialTheme.colorScheme.error
                                            } else {
                                                MaterialTheme.colorScheme.onSurface
                                            }
                                        )
                                    }

                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("${comment.likes}")
                                }

                                TextButton(
                                    onClick = {
                                        replyToCommentId = comment.id
                                        commentsExpanded = true
                                    }
                                ) {
                                    Text("Reply")
                                }
                            }
                        }

                        HorizontalDivider(
                            color = MaterialTheme.colorScheme.outlineVariant
                        )
                    }

                    // Reply indicator.
                    val replyToComment = post.comments.find {
                        it.id == replyToCommentId
                    }

                    if (replyToComment != null) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Replying to ${replyToComment.username}",
                                style = MaterialTheme.typography.labelMedium
                            )

                            Spacer(modifier = Modifier.weight(1f))

                            TextButton(
                                onClick = {
                                    replyToCommentId = null
                                }
                            ) {
                                Text("Cancel")
                            }
                        }
                    }

                    // New comment input.
                    OutlinedTextField(
                        value = commentText,
                        onValueChange = { newText ->
                            commentText = newText

                            commentError = when {
                                newText.length > 300 ->
                                    "Comment cannot exceed 300 characters."

                                newText.isNotBlank() && newText.length < 3 ->
                                    "Comment must be at least 3 characters."

                                else -> null
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        label = {
                            Text(
                                if (replyToCommentId == null) {
                                    "Write a comment"
                                } else {
                                    "Write a reply"
                                }
                            )
                        },
                        supportingText = {
                            Text("${commentText.length}/300")
                        },
                        isError = commentError != null,
                        enabled = !isCommentSubmitting
                    )

                    if (commentError != null) {
                        Text(
                            text = commentError?:"null",
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Button(
                        onClick = {
                            when {
                                commentText.isBlank() -> {
                                    commentError = "Please enter a comment."
                                }

                                commentText.trim().length < 3 -> {
                                    commentError =
                                        "Comment must be at least 3 characters."
                                }

                                commentText.length > 300 -> {
                                    commentError =
                                        "Comment cannot exceed 300 characters."
                                }

                                else -> {
                                    onCommentSubmit(
                                        commentText,
                                        replyToCommentId
                                    )
                                }
                            }
                        },
                        enabled = !isCommentSubmitting &&
                                commentError == null &&
                                commentText.isNotBlank()
                    ) {
                        if (isCommentSubmitting) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(16.dp),
                                strokeWidth = 2.dp
                            )
                        } else {
                            Text("Submit")
                        }
                    }
                }
            }
        }
    }
}
