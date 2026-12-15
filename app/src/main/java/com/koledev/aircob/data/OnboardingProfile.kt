package com.koledev.aircob.data

import java.io.Serializable

/** Records whether a preference came from the user, a skip, or a documented fallback. */
object PreferenceOrigin {
    const val UNSET = "unset"
    const val SELECTED = "selected"
    const val SKIPPED = "skipped"
    const val DEFAULTED = "defaulted"
}

/** Single source of truth for the five onboarding screens and the saved profile. */
data class OnboardingProfile(
    val schemaVersion: Int = OnboardingProfileStore.CURRENT_PROFILE_SCHEMA,
    val interests: Set<String> = DEFAULT_INTEREST_IDS,
    val interestsOrigin: String = PreferenceOrigin.UNSET,
    val hobbiesByCategory: Map<String, Set<String>> = emptyMap(),
    val hobbiesOrigin: String = PreferenceOrigin.UNSET,
    val goals: Set<String> = emptySet(),
    val goalsOrigin: String = PreferenceOrigin.UNSET,
    val dailyChatMinutes: Int? = null,
    val morningGreetingId: String? = null,
    val morningCustomHour: Int? = null,
    val morningCustomMinute: Int? = null,
    val laterCheckInId: String? = null,
    val laterCustomHour: Int? = null,
    val laterCustomMinute: Int? = null,
    val pressurePushFrequencyId: String? = null,
    val dailyRhythmOrigin: String = PreferenceOrigin.UNSET,
    val personalityId: String? = null,
    val personalityOrigin: String = PreferenceOrigin.UNSET,
    val preferredName: String? = null,
    val addressStyleId: String? = null,
    val isCompleted: Boolean = false,
    val createdAtMillis: Long = 0L,
    val updatedAtMillis: Long = 0L
) : Serializable {
    fun safeSnapshot(): OnboardingProfile = copy(
        interests = interests.toSet(),
        hobbiesByCategory = hobbiesByCategory.mapValues { (_, ids) -> ids.toSet() },
        goals = goals.toSet(),
        preferredName = preferredName?.trim()?.takeIf(String::isNotEmpty),
        laterCheckInId = laterCheckInId?.let { savedId ->
            if (savedId == OnboardingProfileStore.LEGACY_LATER_CHECK_IN_ID) {
                OnboardingProfileStore.LATER_CHECK_IN_ID
            } else savedId
        }
    )

    companion object {
        val DEFAULT_INTEREST_IDS = setOf(
            "music_songwriting",
            "music_industry_artist_growth",
            "technology_coding",
            "building_business"
        )
    }
}

object OnboardingProfileValidator {
    private val validInterests = InterestCatalog.categories.mapTo(mutableSetOf()) { it.id } + setOf(
        "movies_series", "fitness_general_wellness"
    )
    private val validGoals = setOf(
        "write_improve_songs", "develop_sound_lyrics", "plan_day_routines", "build_discipline",
        "grow_music_career", "build_manage_business", "learn_new_skills", "code_build_projects",
        "earn_monetise", "organise_ideas_projects", "research_explain_simply", "updates_things_follow"
    )
    private val validMorning = setOf("six_am", "seven_am", "eight_am", "custom")
    private val validLater = setOf("lunchtime", "evening", OnboardingProfileStore.LATER_CHECK_IN_ID, "custom")
    private val validPressure = setOf("every_day", "few_times_a_week", "only_when_i_ask")
    private val validPersonalities = setOf("day_one", "balanced", "straight_up")
    private val validAddresses = setOf("you", "bro", "bestie", "use_my_name", "naturally")
    private val validOrigins = setOf(
        PreferenceOrigin.UNSET, PreferenceOrigin.SELECTED,
        PreferenceOrigin.SKIPPED, PreferenceOrigin.DEFAULTED
    )

    fun isValidDraft(profile: OnboardingProfile): Boolean =
        profile.schemaVersion == OnboardingProfileStore.CURRENT_PROFILE_SCHEMA &&
            !profile.isCompleted && validateFields(profile, requireCompletion = false)

