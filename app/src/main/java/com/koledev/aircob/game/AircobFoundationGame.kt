package com.koledev.aircob.game

import com.badlogic.gdx.ApplicationAdapter
import com.badlogic.gdx.Gdx
import com.badlogic.gdx.Input
import com.badlogic.gdx.InputAdapter
import com.badlogic.gdx.assets.AssetManager
import com.badlogic.gdx.assets.loaders.TextureLoader.TextureParameter
import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.graphics.GL20
import com.badlogic.gdx.graphics.OrthographicCamera
import com.badlogic.gdx.graphics.Texture
import com.badlogic.gdx.graphics.g2d.Animation
import com.badlogic.gdx.graphics.g2d.BitmapFont
import com.badlogic.gdx.graphics.g2d.SpriteBatch
import com.badlogic.gdx.graphics.g2d.TextureRegion
import com.badlogic.gdx.audio.Sound
import com.badlogic.gdx.graphics.glutils.ShapeRenderer
import com.badlogic.gdx.math.Rectangle
import com.badlogic.gdx.math.Vector2
import com.badlogic.gdx.utils.ScreenUtils
import com.badlogic.gdx.utils.viewport.FitViewport
import kotlin.math.max
import kotlin.math.min
import kotlin.random.Random

private object LocalMission { fun seed(): Int = java.time.LocalDate.now().dayOfMonth % 3 }

/**
 * Milestone 3: playable single-lane endless runner prototype.
 * Game rules are deliberately kept independent of the Android/Compose host so the same
 * game session can later be hosted in a mini viewport or full-screen renderer.
 */
