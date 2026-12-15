# Aircob Home Screen & Feature Update — Implementation Report

## Scope

This update was made against the uploaded `AirCob-main (3).zip` project and the supplied Global Pulse/Reuters-style news-screen reference image. The requested 2D runner/gameplay redesign was deliberately excluded. The existing runner implementation was not edited.

## Project inspection

The extracted project contains 133 files, including 42 Kotlin source files and four existing JVM unit-test files. The inspection covered the project/build configuration, Android manifest and permissions, GitHub Actions workflow, source packages, UI components, data/repository layer, resources/fonts, tests and the existing implementation notes/reports.

The app is a native Android application using Kotlin and Jetpack Compose. The existing project already contained onboarding/profile flows, an experience/settings sheet, weather and discovery repositories, a productivity hub, a news centre, a command-centre implementation, and a Sketch Runner destination.

## Implemented changes

### 1. Home Screen structure

`AircobHomeScreen.kt` now places the Home content in the requested default order:

1. Existing header arrangement, with Tools Kit and Settings actions on the left, greeting and profile photo on the right.
2. Location/date/time/time-zone information presented directly on the page background rather than inside its former card.
3. Create a New Task.
4. Start a Conversation, retaining the five-slide carousel and making its selected slide saveable.
5. Your Week at a Glance, with month/year, seven-day selector, and goals/interests/hobbies totals together.
6. Compact Weather card.
7. Your Daily Brief.
8. Global Pulse News preview.
9. AI Daily Discovery.
10. Sketch Run preview.
11. Paint Studio preview.
12. Notepad preview.
13. Brain Teasers preview.
14. Today's Focus.
15. Tools Kit card.
16. Delta Scan planned entry.
17. Good Memories planned entry.

The Home Command Centre card and its separate Home shortcut have been removed. The underlying `AircobCommandCentre.kt` implementation and its route branch have been retained rather than deleted. It is not currently exposed through a replacement Home entry.

The Home scroll state is held inside a `SaveableStateProvider`, and date selection and carousel slide selection use saveable Compose state. Product Hub and News destinations also receive saveable-state containers. Returning from the News Centre's Profile tab now returns to News rather than unexpectedly dropping the user back at Home.

### 2. Weather

`SmartHomeLiveInfo.kt` now has two distinct Home elements:

- An inline location/date/time/time-zone strip with no surrounding card.
- A compact weather card which expands in place to show the available current conditions, feels-like temperature, humidity, wind, hourly forecast, five-day forecast, sunrise/sunset and an Open-Meteo attribution.

The existing `LiveWeatherRepository` is used for device location, weather retrieval and cached data. The expanded/collapsed choice is saveable. Location permission is requested only when the user asks for weather and access is not already granted.

### 3. Global Pulse News — based on the supplied reference

`GlobalNewsCentre.kt` and `DiscoveryRepository.kt` were updated to give the News Centre an image-led editorial layout inspired by the sample:

- Branded masthead and refresh action.
- Horizontally scrolling circular category filters.
- A large photographic featured-story card with category, headline and source/time metadata.
- Latest-story rows with article thumbnails, publisher and date information.
- Bottom navigation for Trending, Search, Categories, Saved and Profile.
- An article view with a large image header, floating back/bookmark/share actions, a rounded white article sheet, category, headline, publisher/date, reading-time estimate, summary, source attribution and related stories.

News remains publisher-feed based. Story photographs are used only when a feed provides an image URL through its media/enclosure/description metadata. Image loading validates HTTP/HTTPS URLs, limits downloaded image bytes, decodes to a bounded image size and uses a visual fallback when the feed has no usable image. No unrelated image is assigned to a headline.

The article view intentionally displays the publisher-provided feed summary, not a scraped or reconstructed copy of the full publisher article. The original publisher link remains available from the article page. The source and publisher attribution are retained.

The repository now includes Politics, Culture and Lifestyle feed/category entries, and keeps article metadata in its existing local cache/bookmark store. Actual feed availability and image availability remain dependent on the external publishers and the user's network.

### 4. AI Daily Discovery and settings

