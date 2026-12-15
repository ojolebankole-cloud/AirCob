# Aircob Profile and Activity Statistics Screens

## Scope
Implemented the Profile screen and Activity Statistics screen from the supplied visual reference, using the active Aircob theme accent rather than hard-coded pink/yellow/blue category colours.

## Profile screen
- Added a dedicated full-screen profile destination opened from the home-screen profile/avatar action.
- Added profile identity header, brand avatar, personalised display name and saved-personalisation tags.
- Added a profile-completeness indicator calculated from the existing onboarding profile fields.
- Added metric cards backed by saved onboarding data: interests, hobbies, goals and daily chat minutes/check-in setup.
- Added a navigation card to Activity Statistics and a settings action that opens the existing Experience Centre.
- Added system back handling and safe-area-aware scrolling.

## Activity Statistics screen
- Added a dedicated screen with a weekly visual strip, an accent-colour highlight, a saved-personalisation summary, and a segmented ring chart.
- Chart values are derived only from saved profile counts (interests, hobbies and goals).
- Explicitly explains that task completion, focus-time and activity-history tracking are not available in this build. No fabricated task counts, percentages or focus-hour totals are displayed.
- Uses the current Aircob accent via `PurpleAccent`, so the selected app accent is applied consistently.

## Navigation
- Home profile action now opens `AircobProfileScreen`.
- Profile statistics card opens `AircobActivityStatisticsScreen`.
- Back from statistics returns to Profile; back from Profile returns to Home.
- Profile settings opens the existing Experience Centre without replacing or deleting its functionality.

## Compatibility and verification
- No changes to onboarding profile schema, preference keys, saved profile serialization, or application identity.
- Existing Experience Centre remains the settings destination.
- Static source review and ZIP integrity checks performed.
- Gradle compilation, unit tests and physical-device rendering have not been run in this environment.