class AircobFoundationGame(
    private val initialScore: Int = 0,
    private val initialDistance: Float = 0f,
    private val initialWorldTime: Float = 0f,
    private val initialCoins: Int = 0,
    private val initialMaterials: Int = 0
) : ApplicationAdapter() {
    companion object {
        private const val WORLD_WIDTH = 960f
        private const val WORLD_HEIGHT = 540f
        private const val GROUND_Y = 78f
        private const val PLAYER_X = 174f
        private const val PLAYER_W = 154f
        private const val PLAYER_H = 154f
    }

    private enum class Phase { READY, RUNNING, PAUSED, GAME_OVER }
    private enum class Motion { RUN, JUMP, FALL, LAND, SLIDE, HAMMER, BUILD, DAMAGE, COLLECT }
    private enum class ObstacleType { CRATE, BARRIER, PIPE, BLOCK, BRIDGE_GAP, VEHICLE, FALLING_LOAD }
    private enum class PickupType { COIN, MATERIAL, GOLDEN_HAMMER, BOOST }
    private enum class Environment(val label: String) { RESIDENTIAL("RESIDENTIAL"), CITY("MODERN CITY"), COASTAL("COASTAL"), CONSTRUCTION("CONSTRUCTION ZONE"), COUNTRYSIDE("COUNTRYSIDE") }
    private enum class DayPhase(val label: String) { MORNING("MORNING"), AFTERNOON("AFTERNOON"), EVENING("EVENING"), NIGHT("NIGHT") }

    private data class Obstacle(
        val type: ObstacleType,
        var x: Float,
        val width: Float,
        val height: Float,
        var y: Float = GROUND_Y,
        var hit: Boolean = false,
        var age: Float = 0f
    )
    private data class Pickup(val type: PickupType, var x: Float, var y: Float, var age: Float = 0f, var collected: Boolean = false)
    private data class FloatingText(val text: String, var x: Float, var y: Float, var life: Float = 0.85f)

    private lateinit var assets: AssetManager
    private lateinit var batch: SpriteBatch
    private lateinit var shapes: ShapeRenderer
    private lateinit var camera: OrthographicCamera
    private lateinit var viewport: FitViewport
    private lateinit var font: BitmapFont
    private lateinit var smallFont: BitmapFont
    private lateinit var runAnimation: Animation<TextureRegion>
    private lateinit var slideAnimation: Animation<TextureRegion>
    private lateinit var foxRun: Animation<TextureRegion>
    private lateinit var wolfRun: Animation<TextureRegion>
    private lateinit var policeRun: Animation<TextureRegion>

    private var phase = Phase.READY
    private var motion = Motion.RUN
    private var elapsed = 0f
    private var worldTime = 0f
    private var distance = 0f
    private var score = 0
    private var bestScore = 0
    private var highScoreRecorded = false
    private var bonusScore = 0
    private var coins = 0
    private var materials = 0
    private var multiplier = 1
    private var multiplierTimer = 0f
    private var specialCharge = 0f
    private var speed = 330f
    private var spawnTimer = 1.15f
    private var jumpVelocity = 0f
    private var playerY = GROUND_Y
    private var onGround = true
    private var slideTimer = 0f
    private var actionTimer = 0f
    private var invulnerableTimer = 0f
    private var damageFlash = 0f
    private var landingTimer = 0f
    private var bridgeBuildTimer = 0f
    private var bridgeProtectionTimer = 0f
    private var chasePressure = 0.22f
    private var pursuerFlash = 0f
    private var runBeforePause = false
    private var pointerDown = Vector2()
    private var swipeConsumed = false
    private val obstacles = mutableListOf<Obstacle>()
    private val pickups = mutableListOf<Pickup>()
    private val floatingTexts = mutableListOf<FloatingText>()
    private val random = Random(0xA1C0B)
    private var groundOffset = 0f
    private var lastObstacleWasGap = false
    private lateinit var progression: AircobProgression
    private var progressionRecorded = false
    private var settingsVisible = false
    private var soundEnabled = true
    private var musicEnabled = true
    private var environment = Environment.RESIDENTIAL
    private var dayPhase = DayPhase.MORNING
    private var missionText = "RUN 1,500 METRES"
    private var missionProgress = 0f
    private var bestDistance = 0
    private var selectedOutfit = "classic"
    private var ambientSoundId = -1L
    private var footstepClock = 0f
    private var sessionSaveClock = 0f

    private fun persistSession() {
        if (!::assets.isInitialized) return
        Gdx.app.getPreferences("aircob_mini_session").putInteger("score", score)
            .putFloat("distance", distance).putFloat("world_time", worldTime)
            .putInteger("coins", coins).putInteger("materials", materials)
            .putInteger("best", bestScore).flush()
    }

    override fun create() {
        Gdx.graphics.setForegroundFPS(60)
        batch = SpriteBatch()
        shapes = ShapeRenderer()
        camera = OrthographicCamera()
        viewport = FitViewport(WORLD_WIDTH, WORLD_HEIGHT, camera)
        assets = AssetManager()
        progression = AircobProgression()
        bestScore = max(Gdx.app.getPreferences("aircob_builder_run").getInteger("best_score", 0), progression.snapshot().bestScore)
        bestDistance = progression.snapshot().lifetimeDistance
        selectedOutfit = Gdx.app.getPreferences("aircob_builder_settings").getString("outfit", "classic")
        soundEnabled = Gdx.app.getPreferences("aircob_builder_settings").getBoolean("sound", true)
        musicEnabled = Gdx.app.getPreferences("aircob_builder_settings").getBoolean("music", true)
        val paths = listOf(
            "aircob/world/construction_day.png", "aircob/world/construction_night.png",
            "aircob/world/tree.png", "aircob/world/house.png", "aircob/world/crane_hook.png",
            "aircob/world/crate.png", "aircob/world/barrier.png", "aircob/world/pipe.png",
            "aircob/world/bridge.png", "aircob/world/truck.png", "aircob/world/wood_planks.png",
            "aircob/characters/aircob_idle.png", "aircob/characters/aircob_run_a.png",
            "aircob/characters/aircob_run_b.png", "aircob/characters/aircob_jump.png",
            "aircob/characters/aircob_falling.png", "aircob/characters/aircob_landing.png",
            "aircob/characters/aircob_slide_a.png", "aircob/characters/aircob_slide_b.png",
            "aircob/characters/aircob_hammer.png", "aircob/characters/aircob_build.png",
            "aircob/characters/aircob_collect.png", "aircob/characters/aircob_damage.png",
            "aircob/characters/aircob_victory.png", "aircob/characters/aircob_celebrate.png",
            "aircob/pursuers/fox.png", "aircob/pursuers/wolf.png", "aircob/pursuers/police_officer.png",
            "aircob/pursuers/fox_run_strip.png", "aircob/pursuers/wolf_run_strip.png",
            "aircob/pursuers/police_officer_run_strip.png",
            "aircob/audio/jump.wav", "aircob/audio/hammer.wav", "aircob/audio/build.wav",
            "aircob/audio/coin.wav", "aircob/audio/hit.wav", "aircob/audio/footstep.wav", "aircob/audio/ambient_loop.wav"
        )
        paths.forEach { path ->
            if (path.startsWith("aircob/audio/")) {
                assets.load(path, Sound::class.java)
            } else {
                val p = TextureParameter().apply {
                    minFilter = Texture.TextureFilter.Linear
                    magFilter = Texture.TextureFilter.Linear
                }
                assets.load(path, Texture::class.java, p)
            }
        }
        assets.finishLoading()
        font = BitmapFont().apply { data.setScale(1.45f); color = Color.WHITE }
        smallFont = BitmapFont().apply { data.setScale(1.0f); color = Color.WHITE }
        runAnimation = Animation(0.14f, region("aircob/characters/aircob_run_a.png"), region("aircob/characters/aircob_run_b.png")).apply { playMode = Animation.PlayMode.LOOP }
        slideAnimation = Animation(0.13f, region("aircob/characters/aircob_slide_a.png"), region("aircob/characters/aircob_slide_b.png")).apply { playMode = Animation.PlayMode.LOOP }
        foxRun = stripAnimation("aircob/pursuers/fox_run_strip.png")
        wolfRun = stripAnimation("aircob/pursuers/wolf_run_strip.png")
        policeRun = stripAnimation("aircob/pursuers/police_officer_run_strip.png")
        viewport.apply(true)
        Gdx.input.inputProcessor = object : InputAdapter() {
            override fun touchDown(screenX: Int, screenY: Int, pointer: Int, button: Int): Boolean {
                val p = viewport.unproject(Vector2(screenX.toFloat(), screenY.toFloat()))
                pointerDown.set(p)
                swipeConsumed = false
                if (phase == Phase.READY && settingsVisible && p.x > 640f && p.y in 120f..190f) {
                    if (p.y >= 155f) { soundEnabled = !soundEnabled; Gdx.app.getPreferences("aircob_builder_settings").putBoolean("sound", soundEnabled).flush() }
                    else { musicEnabled = !musicEnabled; Gdx.app.getPreferences("aircob_builder_settings").putBoolean("music", musicEnabled).flush(); if (musicEnabled) { if (ambientSoundId == -1L) ambientSoundId = sound("aircob/audio/ambient_loop.wav").loop(0.18f) else sound("aircob/audio/ambient_loop.wav").resume(ambientSoundId) } else if (ambientSoundId != -1L) sound("aircob/audio/ambient_loop.wav").pause(ambientSoundId) }
                    return true
                }
                if (phase == Phase.READY && p.x > 690f && p.y in 160f..280f) { settingsVisible = !settingsVisible; return true }
                if (phase == Phase.READY && p.x > 690f && p.y in 290f..390f) {
                    val unlocked = progression.snapshot().unlockedOutfits.toList().sorted()
                    if (unlocked.isNotEmpty()) { val index = unlocked.indexOf(selectedOutfit).coerceAtLeast(0); selectedOutfit = unlocked[(index + 1) % unlocked.size]; Gdx.app.getPreferences("aircob_builder_settings").putString("outfit", selectedOutfit).flush() }
                    return true
                }
                if (phase == Phase.READY || phase == Phase.GAME_OVER) {
                    startNewRun()
                    return true
                }
                if (phase == Phase.PAUSED) { phase = Phase.RUNNING; return true }
                if (p.x > 820f && p.y > 440f) {
                    phase = Phase.PAUSED
                } else if (p.x > 720f && p.y in 72f..112f) {
                    activateSpecial()
                } else if (p.y < 112f) {
                    when {
                        p.x < 235f -> jump()
                        p.x < 470f -> slide()
                        p.x < 705f -> hammer()
                        else -> build()
                    }
                }
                return true
            }
            override fun touchUp(screenX: Int, screenY: Int, pointer: Int, button: Int): Boolean {
                if (phase != Phase.RUNNING) return true
                val p = viewport.unproject(Vector2(screenX.toFloat(), screenY.toFloat()))
                val dx = p.x - pointerDown.x
                val dy = p.y - pointerDown.y
                if (kotlin.math.abs(dy) > 42f && kotlin.math.abs(dy) > kotlin.math.abs(dx)) {
                    if (dy > 0f) jump() else slide()
                    swipeConsumed = true
                }
                return true
            }
            override fun keyDown(keycode: Int): Boolean {
                when (keycode) {
                    Input.Keys.SPACE, Input.Keys.UP, Input.Keys.W -> if (phase == Phase.READY || phase == Phase.GAME_OVER) startNewRun() else jump()
                    Input.Keys.DOWN, Input.Keys.S -> slide()
                    Input.Keys.X, Input.Keys.Z -> hammer()
                    Input.Keys.B -> build()
                    Input.Keys.P, Input.Keys.ESCAPE -> phase = if (phase == Phase.RUNNING) Phase.PAUSED else if (phase == Phase.PAUSED) Phase.RUNNING else phase
                    Input.Keys.ENTER -> if (phase == Phase.PAUSED) phase = Phase.RUNNING
                    Input.Keys.SHIFT_LEFT -> activateSpecial()
                }
                return true
            }
        }
        resetRun()
        if (initialScore > 0 || initialDistance > 0f || initialWorldTime > 0f) {
            score = initialScore
            distance = initialDistance
            bonusScore = (initialScore - initialDistance.toInt()).coerceAtLeast(0)
            worldTime = initialWorldTime
            coins = initialCoins
            materials = initialMaterials
            phase = Phase.RUNNING
        }
        if (musicEnabled) ambientSoundId = sound("aircob/audio/ambient_loop.wav").loop(0.18f)
    }

    private fun region(path: String) = TextureRegion(assets.get(path, Texture::class.java))
    private fun stripAnimation(path: String): Animation<TextureRegion> {
        val texture = assets.get(path, Texture::class.java)
        val frames = TextureRegion.split(texture, texture.width / 2, texture.height)[0].toList()
        return Animation(0.22f, *frames.toTypedArray()).apply { playMode = Animation.PlayMode.LOOP }
    }

    private fun resetRun() {
        phase = Phase.READY
        motion = Motion.RUN
        elapsed = 0f; worldTime = 0f; distance = 0f; score = 0; bonusScore = 0; coins = 0; materials = 0
        highScoreRecorded = false
        progressionRecorded = false
        settingsVisible = false
        missionText = when (LocalMission.seed()) { 0 -> "RUN 1,500 METRES"; 1 -> "COLLECT 15 COINS"; else -> "COMPLETE 2 RUNS" }
        missionProgress = 0f
        multiplier = 1; multiplierTimer = 0f; specialCharge = 0f; speed = 330f
        spawnTimer = 1.15f; jumpVelocity = 0f; playerY = GROUND_Y; onGround = true
        slideTimer = 0f; actionTimer = 0f; invulnerableTimer = 0f; damageFlash = 0f
        landingTimer = 0f; bridgeBuildTimer = 0f; bridgeProtectionTimer = 0f
        chasePressure = 0.22f; pursuerFlash = 0f; groundOffset = 0f; lastObstacleWasGap = false
        obstacles.clear(); pickups.clear(); floatingTexts.clear()
    }

    private fun startNewRun() { resetRun(); phase = Phase.RUNNING }

    override fun render() {
        val dt = Gdx.graphics.deltaTime.coerceIn(0f, 0.033f)
        elapsed += dt
        if (phase == Phase.RUNNING) updateGame(dt)
        if (phase == Phase.GAME_OVER && !highScoreRecorded) {
            if (!progressionRecorded) { progression.recordRun(score, distance.toInt(), coins, materials); progressionRecorded = true; bestDistance = progression.snapshot().lifetimeDistance }
            if (score > bestScore) {
                bestScore = score
                Gdx.app.getPreferences("aircob_builder_run").putInteger("best_score", bestScore).flush()
            }
            highScoreRecorded = true
        }
        ScreenUtils.clear(0.46f, 0.69f, 0.75f, 1f)
        viewport.apply()
        camera.update()
        batch.projectionMatrix = camera.combined
        batch.begin()
        drawWorld()
        batch.end()
        drawEnvironmentDetails()
        drawGroundAndGaps()
        drawPickupShapes()
        drawDestructionEffects()
        batch.begin()
        drawObstacles()
        drawPickupLabels()
        drawPursuers()
        drawPlayer()
        drawFloatingTexts()
        batch.end()
        drawHud()
        if (phase != Phase.RUNNING) drawOverlay()
    }

    private fun updateGame(dt: Float) {
        worldTime += dt
        sessionSaveClock += dt
        if (sessionSaveClock >= 1f) { persistSession(); sessionSaveClock = 0f }
        footstepClock += dt
        if (footstepClock >= 0.34f && onGround && slideTimer <= 0f) { if (soundEnabled) sound("aircob/audio/footstep.wav").play(0.22f); footstepClock = 0f }
        val lifetime = progression.snapshot().lifetimeDistance + distance.toInt()
        val unlockedWorlds = progression.snapshot().unlockedWorlds
        environment = when { lifetime >= 16000 && "countryside" in unlockedWorlds -> Environment.COUNTRYSIDE; lifetime >= 10000 && "construction" in unlockedWorlds -> Environment.CONSTRUCTION; lifetime >= 6000 && "coastal" in unlockedWorlds -> Environment.COASTAL; lifetime >= 2500 && "modern_city" in unlockedWorlds -> Environment.CITY; else -> Environment.RESIDENTIAL }
        dayPhase = DayPhase.values()[((worldTime / 32f).toInt() % 4)]
        missionProgress = when (LocalMission.seed()) { 0 -> (distance / 1500f).coerceIn(0f, 1f); 1 -> (coins / 15f).coerceIn(0f, 1f); else -> (progression.snapshot().dailyRuns / 2f).coerceIn(0f, 1f) }
        val difficulty = min(1.8f, distance / 9000f)
        speed = 330f + difficulty * 115f
        distance += speed * dt * 0.075f
        score = (distance.toInt() + coins * 25 + materials * 40 + bonusScore) * multiplier
        groundOffset = (groundOffset + speed * dt) % 128f
        invulnerableTimer = max(0f, invulnerableTimer - dt)
        damageFlash = max(0f, damageFlash - dt)
        pursuerFlash = max(0f, pursuerFlash - dt)
        multiplierTimer = max(0f, multiplierTimer - dt)
        if (multiplierTimer <= 0f) multiplier = 1
        actionTimer = max(0f, actionTimer - dt)
        slideTimer = max(0f, slideTimer - dt)
        bridgeProtectionTimer = max(0f, bridgeProtectionTimer - dt)
        if (bridgeProtectionTimer > 0f) bridgeBuildTimer = max(0f, bridgeBuildTimer - dt)

        if (!onGround) {
            playerY += jumpVelocity * dt
            jumpVelocity -= 1850f * dt
            if (jumpVelocity < 0f) motion = Motion.FALL
            if (playerY <= GROUND_Y) {
                playerY = GROUND_Y; jumpVelocity = 0f; onGround = true
                landingTimer = 0.16f; motion = Motion.LAND
            }
        } else if (slideTimer > 0f) motion = Motion.SLIDE
        else if (actionTimer > 0f && motion in listOf(Motion.HAMMER, Motion.BUILD, Motion.DAMAGE, Motion.COLLECT)) Unit
        else if (landingTimer > 0f) { landingTimer -= dt; motion = Motion.LAND }
        else motion = Motion.RUN

        spawnTimer -= dt
        if (spawnTimer <= 0f) {
            spawnEncounter()
            spawnTimer = randomBetween(1.12f, 1.82f) * (1f - difficulty * 0.12f).coerceAtLeast(0.72f)
        }
        val worldSpeed = speed * dt
        obstacles.forEach { obstacle ->
            obstacle.x -= worldSpeed
            obstacle.age += dt
            if (obstacle.type == ObstacleType.FALLING_LOAD) obstacle.y = max(GROUND_Y, obstacle.y - 280f * dt)
        }
        pickups.forEach { it.x -= worldSpeed; it.age += dt }
        obstacles.removeAll { it.x + it.width < -50f || it.hit && it.age > 0.35f }
        pickups.removeAll { it.x < -40f || it.collected }
        floatingTexts.forEach { it.life -= dt; it.y += 42f * dt }
        floatingTexts.removeAll { it.life <= 0f }

        handleCollisions()
        chasePressure = (chasePressure + dt * 0.012f).coerceIn(0.08f, 0.94f)
        if (chasePressure >= 0.93f) takeDamage("THE CHASE IS CLOSING IN!")
        specialCharge = min(100f, specialCharge + dt * 1.15f)
    }

    private fun spawnEncounter() {
        val x = WORLD_WIDTH + 70f
        val roll = random.nextInt(100)
        val type = when {
            environment == Environment.COASTAL && roll < 16 -> ObstacleType.BRIDGE_GAP
            environment == Environment.CITY && roll < 18 -> ObstacleType.VEHICLE
            environment == Environment.CONSTRUCTION && roll < 24 -> ObstacleType.FALLING_LOAD
            roll < 20 -> ObstacleType.CRATE
            roll < 36 -> ObstacleType.BARRIER
            roll < 51 -> ObstacleType.PIPE
            roll < 66 -> ObstacleType.BLOCK
            roll < 77 && !lastObstacleWasGap -> ObstacleType.BRIDGE_GAP
            roll < 90 -> ObstacleType.VEHICLE
            else -> ObstacleType.FALLING_LOAD
        }
        lastObstacleWasGap = type == ObstacleType.BRIDGE_GAP
        val dimensions = when (type) {
            ObstacleType.CRATE -> 76f to 76f
            ObstacleType.BARRIER -> 105f to 72f
            ObstacleType.PIPE -> 128f to 104f
            ObstacleType.BLOCK -> 90f to 100f
            ObstacleType.BRIDGE_GAP -> 150f to 95f
            ObstacleType.VEHICLE -> 145f to 118f
            ObstacleType.FALLING_LOAD -> 82f to 100f
        }
        obstacles += Obstacle(type, x, dimensions.first, dimensions.second, if (type == ObstacleType.FALLING_LOAD) 310f else GROUND_Y)
        if (random.nextFloat() < 0.76f) {
            val pickupType = when (random.nextInt(100)) {
                in 0..66 -> PickupType.COIN
                in 67..87 -> PickupType.MATERIAL
                in 88..95 -> PickupType.GOLDEN_HAMMER
                else -> PickupType.BOOST
            }
            pickups += Pickup(pickupType, x + randomBetween(85f, 145f), GROUND_Y + randomBetween(95f, 185f))
        }
    }

    private fun handleCollisions() {
        val player = playerBounds()
        obstacles.forEach { obstacle ->
            if (obstacle.hit) return@forEach
            val rect = obstacleBounds(obstacle)
            if (!player.overlaps(rect)) return@forEach
            when (obstacle.type) {
                ObstacleType.CRATE, ObstacleType.BLOCK -> {
                    if (motion == Motion.HAMMER && actionTimer > 0f) demolish(obstacle)
                    else if (playerY > GROUND_Y + 32f) Unit else takeDamage("OBSTACLE HIT")
                }
                ObstacleType.BARRIER -> if (playerY <= GROUND_Y + 28f) takeDamage("JUMP THE BARRIER")
                ObstacleType.PIPE -> if (slideTimer <= 0f) takeDamage("DUCK UNDER THE PIPE")
                ObstacleType.BRIDGE_GAP -> {
                    if (bridgeProtectionTimer > 0f) Unit else if (motion == Motion.BUILD && actionTimer > 0f) buildBridge(obstacle) else takeDamage("BRIDGE OUT! TAP BUILD")
                }
                ObstacleType.VEHICLE -> if (playerY <= GROUND_Y + 28f) takeDamage("WATCH THE VEHICLE")
                ObstacleType.FALLING_LOAD -> if (playerY < obstacle.y + obstacle.height * 0.55f) takeDamage("FALLING LOAD")
            }
        }
        pickups.forEach { pickup ->
            if (pickup.collected) return@forEach
            val pickupRect = Rectangle(pickup.x, pickup.y, 38f, 38f)
            if (player.overlaps(pickupRect)) collect(pickup)
        }
    }

    private fun playerBounds(): Rectangle {
        val height = if (slideTimer > 0f) 72f else 116f
        val y = if (slideTimer > 0f) GROUND_Y + 3f else playerY + 12f
        return Rectangle(PLAYER_X + 34f, y, 78f, height)
    }

    private fun obstacleBounds(o: Obstacle): Rectangle = when (o.type) {
        ObstacleType.CRATE -> Rectangle(o.x + 8f, o.y + 4f, o.width - 16f, o.height - 4f)
        ObstacleType.BARRIER -> Rectangle(o.x + 8f, o.y + 4f, o.width - 16f, o.height - 4f)
        ObstacleType.PIPE -> Rectangle(o.x + 5f, GROUND_Y + 80f, o.width - 10f, 24f)
        ObstacleType.BLOCK -> Rectangle(o.x + 6f, o.y + 4f, o.width - 12f, o.height - 4f)
        ObstacleType.BRIDGE_GAP -> Rectangle(o.x + 8f, GROUND_Y - 3f, o.width - 16f, 44f)
        ObstacleType.VEHICLE -> Rectangle(o.x + 8f, o.y + 8f, o.width - 16f, o.height - 8f)
        ObstacleType.FALLING_LOAD -> Rectangle(o.x + 8f, o.y + 6f, o.width - 16f, o.height - 10f)
    }

    private fun jump() {
        if (phase != Phase.RUNNING || !onGround || slideTimer > 0f) return
        onGround = false; if (soundEnabled) sound("aircob/audio/jump.wav").play(0.55f); jumpVelocity = 760f; motion = Motion.JUMP; landingTimer = 0f
    }
    private fun slide() {
        if (phase != Phase.RUNNING || !onGround) return
        slideTimer = 0.72f; motion = Motion.SLIDE
    }
    private fun hammer() {
        if (phase != Phase.RUNNING || actionTimer > 0f) return
        motion = Motion.HAMMER; if (soundEnabled) sound("aircob/audio/hammer.wav").play(0.65f); actionTimer = 0.38f
        val target = obstacles.firstOrNull { !it.hit && it.x in (PLAYER_X + 35f)..(PLAYER_X + 230f) && it.type in listOf(ObstacleType.CRATE, ObstacleType.BLOCK) }
        if (target != null) demolish(target) else addText("SWING!", PLAYER_X + 70f, playerY + 150f)
    }
    private fun demolish(obstacle: Obstacle) {
        if (obstacle.hit) return
        obstacle.hit = true; obstacle.age = 0f; materials += 2; bonusScore += 80
        chasePressure = max(0.08f, chasePressure - 0.035f)
        specialCharge = min(100f, specialCharge + 12f)
        addText("+2 MATERIALS", obstacle.x, obstacle.y + obstacle.height)
    }
    private fun build() {
        if (phase != Phase.RUNNING || actionTimer > 0f) return
        if (materials < 2) {
            addText("NEED 2 MATERIALS", PLAYER_X + 12f, playerY + 145f)
            return
        }
        val gap = obstacles.firstOrNull { !it.hit && it.type == ObstacleType.BRIDGE_GAP && it.x in (PLAYER_X + 25f)..(PLAYER_X + 300f) }
        if (gap != null) {
            motion = Motion.BUILD; if (soundEnabled) sound("aircob/audio/build.wav").play(0.65f); actionTimer = 0.65f; buildBridge(gap)
        } else {
            if (soundEnabled) sound("aircob/audio/build.wav").play(0.55f); materials -= 2; bridgeProtectionTimer = 3.2f; actionTimer = 0.55f; motion = Motion.BUILD
            addText("BARRICADE BUILT", PLAYER_X + 5f, playerY + 145f)
        }
    }
    private fun buildBridge(gap: Obstacle) {
        if (gap.hit) return
        if (materials < 2) { addText("NEED 2 MATERIALS", gap.x, GROUND_Y + 110f); return }
        materials -= 2; gap.hit = true; gap.age = 0f; bridgeProtectionTimer = 1.8f
        bonusScore += 150; chasePressure = max(0.08f, chasePressure - 0.10f)
        addText("BRIDGE REPAIRED!", gap.x - 20f, GROUND_Y + 145f)
    }
    private fun collect(pickup: Pickup) {
        pickup.collected = true
        if (soundEnabled) sound("aircob/audio/coin.wav").play(0.55f)
        when (pickup.type) {
            PickupType.COIN -> { coins++; chasePressure = max(0.08f, chasePressure - 0.006f); addText("+COIN", pickup.x, pickup.y + 35f) }
            PickupType.MATERIAL -> { materials++; chasePressure = max(0.08f, chasePressure - 0.012f); addText("+1 MATERIAL", pickup.x, pickup.y + 35f) }
            PickupType.GOLDEN_HAMMER -> { multiplier = 2; multiplierTimer = 8f; specialCharge = min(100f, specialCharge + 30f); addText("2X HAMMER!", pickup.x, pickup.y + 35f) }
            PickupType.BOOST -> { chasePressure = max(0.08f, chasePressure - 0.2f); invulnerableTimer = max(invulnerableTimer, 1.0f); addText("ESCAPE BOOST!", pickup.x, pickup.y + 35f) }
        }
        motion = Motion.COLLECT; actionTimer = 0.22f
    }
    private fun activateSpecial() {
        if (phase != Phase.RUNNING || specialCharge < 100f) return
        specialCharge = 0f; invulnerableTimer = 2.4f; chasePressure = max(0.08f, chasePressure - 0.28f)
        addText("BUILDER BURST!", PLAYER_X, playerY + 190f)
    }
    private fun takeDamage(message: String) {
        if (invulnerableTimer > 0f || phase != Phase.RUNNING) return
        if (soundEnabled) sound("aircob/audio/hit.wav").play(0.65f); invulnerableTimer = 1.45f; damageFlash = 0.34f; motion = Motion.DAMAGE; actionTimer = 0.32f
        chasePressure = (chasePressure + 0.2f).coerceAtMost(1f)
        bonusScore = max(0, bonusScore - 45)
        score = (distance.toInt() + coins * 25 + materials * 40 + bonusScore) * multiplier
        addText(message, PLAYER_X + 10f, playerY + 170f)
        if (chasePressure >= 0.98f) phase = Phase.GAME_OVER
    }
    private fun addText(text: String, x: Float, y: Float) { floatingTexts += FloatingText(text, x, y) }
    private fun randomBetween(minimum: Float, maximum: Float) = minimum + random.nextFloat() * (maximum - minimum)

    private fun drawWorld() {
        val bgPath = if (dayPhase == DayPhase.NIGHT) "aircob/world/construction_night.png" else "aircob/world/construction_day.png"
        batch.draw(tex(bgPath), 0f, 0f, WORLD_WIDTH, WORLD_HEIGHT)
        val drift = (groundOffset * 0.24f) % 900f
        when (environment) {
            Environment.RESIDENTIAL -> {
                batch.draw(tex("aircob/world/house.png"), 120f - drift * 0.35f, 108f, 175f, 155f)
                batch.draw(tex("aircob/world/tree.png"), 570f - drift, 105f, 112f, 135f)
                batch.draw(tex("aircob/world/house.png"), 810f - drift * 0.55f, 108f, 150f, 145f)
            }
            Environment.CITY -> {
                batch.draw(tex("aircob/world/house.png"), 120f - drift * 0.25f, 108f, 175f, 220f)
                batch.draw(tex("aircob/world/house.png"), 420f - drift * 0.42f, 108f, 145f, 285f)
                batch.draw(tex("aircob/world/truck.png"), 760f - drift, 112f, 155f, 100f)
            }
            Environment.COASTAL -> {
                batch.draw(tex("aircob/world/bridge.png"), 500f - drift * 0.55f, 110f, 260f, 90f)
                batch.draw(tex("aircob/world/tree.png"), 120f - drift, 108f, 105f, 130f)
                batch.draw(tex("aircob/world/house.png"), 790f - drift * 0.3f, 108f, 150f, 140f)
            }
            Environment.CONSTRUCTION -> {
                batch.draw(tex("aircob/world/crane_hook.png"), 720f - drift * 0.3f, 245f, 62f, 125f)
                batch.draw(tex("aircob/world/house.png"), 380f - drift * 0.35f, 108f, 190f, 205f)
                batch.draw(tex("aircob/world/wood_planks.png"), 90f - drift, 108f, 150f, 70f)
            }
            Environment.COUNTRYSIDE -> {
                batch.draw(tex("aircob/world/tree.png"), 100f - drift, 105f, 130f, 150f)
                batch.draw(tex("aircob/world/tree.png"), 460f - drift * 0.7f, 105f, 110f, 130f)
                batch.draw(tex("aircob/world/house.png"), 790f - drift * 0.35f, 108f, 150f, 135f)
            }
        }
    }

    /** Procedural scenery and lighting layers keep the five biomes varied without network assets. */
    private fun drawEnvironmentDetails() {
        shapes.projectionMatrix = camera.combined
        shapes.begin(ShapeRenderer.ShapeType.Filled)
        val night = dayPhase == DayPhase.NIGHT
        val tint = when (dayPhase) {
            DayPhase.MORNING -> Color(1f, 0.78f, 0.48f, 0.08f)
            DayPhase.AFTERNOON -> Color(1f, 1f, 0.82f, 0.025f)
            DayPhase.EVENING -> Color(1f, 0.40f, 0.20f, 0.16f)
            DayPhase.NIGHT -> Color(0.05f, 0.09f, 0.28f, 0.42f)
        }
        shapes.color = tint; shapes.rect(0f, 0f, WORLD_WIDTH, WORLD_HEIGHT)
        if (night) {
            shapes.color = Color(0.96f, 0.95f, 0.76f, 0.95f); shapes.circle(830f, 405f, 27f)
            shapes.color = Color(0.75f, 0.84f, 1f, 0.8f)
            for (i in 0..26) { val x = ((i * 137f + 31f) % WORLD_WIDTH); val y = 300f + ((i * 53f) % 185f); shapes.circle(x, y, if (i % 3 == 0) 2.2f else 1.2f) }
        } else {
            val sunColor = if (dayPhase == DayPhase.EVENING) Color(1f, 0.55f, 0.20f, 0.95f) else Color(1f, 0.88f, 0.35f, 0.95f)
            shapes.color = sunColor; shapes.circle(825f, 405f, if (dayPhase == DayPhase.MORNING) 29f else 24f)
        }
        when (environment) {
            Environment.CITY -> {
                shapes.color = Color(0.18f, 0.24f, 0.34f, 0.85f)
                for (i in 0..7) { val x = i * 132f - (groundOffset * 0.10f % 132f); val h = 150f + (i % 3) * 48f; shapes.rect(x, 112f, 82f, h) }
                if (night) { shapes.color = Color(1f, 0.78f, 0.28f, 0.9f); for (i in 0..20) shapes.rect((i * 43f + 18f) % WORLD_WIDTH, 150f + (i % 5) * 28f, 7f, 10f) }
            }
            Environment.COASTAL -> {
                shapes.color = Color(0.12f, 0.62f, 0.79f, 0.78f); shapes.rect(0f, 105f, WORLD_WIDTH, 65f)
                shapes.color = Color(0.75f, 0.87f, 0.77f, 0.8f); for (i in 0..9) shapes.arc(i * 110f - (groundOffset * 0.3f % 110f), 130f, 28f, 0f, 180f)
            }
            Environment.CONSTRUCTION -> {
                shapes.color = Color(0.34f, 0.29f, 0.22f, 0.9f); shapes.rect(640f, 108f, 10f, 245f); shapes.rect(570f, 340f, 180f, 9f)
                shapes.color = Color(0.96f, 0.67f, 0.16f, 0.95f); shapes.rect(595f, 108f, 8f, 210f); shapes.rect(635f, 108f, 8f, 210f)
            }
            Environment.RESIDENTIAL -> {
                shapes.color = Color(0.23f, 0.55f, 0.29f, 0.8f); for (i in 0..9) shapes.circle(i * 105f - (groundOffset * 0.16f % 105f), 115f, 22f)
            }
            Environment.COUNTRYSIDE -> {
                shapes.color = Color(0.30f, 0.55f, 0.27f, 0.9f); for (i in 0..5) shapes.circle(i * 190f - (groundOffset * 0.08f % 190f), 120f, 90f)
                shapes.color = Color(0.87f, 0.72f, 0.35f, 0.8f); shapes.rect(0f, 105f, WORLD_WIDTH, 18f)
            }
        }
        shapes.end()
    }

    private fun drawGroundAndGaps() {
        shapes.projectionMatrix = camera.combined
        shapes.begin(ShapeRenderer.ShapeType.Filled)
        shapes.color = Color(0.20f, 0.22f, 0.23f, 1f)
        shapes.rect(0f, 0f, WORLD_WIDTH, GROUND_Y + 10f)
        shapes.color = Color(0.95f, 0.66f, 0.18f, 1f)
        var x = -groundOffset
        while (x < WORLD_WIDTH) { shapes.rect(x, 35f, 64f, 5f); x += 128f }
        shapes.color = Color(0.12f, 0.14f, 0.15f, 1f)
        shapes.rect(0f, GROUND_Y + 7f, WORLD_WIDTH, 7f)
        shapes.color = Color(0.05f, 0.07f, 0.09f, 1f)
        obstacles.filter { it.type == ObstacleType.BRIDGE_GAP && !it.hit }.forEach {
            shapes.rect(it.x, 0f, it.width, GROUND_Y + 22f)
        }
        shapes.end()
    }

    private fun drawObstacles() {
        obstacles.forEach { o ->
            if (o.hit) return@forEach
            val path = when (o.type) {
                ObstacleType.CRATE -> "aircob/world/crate.png"
                ObstacleType.BARRIER -> "aircob/world/barrier.png"
                ObstacleType.PIPE -> "aircob/world/pipe.png"
                ObstacleType.BLOCK -> "aircob/world/wood_planks.png"
                ObstacleType.BRIDGE_GAP -> "aircob/world/bridge.png"
                ObstacleType.VEHICLE -> "aircob/world/truck.png"
                ObstacleType.FALLING_LOAD -> "aircob/world/crane_hook.png"
            }
            if (o.type == ObstacleType.BRIDGE_GAP) batch.draw(tex(path), o.x, GROUND_Y - 8f, o.width, 76f)
            else batch.draw(tex(path), o.x, o.y, o.width, o.height)
        }
    }

    private fun drawPickupShapes() {
        shapes.projectionMatrix = camera.combined
        shapes.begin(ShapeRenderer.ShapeType.Filled)
        pickups.filter { !it.collected }.forEach { p ->
            val pulse = 1f + kotlin.math.sin(elapsed * 7f + p.age) * 0.08f
            shapes.color = when (p.type) {
                PickupType.COIN -> Color(1f, 0.78f, 0.12f, 1f)
                PickupType.MATERIAL -> Color(0.76f, 0.54f, 0.31f, 1f)
                PickupType.GOLDEN_HAMMER -> Color(1f, 0.85f, 0.25f, 1f)
                PickupType.BOOST -> Color(0.22f, 0.9f, 0.85f, 1f)
            }
            shapes.circle(p.x + 19f, p.y + 19f, 17f * pulse)
        }
        shapes.end()
    }

    private fun drawPickupLabels() {
        pickups.filter { !it.collected }.forEach { p ->
            val label = when (p.type) { PickupType.COIN -> "$"; PickupType.MATERIAL -> "M"; PickupType.GOLDEN_HAMMER -> "H"; PickupType.BOOST -> "+" }
            smallFont.color = Color(0.16f, 0.13f, 0.08f, 1f)
            smallFont.draw(batch, label, p.x + 13f, p.y + 25f)
        }
        smallFont.color = Color.WHITE
    }

    private fun drawDestructionEffects() {
        shapes.projectionMatrix = camera.combined
        shapes.begin(ShapeRenderer.ShapeType.Filled)
        shapes.color = Color(0.95f, 0.62f, 0.20f, 0.75f)
        obstacles.filter { it.hit && it.age < 0.28f }.forEach {
            shapes.circle(it.x + it.width / 2f, it.y + it.height / 2f, 12f + it.age * 55f)
        }
        shapes.end()
    }

    private fun drawPursuers() {
        val y = 76f
        val separation = 48f + chasePressure * 125f
        val alpha = if (pursuerFlash > 0f) 0.35f else 1f
        batch.color = Color(1f, 1f, 1f, alpha)
        batch.draw(foxRun.getKeyFrame(elapsed), 14f + separation * 0.12f, y, 82f, 82f)
        batch.draw(wolfRun.getKeyFrame(elapsed + 0.2f), 28f + separation * 0.34f, y + 45f, 88f, 88f)
        batch.draw(policeRun.getKeyFrame(elapsed + 0.4f), 10f + separation * 0.58f, y + 105f, 82f, 82f)
        batch.color = Color.WHITE
    }

    private fun drawPlayer() {
        val path = when (motion) {
            Motion.JUMP -> "aircob/characters/aircob_jump.png"
            Motion.FALL -> "aircob/characters/aircob_falling.png"
            Motion.LAND -> "aircob/characters/aircob_landing.png"
            Motion.SLIDE -> null
            Motion.HAMMER -> "aircob/characters/aircob_hammer.png"
            Motion.BUILD -> "aircob/characters/aircob_build.png"
            Motion.DAMAGE -> "aircob/characters/aircob_damage.png"
            Motion.COLLECT -> "aircob/characters/aircob_collect.png"
            Motion.RUN -> null
        }
        val sprite = when {
            path != null -> region(path)
            motion == Motion.SLIDE -> slideAnimation.getKeyFrame(elapsed)
            else -> runAnimation.getKeyFrame(elapsed)
        }
        val y = if (motion == Motion.SLIDE) GROUND_Y - 6f else playerY - 28f
        val height = if (motion == Motion.SLIDE) 116f else PLAYER_H
        if (invulnerableTimer > 0f && (elapsed * 14f).toInt() % 2 == 0) batch.color = Color(0.55f, 0.95f, 1f, 0.72f)
        else if (selectedOutfit == "high_visibility") batch.color = Color(0.92f, 1f, 0.52f, 1f)
        batch.draw(sprite, PLAYER_X, y, PLAYER_W, height)
        if (bridgeProtectionTimer > 0f) {
            batch.draw(tex("aircob/world/wood_planks.png"), PLAYER_X + 106f, GROUND_Y + 12f, 66f, 72f)
        }
        batch.color = Color.WHITE
    }

    private fun drawFloatingTexts() {
        floatingTexts.forEach { t ->
            smallFont.color = Color(1f, 0.91f, 0.52f, t.life.coerceIn(0f, 1f))
            smallFont.draw(batch, t.text, t.x, t.y)
        }
        smallFont.color = Color.WHITE
    }

    private fun drawHud() {
        shapes.projectionMatrix = camera.combined
        shapes.begin(ShapeRenderer.ShapeType.Filled)
        shapes.color = Color(0.03f, 0.07f, 0.10f, 0.72f)
        shapes.rect(18f, 454f, 924f, 70f)
        shapes.color = Color(1f, 1f, 1f, 0.15f)
        shapes.rect(24f, 461f, 260f, 7f)
        shapes.color = Color(0.22f, 0.83f, 0.77f, 1f)
        shapes.rect(24f, 461f, 260f * (chasePressure.coerceIn(0f, 1f)), 7f)
        shapes.color = Color(0.05f, 0.08f, 0.11f, 0.82f)
        val buttons = listOf(18f, 252f, 486f, 720f)
        buttons.forEach { shapes.rect(it, 12f, 216f, 58f) }
        shapes.color = Color(0.18f, 0.78f, 0.68f, 0.9f)
        shapes.rect(734f, 86f, 178f * (specialCharge / 100f), 7f)
        shapes.end()
        batch.projectionMatrix = camera.combined
        batch.begin()
        font.draw(batch, "SCORE  $score", 38f, 505f)
        smallFont.draw(batch, "DIST ${distance.toInt()}m", 345f, 500f)
        smallFont.draw(batch, "COINS $coins", 500f, 500f)
        smallFont.draw(batch, "MATERIALS $materials", 625f, 500f)
        smallFont.draw(batch, "${multiplier}X", 835f, 500f)
        smallFont.draw(batch, "${environment.label}  •  ${dayPhase.label}", 345f, 478f)
        smallFont.draw(batch, "MISSION: $missionText", 345f, 458f)
        smallFont.draw(batch, "CHASE", 25f, 478f)
        smallFont.draw(batch, "JUMP", 88f, 47f)
        smallFont.draw(batch, "SLIDE", 322f, 47f)
        smallFont.draw(batch, "HAMMER", 545f, 47f)
        smallFont.draw(batch, "BUILD", 795f, 47f)
        smallFont.draw(batch, "SPECIAL", 842f, 76f)
        smallFont.draw(batch, "Ⅱ", 895f, 505f)
        batch.end()
    }

    private fun drawOverlay() {
        shapes.projectionMatrix = camera.combined
        shapes.begin(ShapeRenderer.ShapeType.Filled)
        shapes.color = Color(0.02f, 0.04f, 0.07f, 0.78f)
        shapes.rect(0f, 0f, WORLD_WIDTH, WORLD_HEIGHT)
        shapes.end()
        batch.projectionMatrix = camera.combined
        batch.begin()
        font.color = Color.WHITE
        when (phase) {
            Phase.READY -> {
                font.draw(batch, "AIRCOB: THE BUILDER RUN", 230f, 350f)
                smallFont.draw(batch, "BUILD  •  BREAK  •  RUN  •  SURVIVE", 310f, 310f)
                font.draw(batch, "TAP TO START", 365f, 210f)
                val p = progression.snapshot()
                smallFont.draw(batch, "CAREER  Runs ${p.lifetimeRuns}  Distance ${p.lifetimeDistance}m  Coins ${p.lifetimeCoins}", 250f, 105f)
                smallFont.draw(batch, "WORLD UNLOCKS ${p.unlockedWorlds.size}/5  •  ACHIEVEMENTS ${p.achievements.size}", 300f, 82f)
                smallFont.draw(batch, "OUTFIT: $selectedOutfit  •  tap here to cycle", 650f, 205f)
                smallFont.draw(batch, "SETTINGS: tap upper-right panel", 650f, 185f)
                if (settingsVisible) { smallFont.draw(batch, "SOUND ${if (soundEnabled) "ON" else "OFF"}  •  MUSIC ${if (musicEnabled) "ON" else "OFF"}", 650f, 160f); smallFont.draw(batch, "Tap settings area to close", 650f, 138f) }
                smallFont.draw(batch, "Swipe up to jump  •  Swipe down to slide", 290f, 170f)
                smallFont.draw(batch, "Buttons: Hammer / Build / Special", 322f, 140f)
            }
            Phase.PAUSED -> {
                font.draw(batch, "PAUSED", 410f, 310f)
                smallFont.draw(batch, "Tap anywhere or press ENTER to resume", 285f, 250f)
            }
            Phase.GAME_OVER -> {
                font.draw(batch, "CHASE CAUGHT YOU!", 300f, 330f)
                font.draw(batch, "SCORE  $score", 385f, 275f)
                smallFont.draw(batch, "Coins: $coins     Materials: $materials", 350f, 235f)
                smallFont.draw(batch, "BEST SCORE  $bestScore", 390f, 205f)
                val p = progression.snapshot()
                smallFont.draw(batch, "CAREER DISTANCE ${p.lifetimeDistance}m  •  ACHIEVEMENTS ${p.achievements.size}", 310f, 125f)
                smallFont.draw(batch, "UNLOCKED OUTFITS ${p.unlockedOutfits.size}  •  TOOLS ${p.unlockedTools.size}  •  WORLDS ${p.unlockedWorlds.size}/5", 270f, 102f)
                font.draw(batch, "TAP TO RUN AGAIN", 330f, 165f)
            }
            Phase.RUNNING -> Unit
        }
        batch.end()
    }

    private fun tex(path: String) = assets.get(path, Texture::class.java)
    private fun sound(path: String) = assets.get(path, Sound::class.java)

    override fun resize(width: Int, height: Int) { viewport.update(width, height, true) }
    override fun pause() { persistSession(); if (ambientSoundId != -1L) sound("aircob/audio/ambient_loop.wav").pause(ambientSoundId); runBeforePause = phase == Phase.RUNNING; if (runBeforePause) phase = Phase.PAUSED }
    override fun resume() { if (musicEnabled && ambientSoundId != -1L) sound("aircob/audio/ambient_loop.wav").resume(ambientSoundId); if (runBeforePause && phase == Phase.PAUSED) phase = Phase.RUNNING; runBeforePause = false }
    override fun dispose() {
        persistSession()
        if (ambientSoundId != -1L) sound("aircob/audio/ambient_loop.wav").stop(ambientSoundId)
        batch.dispose(); shapes.dispose(); assets.dispose(); font.dispose(); smallFont.dispose()
    }
}
