#!/usr/bin/env python3
"""Strict localization gate: resource parity, formats and audited technical literals."""
import re
import sys
import tempfile
from pathlib import Path
import xml.etree.ElementTree as ET
from collections import Counter

SKIP = {".git", ".gradle", ".idea", "build", "__pycache__"}
TOKEN = re.compile(r'//[^\n]*|/\*[\s\S]*?\*/|"""[\s\S]*?"""|"(?:\\.|[^"\\])*"|\'(?:\\.|[^\'\\])*\'')
UI = re.compile(r'@(?:[\w.]+\.)?Composable\b|\b(?:setContent|Text|BasicText|TextField|OutlinedTextField|Icon|AppButton|AppField|AppBanner|AppState|AppConfirm|AppTopBar|AppScreen|AppDestination|showSnackbar|Toast\.makeText|NotificationCompat\.Builder|Notification\.Builder|setContentTitle|setContentText|setText|setTitle)\s*\(')
VISIBLE = re.compile(r'\b(?:Text|BasicText|showSnackbar|setText|setTitle|setContentTitle|setContentText|setContentDescription|appendText|buildAnnotatedString|Toast\.makeText)\s*\(|\b(?:contentDescription|stateDescription|paneTitle|text|label|title|message|placeholder|hint|tooltip)\s*=')
TECH = re.compile(r'// technical-literal: (storage-key|locale-tag|route-id|sql|math-syntax|diagnostic|protocol-id|file-format|test-fixture)\s*$')
FORMAT = re.compile(r'%(?:(\d+)\$)?[-#+ 0,(<]*\d*(?:\.\d+)?([tT][a-zA-Z]|[a-zA-Z%])')
REF = re.compile(r'(?<![\w.])R\.(string|plurals|array)\.(\w+)')
XML_REF = re.compile(r'^@(string|plurals|array)/([\w]+)$')
ANDROID = "{http://schemas.android.com/apk/res/android}"
TEXT_ATTRS = {"text","title","label","hint","summary","contentDescription","stateDescription","paneTitle","tooltipText","description","dialogTitle","dialogMessage","positiveButtonText","negativeButtonText","textOn","textOff"}

def signature(value):
    result = Counter()
    index = 1
    for match in FORMAT.finditer(value):
        pos, kind = match.groups()
        if kind in {"%", "n"}:
            continue
        result[(int(pos) if pos else index, kind.lower())] += 1
        if not pos:
            index += 1
    return result

