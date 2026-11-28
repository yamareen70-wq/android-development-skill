# App color system

Source: [Aefyr/SAI colors.xml](https://github.com/Aefyr/SAI/blob/master/app/src/main/res/values/colors.xml), [styles.xml](https://github.com/Aefyr/SAI/blob/master/app/src/main/res/values/styles.xml), [Theme.java](https://github.com/Aefyr/SAI/blob/master/app/src/main/java/com/aefyr/sai/utils/Theme.java) and [build.gradle](https://github.com/Aefyr/SAI/blob/master/app/build.gradle). Source repository is GPL-3.0 ([license](https://github.com/Aefyr/SAI/blob/master/LICENSE)). Reuse only numeric color values and their semantic associations; the Kotlin implementation is independently written. No upstream Java/XML UI implementation is included.

Normal SAI build defaults: SAI (light) / Ruby (dark). F-Droid build uses F-Droid / F-Droid Dark. The starter defaults to SKY / SLATE_ROSE. All palette identifiers below are independent names.

| Palette | Mode | Background | Panel | Accent | Source text | Source secondary |
|---|---|---|---|---|---|---|
| SKY | Light | #FFFFFF | #FFFFFF | #639EFF | #444444 | #444444 |
| SLATE_ROSE | Dark | #343944 | #3A404A | #FFBCBC | #E5E5E5 | #E5E5E5 |
| BERRY_NIGHT | Dark | #212735 | #293042 | #E52C5F | #F7F4F4 | #C9CACB |
| NEON_VIOLET | Light | #9600FF | #9600FF | #00FF00 | #00FF00 | #00FF00 |
| PURE_BLACK | Dark | #000000 | #0D0D0D | #FFFFFF | #FFFFFF | #FFFFFF |
| OCEAN_BLUE | Light | #FFFFFF | #FFFFFF | #448AFF | #DE000000 | #DE000000 |
| LEAF | Light | #FFFFFF | #FFFFFF | #8BC34A | #444444 | #444444 |
| CHARCOAL_BLUE | Dark | #131313 | #1A1A1A | #71AAEB | #FFFFFF | #E0E0E0 |
| AMBER_NAVY | Dark | #000D26 | #000F2E | #E9B115 | #E6E6E6 | #D9D9D9 |
| BERRY_DAY | Light | #FFFFFF | #FFFFFF | #E52C5F | #444444 | #444444 |
| JADE_NIGHT | Dark | #141F33 | #18243B | #86E2B3 | #CAD7E0 | #C3D0D9 |
| FOREST_NIGHT | Dark | #1C1D21 | #1F2024 | #8BC34A | #EDEDED | #E6E6E6 |

Notes: OCEAN_BLUE text is ARGB #DE000000. SLATE_ROSE source primary text attribute is #444444 but normal text style uses #E5E5E5; the template uses the readable #E5E5E5 for both. NEON_VIOLET is classified light in upstream Theme.java despite its unusual purple background and dark parent style; treat it as an optional high-saturation palette and verify its contrast. M3 roles not present in the original are derived, including error colors, surface containers and outlines. The exact accent is available as primaryContainer with a contrast-aware onPrimaryContainer; primary is contrast-adjusted for text, default controls and icons. For an exact accent filled button use ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primaryContainer, contentColor = MaterialTheme.colorScheme.onPrimaryContainer). Fixed roles derive from the currently active palette accent; no SKY color is forced onto other palettes. Use MaterialTheme.colorScheme for all components, including dialogs, bars, input states and disabled states; do not hardcode colors in screens. Dynamic wallpaper colors are off by default.

## Usage
For new apps use the advanced theme in starter/. For existing apps that need only a standalone theme, copy the appropriate SkillTheme.kt plus templates/theme-resources/AppPalette.kt and its res/values*/colors.xml; adapt packages and merge resources without duplicates. Use the pinned starter Material 3 version or a verified compatible version. Call SkillTheme with the system-derived dark boolean or explicit light/dark. Optional palette overrides: lightPalette = AppPalette.LEAF, darkPalette = AppPalette.FOREST_NIGHT. The starter exposes System / Light / Dark and independent light/dark palette selection in AppearanceScreen; it shows only palettes matching the effective theme and persists each choice in ThemePreferences. Standalone variants accept darkMode and palette parameters but do not supply settings or persistence. Existing apps should use their existing preference storage rather than add another store. Recheck all foreground/background pairings on real screens and previews, including accessibility and system bar contrast.

## Advanced starter mapping
The starter and standalone themes use the same resource-backed AppPalette mapping. Numeric values live exclusively in colors.xml. Semantic roles are derived from resource seeds and the active scheme. The starter has additional appearance and persistence features. See appearance.md.

The canonical picker uses the resolved LocalActivePalette from SkillTheme, never an independent theme flag. Use each candidate's exact accent for the button background and bestInk for text; 4dp corners and selected indicator. Do not change or rename the existing 12 palette seeds. See appearance.md.
