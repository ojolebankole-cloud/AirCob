# Phase 3 — Aircob technical identity migration

## Completed

- Migrated the Kotlin namespace from `com.koledev.major` to `com.koledev.aircob`.
- Updated all Kotlin package declarations, imports, test package declarations, and source references.
- Moved production and unit-test source directories to match the new namespace.
- Renamed MaJOR-derived Kotlin classes, objects, functions, properties, and source filenames to Aircob equivalents, including the application root, home screen, onboarding screens, appearance/settings model and store, release catalog, theme, typography, and artwork component.
- Updated the launcher activity manifest entry to the fully qualified new Kotlin class name.
- Preserved the existing Compose UI, layouts, styling, colours, animation definitions, navigation and feature logic.

## Android application ID — deliberately retained pending owner confirmation

`applicationId` is now `com.koledev.aircob`, following the owner's confirmation that the previous app has never been installed or published and was only pushed to GitHub. This is therefore a clean identity change rather than an attempt to update an existing public installation.

Android treats `com.koledev.aircob` as the Aircob application identity. If a future build using `com.koledev.major` is installed on a device, it will not be updated in place by this new package ID; users would need to install Aircob separately. No existing end-user installation or private app data is expected to require migration based on the owner's confirmation.

Current configuration:
- Kotlin/Android namespace: `com.koledev.aircob`
- Android application ID: `com.koledev.aircob` (owner-authorised identity change)
- Launcher activity: `com.koledev.aircob.MainActivity`

## Saved-data compatibility

The following persisted identifiers and formats remain unchanged:
- SharedPreferences file `major_experience_settings`
- SharedPreferences file `major_personalisation`
- Stored onboarding choice ID `when_i_open_major`
- Existing preference field names, profile JSON schema, profile schema version, and enum IDs used for stored values.

The Kotlin enum constant was renamed to `WHEN_I_OPEN_AIRCOB`, while its serialized ID remains `when_i_open_major`. This keeps already-saved values readable. Preference file names were not renamed, copied, or cleared.

## Verification limitations

- Source/package/import scans and structural checks were performed on the supplied Phase 2 archive.
- Gradle compilation, unit tests, APK installation, upgrade testing, and device runtime checks have not been run in this environment. The project does not include a Gradle wrapper.
- Do not treat the migration as build-verified until the Android CI workflow succeeds.


## Phase 4 follow-up

The original Phase 3 snapshot retained the former preference filenames and later-check-in identifier. Phase 4 now uses `aircob_personalisation`, `aircob_experience_settings`, and `when_i_open_aircob` for new Aircob writes. A non-destructive merge reads values from the former preference filenames when present in the same Android application sandbox, and the old serialized check-in ID is normalised when loading/snapshotting. Legacy preference files are not deleted.
