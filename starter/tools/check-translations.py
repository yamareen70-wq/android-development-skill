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
# Explicit opt-out for labels that the product requires to remain in English and LTR
# (for example calculator keypad keys). It must be an intentional, reviewed decision.
SHARED_NOTATION = re.compile(r'<!--\s*shared-notation\s*-->\s*<string\s+name="([^"]+)"')
# Shared mathematical/technical notation is allowed to be identical in both locales.
# This is a notation allowlist, not a suppression of ordinary translatable UI words.
MATH_NOTATION = frozenset("""
deg rad ans del exp shift menu cas gcd lcm rref floor ceil round trunc sgn factor
mod min max sec csc cot atan ncr npr lim det tr sinh cosh tanh sin cos tan log abs dx pi
""".split())

def untranslated_candidate(value):
    """Identical values are suspicious only when they contain natural-language words."""
    if "\\" in value:  # LaTeX and other notation markup
        return False
    words = re.findall(r"[A-Za-z]{3,}", value)
    return bool(words) and not all(word.lower() in MATH_NOTATION for word in words)

def repeated_index(value):
    """%1$d ... %1$d cannot be formatted with two distinct arguments."""
    indexes = [int(position) for position, _ in FORMAT.findall(value) if position]
    return len(indexes) > 1 and len(set(indexes)) == 1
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

def technical_valid(category, line, literal):
    value = literal[1:-1]
    if category == "storage-key":
        return bool(re.fullmatch(r"[a-z][a-z0-9_.-]*", value) and re.search(r"preferencesDataStore|PreferencesKey|SharedPreferencesMigration|\b(?:STORE|KEY|name)\s*=", line))
    if category == "locale-tag":
        return bool(re.fullmatch(r"(?:[a-z]{2,3}(?:-[A-Za-z0-9]{2,8})*)?", value) or literal == "'-'")
    if category == "route-id":
        return bool(re.search(r"\bconst\s+val\s+[A-Z][A-Z0-9_]*\s*=", line) and re.fullmatch(r"[a-z][a-z0-9_./{}-]*", value))
    if category == "sql":
        return bool(re.search(r"@(?:Query|Entity|DatabaseView)\s*\(", line))
    if category == "math-syntax":
        return bool(re.fullmatch(r"(?:[0-9.]+|[a-z]{1,5}|[+\-*/^()])", value) and re.search(r"take\(|BigDecimal\(|name\s*==|->|s\[i\]", line))
    if category == "diagnostic":
        return bool(re.search(r"\b(?:require|check|error|throw|Log\.[a-z]+)\b", line))
    if category in {"protocol-id", "file-format"}:
        return bool(re.fullmatch(r"[A-Za-z0-9_.:/+-]+", value))
    return False

