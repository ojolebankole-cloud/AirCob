# Aircob brand identity

## Official symbol
The Aircob symbol is supplied as transparent light and dark variants:
- `app/src/main/res/drawable-nodpi/aircob_brand_mark.png` — light mark for dark surfaces.
- `app/src/main/res/drawable-nodpi/aircob_brand_mark_dark.png` — dark mark for light surfaces.

`ui/components/AircobBrandMark.kt` exposes the reusable `AircobBrandMark()` Compose component. It is used in the first-time welcome screen and home header. The Experience Centre uses the Aircob identity in its branded header.

## Launcher identity
Both adaptive launcher XML resources reference `@drawable/ic_launcher_foreground` and the shared black background colour. The foreground image and density-specific legacy/round launcher PNGs contain the Aircob symbol. The Android manifest now exposes the app as `Aircob`.

## Welcome and companion artwork
The welcome screen uses `drawable-nodpi/aircob_welcome.png` for the foreground character artwork. The existing composition, layered backdrop, typography, animation timing, screen layout and onboarding navigation are retained. The interests and hobbies overlays are retained without visual redesign.

## User-facing identity
Visible product labels, welcome copy, home companion labels, Experience Centre headings, About copy, permission explanations and release-note messaging use the Aircob name. Existing product features and availability statements are unchanged; unfinished experiences remain clearly identified as unavailable.

## Compatibility boundary
This is the Phase 2 branding migration. The Android namespace/application ID and Kotlin package remain `com.koledev.aircob` in this phase. Existing persistence keys and serialized values are also retained so this branding change does not invalidate saved local settings or onboarding data.

## Verification boundary
Assets and source references were inspected in the supplied project archive. A full Android Gradle build, unit-test run, APK installation and physical-device visual review are not claimed by this report.
