"""Run all local source gates and optionally compile/build with the pinned wrapper."""
import argparse, os, subprocess, sys
from pathlib import Path
p = argparse.ArgumentParser()
p.add_argument("--compile", action="store_true", help="Also compile Kotlin and process resources")
p.add_argument("--build", action="store_true", help="Also assemble, unit test and lint")
a = p.parse_args()
root = Path(__file__).resolve().parents[1]
for name in ("check-material3.py", "check-ui-resources.py", "check-translations.py"):
    subprocess.run([sys.executable, str(root / "tools" / name), str(root)], cwd=root, check=True)
if a.compile or a.build:
    wrapper = "gradlew.bat" if os.name == "nt" else "gradlew"
    tasks = [":app:assembleDebug", ":app:testDebugUnitTest", ":app:lintDebug"] if a.build else [":app:compileDebugKotlin", ":app:processDebugResources"]
    cmd = [str(root / wrapper), "--no-daemon", *tasks]
    if os.name == "nt":
        cmd = ["cmd.exe", "/c", *cmd]
    subprocess.run(cmd, cwd=root, check=True)
if a.build:
    print("Static checks, assembly, unit tests and lint passed.")
elif a.compile:
    print("Static checks and Kotlin/resource compilation passed; full build and tests not run.")
else:
    print("Static checks passed only; Kotlin compilation and Android tests not run.")
