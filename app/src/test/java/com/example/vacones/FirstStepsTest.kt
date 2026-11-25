package com.example.vacones

import com.example.vacones.Domain.DashboardDomain
import com.example.vacones.data.local.AppPreferences
import com.example.vacones.data.repository.RanchRepository
import com.example.vacones.views.home.components.needsFirstSteps
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class FirstStepsTest {
    private val ranches = listOf("a", "b", "c")

    @Test
    fun keepsTheRanchOnScreenWhenItStillExists() {
        assertEquals("b", AppPreferences.chooseRanch("b", "c", ranches))
    }

    @Test
    fun usesTheSavedRanchWhenTheScreenHasNone() {
        assertEquals("c", AppPreferences.chooseRanch(null, "c", ranches))
    }

    @Test
    fun fallsBackToTheFirstRanchWhenTheSavedOneIsGone() {
        assertEquals("a", AppPreferences.chooseRanch("x", "y", ranches))
        assertNull(AppPreferences.chooseRanch("x", "y", emptyList()))
    }

    @Test
    fun inviteCodeIgnoresCaseSpacesAndDashes() {
        assertEquals("K7MP4QX2", RanchRepository.normalizeInviteCode(" k7mp-4qx2 "))
    }

    @Test
    fun firstStepsShowUntilCorralCowAndAnalysisExist() {
        assertTrue(DashboardDomain(0, 0, 0, null, 0).needsFirstSteps())
        assertTrue(DashboardDomain(3, 1, 0, null, 0).needsFirstSteps())
        assertFalse(DashboardDomain(3, 1, 2, 3.0, 0).needsFirstSteps())
    }
}
