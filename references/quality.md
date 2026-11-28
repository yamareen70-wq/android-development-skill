# Quality gate
- Verify official documentation at developer.android.com and kotlinlang.org for dependency compatibility and API availability.
- Use Gradle wrapper; run ./gradlew assembleDebug testDebugUnitTest lintDebug (or gradlew.bat on Windows). Adjust task names to actual variants. Run connectedDebugAndroidTest when an emulator/device is available.
- Test rotation, process recreation, navigation, offline behavior, dark/light, RTL, accessibility, permissions and storage migrations where applicable.
- Do not commit local.properties, signing keys, credentials, build outputs or personal information. Include README and reproducible setup steps.
- Report commands, observed outcomes, remaining errors and limitations. Never fabricate test results.

- Run `python scripts/check-material3.py` and `python scripts/check-material3.py /path/to/generated-app`. Resolve banned legacy UI imports, dependencies and layout resources. Inspect official component use manually, then build/test/lint.

Mandatory localization: follow references/localization.md (Automatic, Arabic, English; no hardcoded display text).

## Pre-publication gates
Read project-delivery.md. Run all three static checks together via generated `python tools/preflight.py`, then `--compile` for fast feedback and `--build` for full verification. Compile UI and resource changes as a coherent set; never commit dangling resource IDs or imports. A failed guard is evidence of a defect, not a reason to suppress checks. Add regression tests for every reproducible bug. Use feature branch CI when compilation is unavailable locally; verify the exact head SHA and inspect the first causal failure. Preserve reports even on failure. A successful static gate is not a successful APK build or device test.
