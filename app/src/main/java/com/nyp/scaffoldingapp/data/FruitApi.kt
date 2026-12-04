package com.nyp.scaffoldingapp.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

data class FruitApiResponse(
    val fruits: List<Fruit>, val dailyFruitByDate: Map<String, Int>
)

object FruitApi
{

    private const val ENDPOINT = "https://smywdm.mockapi.dog"
    private const val TIMEOUT_MS = 10_000

    suspend fun fetchFruits(): FruitApiResponse = withContext(Dispatchers.IO) {

        val connection = (URL(ENDPOINT).openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = TIMEOUT_MS
            readTimeout = TIMEOUT_MS
        }
        try
        {
            val body = connection.inputStream.bufferedReader().use { it.readText() }
            parse(body)
        }
        finally
        {
            connection.disconnect()
        }
    }
    private fun parse(body: String): FruitApiResponse
    {
        val json = JSONObject(body)

        // Get the fruit array
        val fruitArray = json.getJSONArray("fruits")
        val fruits = mutableListOf<Fruit>()

        for (i in 0 until fruitArray.length())
        {
            val fruitJson = fruitArray.getJSONObject(i)

            // Get the comments for this fruit
            val commentArray = fruitJson.getJSONArray("comments")
            val comments = mutableListOf<FruitComment>()

            for (j in 0 until commentArray.length())
            {
                val commentJson = commentArray.getJSONObject(j)

                comments.add(
                    FruitComment(
                        id = commentJson.getInt("id"),
                        username = commentJson.getString("username"),
                        text = commentJson.getString("text")
                    )
                )
            }
            // Create the fruit
            fruits.add(
                Fruit(
                    id = fruitJson.getInt("id"),
                    name = fruitJson.getString("name"),
                    category = fruitJson.getString("category"),
                    description = fruitJson.getString("description"),
                    likes = fruitJson.getInt("likes"),
                    dislikes = fruitJson.getInt("dislikes"),
                    emoji = fruitJson.getString("emoji"),
                    comments = comments
                )
            )
        }

        // Get the date-to-fruit mapping
        val dateJson = json.getJSONObject("dailyFruitByDate")
        val dailyFruitByDate = mutableMapOf<String, Int>()
        val keys = dateJson.keys()
        while (keys.hasNext())
        {
            val date = keys.next()
            dailyFruitByDate[date] = dateJson.getInt(date)
        }

        return FruitApiResponse(
            fruits = fruits, dailyFruitByDate = dailyFruitByDate
        )
    }

    suspend fun submitVote(
        userId: String,
        fruitId: Int,
        date: String,
        vote: String
    ) = withContext(Dispatchers.IO)
    {
        val connection = (URL("$ENDPOINT/votes").openConnection() as HttpURLConnection).apply {
            requestMethod = "POST"
            connectTimeout = TIMEOUT_MS
            readTimeout = TIMEOUT_MS
            setRequestProperty("Content-Type", "application/json")
            doOutput = true
        }
        try {
            val jsonBody = JSONObject().apply {
                put("userId", userId)
                put("fruitId", fruitId)
                put("date", date)
                put("vote", vote)
            }

            connection.outputStream.use { output ->
                output.write(jsonBody.toString().toByteArray(Charsets.UTF_8))
            }

            val responseCode = connection.responseCode

            if (responseCode !in 200..299) {
                throw Exception("Vote submission failed: HTTP $responseCode")
            }
        }
        finally
        {
            connection.disconnect()
        }
    }

    suspend fun submitComment(
        userId: String,
        fruitId: Int,
        username: String,
        text: String
    ) = withContext(Dispatchers.IO) {

        val connection = (URL("$ENDPOINT/comments").openConnection() as HttpURLConnection).apply{
            requestMethod = "POST"
            connectTimeout = TIMEOUT_MS
            readTimeout = TIMEOUT_MS
            setRequestProperty("Content-Type", "application/json")
            doOutput = true
        }

        try {
            val jsonBody = JSONObject().apply {
                put("userId", userId)
                put("fruitId", fruitId)
                put("username", username)
                put("text", text)
            }

            connection.outputStream.use { output ->
                output.write(jsonBody.toString().toByteArray(Charsets.UTF_8))
            }

            val responseCode = connection.responseCode

            if (responseCode !in 200..299) {
                throw Exception("Comment submission failed: HTTP $responseCode")
            }
        }
        finally
        {
            connection.disconnect()
        }
    }

    suspend fun submitSignUp(
        username: String,
        email: String,
        password: String
    ) = withContext(Dispatchers.IO) {
        val connection = (URL("$ENDPOINT/signup").openConnection() as HttpURLConnection).apply{
            requestMethod = "POST"
            connectTimeout = TIMEOUT_MS
            readTimeout = TIMEOUT_MS
            setRequestProperty("Content-Type", "application/json")
            doOutput = true
        }
        try {
            val jsonBody = JSONObject().apply {
                put("username", username)
                put("email", email)
                put("password", password)
            }
            connection.outputStream.use { it.write(jsonBody.toString().toByteArray(Charsets.UTF_8)) }

            val responseCode = connection.responseCode
            if (responseCode !in 200..299) {
                throw Exception("Sign up failed: HTTP $responseCode")
            }
        } finally {
            connection.disconnect()
        }
    }


}