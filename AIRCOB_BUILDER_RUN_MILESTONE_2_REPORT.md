# Aircob: The Builder Run — Milestone 2 Implementation Report

## Scope

Milestone 2 turns the Milestone 1 LibGDX renderer into a playable, landscape endless-runner session. The new game is launched from the existing Sketch Run destination using a dedicated `AircobGameActivity`. The old Compose doodle runner remains available as a fallback/classic experience. Home Screen mini-game embedding and shared mini/full-screen session hosting remain Milestone 4 work.

## Implemented gameplay

### Movement and controls
- Continuous auto-running with speed that increases as distance grows.
- Single jump with gravity, vertical velocity, ground detection, falling and landing state transitions.
- Slide with a timed low profile and two-frame slide animation.
- Hammer, build and special actions.
- Swipe up/down and on-screen touch controls; keyboard controls are available for emulator/desktop testing.
- Double-jump is intentionally not implemented because it was listed as conditional and was not approved.

### Construction and hammer mechanics
- Hammer action has an animation/action window and checks a forward interaction range.
- Wooden crates and construction blocks can be demolished.
- Demolition marks the obstacle destroyed, creates a burst effect, awards two materials and bonus score, and eases chase pressure.
- Build consumes two materials to repair a broken bridge when the player is in its approach zone.
- Build outside a bridge event consumes two materials and activates a short-lived protective barricade effect.
- Bridge repair awards bonus score and reduces chase pressure.

### Obstacles and collision
- Crates, road barriers, low pipes, construction blocks, bridge gaps, trucks/vehicles and falling crane loads spawn as the run progresses.
- Each obstacle type has a tailored collision rectangle and interaction rule.
- Jumping clears ground-level obstacles/vehicles; sliding clears the low-pipe collision lane; hammer demolishes eligible objects; bridge gaps require a build action and materials.
- Damage applies a temporary invulnerability window, visual flash, score penalty and increased chase pressure.

### Pursuers
- Fox, wolf and police officer use their Milestone 1 two-frame run strips.
- A chase-pressure value is displayed and influences pursuer spacing.
- Taking damage raises pressure; successful demolition, material/coin collection, bridge repair and boosts reduce it.
- The chase can end a run when pressure reaches the catch threshold.

### Collectibles and scoring
- Coins, construction materials, golden hammers and escape boosts spawn in the course.
- Coins and materials contribute to score; materials are also spent on construction.
- Golden hammer activates a timed 2× reward multiplier.
- Escape boost reduces chase pressure and grants brief invulnerability.
- A fully charged special ability grants a short invulnerability burst and chase-distance recovery.
- Distance, collectible totals, material totals and action bonuses feed the score.
- Best score is persisted locally using LibGDX Preferences.

### Game flow and presentation
- Ready, running, paused and game-over phases.
- Start/restart flow and game-over score summary.
- Day/night construction backgrounds alternate over time.
- HUD shows score, distance, coins, materials, multiplier, chase meter and touch controls.
- Android activity uses landscape orientation and immersive mode.

## Controls

- Swipe up or tap JUMP: jump.
- Swipe down or tap SLIDE: slide.
- Tap HAMMER: swing at a nearby crate/block.
- Tap BUILD: repair a nearby bridge or build a temporary protective structure (requires two materials).
- Tap SPECIAL: activate when the charge meter reaches 100%.
- Tap pause control at the top-right or press P/Escape: pause/resume.
- Keyboard: Space/Up/W jump; Down/S slide; X/Z hammer; B build; Shift special; P/Escape pause.

## Integration changes

- `AircobFoundationGame.kt` now contains the playable runner loop and systems.
- `AircobGameActivity.kt` hosts the game in landscape immersive mode.
- `SketchRunnerGame.kt` adds a prominent launch action for Aircob: The Builder Run while preserving the previous Compose runner as a fallback.
- Existing Milestone 1 art and asset paths are reused; no new third-party assets were introduced.

## Verification performed

- Confirmed all renderer texture paths exist in the project asset directory.
- Confirmed the character and pursuer strips referenced by the game are present.
- Validated AndroidManifest.xml parsing.
- Validated ZIP archive integrity after packaging.
- Kotlin compiler parser pass was attempted, but standalone `kotlinc` cannot resolve LibGDX/Android dependencies in this environment; it is not a successful compilation result.

## Not verified / known limitations

- A full Gradle Android build, unit tests and device/emulator runtime test were not possible in this environment because Gradle and the Android SDK are not installed and the project has no Gradle wrapper.
- The pursuer run strips are the two-frame bob variants documented in Milestone 1, not full articulated cycles.
- The game currently uses a single gameplay lane and a compact procedural obstacle sequence; multiple biomes, missions, unlocks, audio and progression polish are later work.
- The current activity is a standalone full-screen host. Embedding the same live session in the Home Screen card and transferring it between mini/full views remains Milestone 4.
- The temporary protective build is represented as a timed defensive effect with a visible wood-plank prop; a full structural placement/build sequence is a later polish item.

## Milestone 2 status

Gameplay systems are implemented in source and the game is reachable from the Sketch Run destination. This is not declared release-ready until GitHub Actions completes `testDebugUnitTest` and `assembleDebug`, followed by hands-on Android gameplay testing.
