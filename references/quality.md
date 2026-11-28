# Quality gate
- Verify official documentation at developer.android.com and kotlinlang.org for dependency compatibility and API availability.
- Use Gradle wrapper; run ./gradlew assembleDebug testDebugUnitTest lintDebug (or gradlew.bat on Windows). Adjust task names to actual variants. Run connectedDebugAndroidTest when an emulator/device is available.
- Test rotation, process recreation, navigation, offline behavior, dark/light, RTL, accessibility, permissions and storage migrations where applicable.
- Do not commit local.properties, signing keys, credentials, build outputs or personal information. Include README and reproducible setup steps.
- Report commands, observed outcomes, remaining errors and limitations. Never fabricate test results.

- Run `python scripts/check-material3.py` and `python scripts/check-material3.py /path/to/generated-app`. Resolve banned legacy UI imports, dependencies and layout resources. Inspect official component use manually, then build/test/lint.


## Mandatory localization and language selection
Every newly generated app MUST include the canonical language system from starter/: Automatic (system), Arabic and English, with persisted selection, RTL/LTR and Android 13+ system per-app language integration. Use references/localization.md. Every app-owned display string must be sourced from matching default English and Arabic Android resources or genuine user/domain data. No direct literals, intermediate string constants, enum names or raw exception messages in UI. Never pass technical identifiers to display sinks. Classify each necessary non-UI source literal explicitly with a truthful technical-literal marker; no blanket exemptions. Run tools/check-translations.py, tools/check-ui-resources.py and Android Lint before delivery; fix failures, never suppress them. Existing apps must integrate the language system without losing other languages or preferences.
