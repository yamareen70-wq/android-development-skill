# Quality gate
- Verify official documentation at developer.android.com and kotlinlang.org for dependency compatibility and API availability.
- Use Gradle wrapper; run ./gradlew assembleDebug testDebugUnitTest lintDebug (or gradlew.bat on Windows). Adjust task names to actual variants. Run connectedDebugAndroidTest when an emulator/device is available.
- Test rotation, process recreation, navigation, offline behavior, dark/light, RTL, accessibility, permissions and storage migrations where applicable.
- Do not commit local.properties, signing keys, credentials, build outputs or personal information. Include README and reproducible setup steps.
- Report commands, observed outcomes, remaining errors and limitations. Never fabricate test results.
