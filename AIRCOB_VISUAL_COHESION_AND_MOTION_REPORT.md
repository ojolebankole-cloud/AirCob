# Aircob Visual Cohesion & Onboarding Motion Pass

## Implemented

### Signature orb
- Re-coloured the reusable `AircobOrb` to a Jack Denim / cool-blue palette.
- Replaced the violet and pink liquid fields with denim blue, slate blue, ice blue and cyan.
- Kept the existing runtime Canvas renderer and reusable IDLE / LISTENING / THINKING / SPEAKING states.

### Daily time sheet (Goals step)
- Replaced the 5–60 minute slider with a vertical, center-snapping wheel.
- New selectable range: 15 minutes through 20 hours (1-minute increments).
- Added fading neighbouring values, a glass selection rail, translucent gradient sheet, soft border and elevation.
- Kept the selection local until the user confirms, then returns the exact minute value to the onboarding profile.
- Profile validation now accepts up to 1,200 minutes while retaining compatibility with existing saved profiles that used 5–14 minutes.

### Clock picker
- Replaced the plain AlertDialog presentation with a custom rounded glass dialog.
- Added translucent gradient surface, white highlight border, deeper shadow, improved heading/support text and denim Save action.
- Preserved the existing 12/24-hour device preference and custom-time persistence.

### Welcome and onboarding motion
- Added staggered welcome entrance transitions for the brand eyebrow, title, supporting copy, orb and CTA.
- Increased the shared six-route onboarding transition timing and softened the horizontal movement.
- The orb remains between the welcome copy and the primary CTA.

### App sheet surfaces
- Applied the glass-white surface and Jack Denim scrim treatment to the Experience Centre sheet.
- The Goals daily-time sheet and clock picker use matching rounded glass styling.

## Verification status
- Source-level edits and targeted static checks completed.
- ZIP integrity will be checked after packaging.
- Gradle unit tests and APK compilation were not run in this environment because Gradle / Android SDK build tooling is not installed here.
- Device-level fling, sheet, and animation performance still needs verification on the target Android phone.
