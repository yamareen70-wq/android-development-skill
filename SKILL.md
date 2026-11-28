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
5. Read references/architecture.md, references/design.md, references/quality.md and references/project-delivery.md; choose other references only for relevant capabilities.
6. Implement real end-to-end features with loading, empty, error, permission and offline states as applicable. Use resource strings, light/dark, responsive layouts, RTL, accessible semantics and least privilege.
7. Complete code, bilingual resources, dependencies, tests and assets together before publishing. Run generated tools/preflight.py and build/lint/test; use a CI-validated feature branch if local compilation is unavailable. Report observed outcomes for the exact revision. Preserve existing data, application ID and signing config. Explicit user constraints always win: if the user forbids Gradle or builds, never run them and report that those gates were skipped.
## Mandatory refactor verification
For feature removal, renames, signature changes and cleanup, audit all usages across the project, including nested callbacks, menus, effects, resources and tests. Reopen the final changed files, review the diff and search for stale identifiers. Require the actual compiler/resource gate before the full build; a static check alone cannot detect unresolved references. Follow the general procedure in references/project-delivery.md, not project-specific workarounds.
## Mandatory Material 3 UI
Follow references/material3-policy.md without exception for app-owned standard widgets. Use only official androidx.compose.material3 components, not Android Views, XML layouts, AppCompat, Material 2 or hand-built substitutes. Compose layout/runtime primitives and necessary OS-owned surfaces are allowed. When an official component is unavailable in the pinned version, select an official M3 alternative or report the limitation. Apply the static check and verify builds; do not add a legacy UI dependency to work around an API error.
## Default color system
Use the custom Sky/Slate Rose color system in all new apps, with Material 3 / Expressive components unchanged. Default to automatic system theme; provide persistent System, Light and Dark settings. Read references/color-system.md and use the canonical advanced SkillTheme in starter/ for every new project. Standalone theme variants are integration alternatives for existing apps only. No dynamic wallpaper color by default; only change palettes or override this system on explicit user request. Keep colors centralized and check contrast. Preserve existing app design on maintenance tasks unless a theme migration is requested.
## Appearance system
Read references/appearance.md. The starter includes persistent DataStore settings, independent light/dark palette selection (only the active theme's palettes are visible), font scale and reset. Use connected button groups for theme/language, and small-corner accent-filled palette buttons. Defaults: Serif for English, licensed TheSans Plain for Arabic when supplied (platform SansSerif fallback), small corners, normal density, expressive motion. Hide font family, corner, density, motion, live preview and color-role showcase controls unless explicitly requested. All app-owned controls must use Material 3. Respect system font scale and motion settings. Keep dynamic wallpaper colors off unless explicitly requested. For existing apps adapt the centralized settings to the existing architecture; avoid duplicate stores.
## Reusable UI kit
For new UI work, prioritize the user's reference layout and purposeful settings, with standard familiar icons and no dead controls. Keep dense single-screen tools on screen where feasible; use accessible alternatives when space is insufficient. Consult templates/design-system/README.md and reuse relevant AppPalette components from templates/design-system/components/. The optional --with-ui-kit generator flag copies the seven native draft files. The starter already has centralized appearance settings. Use only needed components in existing projects. Keep the approved spacing, typography, radii and theme roles; do not introduce unrelated screens. Use CI build evidence and device review; do not infer functionality from mockups. Finish and test specialized features when required.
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

Mandatory resource rules: follow references/ui-resource-policy.md.

Mandatory localization: follow references/localization.md (Automatic, Arabic, English; no hardcoded display text).
