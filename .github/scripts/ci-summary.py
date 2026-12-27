"""Schreibt eine Markdown-Zusammenfassung für den GitHub-Job-Summary.

Aufruf: python3 ci-summary.py <verzeichnis> [abschnitt ...]
  API (verzeichnis = Maven-target-Verzeichnis, z. B. api/target):
    tests      – Testergebnisse (Surefire) und Coverage (JaCoCo)   [Standard]
    checkstyle – Lint-Verstöße (Checkstyle)
    sbom       – Software Bill of Materials (CycloneDX)
  UI (verzeichnis = Angular-Projekt, z. B. app):
    ui-tests   – Testergebnisse (Vitest, JUnit-XML) und Coverage (V8, json-summary)
    ui-sbom    – Software Bill of Materials (CycloneDX aus "npm sbom")
Mehrere Abschnitte lassen sich kombinieren, z. B. "tests sbom".
"""
import csv
import glob
import json
from collections import Counter
import os
import sys
import xml.etree.ElementTree as ET

MAX_LIST = 50


def tests_section(target):
    out = []
    totals = {"tests": 0, "failures": 0, "errors": 0, "skipped": 0}
    failed = []
    for path in sorted(glob.glob(os.path.join(target, "surefire-reports", "TEST-*.xml"))):
        suite = ET.parse(path).getroot()
        for key in totals:
            totals[key] += int(float(suite.get(key, 0)))
        for case in suite.iter("testcase"):
            if case.find("failure") is not None or case.find("error") is not None:
                failed.append(f"{case.get('classname', '')}.{case.get('name', '')}")

    if totals["tests"] == 0:
        out.append("\n⚠️ Keine Testergebnisse gefunden (Build vermutlich vor den Tests abgebrochen).")
    else:
        passed = totals["tests"] - totals["failures"] - totals["errors"] - totals["skipped"]
        icon = "✅" if not failed else "❌"
        out.append(f"\n### {icon} Tests\n")
        out.append("| Gesamt | Bestanden | Fehlgeschlagen | Übersprungen |")
        out.append("|---:|---:|---:|---:|")
        out.append(f"| {totals['tests']} | {passed} | {totals['failures'] + totals['errors']} | {totals['skipped']} |")
        if failed:
            out.append("\n**Fehlgeschlagene Tests:**\n")
            out.extend(f"- `{name}`" for name in failed[:MAX_LIST])

    csv_path = os.path.join(target, "site", "jacoco", "jacoco.csv")
    if os.path.exists(csv_path):
        sums = {}
        with open(csv_path, newline="", encoding="utf-8") as f:
            for row in csv.DictReader(f):
                for kind in ("INSTRUCTION", "BRANCH", "LINE", "METHOD"):
                    missed, covered = sums.get(kind, (0, 0))
                    sums[kind] = (missed + int(row[f"{kind}_MISSED"]), covered + int(row[f"{kind}_COVERED"]))

        labels = {"LINE": "Zeilen", "BRANCH": "Branches", "METHOD": "Methoden", "INSTRUCTION": "Anweisungen"}

        out.append("\n### 📊 Coverage (JaCoCo)\n")
        out.append("| | Abgedeckt | Nicht abgedeckt | Gesamt | Abdeckung |")
        out.append("|---|---:|---:|---:|---:|")
        for kind, label in labels.items():
            missed, covered = sums[kind]
            total = missed + covered
            percent = f"{covered / total * 100:.1f} %" if total else "–"
            out.append(f"| {label} | {covered} | {missed} | {total} | **{percent}** |")
        out.append("\nDer vollständige HTML-Bericht liegt im Artefakt `test-reports`.")
    return out


