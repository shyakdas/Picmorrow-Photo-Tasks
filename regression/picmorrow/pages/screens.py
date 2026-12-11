"""One page object per Picmorrow screen, named after what the user sees."""

from __future__ import annotations

import time

from picmorrow.expectations import CATEGORIES, normalise_spaces
from picmorrow.pages.base_page import (
    ANY_TEXT,
    BasePage,
    description_is,
    label,
    literal,
    text_is,
    text_starts_with,
    xpath,
)


class WelcomePage(BasePage):
    STORY = text_is("Point. Snap. Done.")
    EXPLORE_FIRST = label("Explore first")
    MAX_SWIPES = 8
    FIRST_LAUNCH_SECONDS = 45  # the first launch after a reset is slow on a software-rendered emulator

    def skip(self) -> HomePage:
        """Swipes through the welcome story, picks "Explore first" and closes the one-time AI sheet."""
        self.find(self.STORY, seconds=self.FIRST_LAUNCH_SECONDS)
        for _ in range(self.MAX_SWIPES):
            if self.is_on_screen(self.EXPLORE_FIRST):
                break
            self.swipe_up()
        self.tap(self.EXPLORE_FIRST)
        home = HomePage(self.driver, self.wait_seconds)
        home.dismiss_ai_intro()
        return home


class HomePage(BasePage):
    TITLE = text_is("Active")
    EMPTY_TITLE = text_is("Your next reminder can be a photo")
    TAKE_PHOTO = label("Take photo")
    CAMERA = label("Camera")
    COMPLETED_TAB = label("Completed")
    GOT_IT = label("Got it")

    def wait_until_shown(self) -> HomePage:
        self.find(self.TITLE)
        return self

    def dismiss_ai_intro(self) -> None:
        self.tap_if_present(self.GOT_IT)

    def is_empty(self) -> bool:
        return self.is_visible(self.EMPTY_TITLE)

    def has_take_photo(self) -> bool:
        return self.is_visible(self.TAKE_PHOTO)

    def has_task(self, title: str, seconds: float | None = None) -> bool:
        try:
            self.find(text_is(title), seconds)
            return True
        except AssertionError:
            return False

    def shows_text(self, text: str) -> bool:
        wanted = normalise_spaces(text)
        return any(normalise_spaces(self.label_of(e)) == wanted for e in self.find_all(ANY_TEXT))

    def open_camera(self) -> CameraPage:
        """An empty Home shows "Take photo" and hides the camera button; with tasks it is the other way."""
        self.tap(self.TAKE_PHOTO if self.is_visible(self.TAKE_PHOTO) else self.CAMERA)
        return CameraPage(self.driver, self.wait_seconds).wait_until_shown()

    def open_task(self, title: str) -> TaskDetailsPage:
        self.tap(text_is(title))
        return TaskDetailsPage(self.driver, self.wait_seconds).wait_until_shown()

    def open_completed(self) -> CompletedPage:
        self.tap(self.COMPLETED_TAB)
        return CompletedPage(self.driver, self.wait_seconds)


class CameraPage(BasePage):
    CAPTURE = label("Capture photo")
    SETTLE_SECONDS = 8  # CameraX rebinds the preview a few times right after the screen opens
    CAPTURE_TRIES = 3
    FORM_SECONDS = 30

    def wait_until_shown(self) -> CameraPage:
        self.find(self.CAPTURE, seconds=self.wait_seconds * 2)
        return self

    def capture(self, category: str) -> NewTaskPage:
        """Picks [category] and takes the photo. The emulator camera can ignore a tap while it starts
        streaming, so the shutter is tapped again until the New Photo-Task form opens."""
        self.tap(label(category))
        time.sleep(self.SETTLE_SECONDS)
        form = NewTaskPage(self.driver, self.wait_seconds)
        for attempt in range(1, self.CAPTURE_TRIES + 1):
            if self.is_visible(self.CAPTURE):
                self.tap(self.CAPTURE)
            try:
                return form.wait_until_shown(seconds=self.FORM_SECONDS)
            except AssertionError:
                if attempt == self.CAPTURE_TRIES:
                    raise
        return form


