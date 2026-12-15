# Aircob Onboarding UI/UX Fixes

## Implemented

1. **Denim-blue brand controls**
   - Replaced black onboarding actions and goal selection markers with Aircob jacket denim blue (`#2F6387`).
   - Updated the light-theme onboarding text ink to a readable deep denim blue (`#244B68`).
   - Updated interest and hobby selection colours to the same brand family.

2. **Consistent progress and headers**
   - Converted the later onboarding dot indicators to five equal segmented bars.
   - Interests and Hobbies both show step 2 of 5; Goals, Daily Rhythm and Personality show steps 3, 4 and 5.
   - Standardised the Aircob / Personal header and step label across the five onboarding sections.

3. **Insets and spacing**
   - Added status-bar inset clearance to Hobbies and standardised the top inset spacing across onboarding screens.

4. **Daily Aircob engagement goal**
   - Replaced the tap-adjacent wheel with a touch-responsive slider from 5 to 60 minutes in one-minute increments.
   - Reframed the copy around daily conversations with Aircob AI, not learning or books.
   - Persisted the selected minutes in the local onboarding profile and restored the value when revisiting the Goals step.
   - Added validation for the 5–60 minute range and exposed the saved value in the profile summary.

## Compatibility

- The new `dailyChatMinutes` JSON field is optional when decoding, so profiles saved by older app versions remain readable.
- No schema-version bump is required for this additive optional field.
- This is an overlay patch: it contains only changed source and test files. It does not replace `.git`, `.github`, Gradle configuration, signing files, or other project content.

## Verification status

The source changes and test assertions have been reviewed, but an Android Gradle build has not been run in this environment. Run `gradle --no-daemon testDebugUnitTest assembleDebug` in the project before committing and pushing.
