"""pytest fixtures: one Appium session for the run, a fresh app for every test, a screenshot on failure."""

from __future__ import annotations

import re
import sys
import xml.etree.ElementTree as ET
from pathlib import Path

import pytest

sys.path.insert(0, str(Path(__file__).resolve().parent))

from appium import webdriver  # noqa: E402
from appium.options.android import UiAutomator2Options  # noqa: E402

from picmorrow.adb import Device  # noqa: E402
from picmorrow.config import Settings, load_settings  # noqa: E402
from picmorrow.pages import HomePage, NewTaskPage, WelcomePage  # noqa: E402


@pytest.fixture(scope="session")
def settings() -> Settings:
    return load_settings()


@pytest.fixture(scope="session")
def device(settings: Settings) -> Device:
    return Device(settings)


@pytest.fixture(scope="session")
def driver(settings: Settings):
    if not settings.apk_path.is_file():
        pytest.exit(f"Debug APK not found at {settings.apk_path}; build it with ./gradlew :androidApp:assembleDebug")
    options = UiAutomator2Options()
    options.app = str(settings.apk_path)
    options.app_package = settings.app_id
    options.app_activity = settings.activity
    options.no_reset = True
    options.auto_grant_permissions = True
    options.new_command_timeout = 300
    options.set_capability("appium:autoLaunch", False)
    if settings.device_serial:
        options.udid = settings.device_serial
    session = webdriver.Remote(settings.appium_url, options=options)
    # Read fields that are scrolled below the fold (notes, parking badge, deadline suggestion) too.
    session.update_settings({"allowInvisibleElements": True})
    yield session
    session.quit()


@pytest.fixture
def fresh_app(driver, device: Device):
    """The app as on first launch: data cleared, camera and notifications allowed, then started."""
    device.reset_app()
    device.launch()
    return driver


@pytest.fixture
def home(fresh_app, settings: Settings) -> HomePage:
    """Home with no tasks, reached the way a new user gets there: through the welcome story."""
    return WelcomePage(fresh_app, settings.wait_seconds).skip().wait_until_shown()


@pytest.fixture
def open_photo(driver, device: Device, settings: Settings):
    """Opens the New Photo-Task form for one of the fixed test photos, on a freshly reset app."""

    def _open(photo: Path, category: str | None = None) -> NewTaskPage:
        device.reset_app()
        photo_path = device.put_photo(photo)
        device.open_new_task(photo_path, category)
        # The first launch after a reset is slow on a software-rendered emulator.
        return NewTaskPage(driver, settings.wait_seconds).wait_until_shown(seconds=45)

    return _open


@pytest.hookimpl(hookwrapper=True)
def pytest_runtest_makereport(item, call):
    outcome = yield
    report = outcome.get_result()
    if report.when != "call" or not report.failed:
        return
    driver = item.funcargs.get("driver")
    if driver is None:
        return
    settings = load_settings()
    folder = settings.report_dir / "screenshots"
    folder.mkdir(parents=True, exist_ok=True)
    name = re.sub(r"[^A-Za-z0-9_.-]+", "_", item.nodeid)
    try:
        driver.get_screenshot_as_file(str(folder / f"{name}.png"))
        source = driver.page_source
        (folder / f"{name}.xml").write_text(source, encoding="utf-8")
        # Also in the log, so a failure can be read from the job output without the artifact.
        report.sections.append(("Screen at failure", describe_screen(source)))
    except Exception as error:  # noqa: BLE001 - a missing screenshot must not hide the real failure
        print(f"Could not save failure screenshot: {error}")


SCREEN_FLAGS = ("clickable", "checkable", "checked", "selected", "scrollable", "focused")


def describe_screen(source: str) -> str:
    """One line per element that has words or a state, from the UiAutomator2 page source."""
    lines = []
    for node in ET.fromstring(source.encode("utf-8")).iter():
        words = node.get("text") or ""
        description = node.get("content-desc") or ""
        flags = [flag for flag in SCREEN_FLAGS if node.get(flag) == "true"]
        if not (words or description or flags):
            continue
        kind = (node.get("class") or node.tag).rsplit(".", 1)[-1]
        parts = [kind]
        if words:
            parts.append(f"text={words!r}")
        if description:
            parts.append(f"desc={description!r}")
        parts.extend(flags)
        parts.append(node.get("bounds") or "")
        lines.append(" ".join(parts))
    return "\n".join(lines)