class NewTaskPage(BasePage):
    HEADER = text_is("New Photo-Task")
    # The reading pill puts a sparkle in front of its words ("✨ Filled in from your photo"), so these
    # match on the words alone. A result stays on screen for about 3.5 seconds before it fades out.
    READING_WORDS = "Reading your photo"
    FOUND_WORDS = "Filled in from your photo"
    NONE_WORDS = "No text to read"
    READING_PILL = xpath(
        f"//*[contains(@text, {literal(READING_WORDS)}) or contains(@text, {literal(FOUND_WORDS)})"
        f" or contains(@text, {literal(NONE_WORDS)})]"
    )
    TITLE_FIELD = xpath('//*[@text="TITLE"]/following::android.widget.EditText[1]')
    NOTES_FIELD = xpath('//*[starts-with(@text, "NOTES")]/following::android.widget.EditText[1]')
    SET_REMINDER = label("Set a reminder")
    REMOVE_SPOT = description_is("Remove parking spot")
    DEADLINE_REMIND = text_starts_with("Remind me ")
    DEADLINE_SOURCE = text_starts_with("From the photo: ")
    SAVE = label("Save task")
    # The chip itself has no text; its label is a child text view.
    PICKED = xpath(
        '//*[@selected="true" or (@checkable="true" and @checked="true")]'
        "/descendant-or-self::*[string-length(@text) > 0]"
    )
    REMINDER_TIME = r".*, \d{1,2}:\d{2}.*"
    REMINDER_ROW_SET = xpath('//*[contains(@text, ", ") and contains(@text, ":")]')
    TITLE_TYPING_SECONDS = 5

    def wait_until_shown(self, seconds: float | None = None) -> NewTaskPage:
        self.find(self.HEADER, seconds=seconds or self.wait_seconds * 2)
        return self

    def wait_for_reading(self, seconds: float) -> bool:
        """Waits for on-device text reading to finish; True when it found text on the photo.

        Reads the status pill once per poll. If the result faded before a poll caught it, a title that
        the reading filled in still shows that text was found.
        """
        deadline = time.monotonic() + seconds
        saw_reading = False
        while time.monotonic() < deadline:
            pills = self.find_all(self.READING_PILL)
            words = self.label_of(pills[0]) if pills else ""
            if self.FOUND_WORDS in words:
                return True
            if self.NONE_WORDS in words:
                return False
            if self.READING_WORDS in words:
                saw_reading = True
            elif saw_reading:
                # Reading finished and its result already faded; the suggested title types itself in.
                return self._title_appears(self.TITLE_TYPING_SECONDS)
            time.sleep(0.5)
        raise AssertionError(f"The photo reading result never appeared within {seconds}s")

    def _title_appears(self, seconds: float) -> bool:
        deadline = time.monotonic() + seconds
        while time.monotonic() < deadline:
            if self.title().strip():
                return True
            time.sleep(0.5)
        return False

    def _field(self, locator: tuple[str, str], name: str):
        """A text field found by the label above it. With the keyboard open the form shows only part of
        itself, and Compose leaves the rest out of the tree, so scroll the field into view first."""
        if not self.is_visible(locator):
            self.scroll_to_top()
            self.reveal(locator)
        found = self.find_all(locator)
        if not found:
            raise AssertionError(f"The {name} field is not on the New Photo-Task form")
        return found[0]

    def title(self) -> str:
        return self._field(self.TITLE_FIELD, "Title").get_attribute("text") or ""

    def notes(self) -> str:
        return self._field(self.NOTES_FIELD, "Notes").get_attribute("text") or ""

    def wait_for_title(self, expected: str, seconds: float) -> str:
        """The title once it matches [expected] or has stopped changing; the suggestion types itself in."""
        deadline = time.monotonic() + seconds
        previous = None
        while time.monotonic() < deadline:
            current = self.title()
            if current == expected or (current and current == previous):
                return current
            previous = current
            time.sleep(1)
        return self.title()

    def type_title(self, title: str) -> None:
        # The keyboard is left open on purpose: hiding it can send Back, which closes the form and
        # discards the photo. The form keeps Save above the keyboard.
        field = self._field(self.TITLE_FIELD, "Title")
        field.click()
        field.clear()
        field.send_keys(title)

    def selected_category(self) -> str | None:
        # Compose reports a selected chip as checked (with "Selected" as its state); only tabs get the
        # platform's selected flag. Accept either. The chips sit above the fields, so with the keyboard
        # open they can be scrolled out of the tree.
        found = self._picked_category()
        if found is None:
            self.scroll_to_top()
            found = self._picked_category()
        return found

    def _picked_category(self) -> str | None:
        for element in self.find_all(self.PICKED):
            words = self.label_of(element)
            for category in CATEGORIES:
                if category in words.split():
                    return category
        return None

    def parking_spot(self) -> str | None:
        """The parking badge text, or None when the form shows no badge."""
        if not self.reveal(self.REMOVE_SPOT):
            return None
        badges = self.find_all(text_starts_with("Level ", "Bay "))
        return normalise_spaces(self.label_of(badges[0])) if badges else ""

    def deadline_suggestion(self) -> tuple[str, str] | None:
        """("Remind me Mar 15, 9:00 AM", "From the photo: Collect by 15 Mar"), or None with no suggestion."""
        if not self.reveal(self.DEADLINE_REMIND):
            return None
        self.reveal(self.DEADLINE_SOURCE)
        remind = normalise_spaces(self.label_of(self.find(self.DEADLINE_REMIND)))
        source = normalise_spaces(self.label_of(self.find(self.DEADLINE_SOURCE)))
        return remind, source

    def accept_deadline_suggestion(self) -> None:
        self.tap(self.DEADLINE_REMIND)
        self.wait_until_gone(self.DEADLINE_REMIND)

    def set_reminder_in_one_hour(self) -> str:
        """Picks "In 1 hour" and returns the reminder text the form then shows."""
        # With the keyboard open the reminder row sits below the fold.
        self.reveal(self.SET_REMINDER)
        self.tap(self.SET_REMINDER)
        self.find(text_is("Set reminder"))
        self.tap(label("In 1 hour"))
        self.wait_until_gone(self.SET_REMINDER)
        # Closing the sheet can bring the keyboard back and scroll the row away again.
        self.reveal(self.REMINDER_ROW_SET)
        shown = self.texts_matching(self.REMINDER_TIME)
        assert shown, "The form should show the picked reminder time"
        return normalise_spaces(shown[0])

    def save(self) -> HomePage:
        self.tap(self.SAVE)
        home = HomePage(self.driver, self.wait_seconds)
        home.dismiss_ai_intro()
        return home.wait_until_shown()


class TaskDetailsPage(BasePage):
    HEADER = text_is("Task details")
    MARK_DONE = label("Mark done")
    DONE_STAMP = text_is("DONE")
    BACK = label("Back")

    def wait_until_shown(self) -> TaskDetailsPage:
        self.find(self.HEADER)
        return self

    def shows(self, text: str) -> bool:
        return self.is_visible(text_is(text))

    def reminder_text(self) -> str | None:
        found = self.texts_matching(r".*\d{1,2}:\d{2}.*")
        return normalise_spaces(found[0]) if found else None

    def mark_done_and_review_later(self) -> HomePage:
        self.tap(self.MARK_DONE)
        self.find(text_is("Task done!"))
        self.tap(label("Review later"))
        # Details stays open and shows the task as done; leave it with its own back button.
        self.find(self.DONE_STAMP)
        self.tap(self.BACK)
        return HomePage(self.driver, self.wait_seconds).wait_until_shown()


class CompletedPage(BasePage):
    def has_task(self, title: str) -> bool:
        try:
            self.find(text_is(title))
            return True
        except AssertionError:
            return False

    def shows_completed_date(self) -> bool:
        return self.is_visible(text_starts_with("Completed "))
