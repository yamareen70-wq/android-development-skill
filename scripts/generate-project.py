import argparse, re, shutil
from pathlib import Path
p=argparse.ArgumentParser()
p.add_argument("destination",type=Path)
p.add_argument("--package",required=True)
a=p.parse_args()
if not re.fullmatch(r"[a-z][a-z0-9_]*(\.[a-z][a-z0-9_]*)+",a.package):
    p.error("Use a valid lowercase Java package")
if a.destination.exists():
    p.error("Destination must not exist")
root=Path(__file__).resolve().parents[1]
shutil.copytree(root/"starter",a.destination,ignore=shutil.ignore_patterns("build",".gradle","local.properties",".idea"))
for f in a.destination.rglob("*"):
    if f.is_file() and f.suffix in (".kt",".kts",".xml"):
        f.write_text(f.read_text(encoding="utf-8").replace("skill.template",a.package),encoding="utf-8")
for source in (a.destination/"app/src/main/java/skill/template",a.destination/"app/src/test/java/skill/template"):
    if source.exists():
        target=source.parents[1].joinpath(*a.package.split("."))
        if target!=source:
            target.parent.mkdir(parents=True,exist_ok=True)
            shutil.move(str(source),str(target))
print(a.destination)
