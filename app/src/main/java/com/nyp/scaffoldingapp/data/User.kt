package com.nyp.scaffoldingapp.data

/** One user, as it arrives from the web API. */
data class User(
    val id: Int,
    val name: String,
    val email: String,
    val city: String
)
