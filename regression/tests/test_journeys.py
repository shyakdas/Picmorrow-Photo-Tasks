"""End-to-end journeys a user takes, checked value by value on a real app build."""

from __future__ import annotations

import re

import pytest

from picmorrow.pages import HomePage

pytestmark = pytest.mark.journey
TIME_ON_SCREEN = re.compile(r"\d{1,2}:\d{2}")


def test_first_launch_leads_to_an_empty_home(home: HomePage) -> None:
    assert home.is_visible(HomePage.TITLE), "Home should be titled Active"
    assert home.is_empty(), "A new user's Home should show the empty state"
    assert home.has_take_photo(), "The empty state should offer Take photo"


def test_photo_from_the_camera_becomes_a_task(home: HomePage) -> None:
    form = home.open_camera().capture("Buy")
    form.wait_for_reading(seconds=30)
    assert form.selected_category() == "Buy", "The category picked on the camera should stay picked"
    form.type_title("Buy oat milk")
    assert form.title() == "Buy oat milk"

    home = form.save()
    assert home.has_task("Buy oat milk"), "The saved task should be listed on Home"
    assert not home.is_empty(), "Home should no longer show the empty state"


def test_reminder_is_kept_after_saving(home: HomePage) -> None:
    form = home.open_camera().capture("Buy")
    form.wait_for_reading(seconds=30)
    form.type_title("Collect parcel")
    picked = form.set_reminder_in_one_hour()
    assert TIME_ON_SCREEN.search(picked), f"The form should show the reminder time, got {picked!r}"

    # The task's Home card shows its reminder ("Dec 10, 10:41 PM", like the form); Task details does not.
    home = form.save()
    assert home.has_task("Collect parcel"), "The saved task should be listed on Home"
    assert home.shows_text(picked), f"The Home card should show the reminder {picked!r}"


def test_done_task_moves_to_completed(home: HomePage) -> None:
    form = home.open_camera().capture("Buy")
    form.wait_for_reading(seconds=30)
    form.type_title("Return library book")
    home = form.save()

    home = home.open_task("Return library book").mark_done_and_review_later()
    assert not home.has_task("Return library book", seconds=3), "A done task should leave the Active list"

    completed = home.open_completed()
    assert completed.has_task("Return library book"), "A done task should be listed under Completed"
    assert completed.shows_completed_date(), "Completed tasks should show when they were completed"
