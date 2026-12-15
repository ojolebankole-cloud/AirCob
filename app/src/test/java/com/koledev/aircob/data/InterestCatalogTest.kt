package com.koledev.aircob.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class InterestCatalogTest {
    @Test
    fun exposesExpandedInterestCategoriesWithAtLeastTenHobbiesEach() {
        assertTrue(InterestCatalog.categories.size >= 15)
        InterestCatalog.categories.forEach { category ->
            assertTrue("${category.title} should have at least ten hobbies", category.hobbies.size >= 10)
            assertEquals(category.hobbies.size, category.hobbies.map { it.id }.toSet().size)
        }
    }

    @Test
    fun mapsLegacyInterestIdsIntoTheNewVisibleCategories() {
        val mapped = InterestCatalog.normaliseLegacyInterests(
            setOf("music_songwriting", "movies_series", "fitness_general_wellness", "unknown")
        )
        assertEquals(
            setOf("music_songwriting", "entertainment_trending_gist", "everyday_life_personal_growth"),
            mapped
        )
    }

    @Test
    fun validatesHobbiesAgainstTheirOwningCategory() {
        assertTrue(InterestCatalog.isValidHobbyMap(mapOf("music_songwriting" to setOf("songwriting", "singing"))))
        assertFalse(InterestCatalog.isValidHobbyMap(mapOf("music_songwriting" to setOf("programming"))))
        assertFalse(InterestCatalog.isValidHobbyMap(mapOf("unknown_category" to setOf("songwriting"))))
    }
}
