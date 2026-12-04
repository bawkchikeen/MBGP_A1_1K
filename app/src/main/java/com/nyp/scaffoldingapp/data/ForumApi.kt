package com.nyp.scaffoldingapp.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

object ForumApi {

    private const val ENDPOINT = "https://smywdm.mockapi.dog"
    private const val TIMEOUT_MS = 10_000

    // Retrieve all Forum data
    suspend fun fetchForum(): ForumData = withContext(Dispatchers.IO) {

        val connection = URL("$ENDPOINT/forum")
            .openConnection() as HttpURLConnection

        try {
            connection.requestMethod = "GET"
            connection.connectTimeout = TIMEOUT_MS
            connection.readTimeout = TIMEOUT_MS

            val responseCode = connection.responseCode

            if (responseCode !in 200..299) {
                throw Exception("Forum loading failed: HTTP $responseCode")
            }

            val response = connection.inputStream
                .bufferedReader()
                .use { it.readText() }

            val json = JSONObject(response)
            val postsArray = json.getJSONArray("posts")

            val posts = List(postsArray.length()) { index ->
                val postJson = postsArray.getJSONObject(index)

                val commentsArray = postJson.optJSONArray("comments")

                val comments = if (commentsArray != null) {
                    List(commentsArray.length()) { commentIndex ->
                        val commentJson =
                            commentsArray.getJSONObject(commentIndex)

                        ForumComment(
                            id = commentJson.getInt("id"),
                            username = commentJson.getString("username"),
                            text = commentJson.getString("text"),
                            likes = commentJson.optInt("likes", 0),
                            parentCommentId =
                                if (commentJson.isNull("parentCommentId")) {
                                    null
                                } else {
                                    commentJson.optInt("parentCommentId")
                                }
                        )
                    }
                } else {
                    emptyList()
                }

                ForumPost(
                    id = postJson.getInt("id"),
                    username = postJson.getString("username"),
                    title = postJson.getString("title"),
                    description = postJson.getString("description"),
                    tag = postJson.getString("tag"),
                    likes = postJson.optInt("likes", 0),
                    createdAt = postJson.getString("createdAt"),
                    comments = comments
                )
            }

            ForumData(posts = posts)

        } finally {
            connection.disconnect()
        }
    }

    // Create a new discussion
    suspend fun submitPost(
        userId: String,
        username: String,
        title: String,
        description: String,
        tag: String,
        createdAt: String
    ) = withContext(Dispatchers.IO) {

        val jsonBody = JSONObject().apply {
            put("userId", userId)
            put("username", username)
            put("title", title)
            put("description", description)
            put("tag", tag)
            put("likes", 0)
            put("createdAt", createdAt)
        }

        POSTJson("/forum/posts", jsonBody)
    }

    // Add a comment or reply to a discussion
    suspend fun submitComment(
        userId: String,
        postId: Int,
        username: String,
        text: String,
        parentCommentId: Int? = null
    ) = withContext(Dispatchers.IO) {

        val jsonBody = JSONObject().apply {
            put("userId", userId)
            put("postId", postId)
            put("username", username)
            put("text", text)
            put("likes", 0)

            if (parentCommentId == null) {
                put("parentCommentId", JSONObject.NULL)
            } else {
                put("parentCommentId", parentCommentId)
            }
        }

        POSTJson("/forum/comments", jsonBody)
    }

    // Like or unlike a post/comment
    suspend fun submitLike(
        userId: String,
        targetType: String,
        targetId: Int,
        action: String
    ) = withContext(Dispatchers.IO) {

        val jsonBody = JSONObject().apply {
            put("userId", userId)
            put("targetType", targetType)
            put("targetId", targetId)
            put("action", action)
        }

        POSTJson("/forum/likes", jsonBody)
    }

    // Reusable function for sending POST requests
    private fun POSTJson(
        path: String,
        jsonBody: JSONObject
    ) {
        val connection = URL("$ENDPOINT$path")
            .openConnection() as HttpURLConnection

        try {
            connection.requestMethod = "POST"
            connection.connectTimeout = TIMEOUT_MS
            connection.readTimeout = TIMEOUT_MS
            connection.setRequestProperty(
                "Content-Type",
                "application/json"
            )
            connection.doOutput = true

            connection.outputStream.use { output ->
                output.write(
                    jsonBody.toString().toByteArray(Charsets.UTF_8)
                )
            }

            val responseCode = connection.responseCode

            if (responseCode !in 200..299) {
                val errorMessage = connection.errorStream
                    ?.bufferedReader()
                    ?.use { it.readText() }

                throw Exception(
                    "Request failed: HTTP $responseCode. $errorMessage"
                )
            }

        } finally {
            connection.disconnect()
        }
    }
}
