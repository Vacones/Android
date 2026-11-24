package com.example.vacones.data.remote.api

import com.example.vacones.data.remote.dto.UpdateProfileRequest
import com.example.vacones.data.remote.dto.ChangePasswordRequest
import com.example.vacones.data.remote.dto.ChangePasswordResponse
import com.example.vacones.data.remote.dto.UserDto
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.PATCH
import retrofit2.http.POST

interface ProfileApiService {
    @GET("api/me")
    suspend fun profile(@Header("Authorization") authorization: String): UserDto

    @PATCH("api/me")
    suspend fun updateProfile(
        @Header("Authorization") authorization: String,
        @Body request: UpdateProfileRequest
    ): UserDto

    @POST("api/me/password")
    suspend fun changePassword(
        @Header("Authorization") authorization: String,
        @Body request: ChangePasswordRequest
    ): ChangePasswordResponse
}
