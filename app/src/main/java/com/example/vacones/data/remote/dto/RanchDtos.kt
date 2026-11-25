package com.example.vacones.data.remote.dto

import com.google.gson.annotations.SerializedName

data class RegisterRequest(
    @SerializedName("full_name") val fullName: String,
    val email: String,
    val password: String
)

data class CreateRanchRequest(val name: String)

/** Rancho recién creado o al que el usuario se unió. Versiones viejas del backend no mandan el rol. */
data class RanchSummaryDto(
    val id: String,
    val name: String,
    val timezone: String?,
    val role: String?
)

data class JoinRanchRequest(@SerializedName("invite_code") val inviteCode: String)

data class InviteCodeDto(@SerializedName("invite_code") val inviteCode: String)

data class CreateCorralRequest(val name: String)

data class AddMemberRequest(val email: String, val role: String)

data class MemberDto(
    val id: String,
    @SerializedName("full_name") val fullName: String,
    val email: String,
    val role: String,
    val status: String
)
