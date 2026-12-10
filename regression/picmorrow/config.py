"""Settings for a regression run, read from the environment so CI and a laptop can differ."""

from __future__ import annotations

import os
from dataclasses import dataclass
from pathlib import Path

REGRESSION_ROOT = Path(__file__).resolve().parents[1]
REPO_ROOT = REGRESSION_ROOT.parent


@dataclass(frozen=True)
class Settings:
    app_id: str
    activity: str
    apk_path: Path
    appium_url: str
    device_serial: str | None
    report_dir: Path
    wait_seconds: float
    reading_wait_seconds: float

    @property
    def component(self) -> str:
        return f"{self.app_id}/{self.activity}"


def load_settings() -> Settings:
    return Settings(
        app_id=os.environ.get("PICMORROW_APP_ID", "com.picmorrow.debug"),
        activity=os.environ.get("PICMORROW_ACTIVITY", "com.picmorrow.MainActivity"),
        apk_path=Path(
            os.environ.get(
                "PICMORROW_APK",
                REPO_ROOT / "androidApp/build/outputs/apk/debug/androidApp-debug.apk",
            ),
        ),
        appium_url=os.environ.get("APPIUM_URL", "http://127.0.0.1:4723"),
        device_serial=os.environ.get("ANDROID_SERIAL") or None,
        report_dir=Path(os.environ.get("REGRESSION_REPORT_DIR", REGRESSION_ROOT / "reports")),
        wait_seconds=float(os.environ.get("REGRESSION_WAIT_SECONDS", "15")),
        reading_wait_seconds=float(os.environ.get("REGRESSION_READING_WAIT_SECONDS", "30")),
    )
