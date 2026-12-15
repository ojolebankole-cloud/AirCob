package com.koledev.aircob.data

import android.content.Context
import android.content.SharedPreferences
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import org.json.JSONArray
import org.json.JSONObject

/** Local-only profile storage. A single JSON value is committed atomically on an IO dispatcher. */
class OnboardingProfileStore(context: Context) {
    private val appContext = context.applicationContext
    private val preferences: SharedPreferences =
        appContext.getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE)
    private val writeMutex = Mutex()

    sealed class ReadResult {
        data object Empty : ReadResult()
        data class Draft(val profile: OnboardingProfile) : ReadResult()
        data class Completed(val profile: OnboardingProfile) : ReadResult()
        data object Corrupt : ReadResult()
        data class Unsupported(val schemaVersion: Int) : ReadResult()
    }

    suspend fun load(): ReadResult = withContext(Dispatchers.IO) {
        migrateLegacyPreferencesIfNeeded()
        // A value stored under this key with the wrong SharedPreferences type is
        // corruption too. Preserve it and route to recovery instead of crashing.
        val raw = try {
            preferences.getString(KEY_PROFILE_JSON, null)
        } catch (_: ClassCastException) {
            return@withContext ReadResult.Corrupt
        } ?: return@withContext ReadResult.Empty
        try {
            val json = JSONObject(raw)
            val version = json.requiredInt("schemaVersion")
            if (version > CURRENT_PROFILE_SCHEMA) return@withContext ReadResult.Unsupported(version)
            val profile = decode(json)
            when {
                profile.isCompleted && OnboardingProfileValidator.isValidCompleted(profile) ->
                    ReadResult.Completed(profile.safeSnapshot())
                !profile.isCompleted && OnboardingProfileValidator.isValidDraft(profile) ->
                    ReadResult.Draft(profile.safeSnapshot())
                else -> ReadResult.Corrupt
            }
        } catch (_: Exception) {
            // Keep the original bytes. A later recovery flow may be able to interpret them.
            ReadResult.Corrupt
        }
    }

    suspend fun saveDraft(profile: OnboardingProfile): Boolean = withContext(Dispatchers.IO) {
        migrateLegacyPreferencesIfNeeded()
        writeMutex.withLock {
            val draft = profile.copy(isCompleted = false).safeSnapshot()
            if (!OnboardingProfileValidator.isValidDraft(draft)) return@withLock false
            preferences.edit().putString(KEY_PROFILE_JSON, encode(draft).toString()).commit()
        }
    }

    suspend fun saveCompleted(profile: OnboardingProfile): Boolean = withContext(Dispatchers.IO) {
        migrateLegacyPreferencesIfNeeded()
        writeMutex.withLock {
            val completed = profile.copy(isCompleted = true).safeSnapshot()
            if (!OnboardingProfileValidator.isValidCompleted(completed)) return@withLock false
            preferences.edit().putString(KEY_PROFILE_JSON, encode(completed).toString()).commit()
        }
    }

    /**
     * One-time, non-destructive migration for installations that used the old
     * preference filename under the same Android application sandbox. Existing
     * Aircob values win; the legacy file is deliberately left untouched.
     */
    @Synchronized
    private fun migrateLegacyPreferencesIfNeeded() {
        val alreadyMigrated = try {
            preferences.getBoolean(KEY_LEGACY_MIGRATION_COMPLETE, false)
        } catch (_: ClassCastException) {
            false
        }
        if (alreadyMigrated) return
        val legacy = appContext.getSharedPreferences(LEGACY_PREFERENCES_NAME, Context.MODE_PRIVATE)
        val legacyValues = legacy.all
        if (legacyValues.isEmpty()) return
        val editor = preferences.edit()
        for ((key, value) in legacyValues) {
            if (preferences.contains(key)) continue
            when (value) {
                is String -> editor.putString(key, value)
                is Boolean -> editor.putBoolean(key, value)
                is Int -> editor.putInt(key, value)
                is Long -> editor.putLong(key, value)
                is Float -> editor.putFloat(key, value)
                is Set<*> -> {
                    if (value.all { it is String }) {
                        @Suppress("UNCHECKED_CAST")
                        editor.putStringSet(key, value as Set<String>)
                    }
                }
            }
        }
        // Mark the one-time merge complete so intentionally cleared Aircob values
        // are not silently re-imported from the retained legacy file later.
        editor.putBoolean(KEY_LEGACY_MIGRATION_COMPLETE, true)
        editor.commit()
    }

    private fun encode(profile: OnboardingProfile): JSONObject = JSONObject().apply {
        put("schemaVersion", profile.schemaVersion)
        put("interests", JSONArray(profile.interests.sorted()))
        put("interestsOrigin", profile.interestsOrigin)
        put("hobbiesByCategory", JSONObject().apply {
            profile.hobbiesByCategory.forEach { (categoryId, hobbyIds) ->
                put(categoryId, JSONArray(hobbyIds.sorted()))
            }
        })
        put("hobbiesOrigin", profile.hobbiesOrigin)
        put("goals", JSONArray(profile.goals.sorted()))
        put("goalsOrigin", profile.goalsOrigin)
        putNullable("dailyChatMinutes", profile.dailyChatMinutes)
        putNullable("morningGreetingId", profile.morningGreetingId)
        putNullable("morningCustomHour", profile.morningCustomHour)
        putNullable("morningCustomMinute", profile.morningCustomMinute)
        putNullable("laterCheckInId", profile.laterCheckInId)
        putNullable("laterCustomHour", profile.laterCustomHour)
        putNullable("laterCustomMinute", profile.laterCustomMinute)
        putNullable("pressurePushFrequencyId", profile.pressurePushFrequencyId)
        put("dailyRhythmOrigin", profile.dailyRhythmOrigin)
        putNullable("personalityId", profile.personalityId)
        put("personalityOrigin", profile.personalityOrigin)
        putNullable("preferredName", profile.preferredName)
        putNullable("addressStyleId", profile.addressStyleId)
        put("isCompleted", profile.isCompleted)
        put("createdAtMillis", profile.createdAtMillis)
        put("updatedAtMillis", profile.updatedAtMillis)
    }

    private fun decode(json: JSONObject): OnboardingProfile = OnboardingProfile(
        schemaVersion = json.requiredInt("schemaVersion"),
        interests = json.stringSet("interests"),
        interestsOrigin = json.requiredString("interestsOrigin"),
        hobbiesByCategory = if (json.has("hobbiesByCategory") && !json.isNull("hobbiesByCategory")) json.stringSetMap("hobbiesByCategory") else emptyMap(),
        // Profiles written before hobby selection existed have already completed the old interests step.
        hobbiesOrigin = if (json.has("hobbiesOrigin")) json.requiredString("hobbiesOrigin") else PreferenceOrigin.SKIPPED,
        goals = json.stringSet("goals"),
        goalsOrigin = json.requiredString("goalsOrigin"),
        dailyChatMinutes = json.nullableInt("dailyChatMinutes"),
        morningGreetingId = json.nullableString("morningGreetingId"),
        morningCustomHour = json.nullableInt("morningCustomHour"),
        morningCustomMinute = json.nullableInt("morningCustomMinute"),
        // Accept the old MaJOR identifier from any imported profile, but normalise it
        // immediately so the in-memory model and all future writes use Aircob naming.
        laterCheckInId = json.nullableString("laterCheckInId").let { savedId ->
            if (savedId == LEGACY_LATER_CHECK_IN_ID) LATER_CHECK_IN_ID else savedId
        },
        laterCustomHour = json.nullableInt("laterCustomHour"),
        laterCustomMinute = json.nullableInt("laterCustomMinute"),
        pressurePushFrequencyId = json.nullableString("pressurePushFrequencyId"),
        dailyRhythmOrigin = json.requiredString("dailyRhythmOrigin"),
        personalityId = json.nullableString("personalityId"),
        personalityOrigin = json.requiredString("personalityOrigin"),
        preferredName = json.nullableString("preferredName"),
        addressStyleId = json.nullableString("addressStyleId"),
        isCompleted = json.requiredBoolean("isCompleted"),
        createdAtMillis = json.requiredLong("createdAtMillis"),
        updatedAtMillis = json.requiredLong("updatedAtMillis")
    )

    private fun JSONObject.putNullable(key: String, value: Any?) {
        put(key, value ?: JSONObject.NULL)
    }

    private fun JSONObject.requiredString(key: String): String =
        opt(key) as? String ?: throw IllegalArgumentException("Missing or invalid $key")

    private fun JSONObject.requiredInt(key: String): Int {
        val number = opt(key) as? Number ?: throw IllegalArgumentException("Missing or invalid $key")
        val value = number.toDouble()
        if (!value.isFinite() || value % 1.0 != 0.0 || value < Int.MIN_VALUE || value > Int.MAX_VALUE) {
            throw IllegalArgumentException("Invalid integer $key")
        }
        return value.toInt()
    }

    private fun JSONObject.requiredLong(key: String): Long {
        val number = opt(key) as? Number ?: throw IllegalArgumentException("Missing or invalid $key")
        val value = number.toDouble()
        if (!value.isFinite() || value % 1.0 != 0.0 || value < 0.0 || value > Long.MAX_VALUE.toDouble()) {
            throw IllegalArgumentException("Invalid long $key")
        }
        return number.toLong()
    }

    private fun JSONObject.requiredBoolean(key: String): Boolean =
        opt(key) as? Boolean ?: throw IllegalArgumentException("Missing or invalid $key")

    private fun JSONObject.nullableString(key: String): String? {
        if (!has(key) || isNull(key)) return null
        return opt(key) as? String ?: throw IllegalArgumentException("Invalid $key")
    }

    private fun JSONObject.nullableInt(key: String): Int? {
        if (!has(key) || isNull(key)) return null
        val number = opt(key) as? Number ?: throw IllegalArgumentException("Invalid $key")
        val value = number.toDouble()
        if (!value.isFinite() || value % 1.0 != 0.0 || value < Int.MIN_VALUE || value > Int.MAX_VALUE) {
            throw IllegalArgumentException("Invalid integer $key")
        }
        return value.toInt()
    }

    private fun JSONObject.stringSet(key: String): Set<String> {
        val array = optJSONArray(key) ?: throw IllegalArgumentException("Missing or invalid $key")
        return buildSet {
            for (index in 0 until array.length()) {
                val value = array.opt(index) as? String
                    ?: throw IllegalArgumentException("Invalid entry in $key")
                if (value.isBlank()) throw IllegalArgumentException("Blank entry in $key")
                add(value)
            }
        }
    }


    private fun JSONObject.stringSetMap(key: String): Map<String, Set<String>> {
        val objectValue = optJSONObject(key) ?: throw IllegalArgumentException("Missing or invalid $key")
        return buildMap {
            val keys = objectValue.keys()
            while (keys.hasNext()) {
                val categoryId = keys.next()
                val array = objectValue.optJSONArray(categoryId)
                    ?: throw IllegalArgumentException("Invalid hobby list for $categoryId")
                val ids = buildSet {
                    for (index in 0 until array.length()) {
                        val value = array.opt(index) as? String
                            ?: throw IllegalArgumentException("Invalid hobby entry for $categoryId")
                        if (value.isBlank()) throw IllegalArgumentException("Blank hobby entry for $categoryId")
                        add(value)
                    }
                }
                put(categoryId, ids)
            }
        }
    }

    companion object {
        const val PREFERENCES_NAME = "aircob_personalisation"
        private const val LEGACY_PREFERENCES_NAME = "major_personalisation"
        const val LATER_CHECK_IN_ID = "when_i_open_aircob"
        const val LEGACY_LATER_CHECK_IN_ID = "when_i_open_major"
        private const val KEY_LEGACY_MIGRATION_COMPLETE = "legacy_preferences_migrated"
        const val KEY_PROFILE_JSON = "profile_json"
        const val KEY_SETUP_COMPLETED = "setup_completed" // retained for migration diagnostics only
        const val KEY_PROFILE_SCHEMA = "profile_schema"
        const val KEY_PERSONALITY = "personality"
        const val CURRENT_PROFILE_SCHEMA = 1

        fun isValidProfile(completed: Boolean, schemaVersion: Int, personality: String?): Boolean =
            completed && schemaVersion == CURRENT_PROFILE_SCHEMA &&
                personality in setOf("DAY-ONE", "BALANCED", "STRAIGHT-UP")
    }
}
