package com.koledev.aircob.data

import android.content.Context
import android.content.SharedPreferences
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

enum class AircobAppearanceMode(val id: String, val label: String) {
    LIGHT("light", "Light"),
    DARK("dark", "Dark"),
    SYSTEM("system", "Follow system");

    companion object {
        fun fromId(id: String?): AircobAppearanceMode =
            entries.firstOrNull { it.id == id } ?: LIGHT
    }
}

enum class AircobAccent(val id: String, val label: String, val hex: Long) {
    JACK_DENIM("jack_denim", "Jack Denim", 0xFF2F6387);

    companion object {
        // Older installations may still contain one of the retired accent IDs.
        // Always migrate those values to Aircob's single brand accent.
        fun fromId(id: String?): AircobAccent = JACK_DENIM
    }
}

/**
 * Appearance is intentionally separate from the onboarding profile.
 * Defaults use Aircob's Jack Denim brand colour as the app-wide accent.
 */
data class AircobAppearanceSettings(
    val mode: AircobAppearanceMode = AircobAppearanceMode.LIGHT,
    val dynamicColours: Boolean = false,
    val accent: AircobAccent = AircobAccent.JACK_DENIM,
    val amoledBlack: Boolean = false,
    val ambientGlow: Boolean = false,
    val smoothAnimations: Boolean = true,
    val dynamicGradients: Boolean = false,
    val depthShadows: Boolean = true
) {
    fun normalised(): AircobAppearanceSettings =
        if (mode == AircobAppearanceMode.LIGHT) copy(amoledBlack = false) else this

    companion object {
        val DEFAULT = AircobAppearanceSettings()
    }
}

data class AircobExperienceSettings(
    val appearance: AircobAppearanceSettings = AircobAppearanceSettings.DEFAULT,
    val lastViewedReleaseVersion: String? = null,
    val showWelcomeBack: Boolean = true
)

class AircobExperienceSettingsStore(context: Context) {
    private val writeMutex = Mutex()
    private val appContext = context.applicationContext
    private val prefs: SharedPreferences = appContext.getSharedPreferences(
        PREFERENCES_NAME, Context.MODE_PRIVATE
    )

    suspend fun load(): AircobExperienceSettings = withContext(Dispatchers.IO) {
        migrateLegacyPreferencesIfNeeded()
        val mode = AircobAppearanceMode.fromId(readString(KEY_MODE))
        val appearance = AircobAppearanceSettings(
            mode = mode,
            dynamicColours = readBoolean(KEY_DYNAMIC, false),
            // Legacy accent IDs are intentionally normalised to Jack Denim.
            accent = AircobAccent.fromId(readString(KEY_ACCENT)),
            amoledBlack = readBoolean(KEY_AMOLED, false),
            ambientGlow = readBoolean(KEY_GLOW, false),
            smoothAnimations = readBoolean(KEY_ANIMATIONS, true),
            dynamicGradients = readBoolean(KEY_GRADIENTS, false),
            depthShadows = readBoolean(KEY_DEPTH, true)
        ).normalised()
        AircobExperienceSettings(
            appearance = appearance,
            lastViewedReleaseVersion = readString(KEY_LAST_RELEASE),
            showWelcomeBack = readBoolean(KEY_WELCOME_BACK, true)
        )
    }

    /** Merge old preference values into Aircob storage without overwriting newer values. */
    @Synchronized
    private fun migrateLegacyPreferencesIfNeeded() {
        val alreadyMigrated = try {
            prefs.getBoolean(KEY_LEGACY_MIGRATION_COMPLETE, false)
        } catch (_: ClassCastException) {
            false
        }
        if (alreadyMigrated) return
        val legacy = appContext.getSharedPreferences(LEGACY_PREFERENCES_NAME, Context.MODE_PRIVATE)
        val legacyValues = legacy.all
        if (legacyValues.isEmpty()) return
        val editor = prefs.edit()
        for ((key, value) in legacyValues) {
            if (prefs.contains(key)) continue
            when (value) {
                is String -> editor.putString(key, value)
                is Boolean -> editor.putBoolean(key, value)
                is Int -> editor.putInt(key, value)
                is Long -> editor.putLong(key, value)
                is Float -> editor.putFloat(key, value)
                is Set<*> -> if (value.all { it is String }) {
                    @Suppress("UNCHECKED_CAST")
                    editor.putStringSet(key, value as Set<String>)
                }
            }
        }
        // Do not re-import after the one-time merge: the user must be able to
        // intentionally reset or remove an Aircob setting later.
        editor.putBoolean(KEY_LEGACY_MIGRATION_COMPLETE, true)
        editor.commit()
    }

    private fun readBoolean(key: String, fallback: Boolean): Boolean =
        try { prefs.getBoolean(key, fallback) } catch (_: ClassCastException) { fallback }

    private fun readString(key: String): String? =
        try { prefs.getString(key, null) } catch (_: ClassCastException) { null }

    suspend fun saveAppearance(value: AircobAppearanceSettings): Boolean = withContext(Dispatchers.IO) {
        migrateLegacyPreferencesIfNeeded()
        writeMutex.withLock {
            val safe = value.normalised()
            prefs.edit()
                .putString(KEY_MODE, safe.mode.id)
                .putBoolean(KEY_DYNAMIC, safe.dynamicColours)
                .putString(KEY_ACCENT, safe.accent.id)
                .putBoolean(KEY_AMOLED, safe.amoledBlack)
                .putBoolean(KEY_GLOW, safe.ambientGlow)
                .putBoolean(KEY_ANIMATIONS, safe.smoothAnimations)
                .putBoolean(KEY_GRADIENTS, safe.dynamicGradients)
                .putBoolean(KEY_DEPTH, safe.depthShadows)
                .commit()
        }
    }

    suspend fun saveWelcomeBackEnabled(enabled: Boolean): Boolean = withContext(Dispatchers.IO) {
        migrateLegacyPreferencesIfNeeded()
        writeMutex.withLock { prefs.edit().putBoolean(KEY_WELCOME_BACK, enabled).commit() }
    }

    suspend fun markReleaseViewed(version: String): Boolean = withContext(Dispatchers.IO) {
        migrateLegacyPreferencesIfNeeded()
        writeMutex.withLock {
            prefs.edit().putString(KEY_LAST_RELEASE, version).commit()
        }
    }

    companion object {
        const val PREFERENCES_NAME = "aircob_experience_settings"
        private const val LEGACY_PREFERENCES_NAME = "major_experience_settings"
        private const val KEY_LEGACY_MIGRATION_COMPLETE = "legacy_preferences_migrated"
        private const val KEY_MODE = "appearance_mode"
        private const val KEY_DYNAMIC = "dynamic_colours"
        private const val KEY_ACCENT = "accent_id"
        private const val KEY_AMOLED = "amoled_black"
        private const val KEY_GLOW = "ambient_glow"
        private const val KEY_ANIMATIONS = "smooth_animations"
        private const val KEY_GRADIENTS = "dynamic_gradients"
        private const val KEY_DEPTH = "depth_shadows"
        private const val KEY_LAST_RELEASE = "last_viewed_release_version"
        private const val KEY_WELCOME_BACK = "show_welcome_back"
    }
}
