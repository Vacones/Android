package com.example.vacones.data.remote.dto

import com.google.gson.annotations.SerializedName

/** JSON returned by POST /api/auth/login. */
data class LoginResponse(
    val token: String,
    val user: UserDto
)

/** User shape returned by login and GET /api/me. */
data class UserDto(
    val id: String,
    @SerializedName("full_name") val fullName: String,
    val email: String
)
