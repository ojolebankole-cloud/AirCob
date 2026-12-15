# Aircob Milestone 1 — Smart Home & Live Information

## Scope delivered

This is an additive upgrade to the existing native Android / Jetpack Compose home screen. Existing header, profile actions, task action, weekly date selector, profile-derived summary tiles, daily brief, focus section, floating dock, chat callback and navigation callbacks are retained.

### Smart location, local clock and time zone
- Added an in-context location permission request from the weather card. Aircob requests foreground coarse and fine location only; it does not request background location.
- Uses Android `LocationManager` and the device's available GPS/network location providers. A recent last-known fix is preferred to reduce GPS battery use; otherwise Aircob waits for a fresh fix with a timeout.
- Resolves a readable place name with Android `Geocoder`.
- Uses the weather provider's coordinate-derived IANA time zone for the displayed local clock when available, falling back to the device time zone.
- Shows date, live local time, time-zone ID and short zone label.

### Weather and forecast
- Integrated Open-Meteo Forecast API directly over HTTPS; no API key or SDK is required for development use.
- Current conditions include temperature, apparent temperature, humidity, wind speed, and WMO condition code.
- Displays the next six hourly forecast points, a five-day outlook on expansion, precipitation probability, sunrise and sunset.
- Adds deterministic, weather-data-based guidance for rain, storms, heat, wind and cooler conditions. It is advisory copy, not an emergency alert.
- Caches the last successful response locally in app-private SharedPreferences and uses it when the network is unavailable.
- Refreshes on first home entry when permission is already granted and the cache is absent/stale, then at a 30-minute interval while the home screen remains active. A manual refresh is also available.
- Displays Open-Meteo attribution in the weather card.

## Conversation card
The existing Start a conversation card is retained in its original location and keeps the existing `onOpenChat` callback and Aircob orb. Its copy now rotates through five Aircob introduction slides, with smooth content transitions, animated gradient colour transitions, five selectable indicators, a next control and a 6.5-second automatic advance.

## Returning-user welcome repair
The returning-user welcome screen now has three rotating messages at four-second intervals, animated active indicators, a next action that advances and then continues on the final page, a working Skip action, and the Aircob brand mark on the existing accent-coloured card. The mascot and card composition remain. Light mode receives a white-to-deeper-neutral vertical background gradient; the existing dark-mode gradient is preserved.

## Files changed
- `app/src/main/AndroidManifest.xml`
- `app/src/main/java/com/koledev/aircob/data/LiveWeatherRepository.kt` (new)
- `app/src/main/java/com/koledev/aircob/ui/components/SmartHomeLiveInfo.kt` (new)
- `app/src/main/java/com/koledev/aircob/ui/AircobHomeScreen.kt`
- `app/src/main/java/com/koledev/aircob/ui/WelcomeBackScreen.kt`

## Permissions and privacy
- Added `INTERNET`, `ACCESS_COARSE_LOCATION`, and `ACCESS_FINE_LOCATION`.
- Location is requested only after the user taps **Use my location** (or refreshes the weather before granting permission).
- No background location permission or background location tracking is used.
- Coordinates and the last weather response are cached locally on the device; they are not sent to an Aircob backend. Coordinates are sent to Open-Meteo to retrieve the forecast.

## API terms and attribution
Open-Meteo's public API currently documents free no-key access for non-commercial use, with a stated daily request allowance, and requires CC BY 4.0 attribution. Before shipping Aircob as a commercial/monetised product, confirm the applicable Open-Meteo commercial-use plan/terms. The weather card links to Open-Meteo and shows its attribution.

## Verification status
- Source and project structure inspected.
- Android manifest permission declarations updated.
- API request/response mapping and local cache implemented.
- ZIP integrity and source-level checks are to be completed before handoff.
- A Gradle/Android SDK build could not be run in this execution environment because Gradle and the Android SDK are not installed here. The included GitHub Actions workflow remains the required build verification path. Do not treat this milestone as build-verified until that workflow passes.
