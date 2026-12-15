# Aircob Chat Experience — Navigation Drawer & Chat UI Upgrade

## Scope
Updated `app/src/main/java/com/koledev/aircob/ui/AircobChatScreen.kt` in the latest Orb Refinement project. The existing shared `AircobOrb` component is reused; the chat screen does not introduce a second orb implementation.

## UI delivered
- Left-side animated navigation drawer with dimmed scrim and close-on-outside-tap.
- Drawer actions: New chat, Search chats, Learning, Journals, Library, Project and Creative Studio.
- Weather Forecast is nested under an expandable More row and remains hidden until expanded.
- Recent conversation list, ordered by most recently updated, with active-conversation highlighting.
- Search field filters locally saved conversation titles.
- Settings button in the chat header and settings shortcut at the bottom of the drawer.
- New-chat empty state inspired by the supplied sample: centered headline, large 204 dp Aircob glass orb, supporting copy and bottom composer.
- Continuous-chat state with scrollable user/assistant messages and the same fixed composer.
- Composer shows add, image, web-search, microphone and send affordances, plus a compact tools row for Web Search, Deep Research and Create Image.
- Adaptive use of the app's existing Material You colour scheme, typefaces and surface tokens.
- Back handling closes overlays first and otherwise returns through the existing app navigation.

## Conversation persistence
Conversation messages and titles are saved in app-private SharedPreferences as JSON. The history is local to this installation and survives app restarts. It is not cloud-synchronised, encrypted independently, or shared across devices. Up to 100 conversations are retained.

## Integration boundaries (important)
- The drawer destinations Learning, Journals, Library, Project and Creative Studio are currently presented as navigation entry points with explanatory dialogs; they are not yet wired to dedicated destination routes in `MainActivity`.
- Weather Forecast points the user to the existing Live Information card; a dedicated weather screen route is not added here.
- The composer image, voice, web-search, deep-research and image-generation controls are UI affordances only in this update. No Android document/image picker, speech recognizer, web-search provider, research engine or image-generation service is connected by these controls.
- Existing custom HTTPS AI gateway behaviour is retained. A real AI service still requires a compatible backend endpoint configured in Personalisation Studio. Tool labels do not by themselves create tool execution.
- The existing shared orb component is used at a larger size on the start state and as the assistant identity marker in messages.

## Verification
- Android manifest parsed successfully.
- Source-level checks confirmed required menu labels, expandable weather entry, local history persistence, large start-state orb, settings dialog, continuous message list and composer controls.
- ZIP archive integrity checked after packaging.
- A full Android Gradle build and on-device UI test were not available in this environment. GitHub Actions remains the authoritative compile/build check.
