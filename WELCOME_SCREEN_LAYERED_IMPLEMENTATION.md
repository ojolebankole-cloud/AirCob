> Historical implementation record: the MaJOR name and terminology below describe the project at the time this report was written. These references are retained for audit history and are not current Aircob branding. Source paths in this report have been updated to the current Aircob package where possible.

# MaJOR layered first-time welcome screen

## Implemented direction

The first-time `MeetAircobScreen` now follows the supplied layered welcome reference:

1. **Atmospheric background:** the existing MaJOR four-domain illustration is enlarged, blurred, softened and tinted across the full screen.
2. **Aircob foreground:** the supplied Aircob character is isolated from its black source background and placed as a crisp foreground image. It is sized against the available screen height and overlaps the white sheet edge in a controlled way.
3. **White content sheet:** a bottom-anchored white panel with rounded upper corners contains the eyebrow, headline, supporting copy and primary setup action. The text and button are drawn above the character layer for legibility.

## Asset processing

The supplied Aircob PNG did not contain an alpha channel; it was RGB with a solid black background. The character was separated from that background, edge-softened, tightly cropped and saved as:

`app/src/main/res/drawable-nodpi/aircob_welcome.png`

The resulting asset is RGBA with transparency and retains the full character, including the hammer, gloves and boots.

## Screen behavior preserved

- `MeetAircobScreen` function signature and navigation callbacks are unchanged.
- Existing draft-resume behavior and dynamic button labels are preserved.
- Existing onboarding typography resources are reused: Manrope for the headline/eyebrow/button and DM Sans for supporting copy.
- The returning-user `WelcomeBackScreen` and startup routing were not changed in this implementation.

## Verification

- Confirmed the new drawable exists and has an alpha channel.
- Confirmed the referenced drawable resource name matches `R.drawable.aircob_welcome`.
- Kotlin parser pass found no syntax/parser diagnostics in `MeetAircobScreen.kt`.
- A full Android Gradle build/device screenshot test was not run: the supplied project has no Gradle wrapper, and Android/Compose classpaths are not available in this environment. Run the repository's GitHub Actions Android workflow for authoritative compile/test verification.
