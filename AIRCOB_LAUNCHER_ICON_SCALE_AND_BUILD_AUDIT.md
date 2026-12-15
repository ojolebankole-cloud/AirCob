# Aircob — Launcher Icon Scale Fix & Build-Risk Audit

## Launcher icon correction

The existing Aircob symbol artwork was retained. No logo paths, proportions, colours, or background colours were redesigned.

The visible symbol was reduced to 78% of its previous rendered size and centred in its original canvas. The surrounding black background and transparent adaptive-icon canvas were preserved.

Updated assets:
- `app/src/main/res/drawable-nodpi/ic_launcher_foreground.png` — adaptive-icon foreground.
- `app/src/main/res/mipmap-mdpi/ic_launcher.png` and `ic_launcher_round.png`
- `app/src/main/res/mipmap-hdpi/ic_launcher.png` and `ic_launcher_round.png`
- `app/src/main/res/mipmap-xhdpi/ic_launcher.png` and `ic_launcher_round.png`
- `app/src/main/res/mipmap-xxhdpi/ic_launcher.png` and `ic_launcher_round.png`
- `app/src/main/res/mipmap-xxxhdpi/ic_launcher.png` and `ic_launcher_round.png`

Both adaptive icon XML files continue to reference the same background and foreground resources. The legacy density-specific icons were updated too, so older Android versions do not keep showing the oversized symbol.

## Audit performed

| Area | Result |
|---|---|
| ZIP integrity / extraction | Passed |
| Android XML parsing | Passed (4 XML files) |
| PNG decoding | Passed (16 PNG files) |
| Manifest launcher icon references | Resolved |
| Adaptive icon foreground/background references | Resolved |
| Launcher icon density variants | All 5 densities updated; round variants included |
| Gradle configuration and CI workflow inspected | Completed |
| Kotlin source files inventoried | 31 files; 4 test-source files |
| Gradle wrapper | Not present |
| Local Gradle build / unit tests | Not run — Gradle is not installed in this environment |

## Build-risk findings

1. **No Gradle wrapper is included.** This is not currently a CI blocker because `.github/workflows/android.yml` explicitly installs Gradle 9.6.0 before running `gradle --no-daemon testDebugUnitTest assembleDebug`. A local build from the project root therefore requires an installed Gradle command, or a wrapper to be added separately.
2. **Toolchain pins are explicit.** The project uses Android Gradle Plugin 9.5.0, Kotlin Compose plugin 2.4.10, JDK 17, compile SDK 37 minor API 2, and Build Tools 36.0.0. CI installs JDK 17, Android SDK platform `android-37.2`, Build Tools 36.0.0, and Gradle 9.6.0. These settings were inspected for consistency; they were not proven by an actual build in this environment.
3. **Dependency resolution and Kotlin/Compose compilation remain unverified.** A static audit cannot prove that remote Maven artifacts resolve or that all Kotlin source compiles. The next definitive check is the existing GitHub Actions workflow.
4. **No source-code changes were made for speculative build fixes.** The task's code change is limited to launcher icon resources. Avoiding unverified Gradle/plugin changes reduces the risk of introducing a new build failure.

## Final validation boundary

The icon resources and XML references passed static validation. No Gradle executable is installed here, so neither `testDebugUnitTest` nor `assembleDebug` was executed. No successful APK build is claimed. Device launcher rendering and masking still need confirmation on the user's Android device.
