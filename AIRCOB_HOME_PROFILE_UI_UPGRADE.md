# Aircob Home and Profile UI Upgrade

## Home
- Preserved the existing home information architecture, navigation destinations, companion hero, shortcuts, Today, momentum, and continuation sections.
- Replaced the header's initial-letter/profile placeholder with the locally saved profile photo; the same photo is used on the profile screen.
- Kept the home visual language aligned with the active Material theme and removed the remaining purple-only quick-action border treatment.

## Profile
- Refined the profile identity area into a solid Material card with a completion progress ring, larger circular photo, clear display name, derived @username, and compact personalisation tags.
- Added an image-picker action to add or change the profile photo.
- The selected image URI is stored in app-private SharedPreferences, and Android's persistable document permission is requested so the photo remains available after the app is closed or restarted.
- Profile photo rendering is shared with the Home header and decodes a downsampled bitmap to reduce memory use.
- Existing onboarding profile data, statistics, settings navigation, and callbacks remain unchanged. No remote account, upload, or backend dependency was added.

## Local-only behaviour
- Display name remains sourced from the locally stored onboarding profile (`preferredName`).
- The displayed username is a stable local handle derived from that name; it is not a server account or globally unique username.
- Profile photo URI is stored only on the device in `aircob_local_profile` preferences.

## Validation
- Source and archive structure inspected; ZIP integrity checked after packaging.
- Android Gradle compilation and device testing were not run in this environment because the supplied project archive does not include a Gradle wrapper and Gradle is unavailable here.
