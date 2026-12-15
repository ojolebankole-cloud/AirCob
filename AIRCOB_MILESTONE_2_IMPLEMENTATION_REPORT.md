# Aircob Milestone 2 — Global News & Discovery Engine

## Implementation summary

Milestone 2 is an additive implementation on top of the Milestone 1 project. The existing home-screen hierarchy, weather/location card, weekly selector, profile summaries, daily brief, focus section, five-slide conversation carousel, dock and existing navigation remain in place. A Global Pulse preview and a dedicated Global News Centre were added.

## Implemented features

### Global News Centre
- Aggregates public publisher RSS/Atom feeds from multiple sources without embedding API keys.
- Fetches independent feeds concurrently so a slow or unavailable publisher does not block all other sources.
- Keeps successful sources when another feed fails.
- Deduplicates articles by canonical link and sorts by publication time.
- Refreshes while the home preview or News Centre is open, with a ten-minute cache/refresh interval and manual refresh.
- Uses connection/read timeouts, publisher-identifying User-Agent, stale-cache fallback and graceful empty/error states.
- Displays headline, publisher, category, publisher-provided description, relative publication time and a link to the original report.
- Does not scrape or mirror full publisher articles.

### Coverage categories and current feed registry
- Nigeria: Punch, Premium Times, Channels Television.
- World: BBC World, Al Jazeera, The Guardian.
- Business/finance: BusinessDay Nigeria, Nairametrics, BBC Business.
- Shopping/product releases: Engadget.
- Retail: Retail Dive.
- Marketing/advertising: Marketing Dive.
- Technology: TechCrunch, The Verge, BBC Technology, TechCabal.
- Science: NASA Science (APOD feed).
- Sports: BBC Sport.
- Gaming: Polygon, IGN.
- Entertainment: Variety, BellaNaija.

Feed availability and feed formats are controlled by each publisher and may change. Failed sources are isolated and do not prevent other feeds from loading. The category is based on the feed configuration, not an AI classifier.

### Trending Now
- Extracts repeated meaningful terms from current feed headlines.
- Removes common stop words and shows the most repeated terms as topic tags.
- The UI explicitly describes these as feed-derived terms, not social-network trend rankings or an independent popularity measurement.

### Aircob Daily Discovery
- Selects a rotating daily editorial pick deterministically from the current article set.
- Preview appears on the existing home screen and in the News Centre.
- Opens the selected publisher item in its source detail preview.

### Aircob Daily Briefing
- Adds a concise automated digest assembled from current publisher headlines.
- It is explicitly labelled AUTO-CURATED and the UI states that it is not a generative-AI summary.
- A true AI-generated briefing is not connected because the supplied project has no working LLM/backend integration: the existing chat screen explicitly identifies itself as a preview with live AI not connected. No AI provider credentials or endpoint were present in the supplied source. This item remains a clearly identified integration dependency rather than being falsely represented as AI.

### Saved Discoveries
- Saves publisher stories and Wikipedia search entries locally in app-private SharedPreferences.
- Saved items survive app restarts and are stored independently from the rolling news cache.
- Users can save/unsave from story cards and the story detail dialog, then open the Saved view.
- Saved data contains article metadata and source links, not rehosted full articles.

### Wikipedia knowledge search
- Uses the public MediaWiki Action API search endpoint on English Wikipedia.
- No API key, account or registration is required for the search endpoint.
- Search supports people, places, events and general topics.
- Results show a title, search snippet and direct Wikipedia link; tapping opens the Wikipedia entry.
- Wikipedia entries can also be saved to Saved Discoveries.

## API/key and licensing notes

- No news API key or third-party aggregator key is required by the current feed registry.
- Wikipedia search uses the public MediaWiki API and requires no key for this read-only search use.
- Wikimedia requires descriptive User-Agent identification, asks clients to respect rate limits and `Retry-After`, and recommends a contact URL/email in the User-Agent. The source currently identifies the Android package but does not invent a support contact. Configure Aircob's verified public support URL or email in the User-Agent before release.
- Public RSS availability does not automatically grant unrestricted commercial republication rights. The UI preserves publisher attribution and links to original articles, but Aircob must review each publisher's feed terms and licensing before a commercial/monetised release. RSS providers can withdraw or change feeds.
- The implementation deliberately shows headline/description metadata and links out; it does not present publisher articles as Aircob-owned content.

## Design approach

- Followed editorial mobile news patterns: strong headline hierarchy, small category/source metadata, compact cards, topic chips, saved/bookmark affordances, and a separate full-feed destination.
- Retained Aircob's existing typefaces, colour scheme, rounded surface treatment, spacing language and light/dark theme tokens.
- Added the Global Pulse and Daily Discovery preview after the existing Milestone 1 live-information card. Existing cards and navigation were not removed or reordered beyond this additive insertion.

## Files added/changed

- Added `app/src/main/java/com/koledev/aircob/data/DiscoveryRepository.kt`.
- Added `app/src/main/java/com/koledev/aircob/ui/GlobalNewsCentre.kt`.
- Updated `app/src/main/java/com/koledev/aircob/ui/AircobHomeScreen.kt` to add the home preview callback and Global Pulse preview.
- Updated `app/src/main/java/com/koledev/aircob/MainActivity.kt` to add the News Centre destination and Back navigation.

## Verification status

- Source structure and integration points reviewed.
- Existing `INTERNET` permission from Milestone 1 is reused; no new runtime permission is introduced.
- No API keys or secrets were added.
- Network behavior is isolated per feed with timeouts and stale-cache fallback.
- ZIP integrity and `git diff --check` should be verified after packaging.
- A Gradle/Android SDK build cannot be run in this environment because the supplied project has no Gradle wrapper and this runtime has no Gradle/Android SDK installation. GitHub Actions remains the authoritative compile/test check. Do not treat Milestone 2 as build-verified until that workflow passes.

## Known remaining integration item

- AI-generated briefing requires a real model provider/backend connection. Until then, Aircob correctly labels the implemented briefing as an automated headline digest rather than claiming it is AI-generated.
