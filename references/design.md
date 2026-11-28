# Compose and design system
- Use MaterialTheme colorScheme, typography and shapes; centralize spacing, sizes and motion tokens. Avoid hardcoded colors in reusable components. Default to the custom Sky/Slate Rose palette system in references/color-system.md. Dynamic wallpaper color is disabled unless explicitly requested; maintain centralized roles, including system bars, and persist System/Light/Dark mode.
- Prefer Material 3 Expressive components and motion where supported by the verified dependency version. Use ordinary Material 3 fallbacks when unavailable.
- Build reusable buttons, cards, dialogs, top bars, inputs and feedback. Hoist state, keep composables focused, use previews for light/dark and RTL.
- Respect system insets, edge-to-edge, font scaling, accessibility semantics, touch targets of at least 48 dp and contrast. Use start/end rather than left/right for layouts. Keep math expressions LTR when appropriate.
- Use Canvas for custom graphs or shapes; separate coordinate transforms from drawing, clip to plot bounds, cache expensive work, handle pan/zoom and expose accessible alternatives. Do not put business logic in draw callbacks.

- Use templates/design-system/components/ for the approved AppPalette UI Kit draft. Prefer caller-owned state and localized labels. See templates/design-system/README.md for verified scope and pending native work.

- Mandatory: follow [Material 3 only policy](material3-policy.md). Do not build lookalikes for official components. Compose layout primitives and domain graphics are permitted; all standard controls must use official Material 3 APIs.

- The starter's canonical appearance system is documented in appearance.md. Use it for generated projects; standalone older SkillTheme templates are simple fixed-palette alternatives, not the advanced settings system.

Mandatory localization: follow references/localization.md (Automatic, Arabic, English; no hardcoded display text).
