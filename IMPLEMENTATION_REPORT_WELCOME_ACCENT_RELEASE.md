> Historical implementation record: the MaJOR name and terminology below describe the project at the time this report was written. These references are retained for audit history and are not current Aircob branding. Source paths in this report have been updated to the current Aircob package where possible.

# MaJOR — Welcome Back, Golden Amber & What's New

## Implemented

- Set Golden Amber (`#F2B544`) as the default accent in the theme palette and accent model.
- Migrate the previous default Royal Purple accent to Golden Amber when loading saved appearance preferences. Explicit non-default accent choices remain intact.
- Added a dedicated returning-user Welcome Back screen. It uses the saved preferred name, presents the MaJOR/Aircob hero artwork, includes the greeting “Good to have you back, my friend.” and a prominent “Continue to MaJOR” action.
- First-time users continue through the existing Meet MaJOR onboarding. Incomplete profiles continue to use the existing draft-resume flow.
- Added a persisted “Show Welcome Back” switch under Profile & Settings → Personalisation. It defaults on; turning it off bypasses the greeting and opens Home.
- Populated the release catalogue for installed version `0.1.0` with notes describing only the onboarding/navigation and experience changes represented in this source tree.
- The release sheet is scheduled after the Home route is ready, is version-aware, and is not repeated after the version is marked viewed.

## Flow

- First-time: Splash → Meet MaJOR → onboarding → Home → What's New (if unseen).
- Returning, greeting enabled: Splash → Welcome Back → Home → What's New (if unseen).
- Returning, greeting disabled: Splash → Home → What's New (if unseen).
- Incomplete onboarding: existing Meet MaJOR resume flow remains in place.

## Verification limits

The supplied archive does not contain `gradlew` or the Gradle wrapper directory, and no system `gradle` executable is available in this environment. Therefore a Gradle compile, unit-test run, APK build, and emulator/device visual test could not be performed here. Source-level wiring and the changed files were inspected, but build verification remains outstanding.
