package com.example.vacones.Domain

import java.time.Instant

/** An analysis together with the cow details needed by the history screen. */
data class HistoryEntryDomain(
    val id: String,
    val cowId: String,
    val cowName: String,
    val earTag: String,
    val corralName: String?,
    val status: String,
    val bcs: Double?,
    val createdAt: Instant,
    val completedAt: Instant?
) {
    val needsAttention: Boolean get() = status == "completed" && bcs != null && bcs <= 2.75
}
