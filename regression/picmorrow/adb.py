"""Thin adb helpers: reset the app, grant permissions, put a test photo in app storage, open a route."""

from __future__ import annotations

import shlex
import subprocess
from datetime import datetime
from pathlib import Path
from zoneinfo import ZoneInfo

from picmorrow.config import Settings

# MainActivity opens this route on top of the start screen (see core/common/StartDestination.kt).
START_DESTINATION_EXTRA = "com.picmorrow.extra.START_DESTINATION"
RUNTIME_PERMISSIONS = ("android.permission.CAMERA", "android.permission.POST_NOTIFICATIONS")
UNRESERVED = "-_.~"


def encode_route_argument(value: str) -> str:
    """Percent-encodes like navigation/RouteEncoding.kt, so the app decodes the same path."""
    out = []
    for byte in value.encode("utf-8"):
        char = chr(byte)
        if byte < 0x80 and (char.isalnum() or char in UNRESERVED):
            out.append(char)
        else:
            out.append(f"%{byte:02X}")
    return "".join(out)


class Device:
    def __init__(self, settings: Settings) -> None:
        self.settings = settings

    def _adb(self, *args: str, stdin: bytes | None = None, check: bool = True) -> str:
        command = ["adb"]
        if self.settings.device_serial:
            command += ["-s", self.settings.device_serial]
        result = subprocess.run(
            [*command, *args],
            input=stdin,
            capture_output=True,
            check=False,
            timeout=120,
        )
        if check and result.returncode != 0:
            raise RuntimeError(f"adb {' '.join(args)} failed: {result.stderr.decode(errors='replace')}")
        return result.stdout.decode(errors="replace").strip()

    def shell(self, command: str, check: bool = True) -> str:
        return self._adb("shell", command, check=check)

    # App state

    def reset_app(self) -> None:
        """Stops the app and clears its data, like a fresh install, with camera and notifications allowed."""
        app_id = self.settings.app_id
        self.shell(f"am force-stop {app_id}")
        self.shell(f"pm clear {app_id}")
        for permission in RUNTIME_PERMISSIONS:
            # POST_NOTIFICATIONS only exists on API 33+; a missing permission is not an error here.
            self.shell(f"pm grant {app_id} {permission}", check=False)

    def launch(self, route: str | None = None) -> None:
        # No -W: on a software-rendered emulator the first start after a reset can keep "am start -W"
        # waiting past the adb timeout even though the app opens. The page objects wait for the screen.
        command = f"am start -n {self.settings.component}"
        if route:
            command += f" --es {START_DESTINATION_EXTRA} {shlex.quote(route)}"
        self.shell(command)

    def put_photo(self, photo: Path) -> str:
        """Copies [photo] into the app's private photos folder and returns its absolute path there."""
        app_id = self.settings.app_id
        name = f"regression-{photo.name}"
        self.shell(f"run-as {app_id} mkdir -p files/photos")
        # exec-in streams the bytes unchanged; run-as works because the debug build is debuggable.
        self._adb("exec-in", f"run-as {app_id} sh -c 'cat > files/photos/{name}'", stdin=photo.read_bytes())
        return f"/data/user/0/{app_id}/files/photos/{name}"

    def open_new_task(self, photo_path: str, category: str | None = None) -> None:
        """Opens the New Photo-Task form for a photo, as the camera does after a capture."""
        route = f"new-photo-task?photoPath={encode_route_argument(photo_path)}"
        if category:
            route += f"&category={encode_route_argument(category)}"
        self.launch(route)

    # Device clock

    def now(self) -> datetime:
        """The device's current time in its own time zone, which is what the app reads deadlines in."""
        epoch = int(self.shell("date +%s"))
        zone_name = self.shell("getprop persist.sys.timezone", check=False) or "UTC"
        try:
            zone = ZoneInfo(zone_name)
        except (KeyError, ValueError):
            zone = ZoneInfo("UTC")
        return datetime.fromtimestamp(epoch, tz=zone)

    def uses_24_hour_clock(self) -> bool:
        return self.shell("settings get system time_12_24", check=False) == "24"
