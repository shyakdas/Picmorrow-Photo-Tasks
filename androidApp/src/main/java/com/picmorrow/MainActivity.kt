package com.picmorrow

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.core.view.WindowCompat
import com.picmorrow.core.common.AppVersion
import com.picmorrow.core.common.StartDestinationExtra
import com.picmorrow.feature.appupdate.data.PlayInAppUpdateController
import com.picmorrow.feature.pushmessages.domain.PushMessages
import com.picmorrow.feature.review.data.PlayReviewPrompter
import com.picmorrow.feature.settings.presentation.ThemeSettingsViewModel
import org.koin.android.ext.android.get
import org.koin.androidx.viewmodel.ext.android.viewModel

class MainActivity : ComponentActivity() {
    private val viewModel: MainViewModel by viewModel()
    private val themeViewModel: ThemeSettingsViewModel by viewModel()

    override fun onCreate(savedInstanceState: Bundle?) {
        val splashScreen = installSplashScreen()
        splashScreen.setKeepOnScreenCondition { viewModel.uiState.value == MainUiState.Loading }
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        // Play's in-app update prompt reports back through an Activity result; the outcome itself
        // arrives through the install listener, so the result is not needed here.
        get<PlayInAppUpdateController>().attach(
            registerForActivityResult(ActivityResultContracts.StartIntentSenderForResult()) {},
        )
        // Play's rating sheet is shown over an Activity.
        get<PlayReviewPrompter>().attach(this)
        // Only on a fresh launch: after recreation the restored back stack already contains it. A push
        // message that Firebase showed in the background passes its data as extras, so "open" counts too.
        val requestedDestination = intent.getStringExtra(EXTRA_START_DESTINATION)
            ?: PushMessages.routeFor(intent.getStringExtra(PushMessages.OpenKey))
        val startDestination = requestedDestination.takeIf { savedInstanceState == null }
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

    override fun onDestroy() {
        get<PlayReviewPrompter>().detach(this)
        super.onDestroy()
    }

    companion object {
        const val EXTRA_START_DESTINATION = StartDestinationExtra
    }
}
