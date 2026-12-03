---
name: add-screen
description: Add a new screen or feature to Picmorrow following its feature-first MVVM + Clean layout, Koin DI, string-route navigation and Paparazzi snapshot conventions. Use when asked to add a screen, page, flow or feature.
---

# Add a screen or feature

Read `CLAUDE.md` first. Use `scripts/codemap.sh main <feature>` to find the closest existing
feature and copy its shape (Settings is a small complete example: data + domain + presentation).

## Files to create

```
shared/src/commonMain/kotlin/com/picmorrow/feature/<name>/
  domain/model/...            pure Kotlin models
  domain/repository/XRepository.kt
  domain/usecase/DoThingUseCase.kt      class with suspend operator fun invoke(...)
  data/repository/XRepositoryImpl.kt    (+ data/local/... for Room/DataStore)
  presentation/XViewModel.kt
  presentation/model/XUiState.kt        data class or sealed interface
  presentation/screen/XRoute.kt         koinViewModel(), collectAsStateWithLifecycle(), side effects
  presentation/screen/XScreen.kt        stateless: state + lambdas only
  presentation/components/...           small composables
  platform/XController.kt               only if the screen needs an OS API: interface +
                                        @Composable expect fun rememberXController()
                                        (actuals in shared/src/androidMain and shared/src/iosMain)
```

## Rules

1. commonMain code uses no `android.*`, `java.*`, `R.*` or `System.currentTimeMillis()`. Domain also
   imports no Compose or Room. Platform work goes behind an interface in `domain/` bound per platform
   in Koin (see `TaskPhotoStorage`: `AndroidTaskPhotoStorage` in androidApp, `IosTaskPhotoStorage` in iosMain).
2. ViewModel: constructor injection, `MutableStateFlow` + `asStateFlow()` or
   `stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), initial)`. Catch and rethrow
   `CancellationException` before any generic catch. Inject time as `() -> Long` when tests need it.
3. Use `kotlin.time.Clock` / kotlinx-datetime for time and Kermit for logging.
4. Strings in `shared/src/commonMain/composeResources/values/strings.xml` (`Res.string.x`, no `\'`
   escapes), images in `composeResources/drawable`; colors from `ui/theme/Color.kt` or a
   `XColors(darkTheme)` helper like `HomeColors`; check dark mode with `isPicmorrowDarkTheme()`.
5. Wide layouts: branch on `LocalAdaptiveLayoutInfo.current.useWideLayout`.

## Wire it up

- `shared/.../di/SharedDataModule.kt`: `singleOf(::XRepositoryImpl)` + `single<XRepository> { get<XRepositoryImpl>() }`,
  `factoryOf(::DoThingUseCase)`.
- `shared/.../di/SharedUiModule.kt`: `viewModelOf(::XViewModel)` (use
  `viewModel { (id: Long) -> XViewModel(id, get()) }` for ViewModels with nav arguments).
  Platform bindings go in androidApp `di/AppModule.kt` and iosMain `app/PicmorrowIos.kt`.
  `AppModuleTest` verifies the Android graph, so run it.
- `shared/.../navigation/AppDestination.kt`: add `data object X : AppDestination("x")` (with a `route(arg)` helper
  for arguments) and a `composable(...)` entry in `PicmorrowNavHost.kt`. Update `AppDestinationTest`.

## Tests

- `androidApp/src/test/.../presentation/XViewModelTest.kt` with fake repositories and `runTest`.
- `androidApp/src/test/.../feature/<name>/XScreenScreenshotTest.kt` with Paparazzi (`DeviceConfig.PIXEL_5`),
  light and dark, then `./gradlew recordPaparazziDebug` and commit the PNGs.
- Optional Compose UI test in `androidApp/src/androidTest/.../feature/<name>/`.

Finish with the `verify-change` skill.
