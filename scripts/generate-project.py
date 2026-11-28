import argparse, re, shutil, subprocess, sys
from pathlib import Path
from xml.sax.saxutils import escape
p=argparse.ArgumentParser()
p.add_argument("destination",type=Path)
p.add_argument("--package",required=True)
p.add_argument("--name",default="Android App")
p.add_argument("--with-ui-kit",action="store_true",help="Include reusable AppPalette Compose component drafts")
a=p.parse_args()
if not re.fullmatch(r"[a-z][a-z0-9_]*(\.[a-z][a-z0-9_]*)+",a.package): p.error("Use a valid lowercase Java package")
if a.destination.exists(): p.error("Destination must not exist")
if not a.name.strip() or len(a.name)>100: p.error("Invalid app name")
root=Path(__file__).resolve().parents[1]
shutil.copytree(root/"starter",a.destination,ignore=shutil.ignore_patterns("build",".gradle","local.properties",".idea"))
if a.with_ui_kit:
    source=root/"templates/design-system/components"
    target=a.destination/"app/src/main/java/skill/template/design"
    shutil.copytree(source,target)
    theme=a.destination/"app/src/main/java/skill/template/SkillTheme.kt"
    s=theme.read_text(encoding="utf-8")
    original="shapes = Shapes(medium = RoundedCornerShape(16.dp), large = RoundedCornerShape(24.dp)),"
    if original not in s: raise SystemExit("Starter theme integration needs updating")
    s=s.replace(original,"shapes = skill.template.design.UiTokens.shapes,\n        typography = skill.template.design.UiTokens.typography,")
    theme.write_text(s,encoding="utf-8")
for f in a.destination.rglob("*"):
    if f.is_file() and f.suffix in (".kt",".kts",".xml"):
        f.write_text(f.read_text(encoding="utf-8").replace("skill.template",a.package),encoding="utf-8")
for f in (a.destination/"app/src/main/res").glob("values*/strings.xml"):
    s=f.read_text(encoding="utf-8")
    name=escape(a.name.replace("\\","\\\\").replace("'","\\'").replace('"','\\"'))
    s=re.sub(r'(<string name="app_name">).*?(</string>)',lambda m:m[1]+name+m[2],s)
    f.write_text(s,encoding="utf-8")
subprocess.run([sys.executable, str(root/'scripts/check-material3.py'), str(a.destination)], check=True)
print(a.destination)
