# Aircob Typography System — Implementation

## Included font families

The optimized Android project bundles five curated families:

| Family | Weights | Intended use |
|---|---|---|
| Manrope | 400, 500, 600, 700, 800 | Brand, display and screen headings, names, card titles, buttons, navigation and metadata |
| DM Sans | 400, 500, 600, 700 | Body copy, descriptions, supporting text, settings, release notes, dialog copy and text input |
| Playfair Display | 400, 500, 600, 700 | Selective emotional/editorial phrases and motivational statements |
| Space Grotesk | 400, 500, 600, 700 | Counts, progress values, time values and numeric emphasis |
| Caveat | 400, 500, 600 | One restrained handwritten motivational accent on Home |

Static TTF weights are used rather than bundling both variable and static copies. This makes each Compose weight mapping explicit and predictable. The original archive's duplicate optical-size variants, italics, unused families, README files and extra weights are not copied into Android resources. OFL license notices for all five included families are retained under `app/src/main/assets/fonts/licenses/`.

## Excluded from the app bundle

The following families are not used by the current screens and therefore are not bundled: Caacupe One, Zeyada, Open Sans, Oswald, Smooch Sans, Dancing Script and Shadows Into Light. Oswald and Smooch Sans remain possible future display treatments, but there was no current text element that justified shipping them in this implementation. The handwritten alternatives overlap in role; Caveat is the single selected handwritten accent.

## Typography scale

| Role | Target size | Family |
|---|---:|---|
| Hero / display | 36–40sp | Manrope ExtraBold |
| Welcome name | 30–38sp, responsive to name length | Manrope ExtraBold / Black |
| Screen title | 28–34sp | Manrope Bold |
| Editorial phrase | 19–23sp | Playfair Display Medium |
| Section title | 18–24sp | Manrope Bold |
| Card title | 15–17sp | Manrope SemiBold |
| Body paragraph | 14–16sp | DM Sans Regular |
| Supporting copy | 12–14sp | DM Sans Regular |
| Option title | 14–15sp | Manrope SemiBold |
| Button | 14–16sp | Manrope SemiBold / Bold |
| Metadata | 9–11sp | Manrope Medium / SemiBold |
| Numeric emphasis | 20–36sp | Space Grotesk |
| Handwritten accent | 18sp | Caveat Medium |

The existing layouts were retained. Typography sizes were normalized only where the typography plan called for a clear change, notably the Welcome Back editorial line and Home motivational phrases. No theme colours, layouts, navigation, business logic or onboarding behaviour were intentionally changed.

## Screen assignments

- **Welcome Back:** Manrope for brand labels, welcome eyebrow, name and CTA; Playfair Display for the personal greeting; DM Sans for supporting copy.
- **Meet Aircob:** Manrope for brand labels, main introduction, CTA and action labels; DM Sans for explanatory copy.
- **Interests:** Manrope for step markers, heading, actions and option titles; DM Sans for descriptions; Space Grotesk for selection count.
- **Hobbies:** Manrope for profile/step labels, heading, category and option titles; DM Sans for explanatory copy; Space Grotesk for numeric counts.
- **Goals:** Manrope for headings, goal titles and actions; DM Sans for descriptions; Space Grotesk for selected counts, goal identifiers and prominent learning/book figures.
- **Daily Rhythm:** Manrope for step labels, heading, preference titles and actions; DM Sans for supporting/helper copy; Space Grotesk for numeric/time emphasis where present.
- **Personality:** Manrope for headings, option titles and selection labels; DM Sans for descriptions, traits and name-entry text.
- **Home:** Manrope for brand, greeting, companion title, section headings and navigation; DM Sans for check-in and supporting content; Playfair Display for selected motivational/editorial card headings; Caveat for the short handwritten encouragement.
- **Experience Centre / Profile & Settings:** Manrope for page/section headings, setting titles, labels and actions; DM Sans for descriptions, release notes, privacy copy and dialogs; Space Grotesk for version/numeric metadata.
- **Text entry and system-native controls:** DM Sans is used for the custom name field; native Android widgets can retain the device/system typeface where appropriate.

## Implementation structure

- `ui/theme/Type.kt` defines `AircobFonts`, the named `AircobTextStyles` tokens and the Material 3 `AircobTypography` mapping.
- Screen `Text` calls now select a family explicitly, so a large text size does not accidentally turn body copy into a display face.
- The Material 3 default body and label styles use the curated DM Sans / Manrope families.
- The font resource set is in `app/src/main/res/font/`.

## Build verification

This source archive did not contain a Gradle wrapper, and the implementation environment did not run the project's GitHub Actions workflow. The changes are prepared for the repository's existing GitHub Actions build (`testDebugUnitTest assembleDebug`); the resulting CI build remains the authoritative compile/test check.
