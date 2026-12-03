package com.picmorrow

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.picmorrow.core.common.AppVersion
import com.picmorrow.core.common.LocalAppVersion
import com.picmorrow.feature.settings.domain.model.AppThemeMode
import com.picmorrow.feature.settings.presentation.ThemeSettingsViewModel
import com.picmorrow.navigation.AppDestination
import com.picmorrow.navigation.PicmorrowNavHost
import com.picmorrow.ui.adaptive.ProvideAdaptiveLayoutInfo
import com.picmorrow.ui.theme.PicmorrowTheme
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
import org.koin.compose.viewmodel.koinViewModel

/**
 * Root of the app on every platform: picks the theme, waits for [MainViewModel] to decide the
 * first screen and hosts the navigation graph.
 *
 * @param startDestinationOverride route to open instead of Welcome/Home (shortcut or reminder tap).
 * @param onDarkThemeResolved lets the platform tint system bars to match the chosen theme.
 * @param deepLinkRoutes routes to open while the app is running (reminder taps on iOS).
 */
@Suppress("LongParameterList") // The two ViewModels are defaults that tests and Android pass in.
@Composable
fun PicmorrowApp(
    appVersion: AppVersion,
    startDestinationOverride: String? = null,
    onDarkThemeResolved: (Boolean) -> Unit = {},
    deepLinkRoutes: Flow<String> = emptyFlow(),
    mainViewModel: MainViewModel = koinViewModel(),
    themeViewModel: ThemeSettingsViewModel = koinViewModel(),
) {
    val uiState by mainViewModel.uiState.collectAsStateWithLifecycle()
    val themeUiState by themeViewModel.uiState.collectAsStateWithLifecycle()
    val darkTheme = when (themeUiState.selectedThemeMode) {
        AppThemeMode.System -> isSystemInDarkTheme()
        AppThemeMode.Light -> false
        AppThemeMode.Dark -> true
    }
    SideEffect { onDarkThemeResolved(darkTheme) }

    CompositionLocalProvider(LocalAppVersion provides appVersion) {
        PicmorrowTheme(darkTheme = darkTheme) {
            ProvideAdaptiveLayoutInfo {
                when (uiState) {
                    MainUiState.Loading -> Unit
                    MainUiState.Introduction -> PicmorrowNavHost(
                        startDestination = startDestinationOverride ?: AppDestination.Welcome.route,
                        deepLinkRoutes = deepLinkRoutes,
                    )
                    MainUiState.Home -> PicmorrowNavHost(
                        startDestination = startDestinationOverride ?: AppDestination.Home.route,
                        deepLinkRoutes = deepLinkRoutes,
                    )
                }
            }
        }
    }
}
