# Aircob Returning-User Welcome Accent Correction & Home Screen Redesign

## Scope

This update builds on the existing Phase 4 project and the previously implemented returning-user welcome screen. It changes only the returning-user welcome screen's colour treatment and the existing-user home screen presentation.

## Welcome screen accent correction

- Removed the fixed cyan panel and fixed teal palette.
- The panel, decorative background, progress motif, Skip control and Continue control now derive from the active Aircob theme accent (`PurpleAccent`).
- Foreground colours use the active Material theme's `onPrimary` colour for contrast.
- The existing Aircob character artwork, welcome copy, personalised name, skip/continue callbacks, entrance animation, and overall sample-inspired vertical composition remain intact.
- Accent changes made in Appearance now flow into this screen rather than leaving a separate cyan brand colour behind.

## Existing-user home redesign

- Reworked the home screen into an airy, pastel-accent dashboard inspired by the supplied reference: editorial greeting, softly tinted background, rounded translucent cards, compact shortcut tiles and a floating dock.
- Kept the existing `Start a conversation` entry card as the primary action and retained its original `Chat` callback.
- Integrated the existing animated Aircob orb into the conversation card as the hero visual.
- Added a floating liquid-glass dock with Home, Chat, central conversation, Plan and Profile affordances. Existing supported callbacks are retained; Chat and Plan still use the app's existing unavailable-action flow, and Profile opens the existing Experience Centre.
- Preserved the existing personalised greeting/check-in, profile context, quick actions, Today card, streak introduction, Pressure Push message, Continue section, and Profile & Settings route.
- Did not invent analytics or project counts. Empty-state language remains explicit where data/features are not implemented.
- Used the current theme accent and theme surface colours throughout so light/dark mode and accent selection remain coherent.
- The dock floats above the system navigation area and the scroll content reserves space beneath it.

## Files changed

- `app/src/main/java/com/koledev/aircob/ui/WelcomeBackScreen.kt`
- `app/src/main/java/com/koledev/aircob/ui/AircobHomeScreen.kt`

## Verification status

- Source-level inspection: completed.
- Welcome accent references: no fixed cyan/teal welcome palette remains.
- Home conversation entry point and callbacks: retained.
- Existing helper logic for greeting, check-in, profile context and pressure message: retained.
- Android XML / resources: unchanged by this UI-only update.
- Gradle compilation, unit tests and physical-device rendering: not run in this environment; must be verified in GitHub Actions / on-device before release.
