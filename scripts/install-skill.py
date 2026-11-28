import argparse,shutil
from pathlib import Path
p=argparse.ArgumentParser()
p.add_argument("--project",type=Path,default=Path.cwd())
p.add_argument("--user",action="store_true")
a=p.parse_args()
root=Path(__file__).resolve().parents[1]
dest=(Path.home() if a.user else a.project)/".agents/skills/android-development"
if dest.exists(): p.error("Skill already exists; back it up before replacing")
dest.mkdir(parents=True)
for name in ("SKILL.md","references","templates","starter","scripts","tests","examples"):
    src=root/name
    if src.is_dir(): shutil.copytree(src,dest/name,ignore=shutil.ignore_patterns("build",".gradle","local.properties",".idea"))
    else: shutil.copy2(src,dest/name)
print(dest)
