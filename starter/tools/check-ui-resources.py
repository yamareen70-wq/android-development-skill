#!/usr/bin/env python3
"""Strict UI resource guard. Static checks complement Android Lint and review."""
import re
import sys
import tempfile
from pathlib import Path
import xml.etree.ElementTree as ET

SKIP = {".git", ".gradle", ".idea", "build", "__pycache__"}
TOKEN = re.compile(r'//[^\n]*|/\*[\s\S]*?\*/|"""[\s\S]*?"""|"(?:\\.|[^"\\])*"|\'(?:\\.|[^\'\\])*\'')
RAW_COLOR = re.compile(r'\b(?:Color|android\.graphics\.Color)\s*\(|\bColor\s*\.\s*(?:Black|White|Red|Green|Blue|Yellow|Cyan|Magenta|Gray|DarkGray|LightGray|Transparent|rgb|argb|parseColor)\b|\b0[xX][0-9a-fA-F_]{6,}\b')
UI = re.compile(r'@(?:[\w.]+\.)?Composable\b|\b(?:setContent|Text|BasicText|TextField|OutlinedTextField|Icon|AppButton|AppField|AppBanner|AppState|AppConfirm|AppTopBar|AppScreen|AppDestination|showSnackbar|Toast\.makeText)\s*\(')
LITERAL_AT_SINK = re.compile(r'\b(?:Text|BasicText|showSnackbar|appendText|setText|Toast\.makeText)\s*\(\s*(?:text\s*=\s*)?["\']|\b(?:contentDescription|stateDescription|paneTitle|text|label|title|message|placeholder|hint|tooltip)\s*=\s*["\']')
HEX = re.compile(r'^#[0-9a-fA-F]{3,8}$')
TEXT_ATTRS = {"text", "hint", "contentDescription", "label", "title", "summary", "tooltipText", "stateDescription", "paneTitle", "description"}

def inspect(root):
    errors = []
    locales = {}
    def add(p, line, reason):
        errors.append(f"{p.relative_to(root)}:{line}: {reason}")
    for p in sorted(root.rglob("*")):
        if not p.is_file(): continue
        rel = p.relative_to(root)
        if any(part in SKIP for part in rel.parts): continue
        if p.suffix in {".kt", ".java"}:
            source = p.read_text(encoding="utf-8")
            def mask(m):
                return "".join("\n" if c == "\n" else " " for c in m.group())
            code = TOKEN.sub(mask, source)
            no_comments = TOKEN.sub(lambda m: mask(m) if m.group().startswith(("//", "/*")) else m.group(), source)
            is_test = any(part in {"test", "androidTest", "tests"} for part in rel.parts)
            for m in RAW_COLOR.finditer(code):
                # A JVM test may convert an actual XML resource value into a Color.
                # It is never a literal or a production exception.
                if is_test and p.name == "PaletteResourceFixture.kt" and "/src/test/java/" in ("/" + rel.as_posix()) and m.group().strip() == "Color(" and re.match(r"raw\.toLong\(16\)\)", code[m.end():]) and "values.getValue(names.getValue(id))" in source and "palette.resource.file" in source:
                    continue
                add(p, code.count("\n", 0, m.start())+1, "Raw color in Kotlin/Java; define values only in XML color resources")
            if not is_test and UI.search(code):
                for m in TOKEN.finditer(source):
                    if m.group().startswith(('"', "'")):
                        add(p, source.count("\n",0,m.start())+1, "Literal in UI source; use localized resources or move non-display identifiers out of UI")
            elif not is_test:
                for m in LITERAL_AT_SINK.finditer(no_comments):
                    add(p, no_comments.count("\n",0,m.start())+1, "Hardcoded display text")
        elif p.suffix == ".xml":
            if "res" not in rel.parts and p.name != "AndroidManifest.xml": continue
            try: doc = ET.parse(p).getroot()
            except ET.ParseError as exc:
                add(p, 1, f"Invalid XML: {exc}"); continue
            for el in doc.iter():
                for attr, val in el.attrib.items():
                    name = attr.rsplit("}",1)[-1]
                    if HEX.fullmatch(val.strip()):
                        add(p, 1, "Raw XML color; use @color or theme attribute")
                    if name in TEXT_ATTRS and val and not val.startswith(("@", "?")):
                        add(p, 1, f"Hardcoded XML {name}; use @string")
                val = (el.text or "").strip()
                if HEX.fullmatch(val) and not (p.name == "colors.xml" and el.tag == "color" and p.parent.name.startswith("values")):
                    add(p, 1, "Raw XML color outside values*/colors.xml")
            if p.parent.name in {"values", "values-ar"} and doc.tag == "resources":
                key = p.parent.parent
                lang = p.parent.name
                keys = locales.setdefault(key, {}).setdefault(lang, set())
                for el in doc:
                    if el.tag in {"string", "plurals", "string-array"} and el.get("translatable") != "false" and el.get("name"):
                        keys.add((el.tag, el.get("name")))
    for base, langs in locales.items():
        en, ar = langs.get("values", set()), langs.get("values-ar", set())
        if en != ar:
            errors.append(f"{base.relative_to(root)}: localized resources differ: missing Arabic {sorted(en-ar)}, missing default {sorted(ar-en)}")
    return errors

def self_test():
    with tempfile.TemporaryDirectory() as d:
        root = Path(d)
        ui = root/"Screen.kt"
        ui.write_text('@Composable fun Screen() { Text("Hello", color = Color.Red) }', encoding="utf-8")
        assert len(inspect(root)) == 2
        ui.write_text('@Composable fun Screen() { val title = "Hello"; Text(title) }', encoding="utf-8")
        assert inspect(root)
        ui.write_text('@Composable fun Screen() { Text(stringResource(R.string.home), color = MaterialTheme.colorScheme.onSurface) }', encoding="utf-8")
        assert not inspect(root)
        ui.write_text('enum class AppPalette { SAMPLE; val color = Color(0xFF123456) }', encoding="utf-8")
        assert inspect(root)
        ui.write_text('@Composable fun Screen() { Text(stringResource(R.string.home), color = colorResource(R.color.window)) }', encoding="utf-8")
        assert not inspect(root)
        res = root/"res"/"values"
        res.mkdir(parents=True)
        (res/"strings.xml").write_text('<resources><string name="home">Home</string></resources>',encoding="utf-8")
        assert inspect(root)
        ar = res.parent/"values-ar"; ar.mkdir()
        (ar/"strings.xml").write_text('<resources><string name="home">الرئيسية</string></resources>',encoding="utf-8")
        assert not inspect(root)
        (res/"themes.xml").write_text('<resources><style name="A"><item name="android:windowBackground">#FFFFFF</item></style></resources>',encoding="utf-8")
        assert inspect(root)
        (res/"themes.xml").unlink()
        (res/"colors.xml").write_text('<resources><color name="window">#FFFFFF</color></resources>',encoding="utf-8")
        assert not inspect(root)
    print("UI resource guard self-tests passed.")

if __name__ == "__main__":
    if "--self-test" in sys.argv:
        self_test()
    else:
        root = Path(sys.argv[1]).resolve() if len(sys.argv)>1 else Path(__file__).resolve().parents[1]
        if not root.is_dir(): raise SystemExit(f"Invalid directory: {root}")
        violations = inspect(root)
        if violations: raise SystemExit("\n".join(violations))
        print("Strict UI resource check passed; review and Android Lint remain required.")
