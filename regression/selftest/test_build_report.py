"""The report builder turns JUnit XML into a page and fails the run on failures or missing suites."""

from __future__ import annotations

import json
import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parents[1] / "tools"))

import build_report  # noqa: E402

PASSING = """<testsuite name="a" tests="2"><testcase classname="tests.test_a" name="test_one" time="1.5"/>
<testcase classname="tests.test_a" name="test_two" time="0.5"><skipped message="later"/></testcase></testsuite>"""
FAILING = """<testsuites><testsuite name="b"><testcase classname="tests.test_photo_values"
name="test_values_read_from_photo[parking_sign]" time="9"><failure message="title: expected 'x', got 'y'">
trace &lt;here&gt;</failure></testcase></testsuite></testsuites>"""


def write(folder: Path, name: str, text: str) -> Path:
    folder.mkdir(parents=True, exist_ok=True)
    (folder / name).write_text(text, encoding="utf-8")
    return folder


def test_all_passing_suites_pass(tmp_path: Path) -> None:
    unit = write(tmp_path / "unit", "TEST-a.xml", PASSING)
    out = tmp_path / "site"
    code = build_report.main(["--suite", f"Unit tests={unit}", "--out", str(out), "--fail-on-failure"])
    summary = json.loads((out / "summary.json").read_text())
    assert code == 0
    assert summary["passed"] is True
    assert summary["suites"][0]["tests"] == 2
    assert summary["suites"][0]["skipped"] == 1
    assert "PASSED" in (out / "index.html").read_text()


def test_failure_and_missing_suite_fail_the_run(tmp_path: Path) -> None:
    appium = write(tmp_path / "appium", "junit.xml", FAILING)
    shots = tmp_path / "appium" / "screenshots"
    shots.mkdir()
    (shots / "tests_test_photo_values.py_test_values_read_from_photo_parking_sign_.png").write_bytes(b"png")
    out = tmp_path / "site"
    code = build_report.main(
        [
            "--suite", f"Appium regression={appium}",
            "--suite", f"Maestro journeys={tmp_path / 'nothing'}",
            "--screenshots", str(shots),
            "--meta", "Commit=abc1234",
            "--out", str(out),
            "--fail-on-failure",
        ],
    )  # fmt: skip
    page = (out / "index.html").read_text()
    summary = json.loads((out / "summary.json").read_text())
    assert code == 1
    assert summary["passed"] is False
    assert summary["suites"][1]["ran"] is False
    assert "Maestro journeys did not run" in page
    assert "trace &lt;here&gt;" in page, "messages must be escaped"
    assert "screenshots/tests_test_photo_values.py_test_values_read_from_photo_parking_sign_.png" in page
    assert "abc1234" in page
