# Agent instructions
Read SKILL.md before working. This repository is a general Android development skill. Keep the starter neutral and domain-independent. Keep optional reusable components under templates/. Never inject unrelated screens, libraries or permissions into generated apps. Verify dependencies and report actual build outcomes.

Mandatory UI policy: read references/material3-policy.md. Use official Material 3/Expressive widgets only for app-owned standard controls; reject Android Views, XML UI layouts, AppCompat, Material 2 and custom replicas. Run scripts/check-material3.py and report actual build results.

Mandatory resource rules: follow references/ui-resource-policy.md.

Mandatory localization: follow references/localization.md (Automatic, Arabic, English; no hardcoded display text).

Mandatory delivery and regression policy: read references/project-delivery.md. Make coherent atomic changes, run generated tools/preflight.py before publishing, verify CI for the exact commit, and never suppress checks. Explicit user prohibitions override these defaults: do not run Gradle or builds if the user forbids them, and report the skipped gates honestly. Apply the simplified default appearance in references/appearance.md; domain-specific math or UI capabilities remain opt-in. Do not claim missing binary assets are present.

Mandatory refactor gate: before and after removing or renaming a feature, search all declarations and call sites, including callback lambdas and secondary UI actions. Review final changed files/diff. Run a real Kotlin compilation of the exact tree, then full build/test/lint. Do not treat static source checks as compilation, and do not introduce no-op stubs for obsolete symbols.