def inspect(root):
    errors, groups, source_refs, xml_refs = [], {}, [], []
    def add(p, line, msg):
        errors.append(f"{p.relative_to(root)}:{line}: {msg}")
    def files():
        for p in sorted(root.rglob("*")):
            if p.is_file() and not any(part in SKIP for part in p.relative_to(root).parts):
                yield p
    for p in files():
        rel = p.relative_to(root)
        is_test = any(part in {"test", "androidTest", "tests"} for part in rel.parts)
        if p.suffix in {".kt", ".java"} and not is_test:
            s = p.read_text(encoding="utf-8")
            def mask(m): return "".join("\n" if ch == "\n" else " " for ch in m.group())
            code = TOKEN.sub(mask, s)
            ui = bool(UI.search(code))
            lines = s.splitlines()
            for m in TOKEN.finditer(s):
                literal = m.group()
                if not literal.startswith(('"', "'")):
                    continue
                ln = s.count("\n", 0, m.start()) + 1
                if ui:
                    add(p, ln, "Literal in UI source; use a localized resource or genuine runtime value")
                elif not TECH.search(lines[ln-1]):
                    add(p, ln, "Unclassified source literal; move display text to resources; classify only real technical data")
            if ui:
                for m in re.finditer(r'\.\s*(?:localizedMessage|message|name)\b', code):
                    add(p, code.count("\n", 0, m.start())+1, "Do not display exception messages or enum names; map to localized resources")
            for m in REF.finditer(code):
                source_refs.append((p, code.count("\n",0,m.start())+1, ("string-array" if m[1]=="array" else m[1],m[2])))
        elif p.suffix == ".xml" and ("res" in rel.parts or p.name == "AndroidManifest.xml"):
            try:
                doc = ET.parse(p).getroot()
            except ET.ParseError as exc:
                add(p, 1, f"Invalid XML: {exc}")
                continue
            for el in doc.iter():
                for attr, val in el.attrib.items():
                    name = attr.rsplit("}",1)[-1]
                    if name in TEXT_ATTRS and val and not val.startswith(("@","?")):
                        add(p, 1, f"Hardcoded XML {name}; use @string")
                    m = XML_REF.fullmatch(val)
                    if m: xml_refs.append((p,1,("string-array" if m[1]=="array" else m[1],m[2])))
                if el.tag == "item" and el.get("name","").split(":")[-1] in TEXT_ATTRS:
                    val = (el.text or "").strip()
                    if val and not val.startswith(("@","?")): add(p,1,"Hardcoded style text; use @string")
            if doc.tag != "resources" or p.parent.name not in {"values","values-ar"}:
                continue
            store = groups.setdefault(p.parent.parent, {}).setdefault(p.parent.name,{})
            for el in doc:
                kind = el.tag
                if kind not in {"string","plurals","string-array"}: continue
                name = el.get("name")
                if not name:
                    add(p,1,"Text resource missing a name"); continue
                key = (kind,name)
                if key in store:
                    add(p,1,f"Duplicate text resource: {name}")
                if el.get("translatable") == "false":
                    add(p,1,f"Non-translatable text is forbidden: {name}; declare both locales")
                if el.get("formatted") == "false":
                    add(p,1,f"Disabled formatting check is forbidden: {name}")
                if kind == "string":
                    vals = {"value":"".join(el.itertext()).strip()}
                else:
                    items = list(el)
                    if kind == "plurals":
                        vals = {item.get("quantity"):"".join(item.itertext()).strip() for item in items}
                        expected = {"zero","one","two","few","many","other"} if p.parent.name=="values-ar" else {"one","other"}
                        if len(vals)!=len(items) or not expected.issubset(vals):
                            add(p,1,f"Incomplete/duplicate plural forms: {name}")
                    else:
                        vals = {i:"".join(item.itertext()).strip() for i,item in enumerate(items)}
                if not vals or any(not v for v in vals.values()):
                    add(p,1,f"Empty localized value: {name}")
                store[key] = (p,vals)
    for base, langs in groups.items():
        en, ar = langs.get("values",{}), langs.get("values-ar",{})
        for k in sorted(set(en)^set(ar)):
            add((en.get(k) or ar[k])[0],1,f"Missing {'Arabic' if k in en else 'default English'} resource: {k[1]}")
        for key in set(en)&set(ar):
            ep, ev = en[key]; ap,av = ar[key]
            if key[0]=="plurals":
                expected = signature(ev.get("other",""))
                for qty,val in av.items():
                    if signature(val)!=expected:
                        add(ap,1,f"Plural format mismatch: {key[1]} ({qty})")
                for qty,val in ev.items():
                    if signature(val)!=expected: add(ep,1,f"Plural format mismatch: {key[1]} ({qty})")
            else:
                if set(ev)!=set(av):
                    add(ap,1,f"Array item count differs: {key[1]}")
                for item in set(ev)&set(av):
                    if signature(ev[item])!=signature(av[item]):
                        add(ap,1,f"Format placeholder mismatch: {key[1]}")
    for p,line,key in source_refs+xml_refs:
        # Find the owning module or standalone template resource directory.
        owner = next((a/"res" for a in p.parents if a/"res" in groups),None)
        if owner is not None and key not in groups[owner].get("values",{}):
            add(p,line,f"Undefined default text resource: {key[1]}")
    return errors

def self_test():
    with tempfile.TemporaryDirectory() as temp:
        root = Path(temp)
        ui = root/"Screen.kt"
        ui.write_text('@Composable fun Screen() { Text("Home") }',encoding="utf-8")
        assert inspect(root)
        ui.write_text('@Composable fun Screen() { val title = "Home"; Text(title) }',encoding="utf-8")
        assert inspect(root)
        ui.write_text('@Composable fun Screen() { Text(error.message.orEmpty()) }',encoding="utf-8")
        assert inspect(root)
        ui.write_text('@Composable fun Screen() { Text(stringResource(R.string.home)) }',encoding="utf-8")
        assert not inspect(root)
        tech = root/"Routes.kt"
        tech.write_text('const val HOME = "home"',encoding="utf-8")
        assert inspect(root)
        tech.write_text('const val HOME = "home" // technical-literal: route-id',encoding="utf-8")
        assert not inspect(root)
        for lang, value in [("values","Home %1$d"),("values-ar","الرئيسية %1$s")]:
            folder=root/"res"/lang; folder.mkdir(parents=True)
            (folder/"strings.xml").write_text(f'<resources><string name="home">{value}</string></resources>',encoding="utf-8")
        assert inspect(root)
        ar=root/"res"/"values-ar"/"strings.xml"
        ar.write_text('<resources><string name="home">الرئيسية %1$d</string></resources>',encoding="utf-8")
        assert not inspect(root)
        ar.write_text('<resources/>',encoding="utf-8")
        assert inspect(root)
        ar.write_text('<resources><string name="home" translatable="false">الرئيسية %1$d</string></resources>',encoding="utf-8")
        assert inspect(root)
    print("Translation guard self-tests passed.")

if __name__ == "__main__":
    if "--self-test" in sys.argv:
        self_test()
    else:
        root = Path(sys.argv[1]).resolve() if len(sys.argv)>1 else Path(__file__).resolve().parents[1]
        if not root.is_dir(): raise SystemExit(f"Invalid directory: {root}")
        failures=inspect(root)
        if failures: raise SystemExit("\n".join(failures))
        print("Strict translation check passed.")
