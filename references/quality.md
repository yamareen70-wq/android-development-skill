# Quality gate
- Verify official documentation at developer.android.com and kotlinlang.org for dependency compatibility and API availability.
- Use Gradle wrapper; run ./gradlew assembleDebug testDebugUnitTest lintDebug (or gradlew.bat on Windows). Adjust task names to actual variants. Run connectedDebugAndroidTest when an emulator/device is available.
- Test rotation, process recreation, navigation, offline behavior, dark/light, RTL, accessibility, permissions and storage migrations where applicable.
- Do not commit local.properties, signing keys, credentials, build outputs or personal information. Include README and reproducible setup steps.
- Report commands, observed outcomes, remaining errors and limitations. Never fabricate test results.

- Run `python scripts/check-material3.py` and `python scripts/check-material3.py /path/to/generated-app`. Resolve banned legacy UI imports, dependencies and layout resources. Inspect official component use manually, then build/test/lint.

Mandatory localization: follow references/localization.md (Automatic, Arabic, English; no hardcoded display text).
