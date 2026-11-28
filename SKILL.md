---
name: android-development
description: Build, extend, review, debug and test any native Android application using Kotlin and Jetpack Compose, Material 3 Expressive and a reusable design system. Select persistence, graphics, math, networking and device integrations only as required.
---
# General Android development skill
This is a domain-independent skill for building and maintaining Android applications.
## Workflow
1. Inspect existing code, requirements, build configuration and conventions. Identify user journeys, data models, permissions, target SDK, offline needs, security, accessibility and device constraints.
2. Select the minimum necessary architecture and dependencies. Require Kotlin, Compose and official Material 3 (Expressive where supported), lifecycle-aware state and unidirectional data flow. Preserve existing architecture when modifying projects unless migration is requested.
3. Verify actual APIs and compatible versions from official documentation before dependency changes. Never invent APIs or claim a build passed without running it.
4. For new projects use starter/ or scripts/generate-project.py. Replace neutral sample screens with the actual requested features. Add only screens and capabilities required by the user's application.
5. Read references/architecture.md, references/design.md and references/quality.md; choose other references only for relevant capabilities.
6. Implement real end-to-end features with loading, empty, error, permission and offline states as applicable. Use resource strings, light/dark, responsive layouts, RTL, accessible semantics and least privilege.
7. Build, lint and test; report observed outcomes and limitations. Preserve existing data, application ID and signing config.
## Mandatory Material 3 UI
Follow references/material3-policy.md without exception for app-owned standard widgets. Use only official androidx.compose.material3 components, not Android Views, XML layouts, AppCompat, Material 2 or hand-built substitutes. Compose layout/runtime primitives and necessary OS-owned surfaces are allowed. When an official component is unavailable in the pinned version, select an official M3 alternative or report the limitation. Apply the static check and verify builds; do not add a legacy UI dependency to work around an API error.
## Default color system
Use the custom Sky/Slate Rose color system in all new apps, with Material 3 / Expressive components unchanged. Default to automatic system theme; provide persistent System, Light and Dark settings. Read references/color-system.md, use templates/design-system/SkillTheme.kt or the Expressive variant. No dynamic wallpaper color by default; only change palettes or override this system on explicit user request. Keep colors centralized and check contrast. Preserve existing app design on maintenance tasks unless a theme migration is requested.
## Appearance system
Read references/appearance.md. The starter includes persistent DataStore settings, independent light/dark palette selection, font family and scale, corner and layout density settings, standard/expressive motion, dual previews and reset. All app-owned controls must use Material 3. Respect system font scale and motion settings. Keep dynamic wallpaper colors off unless explicitly requested. For existing apps adapt the centralized settings to the existing architecture; avoid duplicate stores.
## Reusable UI kit
For new UI work, consult templates/design-system/README.md and reuse relevant AppPalette components from templates/design-system/components/. The optional --with-ui-kit generator flag copies the seven native draft files. The starter already has centralized appearance settings. Use only needed components in existing projects. Keep the approved spacing, typography, radii and theme roles; do not introduce unrelated screens. The visual catalog is not evidence of native implementation or build success. Finish and test specialized features when required.
## Capability routing
- UI: Compose, Material 3 Expressive, tokens, components, navigation and adaptive layouts.
- Structured local data: Room; simple preferences: DataStore.
- DI: Hilt when dependency graph warrants it; otherwise constructor injection.
- Remote data: typed API client, repository, timeout/error handling and caching as required.
- Background work: WorkManager for deferrable persistent work.
- Files/media/camera/device features: official Android APIs and appropriate permission flows.
- Canvas: only for custom graphics, charts, drawing or visualization.
- BigDecimal/math engine: only for financial/scientific/precision calculations.
- Tests: unit, integration, Compose UI and migration tests according to risk.
## Resources
templates/ contains independent, opt-in components for general application development. See references/capabilities.md for selection rules. See README.md for installation and generator commands.

## Stable build baseline
For new projects use the pinned version catalog and wrapper under starter/. Read references/build-toolchain.md. Keep Gradle/AGP/Kotlin/SDK/Compose versions compatible; do not introduce preview or dynamic dependencies. Validate the actual generated app before delivery.

## Mandatory resource policy
Follow references/ui-resource-policy.md. No hardcoded user-facing text or colors in app-owned UI; use localized resources and active Material 3/semantic theme roles. All numeric color values (including palette, error, contrast and semantic seeds) must live exclusively in res/values*/colors.xml. No raw or named fixed colors in any Kotlin/Java source, including SkillTheme and AppPalette. Use resource IDs and colorResource for Compose; resolve theme roles dynamically. JVM tests may convert actual XML resource values to Color without fixed values. No theme-file exemptions. Run the strict resource guard, lint and review before delivery.


## Mandatory localization and language selection
Every newly generated app MUST include the canonical language system from starter/: Automatic (system), Arabic and English, with persisted selection, RTL/LTR and Android 13+ system per-app language integration. Use references/localization.md. Every app-owned display string must be sourced from matching default English and Arabic Android resources or genuine user/domain data. No direct literals, intermediate string constants, enum names or raw exception messages in UI. Never pass technical identifiers to display sinks. Classify each necessary non-UI source literal explicitly with a truthful technical-literal marker; no blanket exemptions. Run tools/check-translations.py, tools/check-ui-resources.py and Android Lint before delivery; fix failures, never suppress them. Existing apps must integrate the language system without losing other languages or preferences.
