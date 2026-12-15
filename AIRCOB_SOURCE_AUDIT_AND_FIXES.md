# Aircob Source Audit and Fix Report

Date: 13 December 2026
Input: `Aircob-Profile-and-Activity-Statistics-Redesign.zip`

## Scope inspected

- Android application configuration and manifest
- MainActivity navigation and completed-user destinations
- Onboarding interests and hobbies screens
- Onboarding profile model, validator and local persistence
- Appearance settings persistence and accent handling
- Welcome-back and home-screen theme integration
- Profile and Activity Statistics screens
- Unit tests, Android resources and GitHub Actions workflow

## Findings and fixes

### 1. Missing Compose imports
The uploaded project already contains the required imports:
- `YourHobbiesScreen.kt`: `androidx.compose.ui.draw.clip`
- `YourInterestsScreen.kt`: `androidx.compose.foundation.layout.size`

They were verified in the actual source and retained. No duplicate imports were added.

### 2. User-selected accent colour was being overwritten
`AircobExperienceSettingsStore.load()` previously replaced saved `royal_purple` and `golden_amber` accent IDs with the default Jack Denim accent. This contradicted the available accent options and could make a user's saved choice appear to reset.

Fix:
- All supported saved accent IDs are now restored through `AircobAccent.fromId(...)`.
- Missing or unknown IDs still safely fall back to Jack Denim.
- Regression assertions were added for Royal Purple and Golden Amber.

### 3. Activity Statistics showed fabricated weekly activity
The previous statistics screen drew a seven-day strip with a hard-coded highlighted weekday despite the app not having activity-history data. This could imply a real weekly activity record that does not exist.

Fix:
- Removed the invented weekday progress strip.
- Kept the screen's truthful saved-personalisation summary.
- Kept the explicit notice that task/activity tracking is not available yet.
- Added an accessibility description to the personalisation breakdown chart.

### 4. Profile metric label was inaccurate
The profile screen displayed `dailyChatMinutes` as “Daily rhythm” and described it as the preferred check-in. That field represents daily chat duration, not the check-in time.

Fix:
- Renamed the metric to “Daily chat time”.
- Updated its caption to “Your preferred daily duration”.

### 5. Profile completion calculation hardened
The completion calculation now treats blank preferred names as incomplete, rather than counting any non-null string as a completed name.

### 6. Persistence and navigation review
The profile JSON schema and key names were preserved. Legacy preference filenames and `when_i_open_major` remain only as compatibility inputs; new writes use Aircob identifiers. The existing MainActivity routes from Home → Profile → Statistics and back were checked and left intact.

## Verification performed

- ZIP archive integrity: passed.
- Android manifest and resource XML parsing: passed.
- GitHub Actions YAML parsing: passed.
- Kotlin package declarations and source directory consistency: passed.
- All referenced Android resource names found in the archive: passed.
- Required `clip` and `size` imports: present.
- Old MaJOR strings in active source: only intentional legacy compatibility inputs/comments remain.
- Unit test regression assertions: added.

## Not run

Gradle is not installed in this execution environment and the project has no Gradle wrapper. Therefore:
- `testDebugUnitTest`: not run.
- `assembleDebug`: not run.
- Android device rendering/install test: not run.

The project is packaged for the established Termux → Gradle → GitHub Actions workflow. Do not treat this audit as proof of a successful Android build until the Gradle commands and CI workflow pass.
