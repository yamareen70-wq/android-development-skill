# Optional components
Select only components needed by the actual app. The default starter is neutral. Copy appropriate templates, adapt packages and data models, verify dependencies and test integration. Room and Hilt require compatible KSP configuration. DataStore requires datastore-preferences. Math and Canvas are optional. RecordStore.kt is an example neutral Room schema, not a mandatory data model. See references/capabilities.md.

The design-system and material3-expressive SkillTheme.kt templates are alternatives, not files to copy together. Both require the shared theme-resources/AppPalette.kt and its res/values*/colors.xml. Copy those alongside exactly one SkillTheme.kt; merge resources and adapt packages. No raw colors in Kotlin; see references/color-system.md.

Optional UI kit: design-system/components/ contains reusable native draft components. See design-system/README.md. The generator supports --with-ui-kit.

Mandatory localization: follow references/localization.md (Automatic, Arabic, English; no hardcoded display text).
