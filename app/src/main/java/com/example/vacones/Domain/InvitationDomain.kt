package com.example.vacones.Domain

data class InvitationDomain(
    val id: String,
    val ranchId: String,
    val ranchName: String,
    val role: String,
    val invitedByName: String
)

data class SentInvitationDomain(
    val id: String,
    val fullName: String,
    val email: String,
    val role: String
)
