"""The fixed photo cases and the values the app should show for them on a given day.

Deadline reminders depend on today's date, so the expected reminder is worked out from the device
clock with the same rules as FindDeadlineUseCase and PhotoDeadline.reminderAtMillis in the app.
"""

from __future__ import annotations

from dataclasses import dataclass
from datetime import date, datetime, time, timedelta
from pathlib import Path

import yaml

from picmorrow.config import REGRESSION_ROOT

FIXTURES = REGRESSION_ROOT / "fixtures"
PHOTOS = FIXTURES / "photos"
CATEGORIES = ("Parking", "Buy", "Collect", "Remember")
END_OF_DAY = time(23, 59)
MORNING_HOUR = 9
EVENING_HOUR = 19
PARKING_LEAD = timedelta(minutes=15)
DEFAULT_LEAD = timedelta(hours=1)
LAST_CHANCE = timedelta(minutes=5)


@dataclass(frozen=True)
class PhotoCase:
    id: str
    photo: Path
    title: str
    notes: str
    category: str
    parking_spot: str | None
    deadline: dict | None
    save_with_deadline_reminder: bool


def load_cases(path: Path = FIXTURES / "cases.yaml") -> list[PhotoCase]:
    cases = []
    for raw in yaml.safe_load(path.read_text(encoding="utf-8")):
        expected = raw["expected"]
        if expected["category"] not in CATEGORIES:
            raise ValueError(f"{raw['id']}: unknown category {expected['category']!r}")
        cases.append(
            PhotoCase(
                id=raw["id"],
                photo=PHOTOS / raw["photo"],
                title=expected["title"],
                notes=expected["notes"],
                category=expected["category"],
                parking_spot=expected.get("parking_spot"),
                deadline=expected.get("deadline"),
                save_with_deadline_reminder=bool(expected.get("save_with_deadline_reminder", False)),
            ),
        )
    return cases


def deadline_date(day: int, month: int, today: date) -> date:
    """A day and month with no year: the next time that day comes round, today included."""
    this_year = date(today.year, month, day)
    return this_year if this_year >= today else date(today.year + 1, month, day)


def expected_reminder(deadline: dict, category: str, now: datetime) -> datetime | None:
    """When the app should suggest a reminder for [deadline], or None when it should suggest none."""
    zone = now.tzinfo
    on = deadline_date(int(deadline["day"]), int(deadline["month"]), now.date())
    if deadline.get("time"):
        hour, minute = (int(part) for part in str(deadline["time"]).split(":"))
        at = datetime.combine(on, time(hour, minute), tzinfo=zone)
        lead = PARKING_LEAD if category == "Parking" else DEFAULT_LEAD
        for candidate in (at - lead, at - LAST_CHANCE):
            if candidate > now:
                return candidate
        return None
    if datetime.combine(on, END_OF_DAY, tzinfo=zone) <= now:
        return None
    candidates = [(on, MORNING_HOUR), (on, EVENING_HOUR)]
    if category == "Buy":
        candidates.insert(0, (on - timedelta(days=1), EVENING_HOUR))
    for day, hour in candidates:
        at = datetime.combine(day, time(hour, 0), tzinfo=zone)
        if at > now:
            return at
    return None


def reminder_label(at: datetime, use_24_hour: bool) -> str:
    """How the app writes a reminder time: "Mar 15, 9:00 AM" (MonthDay plus the device time format)."""
    clock = at.strftime("%H:%M") if use_24_hour else f"{at.hour % 12 or 12}:{at.minute:02d} {at.strftime('%p')}"
    return f"{at.strftime('%b')} {at.day}, {clock}"


def normalise_spaces(text: str) -> str:
    """Android writes "9:00 AM" with a narrow no-break space; compare text with plain spaces."""
    return " ".join(text.replace(" ", " ").replace(" ", " ").split())
