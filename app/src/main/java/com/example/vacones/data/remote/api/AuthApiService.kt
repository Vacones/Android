package com.example.vacones.data.remote.api

import com.example.vacones.data.remote.dto.LoginRequest
import com.example.vacones.data.remote.dto.LoginResponse
import com.example.vacones.data.remote.dto.RegisterRequest
import com.example.vacones.data.remote.dto.UserDto
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST

/** Endpoints used by the login and sign-up screens. Retrofit executes suspend calls off the UI thread. */
interface AuthApiService {
    @POST("api/auth/login")
    suspend fun login(@Body request: LoginRequest): LoginResponse

    @POST("api/auth/register")
    suspend fun register(@Body request: RegisterRequest): LoginResponse

    @GET("api/me")
    suspend fun currentUser(@Header("Authorization") authorization: String): UserDto
}
