"""Checks that waits ride out a screen UiAutomator2 cannot read yet, without a device.

Run with: pytest selftest
"""

from __future__ import annotations

import pytest
from selenium.common.exceptions import NoSuchElementException, WebDriverException

from picmorrow.pages.base_page import BasePage, is_busy_screen, retry_busy_screen, text_is

BUSY = "Timed out after 10065ms waiting for the root AccessibilityNodeInfo in the active window."


class FlakyDriver:
    """Fails [failures] times with [error] before it finds the element."""

    def __init__(self, error: Exception, failures: int) -> None:
        self.error = error
        self.failures = failures
        self.calls = 0

    def find_element(self, by: str, value: str) -> str:
        self.calls += 1
        if self.calls <= self.failures:
            raise self.error
        return "element"


def test_busy_screen_is_recognised() -> None:
    assert is_busy_screen(WebDriverException(BUSY))
    assert not is_busy_screen(WebDriverException("invalid selector"))
    assert not is_busy_screen(WebDriverException())


def test_busy_screen_counts_as_not_yet() -> None:
    check = retry_busy_screen(lambda d: d.find_element("xpath", "//*"))
    assert check(FlakyDriver(WebDriverException(BUSY), failures=1)) is False


def test_other_errors_still_fail_the_check() -> None:
    check = retry_busy_screen(lambda d: d.find_element("xpath", "//*"))
    with pytest.raises(WebDriverException, match="invalid selector"):
        check(FlakyDriver(WebDriverException("invalid selector"), failures=1))
    with pytest.raises(NoSuchElementException):
        check(FlakyDriver(NoSuchElementException("missing"), failures=1))


def test_find_waits_through_a_busy_screen() -> None:
    driver = FlakyDriver(WebDriverException(BUSY), failures=2)
    page = BasePage(driver, wait_seconds=5)  # type: ignore[arg-type]
    assert page.find(text_is("New Photo-Task")) == "element"
    assert driver.calls == 3
