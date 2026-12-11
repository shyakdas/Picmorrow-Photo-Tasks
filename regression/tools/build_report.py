"""Builds the regression report site from JUnit XML results.

    python regression/tools/build_report.py \
        --suite "Unit tests=build/regression/unit" \
        --suite "Maestro journeys=build/regression/maestro" \
        --suite "Appium regression=build/regression/appium" \
        --screenshots build/regression/appium/screenshots \
        --meta "Commit=abc1234" --out build/regression/site

Writes index.html (one page, no scripts), summary.json and summary.md into --out. A suite with no
result files counts as failed: it means the suite never ran (for example the emulator did not start).
Exit code is 0 unless --fail-on-failure is given and the run did not pass.
"""

from __future__ import annotations

import argparse
import html
import json
import re
import shutil
import sys
import xml.etree.ElementTree as ET
from dataclasses import asdict, dataclass, field
from datetime import UTC, datetime
from pathlib import Path


@dataclass
class Case:
    name: str
    classname: str
    time: float
    outcome: str  # passed, failed, error, skipped
    message: str = ""
    screenshot: str | None = None


@dataclass
class Suite:
    name: str
    cases: list[Case] = field(default_factory=list)
    files: int = 0

    def count(self, outcome: str) -> int:
        return sum(1 for case in self.cases if case.outcome == outcome)

    @property
    def missing(self) -> bool:
        return self.files == 0

    @property
    def passed(self) -> bool:
        return not self.missing and self.count("failed") == 0 and self.count("error") == 0

    @property
    def seconds(self) -> float:
        return sum(case.time for case in self.cases)


def parse_case(element: ET.Element) -> Case:
    outcome, message = "passed", ""
    for tag in ("failure", "error", "skipped"):
        child = element.find(tag)
        if child is not None:
            outcome = {"failure": "failed", "error": "error", "skipped": "skipped"}[tag]
            message = "\n".join(part for part in (child.get("message"), child.text) if part).strip()
            break
    try:
        seconds = float(element.get("time") or 0)
    except ValueError:
        seconds = 0.0
    return Case(
        name=element.get("name", "?"),
        classname=element.get("classname", ""),
        time=seconds,
        outcome=outcome,
        message=message,
    )


def load_suite(name: str, folder: Path) -> Suite:
    suite = Suite(name=name)
    for path in sorted(folder.rglob("*.xml")) if folder.is_dir() else []:
        try:
            root = ET.parse(path).getroot()
        except ET.ParseError:
            continue
        if root.tag not in ("testsuite", "testsuites"):
            continue
        suite.files += 1
        suite.cases.extend(parse_case(element) for element in root.iter("testcase"))
    return suite


def screenshot_key(case: Case) -> str:
    """The file name conftest.py gives a failure screenshot, built from the pytest node id."""
    module = case.classname.replace(".", "/")
    node = f"{module}.py::{case.name}"
    return re.sub(r"[^A-Za-z0-9_.-]+", "_", node)


def attach_screenshots(suites: list[Suite], screenshots: Path | None, out: Path) -> None:
    if not screenshots or not screenshots.is_dir():
        return
    target = out / "screenshots"
    available = {path.stem: path for path in screenshots.glob("*.png")}
    for suite in suites:
        for case in suite.cases:
            if case.outcome not in ("failed", "error"):
                continue
            key = screenshot_key(case)
            match = available.get(key) or next((p for stem, p in available.items() if stem.endswith(key)), None)
            if match:
                target.mkdir(parents=True, exist_ok=True)
                shutil.copy2(match, target / match.name)
                case.screenshot = f"screenshots/{match.name}"


STYLE = """
body{font:15px/1.5 system-ui,-apple-system,Segoe UI,Roboto,sans-serif;margin:0;background:#f6f7f9;color:#1d2330}
main{max-width:960px;margin:0 auto;padding:24px 16px 48px}
h1{font-size:24px;margin:0 0 4px}h2{font-size:18px;margin:32px 0 8px}
.banner{border-radius:12px;padding:18px 20px;color:#fff;margin:16px 0}
.pass{background:#1f8a4c}.fail{background:#c2362f}
table{border-collapse:collapse;width:100%;background:#fff;border-radius:10px;overflow:hidden}
th,td{text-align:left;padding:8px 12px;border-bottom:1px solid #e6e8ec;vertical-align:top}
th{background:#eef0f3;font-weight:600}
.ok{color:#1f8a4c;font-weight:600}.bad{color:#c2362f;font-weight:600}.muted{color:#6b7280}
pre{white-space:pre-wrap;background:#fff4f3;border:1px solid #f3c9c6;border-radius:8px;padding:10px;font-size:13px}
details{background:#fff;border-radius:10px;padding:8px 12px;margin-top:8px}
img{max-width:280px;border:1px solid #ddd;border-radius:8px;margin-top:6px}
"""


