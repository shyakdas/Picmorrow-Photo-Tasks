---
name: verify-change
description: Pick and run the smallest set of Gradle checks that proves a Picmorrow change works (ktlint, detekt, lint, unit tests, Paparazzi snapshots, androidTest compile). Use before committing, opening a PR, or when asked to build or test.
---

# Verify a change in Picmorrow

Run only what the change can break, narrowest first. Commands run from the repo root.

## 1. Choose the checks

| Changed | Run |
| --- | --- |
| Any Kotlin file | `./gradlew ktlintCheck detekt` (fix style with `./gradlew ktlintFormat`) |
| ViewModel | `./gradlew testDebugUnitTest --tests '*<ClassName>Test'` |
| Use case / repository / anything in commonTest | `./gradlew :shared:testAndroidHostTest` |
| Anything in `shared/src/iosMain`, or new commonMain APIs | `./gradlew :shared:compileKotlinIosSimulatorArm64` (macOS only; Linux skips iOS tasks) |
| `iosApp/` or iOS behaviour | `make ios` on macOS (simulator tests + `xcodebuild`) |
| Composable in `screen/` or `components/` | `./gradlew verifyPaparazziDebug`; if the change is intended, `./gradlew recordPaparazziDebug` and commit the PNGs in `androidApp/src/test/snapshots/images/` |
| Room entity / DAO | `./gradlew :shared:testAndroidHostTest testDebugUnitTest --tests '*AppDatabaseTest'` and `:androidApp:compileDebugAndroidTestKotlin` |
| Resources, manifest, Gradle files | `./gradlew :androidApp:lintDebug :androidApp:assembleDebug` |
| `androidTest` files | `./gradlew :androidApp:compileDebugAndroidTestKotlin` (running them needs a device: `connectedDebugAndroidTest`) |
| Compose resources (strings, drawables) | `./gradlew verifyPaparazziDebug` (bad vector colors or escapes crash snapshots) |
| Before a PR | `make ci` then `./gradlew verifyPaparazziDebug`, plus `make ios` on macOS (same as CI) |

## 2. Read failures

- Lint is `warningsAsErrors = true`: a warning fails the build. Report: `androidApp/build/reports/lint-results-debug.html`.
- Detekt: `MagicNumber` is on, so move literals into named constants (PascalCase in `private companion object`).
  Composables may use PascalCase function names.
- Snapshot diffs: `androidApp/build/paparazzi/failures/`.
- Unit test reports: `androidApp/build/reports/tests/testDebugUnitTest/index.html`.

## 3. Re-run

After a failure, re-run only the failing task or test class while fixing. Run the full set once at the end.
Report which commands ran and their result; do not claim a check passed if it was skipped.
