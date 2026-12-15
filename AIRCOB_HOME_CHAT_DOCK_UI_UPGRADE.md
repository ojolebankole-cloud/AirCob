# Aircob Home, Chat and Navigation Dock UI Upgrade

## Reference implementation

The supplied reference screenshots were used as the primary visual target for the home layout and chat composition. The implementation keeps Aircob's existing Jack Denim identity, typography, theme system, onboarding profile data and existing animated orb.

## Home screen

- Reworked the top area into a compact personal greeting and profile header.
- Added the wide teal Create a new task action, retaining the existing planning placeholder behaviour rather than pretending tasks are persisted.
- Added a horizontally selectable seven-day calendar strip with month navigation and a selected-day treatment.
- Added three compact summary tiles based only on saved onboarding profile data: goals, interests and hobbies. No fabricated email, meeting or productivity totals are displayed.
- Added a Daily Brief card with a personalised nudge and up to three saved goals.
- Preserved the existing Start a conversation card and its Aircob orb, with its action now opening the chat screen.
- Added a Today's Focus section based on the user's saved goals.

## Chat screen

- Added a dedicated Aircob chat destination with a conversation header, companion identity strip, incoming/outgoing message bubbles, timestamps and a rounded composer.
- Added local message entry, send action, IME send handling and automatic scroll to the latest message.
- Attachment and microphone affordances are visual placeholders; their integrations are not enabled.
- Live AI service integration is not present in the supplied project. The screen explicitly communicates this and does not fabricate AI responses.

## Navigation dock

- Replaced the old full-width five-item dock with a floating rounded navigation pill and a separate circular animated Aircob orb action.
- Kept Home, Chat, Plan and Profile destinations accessible.
- Kept the animated orb as a separate dock action that opens Chat.

## Scope and verification

- Existing onboarding, profile, appearance settings, data models and orb implementation were retained.
- The previous orb and onboarding selection-card repair from the supplied base ZIP is preserved.
- Static source review and ZIP integrity checks are performed for this delivery.
- Android compilation and on-device visual verification still require the project's GitHub Actions/device workflow.
