package com.picmorrow

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.core.view.WindowCompat
import com.picmorrow.core.common.AppVersion
import com.picmorrow.core.common.StartDestinationExtra
import com.picmorrow.feature.settings.presentation.ThemeSettingsViewModel
import org.koin.androidx.viewmodel.ext.android.viewModel

class MainActivity : ComponentActivity() {
    private val viewModel: MainViewModel by viewModel()
    private val themeViewModel: ThemeSettingsViewModel by viewModel()

    override fun onCreate(savedInstanceState: Bundle?) {
        val splashScreen = installSplashScreen()
        splashScreen.setKeepOnScreenCondition { viewModel.uiState.value == MainUiState.Loading }
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        // Only on a fresh launch: after recreation the restored back stack already contains it.
        val startDestination = intent.getStringExtra(EXTRA_START_DESTINATION).takeIf { savedInstanceState == null }
        setContent {
            PicmorrowApp(
                appVersion = AppVersion(name = BuildConfig.VERSION_NAME, code = BuildConfig.VERSION_CODE),
                startDestinationOverride = startDestination,
                onDarkThemeResolved = { darkTheme ->
                    WindowCompat.getInsetsController(window, window.decorView).apply {
                        isAppearanceLightStatusBars = !darkTheme
                        isAppearanceLightNavigationBars = !darkTheme
                    }
                },
                mainViewModel = viewModel,
                themeViewModel = themeViewModel,
            )
        }
    }

    companion object {
        const val EXTRA_START_DESTINATION = StartDestinationExtra
    }
}