    fun isValidCompleted(profile: OnboardingProfile): Boolean =
        profile.schemaVersion == OnboardingProfileStore.CURRENT_PROFILE_SCHEMA &&
            profile.isCompleted && validateFields(profile, requireCompletion = true) &&
            profile.createdAtMillis > 0L && profile.updatedAtMillis >= profile.createdAtMillis &&
            profile.personalityId in validPersonalities &&
            profile.personalityOrigin in setOf(PreferenceOrigin.SELECTED, PreferenceOrigin.DEFAULTED) &&
            (profile.personalityOrigin != PreferenceOrigin.DEFAULTED ||
                (profile.personalityId == "day_one" && profile.preferredName == null && profile.addressStyleId == null)) &&
            profile.interestsOrigin in setOf(PreferenceOrigin.SELECTED, PreferenceOrigin.SKIPPED) &&
            (profile.interestsOrigin != PreferenceOrigin.SKIPPED || profile.interests.isEmpty()) &&
            (profile.interestsOrigin != PreferenceOrigin.SKIPPED || profile.hobbiesOrigin == PreferenceOrigin.SKIPPED) &&
            profile.hobbiesOrigin in setOf(PreferenceOrigin.SELECTED, PreferenceOrigin.SKIPPED) &&
            (profile.hobbiesOrigin != PreferenceOrigin.SKIPPED || profile.hobbiesByCategory.isEmpty()) &&
            profile.goalsOrigin in setOf(PreferenceOrigin.SELECTED, PreferenceOrigin.SKIPPED) &&
            (profile.goalsOrigin != PreferenceOrigin.SKIPPED || profile.goals.isEmpty()) &&
            profile.dailyRhythmOrigin in setOf(PreferenceOrigin.SELECTED, PreferenceOrigin.SKIPPED) &&
            (profile.dailyRhythmOrigin != PreferenceOrigin.SKIPPED ||
                (profile.morningGreetingId == null && profile.morningCustomHour == null &&
                    profile.morningCustomMinute == null && profile.laterCheckInId == null &&
                    profile.laterCustomHour == null && profile.laterCustomMinute == null &&
                    profile.pressurePushFrequencyId == null))

    private fun validateFields(profile: OnboardingProfile, requireCompletion: Boolean): Boolean {
        if (!profile.interests.all(validInterests::contains) || !profile.goals.all(validGoals::contains)) return false
        if (profile.hobbiesOrigin !in validOrigins || !InterestCatalog.isValidHobbyMap(profile.hobbiesByCategory)) return false
        if (profile.interestsOrigin == PreferenceOrigin.SELECTED &&
            !profile.hobbiesByCategory.keys.all { it in InterestCatalog.normaliseLegacyInterests(profile.interests) }) return false
        if (profile.interestsOrigin !in validOrigins || profile.goalsOrigin !in validOrigins ||
            profile.dailyRhythmOrigin !in validOrigins || profile.personalityOrigin !in validOrigins) return false
        if (profile.morningGreetingId != null && profile.morningGreetingId !in validMorning) return false
        if (profile.laterCheckInId != null && profile.laterCheckInId !in validLater) return false
        if (profile.pressurePushFrequencyId != null && profile.pressurePushFrequencyId !in validPressure) return false
        if (profile.dailyChatMinutes != null && profile.dailyChatMinutes !in 5..1200) return false
        if (profile.personalityId != null && profile.personalityId !in validPersonalities) return false
        if (profile.addressStyleId != null && profile.addressStyleId !in validAddresses) return false
        if (!validTime(profile.morningCustomHour, profile.morningCustomMinute)) return false
        if (!validTime(profile.laterCustomHour, profile.laterCustomMinute)) return false
        if ((profile.morningGreetingId == "custom") != (profile.morningCustomHour != null)) return false
        if ((profile.morningGreetingId == "custom") != (profile.morningCustomMinute != null)) return false
        if ((profile.laterCheckInId == "custom") != (profile.laterCustomHour != null)) return false
        if ((profile.laterCheckInId == "custom") != (profile.laterCustomMinute != null)) return false
        if (profile.preferredName != profile.preferredName?.trim()) return false
        if (profile.interestsOrigin == PreferenceOrigin.SKIPPED && profile.interests.isNotEmpty()) return false
        if (profile.hobbiesOrigin == PreferenceOrigin.SKIPPED && profile.hobbiesByCategory.isNotEmpty()) return false
        if (profile.hobbiesOrigin == PreferenceOrigin.SELECTED && profile.hobbiesByCategory.values.none { it.isNotEmpty() }) return false
        if (profile.goalsOrigin == PreferenceOrigin.SKIPPED && profile.goals.isNotEmpty()) return false
        if (profile.dailyRhythmOrigin == PreferenceOrigin.SKIPPED &&
            (profile.morningGreetingId != null || profile.morningCustomHour != null ||
                profile.morningCustomMinute != null || profile.laterCheckInId != null ||
                profile.laterCustomHour != null || profile.laterCustomMinute != null ||
                profile.pressurePushFrequencyId != null)) return false
        if (profile.personalityOrigin == PreferenceOrigin.DEFAULTED &&
            (profile.personalityId != "day_one" || profile.preferredName != null || profile.addressStyleId != null)) return false
        if (profile.createdAtMillis < 0L || profile.updatedAtMillis < 0L) return false
        if (profile.createdAtMillis > 0L && profile.updatedAtMillis > 0L &&
            profile.updatedAtMillis < profile.createdAtMillis) return false
        if (requireCompletion && profile.personalityId == null) return false
        return true
    }

    private fun validTime(hour: Int?, minute: Int?): Boolean = when {
        hour == null && minute == null -> true
        hour == null || minute == null -> false
        else -> hour in 0..23 && minute in 0..59
    }
}
