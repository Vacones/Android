package com.example.vacones.data.remote.dto

/** JSON sent to POST /api/auth/login. */
data class LoginRequest(
    val email: String,
    val password: String
)
