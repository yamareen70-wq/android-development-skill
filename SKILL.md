---
name: android-development
description: Build, review, and repair native Android apps with Kotlin, Jetpack Compose, Material 3 Expressive, reusable design systems, Room, DataStore, and optional precision math and Canvas rendering.
---
# Android development
Use this skill when creating or modifying native Android apps. Inspect the existing project before editing. Preserve working features and user data.
## Workflow
1. Identify features, target devices, minimum SDK, localization, storage and permissions. Choose the simplest architecture that meets requirements.
2. Verify Kotlin, AGP, JDK, Gradle, Compose compiler, BOM, KSP and library compatibility against official documentation. Pin versions in a version catalog; never invent APIs or use dynamic versions. Prefer stable APIs; isolate experimental Expressive APIs with explicit opt-in when needed.
3. Use Kotlin, Gradle Kotlin DSL, Compose, Material 3, ViewModel, immutable UI state, unidirectional data flow and lifecycle-aware collection. Separate UI, domain and data as needed; avoid unnecessary modules.
4. Read references/design.md for every UI task, references/math.md for math and graphing, references/storage.md for persistence, and references/quality.md before delivery.
5. Implement complete features including error, loading and empty states; avoid placeholder buttons and fake functionality. Use least privilege and avoid logging private data.
6. Run Gradle build, unit tests and lint; run instrumented tests when a device exists. Fix errors iteratively. Report actual results and any unverified steps; never claim a build passed without evidence.
7. Deliver complete changed files, paths, dependency changes and build instructions. Do not silently change app ID, signing configuration or database schema.
## Defaults
Native Android only unless asked otherwise. Support light/dark and Arabic/English RTL when relevant. Use Room, DataStore, BigDecimal, Math Engine and Canvas only when the application needs them, not as mandatory dependencies for every app.

## Source templates
Read templates/README.md, select relevant source templates, adapt package names and verify dependencies. Do not copy every template indiscriminately. Read examples/calculator.md for integration and tests/README.md for testing. Source templates are not a standalone build. Run python scripts/check-skill.py to check required files.

## Full starter and generation
Read starter/README.md. Generate an isolated project with `python scripts/generate-project.py path/to/new-project --package com.example.app`. Use the included Hilt, Navigation Compose, StateFlow, Room, DataStore and MaterialExpressiveTheme integration as a baseline. Run Android build/test/lint and report actual results. Do not claim the sample sine plot supports arbitrary functions or that Double transcendental functions are exact. Install this skill using scripts/install-skill.py; see README.