def checkstyle_section(target):
    path = os.path.join(target, "checkstyle-result.xml")
    if not os.path.exists(path):
        return ["\n⚠️ Kein Checkstyle-Ergebnis gefunden (Build vermutlich vorher abgebrochen)."]

    violations = []
    for file_el in ET.parse(path).getroot().iter("file"):
        name = file_el.get("name", "")
        short = name.split("/src/", 1)[-1] if "/src/" in name else name
        for err in file_el.iter("error"):
            rule = err.get("source", "").rsplit(".", 1)[-1].removesuffix("Check")
            violations.append((short, err.get("line", "?"), rule, err.get("message", "")))

    if not violations:
        return ["\n### ✅ Checkstyle\n", "Keine Verstöße gefunden."]

    out = [f"\n### ❌ Checkstyle: {len(violations)} Verstöße\n",
           "| Datei | Zeile | Regel | Meldung |", "|---|---:|---|---|"]
    for short, line, rule, msg in violations[:MAX_LIST]:
        msg = msg.replace("|", "\\|")
        out.append(f"| `{short}` | {line} | {rule} | {msg} |")
    if len(violations) > MAX_LIST:
        out.append(f"\n… und {len(violations) - MAX_LIST} weitere (siehe Job-Log).")
    out.append("\nLokal prüfen: `cd api && ./mvnw checkstyle:check`")
    return out


def _licenses(component):
    names = []
    for entry in component.get("licenses", []):
        if "expression" in entry:
            names.append(entry["expression"])
        lic = entry.get("license", {})
        if lic.get("id") or lic.get("name"):
            names.append(lic.get("id") or lic.get("name"))
    return names


def _md(text):
    return str(text).replace("|", "\\|")


def ui_tests_section(base):
    out = []
    junit = os.path.join(base, "test-results", "junit.xml")
    if not os.path.exists(junit):
        out.append("\n⚠️ Keine Testergebnisse gefunden (Build vermutlich vor den Tests abgebrochen).")
    else:
        totals = {"tests": 0, "failures": 0, "errors": 0, "skipped": 0}
        failed = []
        for suite in ET.parse(junit).getroot().iter("testsuite"):
            for key in totals:
                totals[key] += int(float(suite.get(key, 0)))
            for case in suite.iter("testcase"):
                if case.find("failure") is not None or case.find("error") is not None:
                    failed.append(f"{case.get('classname', '')} › {case.get('name', '')}")
        passed = totals["tests"] - totals["failures"] - totals["errors"] - totals["skipped"]
        icon = "✅" if not failed and totals["tests"] else "❌"
        out.append(f"\n### {icon} Tests (Vitest)\n")
        out.append("| Gesamt | Bestanden | Fehlgeschlagen | Übersprungen |")
        out.append("|---:|---:|---:|---:|")
        out.append(f"| {totals['tests']} | {passed} | {totals['failures'] + totals['errors']} | {totals['skipped']} |")
        if failed:
            out.append("\n**Fehlgeschlagene Tests:**\n")
            out.extend(f"- `{name}`" for name in failed[:MAX_LIST])

    summaries = glob.glob(os.path.join(base, "coverage", "**", "coverage-summary.json"), recursive=True)
    if summaries:
        with open(summaries[0], encoding="utf-8") as f:
            total = json.load(f)["total"]
        labels = {"lines": "Zeilen", "branches": "Branches", "functions": "Funktionen", "statements": "Anweisungen"}
        out.append("\n### 📊 Coverage (V8)\n")
        out.append("| | Abgedeckt | Nicht abgedeckt | Gesamt | Abdeckung |")
        out.append("|---|---:|---:|---:|---:|")
        for kind, label in labels.items():
            t, c = total[kind]["total"], total[kind]["covered"]
            percent = f"{c / t * 100:.1f} %" if t else "–"
            out.append(f"| {label} | {c} | {t - c} | {t} | **{percent}** |")
        out.append("\nDer vollständige HTML-Bericht liegt im Artefakt `ui-test-reports`.")
    return out


def sbom_section(target):
    path = os.path.join(target, "classes", "META-INF", "sbom", "application.cdx.json")
    return _sbom_report(path, "Die SBOM liegt im Artefakt `sbom` und im JAR unter `META-INF/sbom/application.cdx.json`.")


def ui_sbom_section(base):
    return _sbom_report(os.path.join(base, "sbom", "ui.cdx.json"), "Die SBOM liegt im Artefakt `ui-sbom`.")


