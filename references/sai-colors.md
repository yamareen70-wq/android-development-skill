# SAI color system

Source: [Aefyr/SAI colors.xml](https://github.com/Aefyr/SAI/blob/master/app/src/main/res/values/colors.xml), [styles.xml](https://github.com/Aefyr/SAI/blob/master/app/src/main/res/values/styles.xml), [Theme.java](https://github.com/Aefyr/SAI/blob/master/app/src/main/java/com/aefyr/sai/utils/Theme.java) and [build.gradle](https://github.com/Aefyr/SAI/blob/master/app/build.gradle). Source repository is GPL-3.0 ([license](https://github.com/Aefyr/SAI/blob/master/LICENSE)). Reuse only numeric color values and their semantic associations; the Kotlin implementation is independently written. No upstream Java/XML UI implementation is included.

Normal SAI build defaults: SAI (light) / Ruby (dark). F-Droid build uses F-Droid / F-Droid Dark. The starter defaults to SAI / Ruby.

| Palette | Mode | Background | Panel | Accent | Source text | Source secondary |
|---|---|---|---|---|---|---|
| SAI | Light | #FFFFFF | #FFFFFF | #639EFF | #444444 | #444444 |
| RUBY | Dark | #343944 | #3A404A | #FFBCBC | #E5E5E5 | #E5E5E5 |
| RENA | Dark | #212735 | #293042 | #E52C5F | #F7F4F4 | #C9CACB |
| ROOTER | Light | #9600FF | #9600FF | #00FF00 | #00FF00 | #00FF00 |
| AMOLED | Dark | #000000 | #0D0D0D | #FFFFFF | #FFFFFF | #FFFFFF |
| PIXEL | Light | #FFFFFF | #FFFFFF | #448AFF | #DE000000 | #DE000000 |
| FDROID | Light | #FFFFFF | #FFFFFF | #8BC34A | #444444 | #444444 |
| DARK | Dark | #131313 | #1A1A1A | #71AAEB | #FFFFFF | #E0E0E0 |
| GOLD | Dark | #000D26 | #000F2E | #E9B115 | #E6E6E6 | #D9D9D9 |
| RENA_LIGHT | Light | #FFFFFF | #FFFFFF | #E52C5F | #444444 | #444444 |
| MINT | Dark | #141F33 | #18243B | #86E2B3 | #CAD7E0 | #C3D0D9 |
| FDROID_DARK | Dark | #1C1D21 | #1F2024 | #8BC34A | #EDEDED | #E6E6E6 |

Notes: Pixel text is ARGB #DE000000. Ruby source primary text attribute is #444444 but normal text style uses #E5E5E5; the template uses the readable #E5E5E5 for both. Rooter is classified light in upstream Theme.java despite its unusual purple background and dark parent style; treat it as an optional high-saturation palette and verify its contrast. M3 roles not present in the original are derived, including error colors, surface containers and outlines. The exact accent is available as primaryContainer with a contrast-aware onPrimaryContainer; primary is contrast-adjusted for text, default controls and icons. For an exact accent filled button use ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primaryContainer, contentColor = MaterialTheme.colorScheme.onPrimaryContainer). Fixed roles use SAI blue for consistency across modes. Use MaterialTheme.colorScheme for all components, including dialogs, bars, input states and disabled states; do not hardcode colors in screens. Dynamic wallpaper colors are off by default.

## Usage
Copy the appropriate SkillTheme.kt (Material 3 or Expressive), change package, and use Material 3 1.4.0 or a verified compatible later version. Call SkillTheme with the system-derived dark boolean or explicit light/dark. Optional palette overrides: lightPalette = SaiPalette.FDROID, darkPalette = SaiPalette.FDROID_DARK. Default starter exposes only System / Light / Dark and persists the selected mode; other palettes are configurable in code rather than requiring an extra settings UI. Existing apps should use their existing preference storage rather than add another store. Recheck all foreground/background pairings on real screens and previews, including accessibility and system bar contrast.
