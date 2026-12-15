# Aircob Orb and Onboarding Selection Repair

## Scope
This repair addresses the two visual problems shown in the supplied onboarding screenshots: the flat-looking identity orb on Meet Aircob, and the layered/grey-looking selected states on the personality and goals cards.

## Aircob identity orb
- Replaced the flat oval-and-dot drawing with a procedurally rendered spherical core.
- Added a soft blue atmospheric halo, translucent outer shell, glass rim, radial-lit deep-blue core, internal moving light sweep, specular highlight, and moving particles.
- Added two restrained intersecting orbital paths to create depth without turning the orb into a spinner.
- Kept the drawing in Compose Canvas; no image assets, third-party rendering engine, or continuously allocated particle objects are required.
- Preserved the existing IDLE, LISTENING, THINKING, and SPEAKING states and their distinct animation pacing. Speaking intensity still responds to `audioLevel`.
- Kept the orb's accessible content description and touch-scale response.

## Personality and goals selection cards
- Removed translucent selected-card fills that could create a muddy grey appearance over the screen surface.
- Kept the card surface opaque and consistent with the active theme.
- Selection is now communicated by the Jack Denim border, selected marker/check, and existing typography emphasis.
- Disabled the default pressed ripple on these two card surfaces so a transient touch overlay cannot resemble a second inset rectangle.
- Preserved card content, ordering, dimensions, navigation, and selection state handling.

## Verification status
- Source files were inspected and edited directly.
- Archive integrity is checked after packaging.
- Whitespace/trailing-space validation is performed on the modified Kotlin files.
- Android compilation and device rendering have not been run in this environment. GitHub Actions must confirm compilation, and the updated screens should be visually checked on-device in both light and dark themes.
