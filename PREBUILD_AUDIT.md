> Historical implementation record: the MaJOR name and terminology below describe the project at the time this report was written. These references are retained for audit history and are not current Aircob branding. Source paths in this report have been updated to the current Aircob package where possible.

# MaJOR — Pre-Build Source & UI Audit

Date: 2026-12-11
Audited input: `MaJOR_Phase_9_Experience_Centre_Source.zip`
Output: corrected Phase 9 source ZIP

## Scope

Inspected the supplied project structure and the Phase 9 experience centre, app entry point,
onboarding/profile persistence, shared theme, home screen, onboarding screens, Android
manifest, Gradle configuration, unit-test sources, and GitHub Actions workflow.

No Gradle build, unit-test execution, APK generation, GitHub Actions run, emulator test,
or physical-device test was performed. This was intentionally a pre-build source audit.

## Fixes applied

1. **Experience Centre Back navigation**
   - The subsection BackHandler was declared before `ModalBottomSheet`.
   - Reordered it after the sheet so the subsection handler receives Back first.
   - Expected behaviour: Back from Appearance/Permissions/etc. returns to the Experience
     Centre menu; Back from the menu can dismiss the sheet.

2. **Bottom-sheet navigation-bar spacing**
   - Removed manually added navigation-bar inset padding from the sheet content.
   - `ModalBottomSheet` already applies its content window insets; the extra padding could
     double-count the navigation area and leave excessive blank space on some devices.
   - Retained a normal bottom content gap.

3. **AMOLED control state**
   - The AMOLED switch now appears unchecked/disabled when the effective appearance is
     light, including Follow System while the device is in light mode.
   - Added explanatory text so the disabled state is understandable.
   - The preview only labels AMOLED when the dark appearance is actually active.

4. **Appearance preview contrast**
   - The Talk to MaJOR preview previously used white text for every accent.
   - Added luminance-based foreground selection so light accents such as Golden Amber use
     dark text, improving readability.

5. **Meet MaJOR onboarding surface**
   - Replaced a hardcoded light-grey pill background with the shared Material 3 surface
     variant token, so it adapts correctly in dark mode and with dynamic colours.

6. **Personality selection outline**
   - Replaced a hardcoded grey outline with the active Material 3 outline colour, keeping
     the selection control consistent across themes.

7. **Corrupt profile storage handling**
   - `OnboardingProfileStore.load()` previously called `SharedPreferences.getString()`
     outside its error handler. If the key existed with a non-string value, a
     `ClassCastException` could escape instead of showing the existing recovery state.
   - It now returns `ReadResult.Corrupt` and preserves the stored value.

8. **Initial appearance loading**
   - The app now waits for saved appearance settings to load before exposing the app UI
     and settings controls.
   - This avoids a default-theme flash and prevents a user changing settings against
     temporary defaults while the stored values are still loading.

## Source-level audit results

- ZIP integrity: passed.
- Android manifest XML parsing: passed.
- Manifest permissions: none declared (no new permission added).
- GitHub Actions YAML parsing: passed.
- Kotlin source/test files inspected: 22.
- Duplicate imports: none found.
- Delimiter/balance scan across Kotlin files: passed.
- Phase 9 accent definitions: nine distinct IDs and colour values.
- Existing project files removed: none.
- Files added by this audit: this report only.
- Files modified by this audit:
  - `app/src/main/java/com/koledev/aircob/MainActivity.kt`
  - `app/src/main/java/com/koledev/aircob/data/OnboardingProfileStore.kt`
  - `app/src/main/java/com/koledev/aircob/ui/MeetAircobScreen.kt`
  - `app/src/main/java/com/koledev/aircob/ui/YourAircobPersonalityScreen.kt`
  - `app/src/main/java/com/koledev/aircob/ui/experience/ExperienceCentre.kt`

## Build configuration review

The project declares AGP 9.5.0, Gradle 9.6.0 in CI, JDK 17, compileSdk 37 and Build Tools
36.0.0. These values match the official AGP 9.5 compatibility requirements. The repository
does not contain a Gradle wrapper; the current GitHub Actions workflow installs Gradle
9.6.0 directly, so the CI workflow does not depend on a wrapper.

Dependency resolution and full Kotlin/Compose compilation remain unverified until the
agreed consolidated build.

## UI audit limitations

This ZIP does not include the original visual-reference image archive. The audit therefore
checked layout and theme code, accessibility semantics, adaptive colour usage, spacing and
navigation behaviour from source. Pixel-level visual judgement, real screen-size overflow,
system-bar appearance, glass rendering and animation smoothness still require an APK on a
real device or emulator.

## Remaining pre-build risks / next checks

- Run `testDebugUnitTest` and `assembleDebug` in the consolidated build stage.
- Inspect the Experience Centre on a small phone and a larger display.
- Verify Back navigation through every Experience Centre subsection.
- Verify saved appearance survives app restart and system light/dark changes.
- Verify dynamic colours on Android 12+ and fallback on older Android.
- Verify permission status refresh after returning from Android Settings.
- Inspect all six primary screens in light, dark and AMOLED modes.
- Confirm no text clipping with larger Android font/display scaling.

No claim of successful compilation or device testing is made by this audit.