def _sbom_report(path, footer):
    if not os.path.exists(path):
        return ["\n### ⚠️ SBOM\n", "Keine SBOM gefunden (Build vermutlich vorher abgebrochen)."]

    with open(path, encoding="utf-8") as f:
        bom = json.load(f)

    components = [c for c in bom.get("components", []) if c.get("type") in (None, "library", "framework")]
    root = bom.get("metadata", {}).get("component", {})
    root_ref = root.get("bom-ref")
    direct_refs = set()
    for dep in bom.get("dependencies", []):
        if dep.get("ref") == root_ref:
            direct_refs = set(dep.get("dependsOn", []))

    license_counter = Counter()
    without_license = []
    for comp in components:
        names = _licenses(comp)
        if not names:
            without_license.append(comp)
        license_counter.update(names or ["(keine Angabe)"])

    direct = sum(1 for c in components if c.get("bom-ref") in direct_refs)
    # npm kennzeichnet reine Build-/Test-Pakete (devDependencies) mit scope "optional"
    build_only = sum(1 for c in components if c.get("scope") == "optional")
    tool = ""
    tools = bom.get("metadata", {}).get("tools", {})
    tool_list = tools.get("components", []) if isinstance(tools, dict) else tools
    if tool_list:
        t = tool_list[0]
        tool = " ".join(filter(None, (t.get('vendor'), t.get('name'), t.get('version'))))

    icon = "✅" if not without_license else "⚠️"
    out = [f"\n### {icon} SBOM (CycloneDX {bom.get('specVersion', '?')})\n",
           "| Anwendung | Komponenten | davon direkt | davon transitiv | nur Build/Test | ohne Lizenzangabe |",
           "|---|---:|---:|---:|---:|---:|",
           f"| `{root.get('name', '?')}` {root.get('version', '')} | {len(components)} | {direct} "
           f"| {len(components) - direct} | {build_only} | {len(without_license)} |"]

    out.append("\n**Lizenzen**\n")
    out.append("| Lizenz | Komponenten |")
    out.append("|---|---:|")
    for name, count in license_counter.most_common():
        out.append(f"| {_md(name)} | {count} |")

    if without_license:
        out.append("\n**Komponenten ohne Lizenzangabe:**\n")
        out.extend(f"- `{c.get('group', '')}:{c.get('name', '')}:{c.get('version', '')}`"
                   for c in without_license[:MAX_LIST])

    out.append(f"\n<details><summary>Alle {len(components)} Komponenten anzeigen</summary>\n")
    out.append("| Direkt | Gruppe | Artefakt | Version | Lizenz | Nur Build/Test |")
    out.append("|:---:|---|---|---|---|:---:|")
    for comp in sorted(components, key=lambda c: (c.get("bom-ref") not in direct_refs,
                                                  c.get("group", ""), c.get("name", ""))):
        mark = "●" if comp.get("bom-ref") in direct_refs else ""
        out.append(f"| {mark} | {_md(comp.get('group', ''))} | {_md(comp.get('name', ''))} "
                   f"| {_md(comp.get('version', ''))} | {_md(', '.join(_licenses(comp)) or '–')} "
                   f"| {'✓' if comp.get('scope') == 'optional' else ''} |")
    out.append("\n</details>\n")

    if tool:
        footer += f" Erzeugt mit {tool}."
    out.append(footer)
    return out


SECTIONS = {"tests": tests_section, "checkstyle": checkstyle_section, "sbom": sbom_section,
            "ui-tests": ui_tests_section, "ui-sbom": ui_sbom_section}

target = sys.argv[1] if len(sys.argv) > 1 else "target"
modes = sys.argv[2:] or ["tests"]
lines = ["## CityFeedback UI" if modes[0].startswith("ui-") else "## CityFeedback API"]
for mode in modes:
    if mode not in SECTIONS:
        sys.exit(f"Unbekannter Abschnitt: {mode} (erlaubt: {', '.join(SECTIONS)})")
    lines += SECTIONS[mode](target)
print("\n".join(lines))