The Home card now offers an on-demand personalised Daily Discovery generated through the app's existing HTTPS AI gateway. It uses the user's selected goals, interests and hobbies, and caches a generated result for the day. It does not pretend that an AI service is connected when no endpoint is configured.

An **AI Connection** section has been added to the Settings bottom sheet. The user can save or clear an HTTPS endpoint there. Saving an endpoint does not verify the service or its privacy practices; the UI states that profile context is sent only when the user explicitly invokes an AI feature.

### 5. Paint Studio

The Paint Studio has been expanded with Pencil, Pen, Marker, Eraser, Line, Rectangle, Circle and Text tools; a colour palette and custom RGB picker; brush sizing; up to four basic stroke layers; undo/redo; square/landscape/portrait canvas presets; image import; local drawing persistence; clear and PNG export.

This is a useful first-pass drawing studio, not a professional layer-based illustration editor. Layers currently provide basic stroke grouping/selection; advanced layer visibility, ordering, masks, blend modes and vector editing are not implemented.

### 6. Notepad

The Notepad now supports multiple locally stored notes, create/edit/delete, search, timestamps and a recent-note preview. It reads the older single-note preference keys so an existing note can be migrated forward when the user saves it. Local quick-summary/checklist helpers are available, with optional connected-AI assistance when the user has configured an endpoint.

### 7. Brain Teasers

The Brain Teasers experience now includes a riddle prompt, answer entry/checking, hints, answer reveal/explanation, next-riddle navigation and a session score. The initial content is a small built-in riddle set; a remote content feed and persistent cross-session score are not part of this update.

## Deliberately excluded / not fully specified

### 2D game

No changes were made to `SketchRunnerGame.kt`. Its SHA-256 is unchanged from the original ZIP:

`4deec00c0596078b77eb5ae114d34f1eef6a1f7e12f17509f2eb0aa8d00a6d37`

The Home placement/preview remains, but the game concept, mechanics, sprites, environments, embedded mini-game and full-screen game redesign are reserved for the separate planning phase requested by the user.

### Delta Scan and Good Memories

These appear at the end of Home as clearly labelled planned entries. Their existing requirements did not define the actual workflows or data model, and the source inspection did not establish complete feature implementations to connect. They have not been represented as completed features and no speculative scanner or memory system has been invented.

## Files changed

Eight Kotlin files were modified:

- `app/src/main/java/com/koledev/aircob/MainActivity.kt`
- `app/src/main/java/com/koledev/aircob/data/DiscoveryRepository.kt`
- `app/src/main/java/com/koledev/aircob/ui/AircobChatScreen.kt`
- `app/src/main/java/com/koledev/aircob/ui/AircobHomeScreen.kt`
- `app/src/main/java/com/koledev/aircob/ui/GlobalNewsCentre.kt`
- `app/src/main/java/com/koledev/aircob/ui/ProductivityHub.kt`
- `app/src/main/java/com/koledev/aircob/ui/components/SmartHomeLiveInfo.kt`
- `app/src/main/java/com/koledev/aircob/ui/experience/ExperienceCentre.kt`

The original runner source, existing tests, manifest, build scripts, resources and other feature implementations were not edited.

## Verification status and limitations

- The original ZIP was extracted and checked; the updated project archive was integrity-checked after packaging.
- A source-level Kotlin syntax scan reported no `expecting` or `unexpected tokens` parser diagnostics for the changed Kotlin files.
- That scan is **not** an Android compile: the local compiler did not have Android/AndroidX/Compose dependencies on its classpath and therefore emitted unresolved platform/library symbols.
- A full Gradle build and unit-test run could not be executed in this environment. There is no `gradle` executable or Gradle wrapper in the uploaded project, and no Android SDK is configured in this container.
- The project contains `.github/workflows/android.yml`, which is configured to run `testDebugUnitTest assembleDebug` in GitHub Actions. This update has not been pushed to or run through the user's GitHub Actions, so CI success is not claimed.
- No emulator/device was available for visual, interaction, location-permission, RSS-source, image-loading, note-persistence or gallery-export runtime testing.

Accordingly, this report describes source changes and static inspection only. The code should be built and exercised in the project's Android/GitHub Actions environment before release.
