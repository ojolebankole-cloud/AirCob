# Aircob Milestone 4 — Personal Intelligence & Advanced Experience

## Delivery summary

Milestone 4 is integrated on top of the Milestone 3 source ZIP. The existing onboarding flow, profile, theme system, home-screen visual language, Smart Home card, Global News Centre, Productivity Hub, Sketch Run and other previous milestone screens were retained. The Command Centre is a new destination and the home-screen changes are additive.

## Implemented features

### 1. Aircob Command Centre
- New Command Centre destination, reachable from a dedicated home card and the home header.
- Central dashboard with shortcuts to voice, music discovery, What's Happening, Quick Search, Random Discovery, Personalisation Studio and Advanced AI.
- Connected-space shortcuts into the existing Chat, Global News Centre, Productivity Hub and Profile screens.
- Back navigation returns to the previous home experience.

### 2. Voice assistant
- Uses Android's speech-recognition activity to capture a spoken request; the app does not run an always-listening wake-word service.
- Routes common spoken commands to Productivity, News, Music Discovery and Quick Search.
- Sends general spoken requests to the configured AI proxy when one is connected.
- Uses Android TextToSpeech to read connected-AI replies aloud.
- Speech recognition and speech output depend on a compatible recognition/TTS service being installed and available on the device.

### 3. Personal Dashboard
- Displays the user's saved onboarding profile counts: goals, interests and hobbies.
- Provides direct access to the saved profile, conversations, news and productivity tools.
- Recommendation query defaults are derived from selected onboarding interests; the app does not claim to run a machine-learning recommendation model.

### 4. Personalisation Studio and home layout
- Eight existing home cards can be independently shown or hidden:
  - Live information
  - Global discovery
  - Productivity toolkit
  - Weekly calendar
  - Personal stats
  - Daily brief
  - Conversation carousel
  - Today's focus
- Each card can be moved up or down. Order and visibility are saved in SharedPreferences and restored when returning to Home.
- The original greeting, create-task entry, Command Centre entry and bottom dock remain fixed anchors; those are not currently movable or hideable.

### 5. Music Discovery
- Uses Apple's public iTunes Search endpoint for song, artist, album and artwork metadata; no API key is embedded.
- Search can be customised by artist, mood or genre.
- The default search phrase is selected from the user's onboarding interests.
- Album artwork is loaded asynchronously; selecting a result opens its external iTunes/Apple listing.
- This milestone does not include an in-app audio player or offline music downloads.

### 6. What's Happening
- Reuses the Milestone 2 publisher RSS aggregation and shows the latest available headlines.
- Refreshes the feed and opens the publisher's original article in the user's browser.
- Feed availability depends on the publishers' RSS endpoints and network access.

### 7. Quick Search
- Searches current/cached publisher headline metadata and Wikipedia search results.
- Wikipedia remains keyless; result links open the relevant reference page.
- Search reports empty results and service errors rather than fabricating matches.

### 8. Random Discovery
- Selects a random item from the available news feed and a random music result based on the user's interest-derived search phrase.
- Results are sourced, clickable items rather than generated or invented facts.

### 9. Advanced AI integrations
- Added a configurable HTTPS AI proxy connection, stored locally as an endpoint URL. No model API key is embedded in the Android APK or stored by this implementation.
- Request contract: `POST application/json` with `{ "input": "...", "context": "...", "app": "Aircob" }`.
- Response contract accepts `reply`, `output`, `text`, or an OpenAI Chat Completions-style `choices[0].message.content` field.
- The configured gateway is now used by the Aircob Chat screen, Command Centre assistant and Milestone 3 Notepad AI helper.
- Profile context is included only when the user submits a request. Note contents are sent only when the user explicitly presses the AI note-assistant action. The endpoint operator receives the submitted prompt and context.
- The endpoint must be a valid HTTPS URL. Saving a URL does not prove that the service is reachable; the first AI request is the connection test.

## Important limitations — do not treat as completed production services

