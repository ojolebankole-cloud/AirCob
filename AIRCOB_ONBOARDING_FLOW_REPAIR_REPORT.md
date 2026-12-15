# Aircob onboarding flow repair

## Flow structure
The onboarding now has one welcome destination followed by five clearly numbered preference screens:

1. **What topics interest you most?** — multi-select interests.
2. **What do you love doing?** — multi-select hobbies filtered by selected interests.
3. **Your goals** — multi-select goals plus the daily-chat-time confirmation sheet.
4. **A rhythm that works for you** — morning greeting, later check-in and Pressure Push frequency.
5. **Let's make this sound like you** — personality, preferred name and address style.

The five progress segments now map to those five preference screens; the welcome screen is intentionally not counted.

## Navigation and selection fixes
- Replaced the combined interests/hobbies route with separate numbered destinations.
- Back buttons and Android system Back now move exactly one screen at a time, including back to the welcome screen.
- Removed global swipe-to-navigate gestures that could conflict with scrolling and selection controls.
- Forward navigation occurs only through the screen's Continue/Skip action, after the draft save succeeds.
- Selection controls expose checkbox/radio semantics and selected/unselected visual states.
- Added a Clear action to the goals screen so all selected goals can be deselected without leaving the screen.
- Removed duplicate bottom Back controls from the hobbies screen; it now has one clear Back control and one Continue action.
- Progress indicators share one animated five-segment component with a distinct current segment and completed segments.

## Profile persistence fix
- The rhythm Continue action now builds the saved profile directly from the complete `DailyRhythmPreferences` snapshot. It no longer relies on a Compose state update having propagated before the save callback runs; this fixes the stale-profile/custom-time persistence bug.
- Draft saving now updates the resume destination and marks the setup as resumable after a successful write.
- The saved profile remains local and uses the existing atomic SharedPreferences JSON store.

## Brand colour
- Added **Jack Denim** (`#2F6387`) as the app's default accent.
- Existing legacy Golden Amber and Royal Purple default values are migrated to Jack Denim when settings load; other explicitly selected custom accents remain available.
- Replaced black selected cards, selected icon badges and borders in the onboarding preference screens with Jack Denim states.
- Updated the appearance palette to include ten accents and updated the accent picker copy/layout.

## Preserved
- The Aircob brand mark and launcher icon assets from the latest brand-identity project.
- The reusable `AircobOrb` Canvas component and its placement between the welcome description and primary CTA.
- Existing profile schema and stored profile fields.

## Verification
- Kotlin source parser check: no syntax errors detected in the modified Kotlin files.
- Navigation smoke tests: passed for forward, back, welcome-back and resume destinations.
- Source audit: no remaining `#171717` selected-card styles in the app UI.
- Full Android Gradle unit tests and APK build: **not run in this environment** because the supplied project has no Gradle wrapper and Gradle/Android SDK build tooling is unavailable here. Run the existing GitHub Actions workflow (`gradle --no-daemon testDebugUnitTest assembleDebug`) to verify the Android build before installing the APK.
