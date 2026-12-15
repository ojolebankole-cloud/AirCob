# Aircob Phase 4 — Saved-Data Protection and Legacy Reference Audit

## Scope

Audited the Phase 3 final project ZIP, including onboarding profile persistence, appearance settings persistence, serialized identifiers, Kotlin callbacks, active source references, documentation paths, and existing unit tests.

## Saved-data findings and fixes

- Onboarding profiles are stored as one JSON string under `profile_json`; writes use `commit()` on an IO dispatcher and are guarded by a coroutine `Mutex`.
- Draft and completed profiles are validated before writing. Corrupt or unsupported records are not automatically overwritten.
- The profile schema remains version `1`; no field names, profile fields, interest IDs, hobby IDs, goal IDs, personality IDs, address-style IDs, or timing values were changed.
- The old later-check-in value `when_i_open_major` is now accepted as a legacy input and normalised to `when_i_open_aircob` in memory. Subsequent saves emit the Aircob value.
- The active UI enum, home-screen prompt matching, validator, and callback now use Aircob names.
- Preference files now use `aircob_personalisation` and `aircob_experience_settings`. Before reading or writing, each store non-destructively merges keys from its former MaJOR-named preference file if one exists in the same Android application sandbox. Existing Aircob values take precedence. A one-time completion marker prevents a later reset from re-importing cleared settings. Legacy files are never cleared or deleted. The merge only works within the same Android application sandbox; it cannot read private data from a separately installed old application ID.
- Because the owner confirmed the previous app was never installed or published and was only pushed to GitHub, there is no known installed-user dataset to migrate. The fallback merge is defensive protection, not evidence that prior device data exists.

## Remaining MaJOR references and classification

- `major_personalisation`, `major_experience_settings`, and `when_i_open_major` remain only as explicit legacy migration inputs.
- Historical implementation reports retain original MaJOR names where they describe the project at the time the work was performed. Their package paths have been updated to the current Aircob source location where possible. These are historical records, not active app branding.
- Active Kotlin source no longer uses MaJOR-derived callbacks or the old serialized check-in ID for new writes.

## Verification performed

- Static search of active Kotlin source for MaJOR-derived identifiers and old preference names.
- Checked profile codec, validation, draft/completed save paths, corrupt/unsupported handling, and settings load/save paths.
- Updated README source paths to the migrated package.
- Added unit coverage for legacy serialized-ID normalisation and validation.

## Not claimed

Gradle compilation, Android runtime SharedPreferences migration, and device installation have not been executed in this environment. These require the Android Gradle build/CI or a device run.
