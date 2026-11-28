# General Android Development Skill
Build any native Android app: utilities, productivity, education, commerce, media, business, offline tools and more. The skill is not tied to any application category.
## Default starter
Kotlin, Compose, Material 3 Expressive, design tokens, Navigation Compose and ViewModel/StateFlow. Neutral home and settings screens; replace them with requested features. Room, DataStore, Hilt, Canvas and BigDecimal are opt-in capabilities rather than compulsory dependencies.
The starter uses Sky light / Slate Rose dark colors (12 source palettes are available in code), with persistent System / Light / Dark mode. See [color reference](references/color-system.md).
The optional UI kit is available with `--with-ui-kit`; see [native draft and status](templates/design-system/README.md).
## Install in Codex
Clone the repository and run `python scripts/install-skill.py --user` or `python scripts/install-skill.py --project /path/to/project`. Reload the agent and invoke $android-development.
## Generate
`python scripts/generate-project.py ../MyApp --package com.example.myapp --name "My App" --name-ar "تطبيقي"`
See starter/README.md for build instructions. Choose optional components using references/capabilities.md.
## Validation
Run `python scripts/check-skill.py` and Android build/test/lint. See GitHub Actions for observed outcomes.

## Mandatory Material 3 policy
All app-owned standard UI uses official Compose Material 3 components. See [policy](references/material3-policy.md) and run `python scripts/check-material3.py` before build.

## Appearance system
See [appearance system](references/appearance.md). The starter includes centralized, persistent appearance preferences and bilingual Material 3 settings.

## Stable toolchain
The default template pins all build versions in [gradle/libs.versions.toml](starter/gradle/libs.versions.toml) and includes the official Gradle Wrapper for Windows and Unix. See [toolchain and verification policy](references/build-toolchain.md). Build status must be confirmed in Actions.

## Mandatory resource policy
Follow references/ui-resource-policy.md. No hardcoded user-facing text or colors in app-owned UI; use localized resources and active Material 3/semantic theme roles. All numeric color values (including palette, error, contrast and semantic seeds) must live exclusively in res/values*/colors.xml. No raw or named fixed colors in any Kotlin/Java source, including SkillTheme and AppPalette. Use resource IDs and colorResource for Compose; resolve theme roles dynamically. JVM tests may convert actual XML resource values to Color without fixed values. No theme-file exemptions. Run the strict resource guard, lint and review before delivery.


## Mandatory localization and language selection
Every newly generated app MUST include the canonical language system from starter/: Automatic (system), Arabic and English, with persisted selection, RTL/LTR and Android 13+ system per-app language integration. Use references/localization.md. Every app-owned display string must be sourced from matching default English and Arabic Android resources or genuine user/domain data. No direct literals, intermediate string constants, enum names or raw exception messages in UI. Never pass technical identifiers to display sinks. Classify each necessary non-UI source literal explicitly with a truthful technical-literal marker; no blanket exemptions. Run tools/check-translations.py, tools/check-ui-resources.py and Android Lint before delivery; fix failures, never suppress them. Existing apps must integrate the language system without losing other languages or preferences.
