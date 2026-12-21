"""Shared waits and finders. Compose exposes text and content descriptions to UiAutomator2,
so screens are found by the words the user sees, the same strings the Maestro flows use."""

from __future__ import annotations

import re
from collections.abc import Callable
from typing import Any

from appium.webdriver.common.appiumby import AppiumBy
from appium.webdriver.webdriver import WebDriver
from appium.webdriver.webelement import WebElement
from selenium.common.exceptions import NoSuchElementException, TimeoutException, WebDriverException
from selenium.webdriver.support.ui import WebDriverWait


def literal(text: str) -> str:
    """An XPath 1.0 string literal for [text]."""
    if '"' not in text:
        return f'"{text}"'
    if "'" not in text:
        return f"'{text}'"
    raise ValueError(f"text with both quote kinds is not supported: {text!r}")


def xpath(expression: str) -> tuple[str, str]:
    return AppiumBy.XPATH, expression


def text_is(text: str) -> tuple[str, str]:
    return xpath(f"//*[@text={literal(text)}]")


def text_starts_with(*prefixes: str) -> tuple[str, str]:
    condition = " or ".join(f"starts-with(@text, {literal(prefix)})" for prefix in prefixes)
    return xpath(f"//*[{condition}]")


def text_contains(text: str) -> tuple[str, str]:
    return xpath(f"//*[contains(@text, {literal(text)})]")


def description_is(text: str) -> tuple[str, str]:
    return xpath(f"//*[@content-desc={literal(text)}]")


def label(text: str) -> tuple[str, str]:
    """Text or content description equal to [text], like Maestro's tapOn."""
    return xpath(f"//*[@text={literal(text)} or @content-desc={literal(text)}]")


ANY_TEXT = xpath("//*[string-length(@text) > 0]")

# UiAutomator2 says this when it cannot read the screen because the app's UI thread is busy, for
# example while a progress animation runs on a slow emulator. It passes on its own a moment later.
BUSY_SCREEN = "root AccessibilityNodeInfo"


def is_busy_screen(error: WebDriverException) -> bool:
    """Whether [error] only means the screen could not be read yet, not that the app is wrong."""
    return BUSY_SCREEN in (error.msg or "")


def retry_busy_screen(condition: Callable[[WebDriver], Any]) -> Callable[[WebDriver], Any]:
    """Wraps a wait condition so a busy screen counts as "not yet" and the wait keeps polling,
    instead of the whole wait failing on one unreadable frame."""

    def check(driver: WebDriver) -> Any:
        try:
            return condition(driver)
        except NoSuchElementException:
            raise
        except WebDriverException as error:
            if is_busy_screen(error):
                return False
            raise

    return check


class BasePage:
    def __init__(self, driver: WebDriver, wait_seconds: float) -> None:
        self.driver = driver
        self.wait_seconds = wait_seconds

    def wait(self, seconds: float | None = None) -> WebDriverWait:
        return WebDriverWait(self.driver, seconds or self.wait_seconds, poll_frequency=0.5)

    def find(self, locator: tuple[str, str], seconds: float | None = None) -> WebElement:
        try:
            return self.wait(seconds).until(retry_busy_screen(lambda d: d.find_element(*locator)))
        except TimeoutException as error:
            raise AssertionError(f"Not on screen after {seconds or self.wait_seconds}s: {locator[1]}") from error

    def find_all(self, locator: tuple[str, str]) -> list[WebElement]:
        return self.driver.find_elements(*locator)

    def is_visible(self, locator: tuple[str, str]) -> bool:
        """Whether the element is part of the screen, even if it is scrolled out of view.

        The session sets allowInvisibleElements, so a form's lower fields can be read without scrolling.
        """
        try:
            self.driver.find_element(*locator)
            return True
        except NoSuchElementException:
            return False

    def is_on_screen(self, locator: tuple[str, str]) -> bool:
        try:
            return self.driver.find_element(*locator).is_displayed()
        except NoSuchElementException:
            return False

    def wait_until_gone(self, locator: tuple[str, str], seconds: float | None = None) -> None:
        try:
            self.wait(seconds).until(retry_busy_screen(lambda _: not self.is_visible(locator)))
        except TimeoutException as error:
            raise AssertionError(f"Still on screen after {seconds or self.wait_seconds}s: {locator[1]}") from error

    def tap(self, locator: tuple[str, str], seconds: float | None = None) -> None:
        element = self.find(locator, seconds)
        if not element.is_displayed():
            element = self.scroll_to(locator)
        element.click()

    def tap_if_present(self, locator: tuple[str, str], seconds: float = 3) -> bool:
        try:
            self.wait(seconds).until(retry_busy_screen(lambda d: d.find_element(*locator))).click()
            return True
        except TimeoutException:
            return False

    def texts_matching(self, pattern: str) -> list[str]:
        """Every text on screen that fully matches the regular expression [pattern]."""
        regex = re.compile(pattern)
        return [text for e in self.find_all(ANY_TEXT) if regex.fullmatch(text := self.label_of(e))]

    def scroll_to(self, locator: tuple[str, str], max_swipes: int = 6) -> WebElement:
        """Scrolls down until [locator] is on screen."""
        for _ in range(max_swipes):
            if self.is_on_screen(locator):
                break
            self.swipe_up()
        return self.find(locator)

    def _scroller(self) -> WebElement | None:
        """The screen's main vertical scrolling container: the tallest scrollable element."""
        scrollables = self.find_all(xpath('//*[@scrollable="true"]'))
        return max(scrollables, key=lambda e: e.rect["height"], default=None)

    def _scroll(self, direction: str) -> bool:
        """One scroll of the main container; False when it could not scroll further that way."""
        scroller = self._scroller()
        if scroller is None:
            return False
        return bool(
            self.driver.execute_script(
                "mobile: scrollGesture", {"elementId": scroller.id, "direction": direction, "percent": 0.6}
            )
        )

    def reveal(self, locator: tuple[str, str], max_scrolls: int = 8) -> bool:
        """Scrolls down until [locator] is in the screen's tree; False if it never shows.

        Compose leaves rows that are scrolled out of view out of the accessibility tree entirely, so
        allowInvisibleElements cannot see them; they have to be scrolled into view first. The scroll
        stays inside the scrolling container, above the keyboard when it is open.
        """
        for _ in range(max_scrolls):
            if self.is_visible(locator):
                return True
            if not self._scroll("down"):
                break
        return self.is_visible(locator)

    def scroll_to_top(self, max_scrolls: int = 8) -> None:
        for _ in range(max_scrolls):
            if not self._scroll("up"):
                return

    def swipe_up(self) -> None:
        size = self.driver.get_window_size()
        self.driver.execute_script(
            "mobile: swipeGesture",
            {
                "left": size["width"] // 4,
                "top": size["height"] // 4,
                "width": size["width"] // 2,
                "height": size["height"] // 2,
                "direction": "up",
                "percent": 0.8,
            },
        )

    @staticmethod
    def label_of(element: WebElement) -> str:
        """The words on an element: its text, or its content description when it has no text."""
        return element.get_attribute("text") or element.get_attribute("content-desc") or ""
