from pathlib import Path
root = Path(__file__).resolve().parents[1]
required = ["SKILL.md","AGENTS.md","starter/settings.gradle.kts","starter/app/build.gradle.kts","starter/app/src/main/AndroidManifest.xml","starter/app/src/main/java/skill/template/MainActivity.kt","starter/app/src/main/java/skill/template/MathEngine.kt","starter/app/src/main/java/skill/template/SkillTheme.kt","starter/app/src/main/java/skill/template/Injection.kt","starter/app/src/main/java/skill/template/CalculatorViewModel.kt","starter/app/src/test/java/skill/template/MathEngineTest.kt","scripts/generate-project.py","scripts/install-skill.py"]
missing = [p for p in required if not (root/p).is_file()]
if missing: raise SystemExit("Missing: "+", ".join(missing))
print("Required files exist. Android build and tests are separate.")
