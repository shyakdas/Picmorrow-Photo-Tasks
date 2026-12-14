package com.picmorrow.navigation

import androidx.compose.animation.AnimatedContentScope
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.navigation.NamedNavArgument
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import androidx.savedstate.read
import com.picmorrow.core.analytics.AnalyticsEvent
import com.picmorrow.core.analytics.AnalyticsTracker
import com.picmorrow.core.analytics.LocalAnalyticsTracker
import com.picmorrow.core.analytics.screenNameForRoute
import com.picmorrow.feature.camera.presentation.screen.CameraRoute
import com.picmorrow.feature.home.presentation.screen.HomeRoute
import com.picmorrow.feature.onboarding.presentation.screen.WelcomeRoute
import com.picmorrow.feature.phototasks.presentation.common.model.PhotoTaskCategory
import com.picmorrow.feature.phototasks.presentation.screen.NewPhotoTaskRoute
import com.picmorrow.feature.settings.presentation.screen.AboutScreen
import com.picmorrow.feature.settings.presentation.screen.PrivacyPolicyScreen
import com.picmorrow.feature.settings.presentation.screen.SettingsRoute
import com.picmorrow.feature.taskdetails.presentation.screen.TaskDetailsRoute
import com.picmorrow.ui.mascot.KaiClip
import com.picmorrow.ui.mascot.LocalMascot
import com.picmorrow.ui.mascot.MascotController
import com.picmorrow.ui.mascot.MascotOverlay
import com.picmorrow.ui.motion.LocalNavAnimatedVisibilityScope
import com.picmorrow.ui.motion.LocalSharedTransitionScope
import com.picmorrow.ui.motion.motionEnabled
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
import org.koin.compose.koinInject

@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun PicmorrowNavHost(
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController(),
    startDestination: String = AppDestination.Welcome.route,
    deepLinkRoutes: Flow<String> = emptyFlow(),
) {
    // Routes to open on top of the start screen: a shortcut or reminder tap at launch, or a reminder
    // tapped while the app is open on iOS.
    val analytics = koinInject<AnalyticsTracker>()
    LaunchedEffect(navController, deepLinkRoutes) {
        deepLinkRoutes.collect { route ->
            screenNameForRoute(route)?.let { screen -> analytics.logEvent(AnalyticsEvent.DeepLinkOpened(screen)) }
            navController.navigate(route) { launchSingleTop = true }
        }
    }

    // One screen_view per destination, named by its route pattern (no task ids or photo paths).
    LaunchedEffect(navController, analytics) {
        navController.currentBackStackEntryFlow.collect { entry ->
            screenNameForRoute(entry.destination.route)?.let(analytics::logScreen)
        }
    }

    val reduceMotion = !motionEnabled()
    val transitions = remember(reduceMotion) { NavTransitions(reduceMotion) }

    // Kai lives above every screen so a cheer survives the navigation that follows it.
    val mascot = remember { MascotController() }
    // Painted behind the screens so one that sinks back during a push fades into the app's own
    // background, not the platform window colour (white on Android, even in dark theme).
    Box(modifier = modifier.background(MaterialTheme.colorScheme.background)) {
        CompositionLocalProvider(LocalMascot provides mascot, LocalAnalyticsTracker provides analytics) {
            // The shared-transition scope lets a task photo fly from its list card into Task details.
            SharedTransitionLayout {
                CompositionLocalProvider(LocalSharedTransitionScope provides this) {
                    NavHost(
                        navController = navController,
                        startDestination = startDestination,
                        enterTransition = transitions.enter,
                        exitTransition = transitions.exit,
                        popEnterTransition = transitions.popEnter,
                        popExitTransition = transitions.popExit,
                    ) {
                        appDestinations(navController, analytics)
                    }
                }
            }
        }
        MascotOverlay(controller = mascot)
    }
}

private fun NavGraphBuilder.appDestinations(navController: NavHostController, analytics: AnalyticsTracker) {
    welcomeDestination(navController, analytics)

    animatedComposable(AppDestination.Home.route) {
        HomeRoute(
            onTakePhotoClick = {
                analytics.logEvent(AnalyticsEvent.CameraOpened(AnalyticsEvent.Source.Home))
                navController.navigate(AppDestination.Camera.route)
            },
            onSettingsClick = {
                analytics.logEvent(AnalyticsEvent.SettingsOpened)
                navController.navigate(AppDestination.Settings.route)
            },
            onTaskClick = { taskId ->
                analytics.logEvent(AnalyticsEvent.TaskOpened(AnalyticsEvent.Source.Home))
                navController.navigate(AppDestination.TaskDetails.route(taskId))
            },
        )
    }

    animatedComposable(AppDestination.Camera.route) {
        CameraRoute(
            onCloseClick = {
                analytics.logEvent(AnalyticsEvent.CameraClosed)
                navController.navigateUp()
            },
            onPhotoCaptured = { photoPath, category ->
                navController.navigate(
                    AppDestination.NewPhotoTask.route(
                        photoPath = photoPath,
                        categoryName = category?.name,
                    ),
                )
            },
        )
    }

    settingsDestinations(navController, analytics)

    newPhotoTaskDestination(navController)
    taskDetailsDestination(navController)
}

