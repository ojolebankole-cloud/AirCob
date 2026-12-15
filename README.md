# Aircob — Native Android app

Aircob is a native Android application built with Kotlin, Jetpack Compose and Material 3.

## Android configuration

- Display name: `Aircob`
- Current application ID / namespace: `com.koledev.aircob`
- Minimum SDK: 26
- Compile SDK: 37
- Target SDK: 36
- Java/Kotlin target: 17
- Version: `0.1.0`

The application ID and Kotlin namespace were migrated in Phase 3. The owner confirmed the earlier project had never been installed or published, so there was no existing installation identity to preserve. The preference fallback described below only applies to old preference filenames in the same app sandbox; it cannot access private data belonging to a separate `com.koledev.major` installation. The owner confirmed no such installation exists.

## Current app experience

- Five-step first-time onboarding: welcome, interests, hobbies, goals, daily rhythm and personality.
- Draft onboarding progress can be resumed; completed profiles are validated and stored locally.
- Returning users see a personalised welcome-back screen and continue to their home dashboard.
- The home dashboard presents the personal greeting, companion entry point, quick actions and profile/settings access.
- The Experience Centre contains Personalisation, What's New & Features, Permissions & Privacy, Appearance & Themes, and About.
- Features that are not connected are explicitly presented as unavailable previews; the app does not claim that unfinished chat, voice, music or project services are operational.

## Release notes and feature availability

Release information is defined by `AircobReleaseCatalog` in `app/src/main/java/com/koledev/aircob/data/AircobReleaseCatalog.kt`. The installed version is read from Android package metadata. The catalogue must only contain verified release information; the UI reports when release notes have not been published rather than inventing update details.

Feature-directory availability labels must reflect functionality present in the installed app. Do not mark a feature Available until it is implemented and verified.

## Appearance and themes

Appearance settings are stored separately from the onboarding profile in app-private SharedPreferences under `aircob_experience_settings`. A non-destructive compatibility reader merges values from the former `major_experience_settings` file when present in the same app sandbox; existing Aircob values take precedence and the old file is not deleted.

Defaults and supported options are defined in `AircobExperienceSettings.kt`. Theme settings affect Material 3 colour roles, onboarding surfaces, selection states, buttons, system-bar icon contrast, home cards and companion hero surfaces. Resetting appearance settings must not erase onboarding data or the viewed-release marker.

## Data and privacy boundaries

- Onboarding profile data is stored locally through `OnboardingProfileStore` in `aircob_personalisation`. A non-destructive compatibility reader can merge the former `major_personalisation` preference file when present in the same app sandbox.
- Appearance settings and the last-viewed release version are stored separately from the onboarding profile.
- Permission status is read from Android APIs rather than represented by editable local flags.
- The current source does not add AI-provider, chat, voice, camera, notification scheduling, screen-sharing, task-engine, streak-engine or media-upload backends.
- The current source does not add new dependencies for the branding migration.

## Aircob brand assets

- `drawable-nodpi/aircob_brand_mark.png` and `aircob_brand_mark_dark.png` provide the official symbol for dark and light surfaces.
- `ui/components/AircobBrandMark.kt` provides the reusable Compose brand-mark component.
- Adaptive and legacy launcher icons use the Aircob symbol.
- `drawable-nodpi/aircob_welcome.png` supplies the Aircob welcome character artwork.
- Existing interests and hobbies decorative overlays remain unchanged.

## Build and verification

The Android CI workflow is `.github/workflows/android.yml`. It runs `testDebugUnitTest` and `assembleDebug`, then uploads the debug APK as `Aircob-debug`.

A source-only archive inspection does not establish that the project compiles or runs on a device. Compilation, unit tests, APK installation, visual review on-device and GitHub Actions verification must be completed before release.


## Technical identity migration (Phase 3)

The Kotlin namespace and Android `applicationId` are both `com.koledev.aircob`. Onboarding and appearance data are stored under Aircob-named preference files, with a non-destructive fallback merge for the former MaJOR preference filenames when available in the same app sandbox. The owner confirmed the former MaJOR app was never installed or published and was only pushed to GitHub, so the application ID was safely changed as part of the Aircob identity migration. See `AIRCOB_PHASE3_TECHNICAL_IDENTITY_MIGRATION.md`.

New writes use Aircob-named preference files and the canonical `when_i_open_aircob` check-in ID. Legacy MaJOR preference files and the old `when_i_open_major` serialized value are accepted only as migration inputs; legacy files are not deleted, and old values are normalised before the next save.
