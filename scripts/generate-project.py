import argparse, re, shutil, subprocess, sys
from pathlib import Path
from xml.sax.saxutils import escape
p=argparse.ArgumentParser()
p.add_argument("destination",type=Path)
p.add_argument("--package",required=True)
p.add_argument("--name",default="Android App",help="English app name")
p.add_argument("--name-ar",default=None,help="Arabic app name; required for a custom English name")
p.add_argument("--project-name", default=None, help="Gradle root project name; defaults to destination folder")
p.add_argument("--with-ui-kit",action="store_true",help="Include reusable AppPalette Compose component drafts")
p.add_argument("--arabic-font",type=Path,help="User-supplied TheSans Plain TTF/OTF with app embedding rights")
a=p.parse_args()
if a.arabic_font is not None:
    if not a.arabic_font.is_file() or a.arabic_font.suffix.lower() not in (".ttf",".otf"): p.error("Supply an existing licensed TTF/OTF font")
    with a.arabic_font.open("rb") as font:
        if font.read(4) not in (b"\x00\x01\x00\x00", b"OTTO", b"true"): p.error("Not a supported OpenType/TrueType font")
if not re.fullmatch(r"[a-z][a-z0-9_]*(\.[a-z][a-z0-9_]*)+",a.package): p.error("Use a valid lowercase Java package")
if a.destination.exists(): p.error("Destination must not exist")
if a.name_ar is None:
    if a.name != "Android App": p.error("Supply --name-ar for the localized app name")
    a.name_ar = "تطبيق أندرويد"
if any(not n.strip() or len(n)>100 for n in (a.name, a.name_ar)): p.error("Invalid app name")
project_name = a.project_name or a.destination.resolve().name
if not re.fullmatch(r"[A-Za-z0-9][A-Za-z0-9_.-]*", project_name): p.error("Use a simple ASCII Gradle project name via --project-name")
root=Path(__file__).resolve().parents[1]
shutil.copytree(root/"starter",a.destination,ignore=shutil.ignore_patterns("build",".gradle","local.properties",".idea"))
if a.arabic_font is not None:
    font_dir = a.destination/"app/src/main/res/font"
    font_dir.mkdir(parents=True, exist_ok=True)
    shutil.copy2(a.arabic_font,font_dir/("the_sans_plain"+a.arabic_font.suffix.lower()))
if a.with_ui_kit:
    source=root/"templates/design-system/components"
    target=a.destination/"app/src/main/java/skill/template/design"
    shutil.copytree(source,target)
for f in a.destination.rglob("*"):
    if f.is_file() and f.suffix in (".kt",".kts",".xml"):
        f.write_text(f.read_text(encoding="utf-8").replace("skill.template",a.package),encoding="utf-8")
settings_file = a.destination/"settings.gradle.kts"
settings_file.write_text(settings_file.read_text(encoding="utf-8").replace('rootProject.name = "AndroidSkillStarter"', f'rootProject.name = "{project_name}"'), encoding="utf-8")
for source_set in ("main","test","androidTest"):
    java = a.destination/"app/src"/source_set/"java"
    old = java/"skill/template"
    new = java.joinpath(*a.package.split("."))
    if old.is_dir() and old != new:
        temp = java/".package-relocation"
        old.rename(temp)
        if not any(old.parent.iterdir()): old.parent.rmdir()
        new.parent.mkdir(parents=True, exist_ok=True)
        temp.rename(new)
for f in (a.destination/"app/src/main/res").glob("values*/strings.xml"):
    s=f.read_text(encoding="utf-8")
    localized_name = a.name_ar if f.parent.name == "values-ar" else a.name
    name=escape(localized_name.replace("\\","\\\\").replace("'","\\'").replace('"','\\"'))
    s=re.sub(r'(<string name="app_name">).*?(</string>)',lambda m:m[1]+name+m[2],s)
    f.write_text(s,encoding="utf-8")
subprocess.run([sys.executable, str(a.destination/"tools/preflight.py")], check=True)
print(a.destination)
