# Picmorrow regression suite

A Python regression suite for the Android app, built the way automation testers usually do it:
**pytest + Appium (UiAutomator2)** with one **page object** per screen. It runs before a release,
together with the unit tests and the Maestro journeys, and publishes one report.

## What it checks

| Test file | What |
| --- | --- |
| `tests/test_journeys.py` | First launch to an empty Home; camera photo to a saved task; reminder kept after saving; mark done and find it in Completed |
| `tests/test_photo_values.py` | Fixed test photos (`fixtures/photos/`) go through the app's on-device text reading. For each one it checks the title, notes, selected category, parking badge and deadline reminder suggestion, then saves and checks Home and Task details |

The expected values live in `fixtures/cases.yaml`. When a release changes how photos are read on
purpose, update the expected values there in the same PR. Deadline reminders depend on the date,
so the expected reminder is worked out from the device clock with the app's own rules
(`picmorrow/expectations.py`).

To add a photo case: add an entry with its `lines` and `expected` values to `cases.yaml`, then run
`python tools/make_photos.py --font /path/to/DejaVuSans-Bold.ttf` and commit the new JPEG.

## Layout

```
regression/
  conftest.py              Appium session, fresh app per test, screenshot + page source on failure
  picmorrow/config.py      settings from environment variables (below)
  picmorrow/adb.py         reset the app, put a test photo in app storage, open a route
  picmorrow/expectations.py  load cases.yaml, expected deadline reminders
  picmorrow/pages/         page objects: Welcome, Home, Camera, New task, Task details, Completed
  tests/                   the regression tests (need an emulator)
  selftest/                tests of the suite itself (no device needed)
  fixtures/                cases.yaml and the fixed photos
  tools/build_report.py    turns JUnit XML from all suites into the report site
  tools/make_photos.py     draws the fixed photos from cases.yaml
  scripts/run_on_emulator.sh  runs Maestro, then the Appium suite, on a running emulator
```

## Run it on your computer

You need an Android emulator (API 34 with Google APIs works best, like CI), Node 20+, Python 3.12+,
and the Android SDK's `adb` on your PATH.

```bash
npm install -g appium@3
appium driver install uiautomator2
python -m venv .venv && . .venv/bin/activate
pip install -r regression/requirements.txt

./gradlew :androidApp:assembleDebug     # the suite installs this APK
appium &                                # in another terminal is fine too
cd regression && python -m pytest       # all tests; add -k parking_sign for one case
```

Or run everything CI runs on the device (Maestro too): `make regression`.

Self-check without a device: `cd regression && pytest selftest`.

Settings (environment variables): `PICMORROW_APK`, `PICMORROW_APP_ID` (default
`com.picmorrow.debug`), `APPIUM_URL` (default `http://127.0.0.1:4723`), `ANDROID_SERIAL`,
`REGRESSION_REPORT_DIR`, `REGRESSION_WAIT_SECONDS`, `REGRESSION_READING_WAIT_SECONDS`.

## In CI

`.github/workflows/regression.yml` runs when the **regression** label is added to a PR into `main`,
again on every new commit while the label is on, and from Actions > Regression > Run workflow.
It runs the unit tests, the Maestro journeys and this suite, builds the report, and fails if
anything failed, so a red Regression check can block the release.

`.github/workflows/pages.yml` then publishes the report to GitHub Pages at
`https://shyakdas.github.io/Picmorrow-Photo-Tasks/regression/` and posts (or updates) one comment on
the PR with the results and the link. The site always shows the latest run. The same workflow
publishes `docs/` at the root of the site, so the privacy policy page the app links to stays where
it is; it also runs when `docs/` changes on `main`.

One-time repo settings, in this order:

1. Merge this change into `main` first.
2. **Settings > Pages > Build and deployment > Source: GitHub Actions.** Then run
   **Actions > Pages > Run workflow** once, so `docs/` (and the privacy policy) is published by the
   new workflow straight away. Switching the source before `pages.yml` is on `main` would take the
   privacy policy page offline until it runs.
3. **Issues > Labels > New label:** `regression`.
4. Optional: **Settings > Branches**, add "Regression report" as a required check on `main`.

The repo is public, so the report page is public too. It shows test names, results and failure
screenshots of the test app; it has no secrets.

## Notes

- Locators use the words on screen, like the Maestro flows. If a string a page object uses changes
  in `strings.xml`, change it in `picmorrow/pages/screens.py` too.
- Fixed photos are put into the debug app's private storage with `run-as` and opened with the same
  route the camera opens after a capture, so the real reading code runs on a known photo.
- iOS is not covered yet; the page objects are Android-only.
