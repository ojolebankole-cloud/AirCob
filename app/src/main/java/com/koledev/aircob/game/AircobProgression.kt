package com.koledev.aircob.game

import com.badlogic.gdx.Gdx
import java.time.LocalDate

/** Local-first progression. All rewards are earned offline and persisted on-device. */
class AircobProgression {
    data class Snapshot(
        val lifetimeRuns: Int,
        val lifetimeDistance: Int,
        val lifetimeCoins: Int,
        val lifetimeMaterials: Int,
        val bestScore: Int,
        val unlockedOutfits: Set<String>,
        val unlockedTools: Set<String>,
        val unlockedWorlds: Set<String>,
        val achievements: Set<String>,
        val dailyDate: String,
        val dailyRuns: Int,
        val dailyDistance: Int
    )

    private val prefs by lazy { Gdx.app.getPreferences("aircob_builder_progression") }
    private val today = LocalDate.now().toString()
    private fun set(key: String): MutableSet<String> = prefs.getString(key, "").split('|').filter { it.isNotBlank() }.toMutableSet()
    private fun saveSet(key: String, values: Set<String>) { prefs.putString(key, values.sorted().joinToString("|")) }

    fun recordRun(score: Int, distance: Int, coins: Int, materials: Int) {
        val oldDate = prefs.getString("daily_date", "")
        val sameDay = oldDate == today
        prefs.putInteger("runs", prefs.getInteger("runs", 0) + 1)
        prefs.putInteger("lifetime_distance", prefs.getInteger("lifetime_distance", 0) + distance)
        prefs.putInteger("lifetime_coins", prefs.getInteger("lifetime_coins", 0) + coins)
        prefs.putInteger("lifetime_materials", prefs.getInteger("lifetime_materials", 0) + materials)
        prefs.putInteger("best_score", maxOf(score, prefs.getInteger("best_score", 0)))
        prefs.putString("daily_date", today)
        prefs.putInteger("daily_runs", if (sameDay) prefs.getInteger("daily_runs", 0) + 1 else 1)
        prefs.putInteger("daily_distance", (if (sameDay) prefs.getInteger("daily_distance", 0) else 0) + distance)
        val achievements = set("achievements")
        if (distance >= 1000) achievements += "first_kilometre"
        if (coins >= 10) achievements += "coin_collector"
        if (materials >= 8) achievements += "site_supplier"
        if (score >= 5000) achievements += "high_flyer"
        saveSet("achievements", achievements)
        val outfits = set("outfits").apply { add("classic"); if (prefs.getInteger("lifetime_coins", 0) >= 100) add("high_visibility") }
        val tools = set("tools").apply { add("starter_hammer"); if (prefs.getInteger("lifetime_materials", 0) >= 50) add("steel_hammer") }
        val worlds = set("worlds").apply {
            add("residential")
            if (prefs.getInteger("lifetime_distance", 0) >= 2500) add("modern_city")
            if (prefs.getInteger("lifetime_distance", 0) >= 6000) add("coastal")
            if (prefs.getInteger("lifetime_distance", 0) >= 10000) add("construction")
            if (prefs.getInteger("lifetime_distance", 0) >= 16000) add("countryside")
        }
        saveSet("outfits", outfits); saveSet("tools", tools); saveSet("worlds", worlds)
        prefs.flush()
    }

    fun snapshot(): Snapshot {
        val sameDay = prefs.getString("daily_date", "") == today
        return Snapshot(
            prefs.getInteger("runs", 0), prefs.getInteger("lifetime_distance", 0),
            prefs.getInteger("lifetime_coins", 0), prefs.getInteger("lifetime_materials", 0),
            prefs.getInteger("best_score", 0), set("outfits"), set("tools"), set("worlds"),
            set("achievements"), today, if (sameDay) prefs.getInteger("daily_runs", 0) else 0,
            if (sameDay) prefs.getInteger("daily_distance", 0) else 0
        )
    }

    fun dailyTarget(): Pair<String, Int> = when (today.takeLast(2).toInt() % 3) {
        0 -> "Run 1,500 metres today" to 1500
        1 -> "Collect 15 coins today" to 15
        else -> "Complete 2 runs today" to 2
    }
}
