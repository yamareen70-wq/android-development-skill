# AppPalette UI Kit — native component templates

The seven Kotlin files in components/ are the available native templates. CI run 46113539767 compiled the previous kit; later changes require their own CI result. No visual catalog is distributed here.

## Use
Generate a neutral starter with `python scripts/generate-project.py ../MyApp --package com.example.myapp --with-ui-kit`, or copy the relevant components/ files and their dependencies into an existing app and adapt packages. Keep the existing SkillTheme and AppPalette. The canonical generated starter supplies live ThemeSettings and ThemeTokens. UiTokens delegates to them and MaterialTheme; do not use the old standalone theme alone with this kit. Copy the complete advanced appearance implementation and resources when integrating into another app. Use localized caller-supplied strings, accessible labels and real callbacks. Keep unrelated features opt-in. Do not add extra libraries automatically.

## Component coverage
- UiTokens: sizes, typography, spacing, radii, borders.
- Buttons: filled, outlined, tonal, elevated, text, destructive, loading, icon, toggle, FAB, segmented and official SplitButtonLayout.
- Inputs: filled/outlined/password/number/text variants, official DockedSearchBar, switches, radio, checkbox, tri-state, range sliders and chips.
- Containers: cards, lists, expandable cards and dividers.
- Navigation: four top bars, bottom navigation, rail, tabs, basic adaptive shell.
- Feedback: progress, empty/error state, official loading indicator, banner composed from M3 Surface and Text, confirmation, modal sheet and menus.
- Screens: generic screen, form and appearance screen.

## Remaining native work
Specialized pickers, OTP/PIN, autocomplete, masks, extended overlays, adaptive toolbars, gesture/reorder interactions, charts, media/PDF/file workflows, authentication, accessibility and platform integrations, and the full set of screen-specific templates still require native implementation and tests. The browser review is not a native APK. Before adoption in production, run Gradle assembleDebug, testDebugUnitTest and lintDebug, and inspect real light/dark, RTL, large font and keyboard layouts. Use official APIs for version-specific Expressive components.

Default: Sky light / Slate Rose dark, system/light/dark persistence. Advanced appearance is documented in ../../references/appearance.md. Button 24dp, card 20dp, field 16dp, dialog 28dp, minimum touch target 48dp. No upstream UI is copied.

Strict Material 3: follow ../../references/material3-policy.md. The visual skeleton/shimmer preview is not a native Material 3 widget and is not implemented as a custom replacement. Use official progress indicators. The previous mock split button and search field are replaced with official Material 3 components. Build verification is still required.

The canonical starter uses simplified appearance controls and fixed defaults documented in ../../references/appearance.md. Reuse its connected groups and theme tokens; do not add removed settings back through optional UI kit components. For specialized editors use domain-specific layout and tests, not generic sample screens.
