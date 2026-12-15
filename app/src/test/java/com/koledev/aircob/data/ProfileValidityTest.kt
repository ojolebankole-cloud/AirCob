package com.koledev.aircob.data

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ProfileValidityTest {
    private fun completedProfile() = OnboardingProfile(
        interests = emptySet(),
        interestsOrigin = PreferenceOrigin.SKIPPED,
        hobbiesByCategory = emptyMap(),
        hobbiesOrigin = PreferenceOrigin.SKIPPED,
        goals = emptySet(),
        goalsOrigin = PreferenceOrigin.SKIPPED,
        dailyRhythmOrigin = PreferenceOrigin.SKIPPED,
        personalityId = "day_one",
        personalityOrigin = PreferenceOrigin.DEFAULTED,
        isCompleted = true,
        createdAtMillis = 100L,
        updatedAtMillis = 100L
    )

    @Test
    fun completedProfileWithDocumentedFallbackIsValid() {
        assertTrue(OnboardingProfileValidator.isValidCompleted(completedProfile()))
    }

    @Test
    fun incompleteProfileIsNotACompletedProfile() {
        assertFalse(OnboardingProfileValidator.isValidCompleted(completedProfile().copy(isCompleted = false)))
    }

    @Test
    fun unknownPreferenceIdentifiersAreRejected() {
        assertFalse(
            OnboardingProfileValidator.isValidCompleted(
                completedProfile().copy(interests = setOf("unknown_interest"))
            )
        )
        assertFalse(
            OnboardingProfileValidator.isValidCompleted(
                completedProfile().copy(personalityId = "unknown_personality")
            )
        )
    }

    @Test
    fun customTimesMustBeCompleteAndWithinClockRange() {
        val validCustom = completedProfile().copy(
            morningGreetingId = "custom",
            morningCustomHour = 6,
            morningCustomMinute = 45,
            dailyRhythmOrigin = PreferenceOrigin.SELECTED
        )
        assertTrue(OnboardingProfileValidator.isValidCompleted(validCustom))
        assertFalse(
            OnboardingProfileValidator.isValidCompleted(validCustom.copy(morningCustomMinute = null))
        )
        assertFalse(
            OnboardingProfileValidator.isValidCompleted(validCustom.copy(morningCustomHour = 24))
        )
    }

    @Test
    fun skippedPreferencesRemainEmptyAndExplicitlyMarked() {
        val profile = completedProfile()
        assertTrue(profile.interests.isEmpty())
        assertTrue(profile.goals.isEmpty())
        assertTrue(profile.interestsOrigin == PreferenceOrigin.SKIPPED)
        assertTrue(profile.goalsOrigin == PreferenceOrigin.SKIPPED)
        assertTrue(profile.dailyRhythmOrigin == PreferenceOrigin.SKIPPED)
    }

    @Test
    fun personalityFallbackIsDistinctFromUserSelection() {
        assertTrue(OnboardingProfileValidator.isValidCompleted(completedProfile()))
        assertFalse(
            OnboardingProfileValidator.isValidCompleted(
                completedProfile().copy(personalityOrigin = PreferenceOrigin.UNSET)
            )
        )
    }

    @Test
    fun skippedSectionsCannotContainHiddenSelections() {
        val skipped = completedProfile()
        assertFalse(
            OnboardingProfileValidator.isValidCompleted(
                skipped.copy(interests = setOf("music_songwriting"))
            )
        )
        assertFalse(
            OnboardingProfileValidator.isValidCompleted(
                skipped.copy(morningGreetingId = "seven_am")
            )
        )
    }

    @Test
    fun defaultedPersonalityMustUseSafeDayOneFallbackWithoutInventedPersonalDetails() {
        val fallback = completedProfile()
        assertTrue(OnboardingProfileValidator.isValidCompleted(fallback))
        assertFalse(
            OnboardingProfileValidator.isValidCompleted(
                fallback.copy(personalityId = "balanced")
            )
        )
        assertFalse(
            OnboardingProfileValidator.isValidCompleted(
                fallback.copy(preferredName = "Somebody")
            )
        )
    }

    @Test
    fun incompleteDraftCanRetainUnsetValuesWithoutBeingCompleted() {
        val draft = OnboardingProfile()
        assertTrue(OnboardingProfileValidator.isValidDraft(draft))
        assertFalse(OnboardingProfileValidator.isValidCompleted(draft))
    }

    @Test
    fun useMyNameCanRemainSelectedWithoutInventingAName() {
        val profile = completedProfile().copy(
            personalityOrigin = PreferenceOrigin.SELECTED,
            addressStyleId = "use_my_name",
            preferredName = null
        )
        assertTrue(OnboardingProfileValidator.isValidCompleted(profile))
    }

    @Test
    fun unsupportedSchemaIsNotAccepted() {
        assertFalse(
            OnboardingProfileValidator.isValidCompleted(
                completedProfile().copy(schemaVersion = OnboardingProfileStore.CURRENT_PROFILE_SCHEMA + 1)
            )
        )
    }
    @Test
    fun dailyAircobChatGoalMustBeBetweenFiveAndSixtyMinutes() {
        assertTrue(OnboardingProfileValidator.isValidCompleted(completedProfile().copy(dailyChatMinutes = 5)))
        assertTrue(OnboardingProfileValidator.isValidCompleted(completedProfile().copy(dailyChatMinutes = 60)))
        assertTrue(OnboardingProfileValidator.isValidCompleted(completedProfile().copy(dailyChatMinutes = 1200)))
        assertFalse(OnboardingProfileValidator.isValidCompleted(completedProfile().copy(dailyChatMinutes = 4)))
        assertFalse(OnboardingProfileValidator.isValidCompleted(completedProfile().copy(dailyChatMinutes = 1201)))
    }
    @Test
    fun legacyCheckInIdentifierNormalisesToAircobBeforeValidationAndSave() {
        val legacy = completedProfile().copy(
            laterCheckInId = OnboardingProfileStore.LEGACY_LATER_CHECK_IN_ID,
            dailyRhythmOrigin = PreferenceOrigin.SELECTED
        )
        val normalised = legacy.safeSnapshot()
        assertTrue(OnboardingProfileValidator.isValidCompleted(normalised))
        assertTrue(normalised.laterCheckInId == OnboardingProfileStore.LATER_CHECK_IN_ID)
        assertTrue(normalised.laterCheckInId != OnboardingProfileStore.LEGACY_LATER_CHECK_IN_ID)
    }

    @Test
    fun canonicalAircobCheckInIdentifierIsAccepted() {
        val profile = completedProfile().copy(
            laterCheckInId = OnboardingProfileStore.LATER_CHECK_IN_ID,
            dailyRhythmOrigin = PreferenceOrigin.SELECTED
        )
        assertTrue(OnboardingProfileValidator.isValidCompleted(profile))
    }

}
