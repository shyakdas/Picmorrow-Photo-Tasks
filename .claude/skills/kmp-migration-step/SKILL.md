---
name: kmp-migration-step
description: Carry out one phase of the Picmorrow Kotlin Multiplatform migration from docs/kmp-migration-plan.md, keeping the Android app green after every step. Use when asked to work on KMP, iOS support, the shared module, or a numbered migration phase.
---

# Run one KMP migration phase

The plan lives in `docs/kmp-migration-plan.md`. Each phase is one PR that leaves the Android app
building, tested and releasable.

## Before starting

1. Read the phase section in the plan and its "Done when" list. Do not read the whole repo:
   use `scripts/codemap.sh main <path>` and open only the files the phase names.
2. Check the phase's library versions on the web (Kotlin, Compose Multiplatform, Room, Koin,
   navigation, lifecycle, DataStore change often). Update `gradle/libs.versions.toml` only.
3. Create a branch `refactor/kmp-phase-<n>-<topic>`.

## While working

- Move code with `git mv` so history follows the file. Keep package names (`com.picmorrow...`)
  unchanged when moving into `shared/src/commonMain/kotlin/`.
- Code that compiles in `commonMain` must not touch `android.*`, `androidx.core`, `java.io`,
  `java.time`, `System.currentTimeMillis()`, `R.*` or `Log`. Replace with the common alternative
  listed in the plan (kotlinx-datetime / `kotlin.time.Clock`, okio or kotlinx-io, Compose resources
  `Res.*`, Kermit) or put it behind an interface / `expect` declaration.
- Prefer an interface in `commonMain` + implementation per platform registered in a platform Koin
  module over `expect class`. Use `expect fun` / `expect val` only for small factories.
- Keep `AndroidX` names that are already multiplatform (ViewModel, lifecycle, Room, DataStore,
  navigation) and change only the artifact coordinates.
- After moving tests, run them on JVM/Android first (`:shared:testAndroidHostTest` or
  `:shared:allTests` depending on the plan's Gradle setup), then iOS simulator tests if iOS exists.

## Done when

- `./gradlew :androidApp:assembleDebug` (or `:app:assembleDebug` before the module split) passes.
- `make ci` and `verifyPaparazziDebug` pass (snapshot PNG paths may move with the tests; record again
  only if pixels changed on purpose).
- For phases with iOS: `./gradlew :shared:linkDebugFrameworkIosSimulatorArm64` passes.
- `CLAUDE.md` and `docs/architecture.md` describe the new module layout; tick the phase in the plan.
