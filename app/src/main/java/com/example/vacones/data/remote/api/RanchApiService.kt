package com.example.vacones.data.remote.api

import com.example.vacones.data.remote.dto.AddMemberRequest
import com.example.vacones.data.remote.dto.CorralDto
import com.example.vacones.data.remote.dto.CreateCorralRequest
import com.example.vacones.data.remote.dto.CreateRanchRequest
import com.example.vacones.data.remote.dto.InviteCodeDto
import com.example.vacones.data.remote.dto.JoinRanchRequest
import com.example.vacones.data.remote.dto.MemberDto
import com.example.vacones.data.remote.dto.RanchDto
import com.example.vacones.data.remote.dto.RanchSummaryDto
import com.google.gson.JsonObject
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.Path

/** Alta de ranchos, invitaciones, miembros y corrales. */
interface RanchApiService {
    @GET("api/ranches")
    suspend fun ranches(@Header("Authorization") authorization: String): List<RanchDto>

    @POST("api/ranches")
    suspend fun createRanch(
        @Header("Authorization") authorization: String,
        @Body request: CreateRanchRequest
    ): RanchSummaryDto

    @POST("api/ranches/join")
    suspend fun join(
        @Header("Authorization") authorization: String,
        @Body request: JoinRanchRequest
    ): RanchSummaryDto

    @GET("api/ranches/{ranchId}/invite-code")
    suspend fun inviteCode(
        @Header("Authorization") authorization: String,
        @Path("ranchId") ranchId: String
    ): InviteCodeDto

    @POST("api/ranches/{ranchId}/invite-code")
    suspend fun newInviteCode(
        @Header("Authorization") authorization: String,
        @Path("ranchId") ranchId: String
    ): InviteCodeDto

    @GET("api/ranches/{ranchId}/members")
    suspend fun members(
        @Header("Authorization") authorization: String,
        @Path("ranchId") ranchId: String
    ): List<MemberDto>

    @POST("api/ranches/{ranchId}/members")
    suspend fun addMember(
        @Header("Authorization") authorization: String,
        @Path("ranchId") ranchId: String,
        @Body request: AddMemberRequest
    ): JsonObject

    @GET("api/ranches/{ranchId}/corrals")
    suspend fun corrals(
        @Header("Authorization") authorization: String,
        @Path("ranchId") ranchId: String
    ): List<CorralDto>

    @POST("api/ranches/{ranchId}/corrals")
    suspend fun createCorral(
        @Header("Authorization") authorization: String,
        @Path("ranchId") ranchId: String,
        @Body request: CreateCorralRequest
    ): CorralDto
}
