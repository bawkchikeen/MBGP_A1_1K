package com.nyp.scaffoldingapp.ui.forum

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nyp.scaffoldingapp.data.ForumApi
import com.nyp.scaffoldingapp.data.ForumData
import com.nyp.scaffoldingapp.data.ForumComment
import com.nyp.scaffoldingapp.data.ForumPost
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.time.LocalDateTime

class ForumViewModel : ViewModel()
{

    private val _state = MutableStateFlow<ForumUiState>(
        ForumUiState.Loading()
    )
    val state: StateFlow<ForumUiState> = _state

    private val _validationErrors = MutableStateFlow(ForumValidationErrors())
    val validationErrors: StateFlow<ForumValidationErrors> = _validationErrors

    private val _isSubmittingPost = MutableStateFlow(false)
    val isSubmittingPost: StateFlow<Boolean> = _isSubmittingPost

    private val _pendingCommentPostId = MutableStateFlow<Int?>(null)
    val pendingCommentPostId: StateFlow<Int?> = _pendingCommentPostId

    private val _pendingLikeTarget = MutableStateFlow<String?>(null)
    val pendingLikeTarget: StateFlow<String?> = _pendingLikeTarget

    private val _actionError = MutableStateFlow<String?>(null)
    val actionError: StateFlow<String?> = _actionError

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery

    private val _selectedTag = MutableStateFlow("All")
    val selectedTag: StateFlow<String> = _selectedTag

    private val _sortOrder = MutableStateFlow(ForumSortOrder.NEWEST)
    val sortOrder: StateFlow<ForumSortOrder> = _sortOrder

    private var isLoading = false

    init
    {
        load()
    }

    fun load()
    {
        if (isLoading) return

        val previousData = when (val current = _state.value)
        {
            is ForumUiState.Ready -> current.data
            is ForumUiState.Loading -> current.previousData
            is ForumUiState.Failed -> current.previousData
        }

        viewModelScope.launch {
            isLoading = true
            _state.value = ForumUiState.Loading(previousData)

            try
            {
                val response = ForumApi.fetchForum()

                // Preserve likes made locally before refreshing.
                val likedPosts = previousData?.likedPostIds ?: emptySet()
                val likedComments = previousData?.likedCommentIds ?: emptySet()

                val updatedPosts = response.posts.map { post ->
                    post.copy(
                        likes = post.likes + if (post.id in likedPosts) 1 else 0,
                        comments = post.comments.map { comment ->
                            comment.copy(
                                likes = comment.likes + if (comment.id in likedComments) 1 else 0
                            )
                        })
                }

                _state.value = ForumUiState.Ready(
                    ForumData(
                        posts = updatedPosts,
                        likedPostIds = likedPosts,
                        likedCommentIds = likedComments
                    )
                )

                _actionError.value = null

            }
            catch (e: CancellationException)
            {
                throw e
            }
            catch (e: Exception)
            {
                Log.e("ForumViewModel", "Failed to load Forum", e)

                _state.value = ForumUiState.Failed(
                    message = "Unable to load discussions. Check your connection and try again.",
                    previousData = previousData
                )
            }
            finally
            {
                isLoading = false
            }
        }
    }

    private fun updateData(
        transform: (ForumData) -> ForumData
    )
    {
        val data = when (val current = _state.value)
        {
            is ForumUiState.Ready -> current.data
            is ForumUiState.Loading -> current.previousData
            is ForumUiState.Failed -> current.previousData
        } ?: return

        _state.value = ForumUiState.Ready(transform(data))
    }

    fun validatePostTitle(value: String, showRequired: Boolean = false) {
        val error = when {
            value.isBlank() && showRequired ->
                "Title is required."
            value.isNotBlank() && value.length < 5 ->
                "Title must contain at least 5 characters."
            value.length > 80 ->
                "Title cannot exceed 80 characters."
            else -> null
        }

        _validationErrors.value =
            _validationErrors.value.copy(title = error)
    }

