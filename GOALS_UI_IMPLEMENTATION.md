> Historical implementation record: the MaJOR name and terminology below describe the project at the time this report was written. These references are retained for audit history and are not current Aircob branding. Source paths in this report have been updated to the current Aircob package where possible.

# MaJOR onboarding — Goals UI update

## What changed
- Reworked `YourGoalsScreen` into a clean, premium, typography-led Compose layout.
- Replaced the handwritten-style hierarchy with a consistent native sans-serif hierarchy, stronger headline scale, centered supporting copy, and a compact progress treatment.
- Refined goal rows with larger touch targets, cleaner rounded surfaces, clearer selection contrast, and animated selection feedback.
- Kept all existing goal IDs, selection state callbacks, skip behavior, and onboarding navigation callback contract intact.
- The main Continue action now opens a Material 3 modal bottom sheet.
- The sheet includes the requested daily-learning-time selector, a selected 15-minute default, adjacent selectable minute values, an animated yearly book estimate, and a final Continue action.
- The final Continue action invokes the existing onboarding callback; dismissing the sheet leaves the user on the Goals screen.

## Implementation notes
- The screen remains native Jetpack Compose and uses the project's existing Material 3 dependency.
- Typography uses the platform sans-serif family already configured by the app theme, avoiding an external font download or runtime font dependency.
- The daily minute selection is currently local to the sheet and is not added to the persisted profile schema; the existing profile model has no learning-duration field.
