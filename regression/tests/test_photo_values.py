"""Fixed test photos go through on-device text reading, and every value the app fills in is checked.

Each case in fixtures/cases.yaml names a photo and the title, notes, category, parking spot and
deadline reminder that Picmorrow must produce for it. The same photos are used on every release,
so a change that alters what the app reads shows up as a failed value here.
"""

from __future__ import annotations

import pytest

from picmorrow.adb import Device
from picmorrow.config import Settings
from picmorrow.expectations import PhotoCase, expected_reminder, load_cases, normalise_spaces, reminder_label

pytestmark = pytest.mark.values
CASES = load_cases()


@pytest.mark.parametrize("case", CASES, ids=[case.id for case in CASES])
def test_values_read_from_photo(case: PhotoCase, open_photo, device: Device, settings: Settings) -> None:
    form = open_photo(case.photo)
    assert form.wait_for_reading(settings.reading_wait_seconds), f"No text was read from {case.photo.name}"
    now = device.now()

    # Collect every mismatch so one run shows all the values that changed, not just the first.
    problems: list[str] = []

    def check(name: str, actual, expected) -> None:
        if actual != expected:
            problems.append(f"{name}: expected {expected!r}, got {actual!r}")

    check("title", form.wait_for_title(case.title, settings.wait_seconds), case.title)
    check("notes", form.notes(), case.notes)
    check("category", form.selected_category(), case.category)
    check("parking spot", form.parking_spot(), case.parking_spot)

    expected_at = expected_reminder(case.deadline, case.category, now) if case.deadline else None
    suggestion = form.deadline_suggestion()
    if expected_at is None:
        check("deadline reminder", suggestion, None)
    else:
        label = reminder_label(expected_at, device.uses_24_hour_clock())
        check("deadline reminder", suggestion, (f"Remind me {label}", f"From the photo: {case.deadline['source']}"))

    assert not problems, f"{case.photo.name}:\n  " + "\n  ".join(problems)

    if case.save_with_deadline_reminder and expected_at is not None:
        form.accept_deadline_suggestion()
    home = form.save()
    assert home.has_task(case.title), f"The saved task {case.title!r} should be listed on Home"
    if case.parking_spot:
        assert home.shows_text(case.parking_spot), f"Home card should show the parking badge {case.parking_spot!r}"
    if case.save_with_deadline_reminder and expected_at is not None:
        expected_label = normalise_spaces(reminder_label(expected_at, device.uses_24_hour_clock()))
        assert home.shows_text(expected_label), f"Home card should show the reminder {expected_label!r}"

    details = home.open_task(case.title)
    assert details.shows(case.category), f"Task details should show the category {case.category!r}"
    assert details.shows(case.notes), f"Task details should show the notes {case.notes!r}"
