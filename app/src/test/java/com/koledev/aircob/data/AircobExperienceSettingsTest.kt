package com.koledev.aircob.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AircobExperienceSettingsTest {

    @Test
    fun defaultsUseJackDenimAndCurrentAppearanceSettings() {
        val defaults = AircobAppearanceSettings.DEFAULT

        assertEquals(AircobAppearanceMode.LIGHT, defaults.mode)
        assertEquals(AircobAccent.JACK_DENIM, defaults.accent)
        assertFalse(defaults.dynamicColours)
        assertFalse(defaults.amoledBlack)
        assertFalse(defaults.ambientGlow)
        assertTrue(defaults.smoothAnimations)
        assertFalse(defaults.dynamicGradients)
        assertTrue(defaults.depthShadows)
    }

    @Test
    fun unknownModeAndRetiredAccentsFallBackSafely() {
        assertEquals(
            AircobAppearanceMode.LIGHT,
            AircobAppearanceMode.fromId("unknown")
        )

        assertEquals(
            AircobAccent.JACK_DENIM,
            AircobAccent.fromId("not-an-accent")
        )

        assertEquals(
            AircobAccent.JACK_DENIM,
            AircobAccent.fromId("royal_purple")
        )

        assertEquals(
            AircobAccent.JACK_DENIM,
            AircobAccent.fromId("golden_amber")
        )
    }

    @Test
    fun accentPaletteContainsOnlyJackDenim() {
        assertEquals(1, AircobAccent.entries.size)
        assertEquals(1, AircobAccent.entries.map { it.hex }.toSet().size)
        assertEquals(1, AircobAccent.entries.map { it.id }.toSet().size)
        assertEquals(0xFF2F6387L, AircobAccent.JACK_DENIM.hex)
    }

    @Test
    fun amoledIsDisabledWhenExplicitLightModeIsSelected() {
        val normalised = AircobAppearanceSettings(
            mode = AircobAppearanceMode.LIGHT,
            amoledBlack = true
        ).normalised()

        assertFalse(normalised.amoledBlack)
    }

    @Test
    fun currentReleaseHasVerifiedWelcomeAndAppearanceNotes() {
        val release = AircobReleaseCatalog.releases.single()

        assertEquals("0.1.0", release.version)
        assertTrue(release.newFeatures.any { it.contains("Welcome Back") })
        assertTrue(release.improvements.any { it.contains("Jack Denim") })
    }
}
