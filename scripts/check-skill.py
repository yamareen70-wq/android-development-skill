from pathlib import Path
root = Path(__file__).resolve().parents[1]
required = ["SKILL.md", "AGENTS.md", "templates/math-engine/MathEngine.kt", "templates/design-system/SkillTheme.kt", "templates/room/History.kt", "templates/datastore/Settings.kt", "templates/canvas/Plot.kt", "tests/MathEngineTest.kt"]
missing = [p for p in required if not (root / p).is_file()]
if missing:
    raise SystemExit("Missing: " + ", ".join(missing))
print("Required skill files exist; this is not an Android compilation test.")
