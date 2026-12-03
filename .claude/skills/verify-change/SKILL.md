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
| ViewModel / use case / repository | `./gradlew testDebugUnitTest --tests '*<ClassName>Test'` |
| Composable in `screen/` or `components/` | `./gradlew verifyPaparazziDebug`; if the change is intended, `./gradlew recordPaparazziDebug` and commit the PNGs in `androidApp/src/test/snapshots/images/` |
| Room entity / DAO | `./gradlew testDebugUnitTest --tests '*AppDatabaseTest'` and `:androidApp:compileDebugAndroidTestKotlin` |
| Resources, manifest, Gradle files | `./gradlew :androidApp:lintDebug :androidApp:assembleDebug` |
| `androidTest` files | `./gradlew :androidApp:compileDebugAndroidTestKotlin` (running them needs a device: `connectedDebugAndroidTest`) |
| Before a PR | `make ci` then `./gradlew verifyPaparazziDebug` (same as CI) |

## 2. Read failures

- Lint is `warningsAsErrors = true`: a warning fails the build. Report: `androidApp/build/reports/lint-results-debug.html`.
- Detekt: `MagicNumber` is on, so move literals into named constants (PascalCase in `private companion object`).
  Composables may use PascalCase function names.
- Snapshot diffs: `androidApp/build/paparazzi/failures/`.
- Unit test reports: `androidApp/build/reports/tests/testDebugUnitTest/index.html`.

## 3. Re-run

After a failure, re-run only the failing task or test class while fixing. Run the full set once at the end.
Report which commands ran and their result; do not claim a check passed if it was skipped.
