# Pinned stable Android toolchain (2026-11-28)
Baseline for new native projects: Gradle 9.5.0, AGP 9.3.1, Kotlin and Compose compiler 2.4.21, Compose BOM 2026.11.01 (Material 3 1.5.0), Android compile SDK 37.1, target SDK 36, minimum SDK 24. JDK 21 is the required baseline Gradle runtime (AGP 9.3 has a documented Lint crash on JDK 17, issue 522845800); Java/Kotlin bytecode target is 17. AGP 9 uses built-in Kotlin, do not apply kotlin-android to the app module. All library versions are centralized in starter/gradle/libs.versions.toml; Gradle distribution and SHA-256 are in wrapper properties. No preview versions or dynamic versions. Use existing app versions when editing unless upgrade is requested.
The stable November Compose release requires compile SDK 37.1 and AGP 9.3.1 or later; target 36 remains deliberate to avoid introducing newer target behavior changes without testing. Minimum 24 is a conservative baseline; change after checking dependency requirements. Room, KSP, Hilt and other optional libraries must be selected and verified separately; do not apply unused plugins.
Before calling the baseline validated, run wrapper --version, assembleDebug, testDebugUnitTest, lintDebug on a clean generated project with and without the UI kit. Do not mark compatibility as proven from release tables alone. Update Gradle, AGP, Kotlin, SDK and Compose BOM together only after reviewing compatibility and passing CI.
Evidence: CI run 46113539767 passed both generated variants, assembleDebug, testDebugUnitTest and lintDebug using the pinned versions. Kotlin 2.4.21 is an official bug-fix release dated October 8, 2026. Do not upgrade merely because newer versions exist; validate upgrades separately. This evidence applies to that commit, not later edits.
Sources:
- https://kotlinlang.org/docs/releases.html
- https://developer.android.com/build/releases/agp-9-3-0-release-notes
- https://kotlinlang.org/docs/gradle-configure-project.html
- https://developer.android.com/blog/posts/jetpack-compose-november-2026-release
- https://developer.android.com/studio/releases
- https://gradle.org/release-checksums/

New generated apps contain a build workflow and `tools/preflight.py`; follow project-delivery.md. Reuse the pinned baseline without an unsolicited version upgrade. New dependency, version catalog entry, module dependency, initialization, source and tests must land together. Report the exact successful run rather than carrying forward previous green status.
