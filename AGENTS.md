# Agent instructions
Read SKILL.md before working. This repository is a general Android development skill. Keep the starter neutral and domain-independent. Keep optional reusable components under templates/. Never inject unrelated screens, libraries or permissions into generated apps. Verify dependencies and report actual build outcomes.

Mandatory UI policy: read references/material3-policy.md. Use official Material 3/Expressive widgets only for app-owned standard controls; reject Android Views, XML UI layouts, AppCompat, Material 2 and custom replicas. Run scripts/check-material3.py and report actual build results.

## Mandatory resource policy
Follow references/ui-resource-policy.md. No hardcoded user-facing text or colors in app-owned UI; use localized resources and active Material 3/semantic theme roles. Central palette definitions and platform color resources are the only source-value locations. Run the strict resource guard, lint and review before delivery.
