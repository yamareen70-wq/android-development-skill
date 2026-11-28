# Android development skill
Reusable Android development skill for Codex and compatible agents. Kotlin, Jetpack Compose, Material 3 Expressive, design tokens, BigDecimal math, Canvas, Room, DataStore, Hilt and Navigation Compose.
## Install
Clone the repository, then run `python scripts/install-skill.py --project /path/to/project` or `python scripts/install-skill.py --user`. Restart/reload your agent if necessary and invoke $android-development.
## Generate
Run `python scripts/generate-project.py ../my-app --package com.example.myapp`. See starter/README.md for Android SDK/JDK/Gradle requirements. No existing directory is overwritten.
## Verification
Run `python scripts/check-skill.py`, then build the starter using Gradle. CI configuration is separate from evidence of passing tests. See references/quality.md.
## Sources
- https://developer.android.com/build/releases/agp-8-13-0-release-notes
- https://developer.android.com/jetpack/androidx/releases/compose-material3
- https://developer.android.com/training/dependency-injection/hilt-android
- https://developers.openai.com/api/reference/cli
