"""Static guardrail for legacy app-owned UI; not a full Kotlin parser."""
from pathlib import Path
import re
import sys

def check(root):
    violations = []
    banned = re.compile(
        r"\b(?:android\.widget|android\.view\.(?:View|ViewGroup|LayoutInflater|SurfaceView|TextureView)|"
        r"android\.app\.(?:AlertDialog|Dialog|Activity|ProgressDialog)|"
        r"androidx\.appcompat|androidx\.fragment\.app|androidx\.recyclerview|"
        r"androidx\.compose\.material(?!3)(?!\.icons\b)|"
        r"androidx\.compose\.ui\.viewinterop|androidx\.compose\.ui\.viewinterop\.AndroidView|"
        r"com\.google\.android\.material)(?:\b|\.)"
    )
    calls = re.compile(r"\b(?:AndroidView|AndroidViewBinding|BasicText|BasicTextField|setContentView|findViewById)\s*(?:<[^>\n]+>)?\s*\(")
    dependency = re.compile(r"(?:androidx\.appcompat:|androidx\.recyclerview:|androidx\.compose\.material:material(?:[:\"']|$)|com\.google\.android\.material:)")
    for p in root.rglob("*"):
        if not p.is_file():
            continue
        rel = p.relative_to(root)
        if any(part in {".git", ".gradle", ".idea", "build", "__pycache__"} for part in rel.parts):
            continue
        if p.suffix == ".xml" and any(part == "layout" or part.startswith("layout-") for part in rel.parts):
            violations.append(f"{rel}: legacy XML UI layout")
        if p.suffix not in {".kt", ".java", ".kts", ".gradle", ".toml"}:
            continue
        source = p.read_text(encoding="utf-8")
        for i, line in enumerate(source.splitlines(), 1):
            code = line.split("//", 1)[0]
            if banned.search(code) or calls.search(code) or dependency.search(code):
                violations.append(f"{rel}:{i}: legacy UI reference: {code.strip()}")
    return violations

if __name__ == "__main__":
    root = Path(sys.argv[1]).resolve() if len(sys.argv) > 1 else Path(__file__).resolve().parents[1]
    if not root.is_dir():
        raise SystemExit(f"Invalid directory: {root}")
    failures = check(root)
    if failures:
        raise SystemExit("\n".join(failures))
    print("Material 3 static guard passed; manual review and Android build still required.")
