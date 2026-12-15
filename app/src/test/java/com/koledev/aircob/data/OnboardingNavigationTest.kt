package com.koledev.aircob.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class OnboardingNavigationTest {
    @Test
    fun movesForwardAcrossWelcomeAndFivePreferenceScreens() {
        assertEquals(2, OnboardingNavigation.forward(1))
        assertEquals(3, OnboardingNavigation.forward(2))
        assertEquals(4, OnboardingNavigation.forward(3))
        assertEquals(5, OnboardingNavigation.forward(4))
        assertEquals(6, OnboardingNavigation.forward(5))
        assertEquals(6, OnboardingNavigation.forward(6))
    }

    @Test
    fun movesBackOneScreenAtATimeIncludingToWelcome() {
        assertEquals(5, OnboardingNavigation.back(6))
        assertEquals(4, OnboardingNavigation.back(5))
        assertEquals(3, OnboardingNavigation.back(4))
        assertEquals(2, OnboardingNavigation.back(3))
        assertEquals(1, OnboardingNavigation.back(2))
        assertEquals(1, OnboardingNavigation.back(1))
    }

    @Test
    fun systemBackIsHandledOnlyAfterTheWelcomeScreen() {
        assertFalse(OnboardingNavigation.canGoBack(1))
        for (step in 2..6) assertTrue(OnboardingNavigation.canGoBack(step))
    }

    @Test
    fun freshDraftResumesAtInterests() {
        assertEquals(2, OnboardingNavigation.resumeStep(OnboardingProfile()))
    }

    @Test
    fun resumesAtFirstUnfinishedPreferenceScreen() {
        val interestsDone = OnboardingProfile(
            interestsOrigin = PreferenceOrigin.SELECTED,
            hobbiesOrigin = PreferenceOrigin.SELECTED,
            hobbiesByCategory = mapOf("music_songwriting" to setOf("songwriting"))
        )
        assertEquals(4, OnboardingNavigation.resumeStep(interestsDone))

        val interestsOnly = interestsDone.copy(hobbiesOrigin = PreferenceOrigin.UNSET, hobbiesByCategory = emptyMap())
        assertEquals(3, OnboardingNavigation.resumeStep(interestsOnly))

        val goalsDone = interestsDone.copy(goalsOrigin = PreferenceOrigin.SKIPPED)
        assertEquals(5, OnboardingNavigation.resumeStep(goalsDone))

        val rhythmDone = goalsDone.copy(dailyRhythmOrigin = PreferenceOrigin.SELECTED)
        assertEquals(6, OnboardingNavigation.resumeStep(rhythmDone))

        val interestsSkipped = OnboardingProfile(
            interests = emptySet(), interestsOrigin = PreferenceOrigin.SKIPPED,
            hobbiesOrigin = PreferenceOrigin.SKIPPED
        )
        assertEquals(4, OnboardingNavigation.resumeStep(interestsSkipped))
    }
}
