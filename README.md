# General Android Development Skill
Build any native Android app: utilities, productivity, education, commerce, media, business, offline tools and more. The skill is not tied to any application category.
## Default starter
Kotlin, Compose, Material 3 Expressive, design tokens, Navigation Compose and ViewModel/StateFlow. Neutral home and settings screens; replace them with requested features. Room, Hilt, Canvas and BigDecimal are opt-in capabilities; DataStore is included for appearance settings. Additional domain persistence and libraries are optional. These optional libraries are not compulsory dependencies.
The starter uses Sky light / Slate Rose dark colors (12 source palettes are available; settings show only palettes for the active theme), with persistent System / Light / Dark mode. See [color reference](references/color-system.md).
The optional UI kit is available with `--with-ui-kit`; see [native draft and status](templates/design-system/README.md).
## Install
Clone the repository and run `python scripts/install-skill.py --user` or `python scripts/install-skill.py --project /path/to/project`. For Claude Code add `--agent claude`. Reload the agent and invoke the skill. The installer copies AGENTS.md and all required resources.
## Generate
`python scripts/generate-project.py ../MyApp --package com.example.myapp --name "My App" --name-ar "تطبيقي"`
See starter/README.md for build instructions. Choose optional components using references/capabilities.md.
## Validation
Run `python scripts/check-skill.py` and Android build/test/lint. Each generated app includes `tools/preflight.py` and a GitHub Actions workflow for static checks, build, unit tests, lint, reports and debug APK. See [delivery and regression policy](references/project-delivery.md). Verify the exact commit in Actions.

## Mandatory Material 3 policy
All app-owned standard UI uses official Compose Material 3 components. See [policy](references/material3-policy.md) and run `python scripts/check-material3.py` before build.

## Appearance system
See [appearance system](references/appearance.md). The starter includes centralized persistent appearance preferences, connected theme/language button groups, and accent-filled small-corner buttons for the active palette family only. English Serif, Arabic TheSans Plain when a licensed file is provided (otherwise platform SansSerif), small corners, normal density and expressive motion are fixed defaults. Settings expose language, theme, palette, font size and reset only. To include a licensed Arabic font, pass `--arabic-font /path/to/TheSans.ttf` during generation.

## Stable toolchain
The default template pins all build versions in [gradle/libs.versions.toml](starter/gradle/libs.versions.toml) and includes the official Gradle Wrapper for Windows and Unix. See [toolchain and verification policy](references/build-toolchain.md). Build status must be confirmed in Actions.

Mandatory resource rules: follow references/ui-resource-policy.md.

Mandatory localization: follow references/localization.md (Automatic, Arabic, English; no hardcoded display text).

## Third-party notices
See [THIRD_PARTY_NOTICES.md](THIRD_PARTY_NOTICES.md). A repository-wide license is pending owner selection.
