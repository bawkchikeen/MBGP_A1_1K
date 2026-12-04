package com.nyp.scaffoldingapp.data

data class ForumComment(
    val id: Int,
    val username: String,
    val text: String,
    val likes: Int = 0,
    val parentCommentId: Int? = null
)

data class ForumPost(
    val id: Int,
    val username: String,
    val title: String,
    val description: String,
    val tag: String,
    val likes: Int,
    val createdAt: String,
    val comments: List<ForumComment> = emptyList()
)

data class ForumData(
    val posts: List<ForumPost> = emptyList(),
    //Set doesn't allow dupes
    val likedPostIds: Set<Int> = emptySet(),
    val likedCommentIds: Set<Int> = emptySet()
)
