package com.koledev.aircob.game

import android.os.Bundle
import com.badlogic.gdx.backends.android.AndroidApplication
import com.badlogic.gdx.backends.android.AndroidApplicationConfiguration

/** Dedicated LibGDX host used to validate the renderer independently of the Compose UI. */
class AircobGameActivity : AndroidApplication() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val configuration = AndroidApplicationConfiguration().apply {
            useAccelerometer = false
            useCompass = false
            useGyroscope = false
            useWakelock = false
            useImmersiveMode = true
            numSamples = 0
        }
        val game = AircobFoundationGame(
            initialScore = intent.getIntExtra("session_score", 0),
            initialDistance = intent.getFloatExtra("session_distance", 0f),
            initialWorldTime = intent.getFloatExtra("session_world_time", 0f),
            initialCoins = intent.getIntExtra("session_coins", 0),
            initialMaterials = intent.getIntExtra("session_materials", 0)
        )
        initialize(game, configuration)
    }
}
