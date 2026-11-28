---
name: android-development
description: Build, extend, review, debug and test any native Android application using Kotlin and Jetpack Compose, Material 3 Expressive and a reusable design system. Select persistence, graphics, math, networking and device integrations only as required.
---
# General Android development skill
This is a domain-independent skill, not a calculator generator.
## Workflow
1. Inspect existing code, requirements, build configuration and conventions. Identify user journeys, data models, permissions, target SDK, offline needs, security, accessibility and device constraints.
2. Select the minimum necessary architecture and dependencies. Default to Kotlin, Compose, Material 3 (Expressive where supported), lifecycle-aware state and unidirectional data flow. Preserve existing architecture when modifying projects unless migration is requested.
3. Verify actual APIs and compatible versions from official documentation before dependency changes. Never invent APIs or claim a build passed without running it.
4. For new projects use starter/ or scripts/generate-project.py. Replace neutral sample screens with the actual requested features. Never add calculator, graph, history or math UI unless requested.
5. Read references/architecture.md, references/design.md and references/quality.md; choose other references only for relevant capabilities.
6. Implement real end-to-end features with loading, empty, error, permission and offline states as applicable. Use resource strings, light/dark, responsive layouts, RTL, accessible semantics and least privilege.
7. Build, lint and test; report observed outcomes and limitations. Preserve existing data, application ID and signing config.
## Default color system
Use the custom Sky/Slate Rose color system in all new apps, with Material 3 / Expressive components unchanged. Default to automatic system theme; provide persistent System, Light and Dark settings. Read references/color-system.md, use templates/design-system/SkillTheme.kt or the Expressive variant. No dynamic wallpaper color by default; only change palettes or override this system on explicit user request. Keep colors centralized and check contrast. Preserve existing app design on maintenance tasks unless a theme migration is requested.
## Reusable UI kit
For new UI work, consult templates/design-system/README.md and reuse relevant AppPalette components from templates/design-system/components/. The optional --with-ui-kit generator flag copies the seven native draft files and connects UiTokens to the theme. Use only needed components in existing projects. Keep the approved spacing, typography, radii and theme roles; do not introduce unrelated screens. The visual catalog is not evidence of native implementation or build success. Finish and test specialized features when required.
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
templates/ contains opt-in components; examples/calculator/ is an optional example, never the default project. See references/capabilities.md for selection rules. See README.md for installation and generator commands.
