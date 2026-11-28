# General Android starter
Open this directory in Android Studio Quail 4 (2026.1.4) or compatible newer stable IDE. Install JDK 21, SDK 37.1 and Build Tools 36.0.0. The Gradle wrapper is pinned to 9.5.0. See ../references/build-toolchain.md and gradle/libs.versions.toml. Run `./gradlew :app:assembleDebug :app:testDebugUnitTest :app:lintDebug` on Linux/macOS, or `gradlew.bat :app:assembleDebug :app:testDebugUnitTest :app:lintDebug` on Windows. The starter contains neutral screens and persistent appearance settings, bilingual resources, Navigation Compose, ViewModel/StateFlow and Material 3 Expressive. No domain-specific features are included. Optional components are in templates/. Actual compilation and lint status are tracked in CI.

Python 3 is required for the mandatory preBuild UI resource check (set PYTHON to override the interpreter path). No hardcoded UI text or colors; use localized resources and centralized theme roles. Run `python3 tools/check-ui-resources.py --self-test` to verify guard examples. See ../references/ui-resource-policy.md.

All palette values are defined in app/src/main/res/values*/colors.xml. Kotlin resolves them by resource ID; no theme-file exemptions. The JVM palette tests read the real XML resource values.

Mandatory localization: follow references/localization.md (Automatic, Arabic, English; no hardcoded display text).
