package com.example.vacones.Domain

data class RanchDomain(
    val id: String,
    val name: String,
    val timezone: String,
    val role: String
)

data class DashboardDomain(
    val activeCows: Int,
    val corrals: Int,
    val completedAnalyses: Int,
    val averageSavedBcs: Double?,
    val lowBcsAssessments: Int
)

data class MemberDomain(
    val id: String,
    val fullName: String,
    val email: String,
    val role: String,
    val active: Boolean
)

/** Nombre del rol como lo ve el usuario. */
fun roleLabel(role: String): String = when (role) {
    "owner" -> "Dueño"
    "manager" -> "Encargado"
    "worker" -> "Trabajador"
    "viewer" -> "Solo consulta"
    else -> role
}
