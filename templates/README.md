# Optional components
Select only components needed by the actual app. The default starter is neutral. Copy appropriate templates, adapt packages and data models, verify dependencies and test integration. Room and Hilt require compatible KSP configuration. DataStore requires datastore-preferences. Math and Canvas are optional. History.kt is an example Room schema, not a mandatory data model. See references/capabilities.md.

The design-system and material3-expressive SkillTheme.kt templates are alternatives, not files to copy together. Both require the shared theme-resources/AppPalette.kt and its res/values*/colors.xml. Copy those alongside exactly one SkillTheme.kt; merge resources and adapt packages. No raw colors in Kotlin; see references/color-system.md.

Optional UI kit: design-system/components/ contains reusable native draft components. See design-system/README.md. The generator supports --with-ui-kit.


## Mandatory localization and language selection
Every newly generated app MUST include the canonical language system from starter/: Automatic (system), Arabic and English, with persisted selection, RTL/LTR and Android 13+ system per-app language integration. Use references/localization.md. Every app-owned display string must be sourced from matching default English and Arabic Android resources or genuine user/domain data. No direct literals, intermediate string constants, enum names or raw exception messages in UI. Never pass technical identifiers to display sinks. Classify each necessary non-UI source literal explicitly with a truthful technical-literal marker; no blanket exemptions. Run tools/check-translations.py, tools/check-ui-resources.py and Android Lint before delivery; fix failures, never suppress them. Existing apps must integrate the language system without losing other languages or preferences.