    fun validatePostDescription(
        value: String,
        showRequired: Boolean = false
    ) {
        val error = when {
            value.isBlank() && showRequired ->
                "Description is required."
            value.isNotBlank() && value.length < 10 ->
                "Description must contain at least 10 characters."
            value.length > 500 ->
                "Description cannot exceed 500 characters."
            else -> null
        }

        _validationErrors.value =
            _validationErrors.value.copy(description = error)
    }

    fun validatePostTag(value: String) {
        val error = if (value.isBlank()) {
            "Please select a tag."
        } else {
            null
        }

        _validationErrors.value =
            _validationErrors.value.copy(tag = error)
    }

    fun validateComment(
        value: String,
        showRequired: Boolean = false
    ) {
        val error = when {
            value.isBlank() && showRequired ->
                "Comment cannot be empty."
            value.isNotBlank() && value.length < 3 ->
                "Comment must contain at least 3 characters."
            value.length > 300 ->
                "Comment cannot exceed 300 characters."
            else -> null
        }

        _validationErrors.value =
            _validationErrors.value.copy(comment = error)
    }

    fun isPostValid(
        title: String,
        description: String,
        tag: String
    ): Boolean {
        validatePostTitle(title, showRequired = true)
        validatePostDescription(description, showRequired = true)
        validatePostTag(tag)

        val errors = _validationErrors.value

        return errors.title == null &&
                errors.description == null &&
                errors.tag == null
    }


    fun createPost(
        title: String,
        description: String,
        tag: String
    ) {
        if (_isSubmittingPost.value) return

        if (!isPostValid(title, description, tag)) return

        if (_state.value !is ForumUiState.Ready) {
            _actionError.value = "Forum data is not ready. Please refresh."
            return
        }

        viewModelScope.launch {
            _isSubmittingPost.value = true
            _actionError.value = null

            try {
                val username = "You"

                val createdAt = LocalDateTime.now().toString()

                ForumApi.submitPost(
                    userId = "user_001",
                    username = username,
                    title = title.trim(),
                    description = description.trim(),
                    tag = tag,
                    createdAt = createdAt
                )

                updateData { data ->
                    val nextId =
                        (data.posts.maxOfOrNull { it.id } ?: 0) + 1

                    val newPost = ForumPost(
                        id = nextId,
                        username = username,
                        title = title.trim(),
                        description = description.trim(),
                        tag = tag,
                        likes = 0,
                        createdAt = createdAt
                    )

                    data.copy(posts = listOf(newPost) + data.posts)
                }

                _validationErrors.value = ForumValidationErrors()

            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("ForumViewModel", "Failed to create post", e)
                _actionError.value =
                    "Unable to create discussion. Please try again."
            } finally {
                _isSubmittingPost.value = false
            }
        }
    }

    fun addComment(
        postId: Int,
        text: String,
        parentCommentId: Int? = null
    ) {
        if (_pendingCommentPostId.value != null) return

        validateComment(text, showRequired = true)

        if (_validationErrors.value.comment != null) return

        if (_state.value !is ForumUiState.Ready) {
            _actionError.value = "Forum data is not ready. Please refresh."
            return
        }

        viewModelScope.launch {
            _pendingCommentPostId.value = postId
            _actionError.value = null

            try {
                val username = "You"

                ForumApi.submitComment(
                    userId = "user_001",
                    postId = postId,
                    username = username,
                    text = text.trim(),
                    parentCommentId = parentCommentId
                )

                updateData { data ->
                    val nextId = (
                            data.posts
                                .flatMap { it.comments }
                                .maxOfOrNull { it.id } ?: 0
                            ) + 1

                    val newComment = ForumComment(
                        id = nextId,
                        username = username,
                        text = text.trim(),
                        likes = 0,
                        parentCommentId = parentCommentId
                    )

                    data.copy(
                        posts = data.posts.map { post ->
                            if (post.id == postId) {
                                post.copy(
                                    comments = post.comments + newComment
                                )
                            } else {
                                post
                            }
                        }
                    )
                }

                _validationErrors.value =
                    _validationErrors.value.copy(comment = null)

            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("ForumViewModel", "Failed to add comment", e)
                _actionError.value =
                    "Unable to post comment. Please try again."
            } finally {
                _pendingCommentPostId.value = null
            }
        }
    }


