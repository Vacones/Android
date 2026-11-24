package com.example.vacones.Domain

/** User information used by the app, independent of the API response shape. */
data class UserDomain(
    val id: String,
    val fullName: String,
    val email: String
)
