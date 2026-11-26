package com.example.vacones.data.remote.dto

import com.google.gson.annotations.SerializedName

data class CreateInvitationRequest(val email: String, val role: String)

data class InvitationDto(
    val id: String,
    @SerializedName("ranch_id") val ranchId: String,
    @SerializedName("ranch_name") val ranchName: String,
    val role: String,
    @SerializedName("invited_by_name") val invitedByName: String
)

data class SentInvitationDto(
    val id: String,
    @SerializedName("full_name") val fullName: String,
    val email: String,
    val role: String
)

data class InvitationResponseDto(
    val id: String,
    @SerializedName("ranch_id") val ranchId: String,
    val status: String
)
