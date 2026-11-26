package com.example.vacones

import com.example.vacones.data.remote.dto.CreateInvitationRequest
import com.example.vacones.data.remote.dto.InvitationDto
import com.example.vacones.data.remote.dto.InvitationResponseDto
import com.google.gson.Gson
import org.junit.Assert.assertEquals
import org.junit.Test

class InvitationDtoTest {
    private val gson = Gson()

    @Test
    fun readsTheBackendInboxAndAcceptanceFields() {
        val invitation = gson.fromJson(
            """{"id":"inv-1","ranch_id":"r-1","ranch_name":"El Roble","role":"worker","invited_by_name":"Ana"}""",
            InvitationDto::class.java
        )
        assertEquals("r-1", invitation.ranchId)
        assertEquals("El Roble", invitation.ranchName)
        assertEquals("Ana", invitation.invitedByName)

        val accepted = gson.fromJson(
            """{"id":"inv-1","ranch_id":"r-1","role":"worker","status":"accepted"}""",
            InvitationResponseDto::class.java
        )
        assertEquals("r-1", accepted.ranchId)
        assertEquals("accepted", accepted.status)
    }

    @Test
    fun sendsOnlyEmailAndRoleWhenInviting() {
        assertEquals(
            """{"email":"ana@example.com","role":"viewer"}""",
            gson.toJson(CreateInvitationRequest("ana@example.com", "viewer"))
        )
    }
}
