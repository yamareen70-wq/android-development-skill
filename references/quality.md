# Quality gate
- Verify official documentation at developer.android.com and kotlinlang.org for dependency compatibility and API availability.
- Use Gradle wrapper; run ./gradlew assembleDebug testDebugUnitTest lintDebug (or gradlew.bat on Windows). Adjust task names to actual variants. Run connectedDebugAndroidTest when an emulator/device is available.
- Test rotation, process recreation, navigation, offline behavior, dark/light, RTL, accessibility, permissions and storage migrations where applicable.
- Do not commit local.properties, signing keys, credentials, build outputs or personal information. Include README and reproducible setup steps.
- Report commands, observed outcomes, remaining errors and limitations. Never fabricate test results.
- If the user explicitly forbids Gradle or local builds, do not run them; report that build/test/lint were not executed and rely on static guards plus existing CI evidence only.

- Run `python scripts/check-material3.py` and `python scripts/check-material3.py /path/to/generated-app`. Resolve banned legacy UI imports, dependencies and layout resources. Inspect official component use manually, then build/test/lint.

Mandatory localization: follow references/localization.md (Automatic, Arabic, English; no hardcoded display text).

## Pre-publication gates
Read project-delivery.md. Run all three static checks together via generated `python tools/preflight.py`, then `--compile` for fast feedback and `--build` for full verification. Compile UI and resource changes as a coherent set; never commit dangling resource IDs or imports. A failed guard is evidence of a defect, not a reason to suppress checks. Add regression tests for every reproducible bug. Use feature branch CI when compilation is unavailable locally; verify the exact head SHA and inspect the first causal failure. Preserve reports even on failure. A successful static gate is not a successful APK build or device test.

## Refactoring verification
Apply the cross-reference audit in project-delivery.md whenever a declaration or feature is removed, renamed or changed. Search callers across source sets, especially callbacks in nested or infrequently used UI paths. Inspect the complete post-edit files and diff. A static guard pass is not a compile pass: require a separate successful compiler/resource step before full assembly, tests and lint. The starter workflow now exposes that step explicitly; skill CI includes a negative compiler-gate fixture in an isolated generated project. Do not replace semantic checks with a hardcoded identifier blacklist.
