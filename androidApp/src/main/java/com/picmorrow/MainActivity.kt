package com.picmorrow

import android.content.Intent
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
import com.picmorrow.navigation.WebLinks
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.receiveAsFlow
import org.koin.android.ext.android.get
import org.koin.androidx.viewmodel.ext.android.viewModel

class MainActivity : ComponentActivity() {
    private val viewModel: MainViewModel by viewModel()
    private val themeViewModel: ThemeSettingsViewModel by viewModel()

    /** Web links that arrive while this Activity is already running (onNewIntent). */
    private val newIntentRoutes = Channel<String>(Channel.BUFFERED)
    private val deepLinkRoutes = newIntentRoutes.receiveAsFlow()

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
        // Only on a fresh launch: after recreation the restored back stack already contains it.
        val startDestination = intent.routeToOpen().takeIf { savedInstanceState == null }
        setContent {
            PicmorrowApp(
                appVersion = AppVersion(name = BuildConfig.VERSION_NAME, code = BuildConfig.VERSION_CODE),
                startDestinationOverride = startDestination,
                deepLinkRoutes = deepLinkRoutes,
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

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        intent.routeToOpen()?.let(newIntentRoutes::trySend)
    }

    /**
     * The screen an intent asks for: the start destination extra (shortcut, reminder tap), an App
     * Link such as https://shyakdas.github.io/Picmorrow-Photo-Tasks/open/camera (see [WebLinks]), or
     * the "open" data of a push message that Firebase showed in the background (see [PushMessages]).
     */
    private fun Intent.routeToOpen(): String? =
        getStringExtra(EXTRA_START_DESTINATION)
            ?: dataString.takeIf { action == Intent.ACTION_VIEW }?.let(WebLinks::routeFor)
            ?: PushMessages.routeFor(getStringExtra(PushMessages.OpenKey))

    override fun onDestroy() {
        get<PlayReviewPrompter>().detach(this)
        super.onDestroy()
    }

    companion object {
        const val EXTRA_START_DESTINATION = StartDestinationExtra
    }
}
