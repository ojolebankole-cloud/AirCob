package com.koledev.aircob.data

/** Explicit welcome + five preference destinations. */
object OnboardingNavigation {
    const val WELCOME_STEP = 1
    const val FIRST_PREFERENCE_STEP = 2
    const val LAST_STEP = 6

    fun forward(currentStep: Int): Int =
        if (currentStep in WELCOME_STEP until LAST_STEP) currentStep + 1
        else currentStep.coerceIn(WELCOME_STEP, LAST_STEP)

    fun back(currentStep: Int): Int =
        if (currentStep in (WELCOME_STEP + 1)..LAST_STEP) currentStep - 1
        else WELCOME_STEP

    fun canGoBack(currentStep: Int): Boolean = currentStep > WELCOME_STEP

    /** Resume at the first preference screen not explicitly completed or skipped. */
    fun resumeStep(profile: OnboardingProfile): Int = when {
        profile.interestsOrigin == PreferenceOrigin.UNSET -> 2
        profile.interestsOrigin == PreferenceOrigin.SELECTED && profile.hobbiesOrigin == PreferenceOrigin.UNSET -> 3
        profile.goalsOrigin == PreferenceOrigin.UNSET -> 4
        profile.dailyRhythmOrigin == PreferenceOrigin.UNSET -> 5
        profile.personalityOrigin == PreferenceOrigin.UNSET -> 6
        else -> 6
    }
}
