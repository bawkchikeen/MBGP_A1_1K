package com.nyp.scaffoldingapp.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

/**
 * The data source: the only code in the app that talks to the network.
 * The ViewModel calls fetchUser(); it never sees a URL or a connection.
 */
object UserApi {

    // Replace with your own endpoint later, e.g. one you made on mockapi.dog
    private const val ENDPOINT = "https://jsonplaceholder.typicode.com/users/1"
    private const val TIMEOUT_MS = 10_000

    // Main-safe: switches to the IO thread itself, so it can be called from anywhere.
    suspend fun fetchUser(): User = withContext(Dispatchers.IO) {
        // TODO 1: open an HttpURLConnection to ENDPOINT.
        //         Set requestMethod to "GET", and connectTimeout / readTimeout to TIMEOUT_MS.
        // TODO 2: read connection.inputStream as text.
        //         Call connection.disconnect() in a finally block.
        // TODO 3: return parse(body)
        error("TODO 1–3: fetchUser() is not written yet")
    }

    private fun parse(body: String): User {
        // TODO 4: turn the text into a User with JSONObject(body).
        //         Read "id", "name", "email", and "city" from inside "address".
        error("TODO 4: parse() is not written yet")
    }
}
