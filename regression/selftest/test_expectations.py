"""Checks the suite's own helpers without a device, so CI can catch a broken suite early.

Run with: pytest selftest
"""

from __future__ import annotations

from datetime import datetime
from zoneinfo import ZoneInfo

from picmorrow.adb import encode_route_argument
from picmorrow.expectations import (
    CATEGORIES,
    deadline_date,
    expected_reminder,
    load_cases,
    normalise_spaces,
    reminder_label,
)

ZONE = ZoneInfo("Asia/Kolkata")


def at(*parts: int) -> datetime:
    return datetime(*parts, tzinfo=ZONE)


def test_route_argument_is_encoded_like_the_app() -> None:
    assert encode_route_argument("/data/user/0/a b.jpg") == "%2Fdata%2Fuser%2F0%2Fa%20b.jpg"
    assert encode_route_argument("photo-1_x.~jpg") == "photo-1_x.~jpg"
    assert encode_route_argument("é") == "%C3%A9"


def test_every_case_has_a_photo_and_known_category() -> None:
    cases = load_cases()
    assert len({case.id for case in cases}) == len(cases)
    for case in cases:
        assert case.photo.is_file(), f"missing photo {case.photo}"
        assert case.category in CATEGORIES
        assert case.title


def test_date_without_year_is_the_next_time_it_comes_round() -> None:
    assert deadline_date(15, 3, at(2026, 12, 10).date()).year == 2027
    assert deadline_date(15, 12, at(2026, 12, 10).date()).year == 2026
    assert deadline_date(10, 12, at(2026, 12, 10).date()).year == 2026


def test_date_only_reminder_is_morning_then_evening() -> None:
    deadline = {"day": 15, "month": 3, "time": None}
    assert expected_reminder(deadline, "Collect", at(2026, 12, 10, 10, 0)) == at(2027, 3, 15, 9, 0)
    assert expected_reminder(deadline, "Collect", at(2027, 3, 15, 10, 0)) == at(2027, 3, 15, 19, 0)
    assert expected_reminder(deadline, "Collect", at(2027, 3, 15, 20, 0)) is None


def test_things_to_buy_are_reminded_the_evening_before() -> None:
    deadline = {"day": 15, "month": 3, "time": None}
    assert expected_reminder(deadline, "Buy", at(2026, 12, 10, 10, 0)) == at(2027, 3, 14, 19, 0)


def test_timed_deadline_leads_by_category() -> None:
    deadline = {"day": 15, "month": 3, "time": "14:30"}
    assert expected_reminder(deadline, "Parking", at(2027, 3, 15, 8, 0)) == at(2027, 3, 15, 14, 15)
    assert expected_reminder(deadline, "Collect", at(2027, 3, 15, 8, 0)) == at(2027, 3, 15, 13, 30)
    assert expected_reminder(deadline, "Collect", at(2027, 3, 15, 14, 0)) == at(2027, 3, 15, 14, 25)


def test_reminder_label_matches_the_app_format() -> None:
    assert reminder_label(at(2027, 3, 15, 9, 0), use_24_hour=False) == "Mar 15, 9:00 AM"
    assert reminder_label(at(2027, 3, 15, 19, 5), use_24_hour=True) == "Mar 15, 19:05"
    assert normalise_spaces("Mar 15, 9:00 AM") == "Mar 15, 9:00 AM"