def render_html(suites: list[Suite], meta: dict[str, str], title: str, passed: bool) -> str:
    e = html.escape
    total = sum(len(s.cases) for s in suites)
    failed = sum(s.count("failed") + s.count("error") for s in suites)
    missing = [s.name for s in suites if s.missing]
    if passed:
        headline = f"All {total} checks passed"
    else:
        parts = [f"{failed} of {total} checks failed"] if failed else []
        parts += [f"{name} did not run" for name in missing]
        headline = "; ".join(parts) or "Regression failed"
    rows = []
    for s in suites:
        status = (
            "<span class=bad>Did not run</span>"
            if s.missing
            else ("<span class=ok>Passed</span>" if s.passed else "<span class=bad>Failed</span>")
        )
        rows.append(
            f"<tr><td>{e(s.name)}</td><td>{status}</td><td>{len(s.cases)}</td>"
            f"<td>{s.count('failed') + s.count('error')}</td><td>{s.count('skipped')}</td>"
            f"<td>{s.seconds:.0f}s</td></tr>",
        )
    meta_rows = "".join(f"<tr><th>{e(k)}</th><td>{e(v)}</td></tr>" for k, v in meta.items())
    sections = []
    for s in suites:
        bad = [c for c in s.cases if c.outcome in ("failed", "error")]
        good = [c for c in s.cases if c.outcome in ("passed", "skipped")]
        body = [f"<h2>{e(s.name)}</h2>"]
        if s.missing:
            body.append("<p class=bad>No results: this suite did not run. Check the workflow log.</p>")
        for c in bad:
            shot = (
                f'<br><a href="{e(c.screenshot)}"><img src="{e(c.screenshot)}" alt="Screen at failure"></a>'
                if c.screenshot
                else ""
            )
            body.append(
                f"<p><span class=bad>✗</span> <b>{e(c.name)}</b> <span class=muted>{e(c.classname)}</span></p>"
                f"<pre>{e(c.message[:4000])}</pre>{shot}",
            )
        if good:
            items = "".join(
                f"<tr><td>{'↷' if c.outcome == 'skipped' else '<span class=ok>✓</span>'}</td>"
                f"<td>{e(c.name)}</td><td class=muted>{e(c.classname)}</td><td>{c.time:.1f}s</td></tr>"
                for c in good
            )
            body.append(f"<details><summary>{len(good)} passed or skipped</summary><table>{items}</table></details>")
        sections.append("".join(body))
    return f"""<!DOCTYPE html>
<html lang="en"><head><meta charset="utf-8"><meta name="viewport" content="width=device-width,initial-scale=1">
<title>{e(title)}</title><style>{STYLE}</style></head>
<body><main>
<h1>{e(title)}</h1>
<div class="banner {"pass" if passed else "fail"}"><b>{"PASSED" if passed else "FAILED"}</b> · {e(headline)}</div>
<table>{meta_rows}</table>
<h2>Suites</h2>
<table><tr><th>Suite</th><th>Result</th><th>Tests</th><th>Failed</th><th>Skipped</th><th>Time</th></tr>{"".join(rows)}</table>
{"".join(sections)}
</main></body></html>
"""


def render_markdown(suites: list[Suite], passed: bool, report_url: str | None) -> str:
    lines = [f"### Regression {'passed ✅' if passed else 'failed ❌'}", ""]
    lines += ["| Suite | Result | Tests | Failed |", "| --- | --- | --- | --- |"]
    for s in suites:
        result = "did not run" if s.missing else ("passed" if s.passed else "failed")
        lines.append(f"| {s.name} | {result} | {len(s.cases)} | {s.count('failed') + s.count('error')} |")
    failures = [(s.name, c.name) for s in suites for c in s.cases if c.outcome in ("failed", "error")]
    if failures:
        lines += ["", "Failed checks:"]
        lines += [f"- {suite}: `{name}`" for suite, name in failures[:20]]
        if len(failures) > 20:
            lines.append(f"- and {len(failures) - 20} more")
    if report_url:
        lines += ["", f"Full report: {report_url}"]
    return "\n".join(lines) + "\n"


def parse_pairs(values: list[str], flag: str) -> dict[str, str]:
    pairs = {}
    for value in values:
        if "=" not in value:
            sys.exit(f"{flag} expects NAME=VALUE, got {value!r}")
        key, _, rest = value.partition("=")
        pairs[key.strip()] = rest.strip()
    return pairs


def main(argv: list[str] | None = None) -> int:
    parser = argparse.ArgumentParser(description="Build the regression report site from JUnit XML.")
    parser.add_argument("--suite", action="append", default=[], help="NAME=DIR with JUnit XML files")
    parser.add_argument("--meta", action="append", default=[], help="NAME=VALUE shown at the top")
    parser.add_argument("--screenshots", type=Path, help="folder of failure screenshots from conftest.py")
    parser.add_argument("--out", type=Path, required=True)
    parser.add_argument("--title", default="Picmorrow regression report")
    parser.add_argument("--report-url", help="where the site will be published, for summary.md")
    parser.add_argument("--fail-on-failure", action="store_true")
    args = parser.parse_args(argv)

    suites = [load_suite(name, Path(folder)) for name, folder in parse_pairs(args.suite, "--suite").items()]
    if not suites:
        parser.error("give at least one --suite")
    meta = {"Generated": datetime.now(UTC).strftime("%Y-%m-%d %H:%M UTC"), **parse_pairs(args.meta, "--meta")}
    passed = all(s.passed for s in suites)

    args.out.mkdir(parents=True, exist_ok=True)
    attach_screenshots(suites, args.screenshots, args.out)
    (args.out / "index.html").write_text(render_html(suites, meta, args.title, passed), encoding="utf-8")
    (args.out / ".nojekyll").write_text("", encoding="utf-8")
    summary = {
        "passed": passed,
        "meta": meta,
        "suites": [
            {
                "name": s.name,
                "ran": not s.missing,
                "passed": s.passed,
                "tests": len(s.cases),
                "failed": s.count("failed") + s.count("error"),
                "skipped": s.count("skipped"),
                "failures": [asdict(c) for c in s.cases if c.outcome in ("failed", "error")],
            }
            for s in suites
        ],
    }
    (args.out / "summary.json").write_text(json.dumps(summary, indent=2), encoding="utf-8")
    (args.out / "summary.md").write_text(render_markdown(suites, passed, args.report_url), encoding="utf-8")
    print(render_markdown(suites, passed, args.report_url))
    return 1 if args.fail_on_failure and not passed else 0


if __name__ == "__main__":
    sys.exit(main())
