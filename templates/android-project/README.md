# Project scaffold
Create an Empty Activity project in Android Studio with Kotlin and Compose. Keep the generated compatible AGP/Kotlin/Gradle configuration and wrapper. Add dependencies via a version catalog; verify Compose BOM and KSP compatibility. Suggested packages: ui/theme, ui/components, feature, domain, data/local, data/preferences. Add the required templates selectively. Use applicationContext for persistence singletons. Build with assembleDebug, testDebugUnitTest and lintDebug.

Use the canonical starter generator for every new app, including mandatory app language selection and translations. The minimal MainActivity.kt example now includes the same language controller and picker. Copy all Kotlin files in this directory, merge res and AndroidManifest.xml, use one resource-backed SkillTheme and verify dependencies. Prefer the full starter for advanced appearance and a complete build.

Mandatory localization: follow references/localization.md (Automatic, Arabic, English; no hardcoded display text).

Language selection uses ConnectedChoiceGroup.kt; include that shared component when copying the minimal template.