private fun NavGraphBuilder.welcomeDestination(navController: NavHostController, analytics: AnalyticsTracker) {
    animatedComposable(AppDestination.Welcome.route) {
        WelcomeRoute(
            onTakeFirstPhotoClick = {
                analytics.logEvent(AnalyticsEvent.OnboardingChoice(AnalyticsEvent.Choice.TakePhoto))
                analytics.logEvent(AnalyticsEvent.CameraOpened(AnalyticsEvent.Source.Welcome))
                navController.navigate(AppDestination.Camera.route)
            },
            onExploreFirstClick = {
                analytics.logEvent(AnalyticsEvent.OnboardingChoice(AnalyticsEvent.Choice.Explore))
                navController.navigate(AppDestination.Home.route) {
                    popUpTo(AppDestination.Welcome.route) {
                        inclusive = true
                    }
                }
            },
        )
    }
}

/** A destination that exposes its animated scope so shared elements inside it can join transitions. */
private fun NavGraphBuilder.animatedComposable(
    route: String,
    arguments: List<NamedNavArgument> = emptyList(),
    content: @Composable AnimatedContentScope.(NavBackStackEntry) -> Unit,
) {
    composable(route = route, arguments = arguments) { backStackEntry ->
        CompositionLocalProvider(LocalNavAnimatedVisibilityScope provides this) {
            content(backStackEntry)
        }
    }
}

private fun NavGraphBuilder.settingsDestinations(navController: NavHostController, analytics: AnalyticsTracker) {
    animatedComposable(AppDestination.Settings.route) {
        SettingsRoute(
            onBackClick = navController::navigateUp,
            onAboutClick = {
                analytics.logEvent(AnalyticsEvent.AboutOpened)
                navController.navigate(AppDestination.About.route)
            },
            onPrivacyPolicyClick = {
                analytics.logEvent(AnalyticsEvent.PrivacyPolicyOpened(AnalyticsEvent.Source.Settings))
                navController.navigate(AppDestination.PrivacyPolicy.route)
            },
        )
    }
    animatedComposable(AppDestination.About.route) {
        AboutScreen(
            onBackClick = navController::navigateUp,
            onPrivacyPolicyClick = {
                analytics.logEvent(AnalyticsEvent.PrivacyPolicyOpened(AnalyticsEvent.Source.About))
                navController.navigate(AppDestination.PrivacyPolicy.route)
            },
        )
    }
    animatedComposable(AppDestination.PrivacyPolicy.route) {
        PrivacyPolicyScreen(onBackClick = navController::navigateUp)
    }
}

private fun NavGraphBuilder.taskDetailsDestination(navController: NavHostController) {
    animatedComposable(
        route = AppDestination.TaskDetails.route,
        arguments = listOf(
            navArgument(AppDestination.TaskDetails.TaskIdArg) { type = NavType.LongType },
        ),
    ) { backStackEntry ->
        val taskId = backStackEntry.arguments?.read {
            val key = AppDestination.TaskDetails.TaskIdArg
            if (contains(key)) getLong(key) else null
        } ?: return@animatedComposable
        TaskDetailsRoute(
            taskId = taskId,
            onBackClick = navController::navigateUp,
        )
    }
}

private fun NavGraphBuilder.newPhotoTaskDestination(navController: NavHostController) {
    animatedComposable(
        route = AppDestination.NewPhotoTask.route,
        arguments = listOf(
            navArgument(AppDestination.NewPhotoTask.PhotoPathArg) {
                type = NavType.StringType
            },
            navArgument(AppDestination.NewPhotoTask.CategoryArg) {
                type = NavType.StringType
                nullable = true
                defaultValue = null
            },
        ),
    ) { backStackEntry ->
        // Navigation already decodes query arguments, so the values arrive as plain strings.
        val photoPath = backStackEntry.arguments?.read {
            getStringOrNull(AppDestination.NewPhotoTask.PhotoPathArg)
        }.orEmpty()
        val category =
            backStackEntry.arguments
                ?.read { getStringOrNull(AppDestination.NewPhotoTask.CategoryArg) }
                .let(PhotoTaskCategory::fromName)
        val mascot = LocalMascot.current

        NewPhotoTaskRoute(
            photoPath = photoPath,
            selectedCategory = category,
            onCancelClick = {
                navController.navigateUp()
            },
            onRetakeClick = {
                navController.navigateUp()
            },
            onSaved = {
                mascot.cheer(KaiClip.GotIt)
                navController.navigate(AppDestination.Home.route) {
                    popUpTo(navController.graph.id)
                    launchSingleTop = true
                }
            },
        )
    }
}
