package com.example.vacones.data.remote.api

import com.example.vacones.data.remote.dto.CreateInvitationRequest
import com.example.vacones.data.remote.dto.InvitationDto
import com.example.vacones.data.remote.dto.InvitationResponseDto
import com.example.vacones.data.remote.dto.SentInvitationDto
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.Path

interface InvitationApiService {
    @GET("api/me/invitations")
    suspend fun inbox(@Header("Authorization") authorization: String): List<InvitationDto>

    @POST("api/me/invitations/{id}/accept")
    suspend fun accept(@Header("Authorization") authorization: String, @Path("id") id: String): InvitationResponseDto

    @POST("api/me/invitations/{id}/decline")
    suspend fun decline(@Header("Authorization") authorization: String, @Path("id") id: String): InvitationResponseDto

    @GET("api/ranches/{ranchId}/invitations")
    suspend fun sent(@Header("Authorization") authorization: String, @Path("ranchId") ranchId: String): List<SentInvitationDto>

    @POST("api/ranches/{ranchId}/invitations")
    suspend fun create(
        @Header("Authorization") authorization: String,
        @Path("ranchId") ranchId: String,
        @Body request: CreateInvitationRequest
    ): InvitationResponseDto
}