    fun likePost(postId: Int) {
        toggleLike("post", postId)
    }

    fun likeComment(commentId: Int) {
        toggleLike("comment", commentId)
    }

    private fun toggleLike(
        targetType: String,
        targetId: Int
    ) {
        if (_pendingLikeTarget.value != null) return

        val currentData = (_state.value as? ForumUiState.Ready)?.data
            ?: return

        val isCurrentlyLiked = when (targetType) {
            "post" -> targetId in currentData.likedPostIds
            "comment" -> targetId in currentData.likedCommentIds
            else -> return
        }

        val action = if (isCurrentlyLiked) "unlike" else "like"

        val pendingKey = "${targetType}_$targetId"

        viewModelScope.launch {
            _pendingLikeTarget.value = pendingKey
            _actionError.value = null

            try {
                ForumApi.submitLike(
                    userId = "user_001",
                    targetType = targetType,
                    targetId = targetId,
                    action = action
                )

                updateData { data ->
                    if (targetType == "post") {
                        val updatedLikedPosts =
                            if (isCurrentlyLiked) {
                                data.likedPostIds - targetId
                            } else {
                                data.likedPostIds + targetId
                            }

                        data.copy(
                            posts = data.posts.map { post ->
                                if (post.id == targetId) {
                                    post.copy(
                                        likes = (
                                                post.likes +
                                                        if (isCurrentlyLiked) -1 else 1
                                                ).coerceAtLeast(0)
                                    )
                                } else {
                                    post
                                }
                            },
                            likedPostIds = updatedLikedPosts
                        )
                    } else {
                        val updatedLikedComments =
                            if (isCurrentlyLiked) {
                                data.likedCommentIds - targetId
                            } else {
                                data.likedCommentIds + targetId
                            }

                        data.copy(
                            posts = data.posts.map { post ->
                                post.copy(
                                    comments = post.comments.map { comment ->
                                        if (comment.id == targetId) {
                                            comment.copy(
                                                likes = (
                                                        comment.likes +
                                                                if (isCurrentlyLiked) -1 else 1
                                                        ).coerceAtLeast(0)
                                            )
                                        } else {
                                            comment
                                        }
                                    }
                                )
                            },
                            likedCommentIds = updatedLikedComments
                        )
                    }
                }

            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("ForumViewModel", "Failed to update like", e)
                _actionError.value =
                    "Unable to update like. Please try again."
            } finally {
                _pendingLikeTarget.value = null
            }
        }
    }


    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun selectTag(tag: String) {
        _selectedTag.value = tag
    }

    fun updateSortOrder(order: ForumSortOrder) {
        _sortOrder.value = order
    }

    fun getAvailableTags(): List<String> {
        val data = when (val current = _state.value) {
            is ForumUiState.Ready -> current.data
            is ForumUiState.Loading -> current.previousData
            is ForumUiState.Failed -> current.previousData
        }

        return listOf("All") +
                (data?.posts?.map { it.tag }?.distinct()?.sorted()
                    ?: emptyList())
    }

    fun getFilteredPosts(): List<ForumPost> {
        val data = when (val current = _state.value) {
            is ForumUiState.Ready -> current.data
            is ForumUiState.Loading -> current.previousData
            is ForumUiState.Failed -> current.previousData
        } ?: return emptyList()

        val query = _searchQuery.value.trim()

        val filteredPosts = data.posts.filter { post ->
            val matchesSearch =
                post.title.contains(query, ignoreCase = true) ||
                        post.description.contains(query, ignoreCase = true) ||
                        post.username.contains(query, ignoreCase = true)

            val matchesTag =
                _selectedTag.value == "All" ||
                        post.tag == _selectedTag.value

            matchesSearch && matchesTag
        }

        return when (_sortOrder.value) {
            ForumSortOrder.NEWEST ->
                filteredPosts.sortedByDescending { it.createdAt }

            ForumSortOrder.POPULAR ->
                filteredPosts.sortedByDescending { it.likes }
        }
    }
}