def inspect(root):
    errors, groups, source_refs, xml_refs, notation = [], {}, [], [], {}
    technical_names, enum_names, ui_sources = set(), set(), []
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
            enum_names.update(re.findall(r"\benum\s+class\s+(\w+)", code))
            if ui: ui_sources.append((p,code))
            lines = s.splitlines()
            for m in TOKEN.finditer(s):
                literal = m.group()
                if not literal.startswith(('"', "'")):
                    continue
                ln = s.count("\n", 0, m.start()) + 1
                if ui:
                    add(p, ln, "Literal in UI source; use a localized resource or genuine runtime value")
                else:
                    category = TECH.search(lines[ln-1])
                    if not category or not technical_valid(category[1], lines[ln-1], literal):
                        add(p, ln, "Invalid or unclassified technical literal; move display text to resources")
                    elif category[1] in {"route-id","storage-key","protocol-id","file-format"}:
                        declaration = re.search(r"\b(?:const\s+)?val\s+(\w+)\s*(?::[^=]+)?=", lines[ln-1])
                        if declaration: technical_names.add(declaration[1])
            if ui:
                for m in re.finditer(r'\.\s*(?:localizedMessage|message)\b', code):
                    add(p, code.count("\n", 0, m.start())+1, "Do not display exception messages; map to localized resources")
            for m in REF.finditer(code):
                source_refs.append((p, code.count("\n",0,m.start())+1, ("string-array" if m[1]=="array" else m[1],m[2])))
        elif p.suffix == ".xml" and ("res" in rel.parts or p.name == "AndroidManifest.xml"):
            notation[p] = set(SHARED_NOTATION.findall(p.read_text(encoding="utf-8")))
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
                if kind == "string" and repeated_index(vals.get("value", "")):
                    add(p,1,f"Repeated single format index: {name}")
                store[key] = (p,vals)
    for p, code in ui_sources:
        # Conservative direct/one-hop checks, not full Kotlin/Java data-flow analysis.
        enum_vars = set()
        if enum_names:
            enum_types = "|".join(re.escape(n) for n in sorted(enum_names))
            enum_vars.update(re.findall(r"\b(\w+)\s*:\s*(?:" + enum_types + r")\b", code))
            enum_vars.update(re.findall(r"\bval\s+(\w+)\s*=\s*(?:" + enum_types + r")\.", code))
        aliases = set(technical_names)
        for match in re.finditer(r"\bval\s+(\w+)\s*=\s*((?:\w+\.)*\w+)\s*(?:\n|;|$)", code):
            if match[2].split(".")[-1] in technical_names:
                aliases.add(match[1])
        for match in VISIBLE.finditer(code):
            # Restrict to first expression in the same line; avoid unrelated navigation code.
            tail = code[match.end():].split("\n", 1)[0]
            expression = re.match(r"\s*(?:text\s*=\s*)?((?:\w+\.)*\w+)", tail)
            if not expression:
                continue
            expr = expression[1]
            parts = expr.split(".")
            if parts[-1] in aliases and not tail.lstrip().startswith("stringResource"):
                add(p, code.count("\n",0,match.start())+1,"Technical identifier used as display text")
            if parts[-1] == "name" and (parts[0] in enum_names or parts[0] in enum_vars):
                add(p, code.count("\n",0,match.start())+1,"Enum name used as display text; map to localized resources")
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
                    elif (ev[item]==av[item] and untranslated_candidate(ev[item])
                          and key[1] not in notation.get(ep,set()) and key[1] not in notation.get(ap,set())):
                        add(ap,1,f"Untranslated value identical in both locales: {key[1]}")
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
        tech.write_text('const val HOME = "Welcome to the app" // technical-literal: route-id',encoding="utf-8")
        assert inspect(root)
        tech.write_text('const val HOME = "home" // technical-literal: route-id',encoding="utf-8")
        ui.write_text('@Composable fun Screen() { Text(Routes.HOME) }',encoding="utf-8")
        assert inspect(root)
        ui.write_text('@Composable fun Screen(file: File) { Text(file.name) }',encoding="utf-8")
        assert not inspect(root)
        ui.write_text('@Composable fun Screen() { Text(stringResource(R.string.home)) }',encoding="utf-8")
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
        en_file=root/"res"/"values"/"strings.xml"
        en_file.write_text('<resources><string name="home">Home %1$d</string></resources>',encoding="utf-8")
        ar.write_text('<resources><string name="home">الرئيسية %1$d</string></resources>',encoding="utf-8")
        assert not inspect(root)
        ar.write_text('<resources><string name="home">Home %1$d</string></resources>',encoding="utf-8")
        assert inspect(root)  # untranslated natural-language value
        en_file.write_text('<resources><string name="home">%1$d × %1$d</string></resources>',encoding="utf-8")
        ar.write_text('<resources><string name="home">%1$d × %1$d</string></resources>',encoding="utf-8")
        assert inspect(root)  # one index cannot supply two arguments
        en_file.write_text('<resources><string name="home">sin</string></resources>',encoding="utf-8")
        ar.write_text('<resources><string name="home">sin</string></resources>',encoding="utf-8")
        assert not inspect(root)  # shared mathematical notation
        en_file.write_text('<resources><!-- shared-notation --><string name="home">Indef. integral</string></resources>',encoding="utf-8")
        ar.write_text('<resources><!-- shared-notation --><string name="home">Indef. integral</string></resources>',encoding="utf-8")
        assert not inspect(root)  # explicitly English keypad label
        en_file.write_text('<resources><string name="home">Indef. integral</string></resources>',encoding="utf-8")
        ar.write_text('<resources><string name="home">Indef. integral</string></resources>',encoding="utf-8")
        assert inspect(root)  # opt-out removed, so the label must be translated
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
