# Aircob Icon and Navigation Refinement

## Implemented
- Added the official Compose Material Icons Extended dependency.
- Replaced the Home bottom dock's text-symbol glyphs with vector icons for Home, Chat, Plan and Profile.
- Replaced the oversized centre star glyph with the animated Aircob Orb, sized at 56 dp inside a 58 dp touch area.
- Increased the dock height slightly and retained a solid Material surface with a restrained outline and elevation.
- Replaced the smiling-face profile fallback with a person-outline icon; a saved profile initial still appears when available.
- Replaced Home shortcut symbols with distinct vector icons for Chat, Voice, Music, Project and Plan my day.
- Replaced profile settings, activity statistics, and forward affordance symbols with vector icons.
- Replaced Experience Centre menu and feature-category symbols with named Material vector icons.
- Replaced onboarding back-chevron text with a vector back icon.
- Used the active Material primary colour for the Home and Profile accents.

## Design constraints
- No emoji are used as navigation icons.
- The bottom-centre action is the animated Aircob Orb, not a star glyph.
- Navigation icons are vector assets, so they remain crisp at different display densities and font scales.
- Existing navigation callbacks and feature availability behaviour are unchanged.

## Validation
- Source-level inspection and whitespace checks were performed.
- This environment does not contain a Gradle wrapper or installed Gradle, so Android compilation and tests were not run.