1. **No hosted AI provider or backend is included.** Aircob's AI features become genuinely model-powered only after the owner supplies and deploys a compatible HTTPS proxy endpoint. Until then, the app clearly reports that AI is not connected; it does not pretend local text helpers are generative AI.
2. **The AI proxy contract is custom.** A backend adapter is required if the chosen provider expects a different request schema, authentication, model selection, or response envelope. Provider secrets should remain on the server, not in the Android client.
3. **Voice is not a wake-word assistant.** It launches the Android speech-recognition UI when requested. Device support, language availability, connectivity and recognition quality depend on Android's installed speech service. Text-to-speech depends on the device's TTS engine.
4. **Music Discovery is metadata discovery, not a streaming service.** Tracks open externally; no in-app playback, user library sync or streaming entitlement is implemented.
5. **Personal recommendations are rule-based.** They use selected interests to form discovery searches and show profile context; there is no trained ranking model or cross-user behavioural analytics.
6. **Personal Dashboard is profile-based.** It does not yet aggregate Google Calendar, email, contacts, health, finance, or third-party account data.
7. **Home customisation covers the eight named cards above.** Fixed navigation and primary action elements remain in place by design.
8. **What's Happening inherits RSS limitations** already documented in Milestone 2. Feed access, publisher licensing, availability and commercial display rights must be reviewed before monetised release.
9. **No full Android Gradle build or physical-device test was possible in this environment.** The source archive has no Gradle wrapper and this runtime has no Android SDK/Gradle installation. A standalone Kotlin parser pass found no syntax-token errors, but cannot establish successful Android/Compose compilation. GitHub Actions and device testing remain required.

## Files added

- `app/src/main/java/com/koledev/aircob/data/AircobPersonalisationStore.kt`
- `app/src/main/java/com/koledev/aircob/data/MusicDiscoveryRepository.kt`
- `app/src/main/java/com/koledev/aircob/ui/AircobCommandCentre.kt`

## Files updated

- `app/src/main/java/com/koledev/aircob/MainActivity.kt` — Command Centre route and callbacks.
- `app/src/main/java/com/koledev/aircob/ui/AircobHomeScreen.kt` — additive Command Centre entry and user-controlled ordering/visibility for eight major home cards.
- `app/src/main/java/com/koledev/aircob/ui/AircobChatScreen.kt` — connected AI gateway integration and honest connection state.
- `app/src/main/java/com/koledev/aircob/ui/ProductivityHub.kt` — connected AI note-assistant action while retaining local summary/checklist helpers.

## Validation performed

- Kotlin parser pass over changed Kotlin sources: no parser-level `expecting`, `unexpected tokens`, unclosed-brace or unclosed-comment diagnostics.
- Android manifest XML parsed successfully.
- ZIP archive integrity checked after packaging.
- Whitespace scan run on changed Kotlin and report files.
- **Not performed:** Android Gradle compilation, emulator/physical-device execution, speech-recognition test, TTS test, RSS/iTunes live endpoint test, or connection to an actual AI backend.


## Orb visual refinement (follow-up update)

The shared `AircobOrb` component has been redesigned centrally, so its appearance is consistent anywhere the component is used (onboarding, Home conversation card, Home floating action button and Chat identity strip). The previous radar-like orbit rings and travelling particle dots have been removed.

The replacement is a procedural Compose Canvas orb with:
- A translucent spherical glass shell, layered refractive rim and soft studio reflections.
- A deep blue core retaining Aircob's existing blue/teal identity, with restrained violet/pink refraction accents.
- Curved, translucent inner energy ribbons and independently moving highlights to create a layered, fluid-glass appearance.
- Slow idle breathing and continuous internal movement; more responsive timing for listening, thinking and speaking states.
- A shared `AircobOrbState` API and accessibility description.

The Command Centre Voice Assistant screen now uses the shared orb and switches to the THINKING visual state while an AI request is in progress. The orb is a procedural 2D-rendered visual, not a physically simulated 3D model; it is designed to remain crisp at the different sizes used across the app.

Verification for this follow-up:
- All existing `AircobOrb` call sites continue to use the same shared composable API.
- Android manifest remains unchanged and valid.
- No full Gradle/Android SDK build or physical-device animation test was available in this environment. GitHub Actions and on-device testing remain required before release.
