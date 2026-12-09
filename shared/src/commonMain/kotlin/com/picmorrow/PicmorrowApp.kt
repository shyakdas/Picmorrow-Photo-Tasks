package com.picmorrow

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.picmorrow.core.common.AppVersion
import com.picmorrow.core.common.LocalAppVersion
import com.picmorrow.feature.appupdate.domain.SoftUpdateState
import com.picmorrow.feature.appupdate.presentation.SoftUpdateViewModel
import com.picmorrow.feature.appupdate.presentation.components.SoftUpdateBanner
import com.picmorrow.feature.appupdate.presentation.screen.ForceUpdateScreen
import com.picmorrow.feature.settings.domain.model.AppThemeMode
import com.picmorrow.feature.settings.presentation.ThemeSettingsViewModel
import com.picmorrow.navigation.AppDestination
import com.picmorrow.navigation.PicmorrowNavHost
import com.picmorrow.ui.adaptive.ProvideAdaptiveLayoutInfo
import com.picmorrow.ui.motion.LocalReduceMotion
import com.picmorrow.ui.motion.rememberSystemReduceMotion
import com.picmorrow.ui.theme.PicmorrowTheme
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.onStart
import org.koin.compose.viewmodel.koinViewModel

/**
 * Root of the app on every platform: picks the theme, waits for [MainViewModel] to decide the
 * first screen and hosts the navigation graph.
 *
 * @param startDestinationOverride route to open on top of Welcome/Home (shortcut or reminder tap), so
 *   back from it returns into the app instead of leaving it. Pass it only on a fresh launch.
 * @param onDarkThemeResolved lets the platform tint system bars to match the chosen theme.
 * @param deepLinkRoutes routes to open while the app is running (reminder taps on iOS).
 */
@Suppress("LongParameterList", "LongMethod") // The ViewModels are defaults that tests and Android pass in.
@Composable
fun PicmorrowApp(
    appVersion: AppVersion,
    startDestinationOverride: String? = null,
    onDarkThemeResolved: (Boolean) -> Unit = {},
    deepLinkRoutes: Flow<String> = emptyFlow(),
    mainViewModel: MainViewModel = koinViewModel(),
    themeViewModel: ThemeSettingsViewModel = koinViewModel(),
    softUpdateViewModel: SoftUpdateViewModel = koinViewModel(),
) {
    val uiState by mainViewModel.uiState.collectAsStateWithLifecycle()
    val themeUiState by themeViewModel.uiState.collectAsStateWithLifecycle()
    val softUpdateState by softUpdateViewModel.state.collectAsStateWithLifecycle()
    val darkTheme = when (themeUiState.selectedThemeMode) {
        AppThemeMode.System -> isSystemInDarkTheme()
        AppThemeMode.Light -> false
        AppThemeMode.Dark -> true
    }
    SideEffect { onDarkThemeResolved(darkTheme) }

    // Launch routes and in-app deep links share one path: they are pushed onto the normal stack.
    val routesToOpen = remember(startDestinationOverride, deepLinkRoutes) {
        if (startDestinationOverride == null) {
            deepLinkRoutes
        } else {
            deepLinkRoutes.onStart { emit(startDestinationOverride) }
        }
    }

    CompositionLocalProvider(
        LocalAppVersion provides appVersion,
        LocalReduceMotion provides rememberSystemReduceMotion(),
    ) {
        PicmorrowTheme(darkTheme = darkTheme) {
            ProvideAdaptiveLayoutInfo {
                Box(modifier = Modifier.fillMaxSize()) {
                    when (val state = uiState) {
                        MainUiState.Loading -> Unit
                        is MainUiState.UpdateRequired -> ForceUpdateScreen(
                            storeUrl = state.storeUrl,
                            onUpdateClick = mainViewModel::onForceUpdateTapped,
                        )
                        MainUiState.Introduction -> PicmorrowNavHost(
                            startDestination = AppDestination.Welcome.route,
                            deepLinkRoutes = routesToOpen,
                        )
                        MainUiState.Home -> PicmorrowNavHost(
                            startDestination = AppDestination.Home.route,
                            deepLinkRoutes = routesToOpen,
                        )
                    }
                    // The optional update offer never covers the blocking update screen.
                    if (uiState == MainUiState.Home || uiState == MainUiState.Introduction) {
                        LaunchedEffect(softUpdateState is SoftUpdateState.Available) {
                            if (softUpdateState is SoftUpdateState.Available) softUpdateViewModel.onShown()
                        }
                        SoftUpdateBanner(
                            state = softUpdateState,
                            onUpdate = softUpdateViewModel::onUpdate,
                            onRestart = softUpdateViewModel::onRestart,
                            onLater = softUpdateViewModel::onLater,
                            modifier = Modifier.align(Alignment.BottomCenter),
                        )
                    }
                }
            }
        }
    }
}
