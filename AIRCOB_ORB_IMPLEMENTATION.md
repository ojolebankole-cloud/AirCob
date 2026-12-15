# Aircob Orb — implementation notes

## Component

`app/src/main/java/com/koledev/aircob/ui/components/AircobOrb.kt`

`AircobOrb` is a reusable Jetpack Compose Canvas component. It does not depend on a screen, image asset, GIF, video, AGSL shader, or third-party rendering library.

```kotlin
AircobOrb(
    modifier = Modifier,
    size = 120.dp,
    state = AircobOrbState.IDLE
)
```

Supported states:

- `IDLE`: slow, calm breathing and liquid colour drift.
- `LISTENING`: more noticeable breathing and faster colour movement.
- `THINKING`: quicker internal movement.
- `SPEAKING`: responsive pulse; pass a normalized `audioLevel` from `0f` to `1f` when live audio amplitude is available.

The component currently defaults to `IDLE` on the first-time `MeetAircobScreen`, positioned after the onboarding description and before the primary Continue setup button. Other screens can reuse it by importing `AircobOrb` and `AircobOrbState`.

## Rendering approach

- Multiple animated radial colour fields create the lavender, blue, cyan and subtle pink liquid interior.
- A moving curved translucent current adds a sense of depth and flow.
- Pearlescent base colour, restrained reflections and an iridescent rim create the glass appearance.
- A soft ambient bloom and gentle breathing scale complete the idle animation.
- Continuous linear phase cycles avoid the obvious stop-and-reverse motion of a reversing tween.

## Verification status

Source-level review completed. The project archive does not include a Gradle wrapper and this environment does not have Gradle installed, so an Android compile/test run was not performed here. Run the repository GitHub Actions workflow (`testDebugUnitTest assembleDebug`) before installing the APK.
