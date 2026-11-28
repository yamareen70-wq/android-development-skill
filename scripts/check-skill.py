from pathlib import Path
import subprocess, sys
root=Path(__file__).resolve().parents[1]
required=["references/color-system.md","templates/design-system/SkillTheme.kt","templates/material3-expressive/SkillTheme.kt","starter/app/src/test/java/skill/template/AppPaletteTest.kt","SKILL.md","AGENTS.md","references/capabilities.md","starter/app/build.gradle.kts","starter/app/src/main/java/skill/template/MainActivity.kt","starter/app/src/main/java/skill/template/AppViewModel.kt","scripts/generate-project.py","templates/math-engine/MathEngine.kt"]
required += ["templates/design-system/README.md"] + ["templates/design-system/components/"+name+".kt" for name in ("UiTokens","Buttons","Inputs","Containers","Navigation","Feedback","Screens")]
required += ["references/material3-policy.md", "scripts/check-material3.py"]
required += ["starter/app/src/main/java/skill/template/"+name+".kt" for name in ("AppPalette","ThemeSettings","ThemePreferences","ThemeTokens","SemanticColors","SystemBars","AppearanceScreen")] + ["starter/app/src/test/java/skill/template/ThemeSettingsTest.kt", "references/appearance.md"]
required += ["references/build-toolchain.md", "starter/gradle/libs.versions.toml", "starter/gradlew", "starter/gradlew.bat", "starter/gradle/wrapper/gradle-wrapper.jar", "starter/gradle/wrapper/gradle-wrapper.properties"]
required += ["references/localization.md", "starter/tools/check-translations.py", "starter/app/src/main/res/xml/locales_config.xml", "starter/app/src/test/java/skill/template/LanguageModeTest.kt"]
required += ["starter/app/src/main/java/skill/template/"+name+".kt" for name in ("AppLanguage","LanguageMode","LanguageSettings")]
required += ["starter/app/src/main/java/skill/template/ConnectedChoiceGroup.kt", "templates/android-project/ConnectedChoiceGroup.kt"]
required += ["references/project-delivery.md","starter/tools/preflight.py","starter/tools/check-material3.py","starter/.github/workflows/android.yml","starter/app/src/main/java/skill/template/ArabicTypeface.kt","starter/app/src/main/res/drawable/ic_palette_check.xml"]
if (root/"scripts/check-material3.py").read_bytes() != (root/"starter/tools/check-material3.py").read_bytes():
    raise SystemExit("Material 3 guard copies differ")
missing=[p for p in required if not (root/p).is_file()]
if missing: raise SystemExit("Missing: "+", ".join(missing))
assert not list((root/"starter").rglob("MathEngine.kt"))
print("Required files exist; neutral starter has no domain-specific math engine.")

subprocess.run([sys.executable, str(root/'scripts/check-material3.py'), str(root)], check=True)

subprocess.run([sys.executable, str(root/"starter/tools/check-ui-resources.py"), "--self-test"], check=True)
subprocess.run([sys.executable, str(root/"starter/tools/check-ui-resources.py"), str(root)], check=True)

for rel in ("AppPalette.kt", "res/values/colors.xml", "res/values-night/colors.xml"):
    canonical = root/"starter/app/src/main"/("java/skill/template/AppPalette.kt" if rel == "AppPalette.kt" else rel)
    shared = root/"templates/theme-resources"/rel
    if canonical.read_bytes() != shared.read_bytes():
        raise SystemExit("Theme resource copies differ: "+rel)

subprocess.run([sys.executable, str(root/"starter/tools/check-translations.py"), "--self-test"], check=True)
subprocess.run([sys.executable, str(root/"starter/tools/check-translations.py"), str(root)], check=True)

workflow=(root/"starter/.github/workflows/android.yml").read_text(encoding="utf-8")
if "tools/preflight.py --compile" not in workflow or "tools/preflight.py --build" not in workflow or workflow.index("tools/preflight.py --compile") > workflow.index("tools/preflight.py --build"):
    raise SystemExit("Generated CI must compile before full build")
