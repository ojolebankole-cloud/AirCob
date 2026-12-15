# Aircob onboarding — Goals and time selection refinement

## Scope
- Screen 3: Your Goals
- Daily Aircob Time bottom sheet opened from Goals
- Custom morning/check-in time dialog on Your Daily Rhythm

## Functional repair
- Removed the changing `initialSelectedIds` value from the `rememberSaveable` inputs. The parent screen mirrors goal selections into its profile draft; using that changing draft as a saveable-state key could recreate the local selection state during interaction.
- Goal selection now updates the local snapshot and reports the changed set to the parent only from the actual selection action. This avoids a side-effect callback on every recomposition and keeps multi-select stable.
- Goal rows use the clickable Material surface interaction and animate their size and selected styling; the selected state has a vector check icon and a stronger outline.

## UX improvements
- Replaced the translucent gradient/glass styling in the daily-time bottom sheet with a solid Material surface and theme-aware surface colours.
- Kept the centered snapping duration wheel, but reduced its choices to 5-minute increments to make a long range practical to navigate.
- Improved the selected duration rail and clarified the wheel instruction.
- Replaced the translucent gradient/glass background in the custom clock-time dialog with a solid Material surface, a subtle outline, and a cleaner handle.
- Retained the native Material 3 time picker, locale-aware 12/24-hour mode, Cancel, and Save behaviour.

## Preserved
- Goal IDs and their persisted data format.
- Existing onboarding navigation and Continue/Skip callbacks.
- Daily duration range (15 minutes to 20 hours).
- Custom time values and local profile storage.

## Validation
- Source inspected and edited.
- ZIP integrity checked after packaging.
- Android build and device interaction tests were not run in this environment because this archive does not include a Gradle wrapper and Gradle is unavailable here. Please validate the updated APK through the existing Android build workflow.
