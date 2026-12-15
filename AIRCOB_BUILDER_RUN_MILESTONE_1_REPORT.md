# Aircob: The Builder Run — Milestone 1 Implementation Report

## Scope delivered

Milestone 1 establishes a first original art pack and a LibGDX-based Android rendering foundation. It intentionally does **not** implement runner physics, obstacle spawning, collision gameplay, construction interactions, pursuer AI, rewards, or the Home Screen/full-screen shared session; those belong to later milestones.

## 1. Character art

- Created a distinct builder character concept: yellow hard hat, orange work shirt, blue overalls, gloves, boots, tool belt and hammer.
- Processed the generated character action sheet into transparent 256×256 PNG frames.
- Added a 4×3 atlas and JSON frame-coordinate manifest.
- Added individual assets for idle, two running poses, jump, victory, damage, two slide poses, hammer, build, collect and celebrate.
- Added `falling` and `landing` compatibility assets. These are documented as provisional reuses of existing poses, not unique final animation drawings.
- Initial run animation loops between the two run poses. The remaining states are available as action poses for Milestone 2 state transitions and subsequent art refinement.

## 2. Pursuer art

- Added original fox, wolf and police-officer illustrations.
- Added two-cell run-strip files for each character as an initial animation asset format. These are simple bob/scale variants, not fully articulated multi-frame running cycles; the full cycles remain an art refinement item.

## 3. Environment asset library

Added day and night construction-zone backgrounds plus reusable transparent props: crate, barrier, pipe, bridge, tree, house, truck, crane hook and wood planks.

## 4. LibGDX foundation

- Added LibGDX core and Android backend dependencies (1.13.1), plus Android native runtime artifacts for arm64-v8a, armeabi-v7a and x86_64.
- Added `AircobFoundationGame`, an `ApplicationAdapter` using `AssetManager`, `SpriteBatch`, `OrthographicCamera`, `FitViewport`, a frame-based `Animation`, resize handling and touch/key input.
- Added `AircobGameActivity`, a dedicated Android `Activity` host that initializes the LibGDX renderer using the supported AndroidApplication lifecycle.
- Added lifecycle pause/resume handling and texture filtering.
- The foundation scene displays the construction background, scrolling/parallax props, animated Aircob and the three pursuer designs as a cast preview.

## 5. Preservation

- The existing `SketchRunnerGame.kt` gameplay prototype was not overwritten. The new renderer is isolated under `com.koledev.aircob.game` so the existing route remains recoverable while the replacement is developed.
- The dedicated game activity is registered but is not yet wired into the Home Screen or game destination. Home-card embedding requires a Fragment-based host and is deliberately deferred to the integration milestone rather than attempting to instantiate an Activity as a Compose child view.

## Verification and limitations

- Asset paths referenced by the LibGDX renderer were checked against the packaged asset tree.
- Atlas frame dimensions and JSON metadata were generated consistently (4 columns × 3 rows, 256×256 cells).
- The ZIP archive was checked for integrity after packaging.
- **Android compilation and device runtime were not verified in this environment**: the supplied project has no Gradle wrapper, and no Gradle executable/Android SDK is available here. GitHub Actions must run the Android build before this can be called build-verified.
- This is a foundation milestone, not a finished game. Dedicated falling/landing animation frames, articulated pursuer cycles, additional polished environment themes, gameplay systems and mini-game/full-screen state sharing remain future work.

## Files added/changed

- `app/build.gradle.kts` — LibGDX dependencies.
- `app/src/main/java/com/koledev/aircob/game/AircobFoundationGame.kt` — renderer and asset manager.
- `app/src/main/java/com/koledev/aircob/game/AircobGameActivity.kt` — LibGDX Android activity host.
- `app/src/main/AndroidManifest.xml` — registers the non-exported landscape game activity.
- `app/src/main/assets/aircob/**` — character, pursuer and environment art.
- `app/src/main/assets/aircob/ASSET_CATALOG.md` — asset inventory and limitations.
