package com.picmorrow.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import androidx.savedstate.read
import com.picmorrow.feature.camera.presentation.screen.CameraRoute
import com.picmorrow.feature.home.presentation.screen.HomeRoute
import com.picmorrow.feature.onboarding.presentation.screen.WelcomeRoute
import com.picmorrow.feature.phototasks.presentation.common.model.PhotoTaskCategory
import com.picmorrow.feature.phototasks.presentation.screen.NewPhotoTaskRoute
import com.picmorrow.feature.settings.presentation.screen.AboutScreen
import com.picmorrow.feature.settings.presentation.screen.PrivacyPolicyScreen
import com.picmorrow.feature.settings.presentation.screen.SettingsRoute
import com.picmorrow.feature.taskdetails.presentation.screen.TaskDetailsRoute
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow

@Composable
fun PicmorrowNavHost(
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController(),
    startDestination: String = AppDestination.Welcome.route,
    deepLinkRoutes: Flow<String> = emptyFlow(),
) {
    // Routes to open on top of the start screen: a shortcut or reminder tap at launch, or a reminder
    // tapped while the app is open on iOS.
    LaunchedEffect(navController, deepLinkRoutes) {
        deepLinkRoutes.collect { route -> navController.navigate(route) { launchSingleTop = true } }
    }

    NavHost(
        navController = navController,
        startDestination = startDestination,
        modifier = modifier,
    ) {
        composable(AppDestination.Welcome.route) {
            WelcomeRoute(
                onTakeFirstPhotoClick = {
                    navController.navigate(AppDestination.Camera.route)
                },
                onExploreFirstClick = {
                    navController.navigate(AppDestination.Home.route) {
                        popUpTo(AppDestination.Welcome.route) {
                            inclusive = true
                        }
                    }
                },
            )
        }

        composable(AppDestination.Home.route) {
            HomeRoute(
                onTakePhotoClick = {
                    navController.navigate(AppDestination.Camera.route)
                },
                onSettingsClick = {
                    navController.navigate(AppDestination.Settings.route)
                },
                onTaskClick = { taskId ->
                    navController.navigate(AppDestination.TaskDetails.route(taskId))
                },
            )
        }

        composable(AppDestination.Camera.route) {
            CameraRoute(
                onCloseClick = {
                    navController.navigateUp()
                },
                onPhotoCaptured = { photoPath, category ->
                    navController.navigate(
                        AppDestination.NewPhotoTask.route(
                            photoPath = photoPath,
                            categoryName = category.name,
                        ),
                    )
                },
            )
        }

        settingsDestinations(navController)

        newPhotoTaskDestination(navController)
        taskDetailsDestination(navController)
    }
}

private fun NavGraphBuilder.settingsDestinations(navController: NavHostController) {
    composable(AppDestination.Settings.route) {
        SettingsRoute(
            onBackClick = navController::navigateUp,
            onAboutClick = { navController.navigate(AppDestination.About.route) },
            onPrivacyPolicyClick = { navController.navigate(AppDestination.PrivacyPolicy.route) },
        )
    }
    composable(AppDestination.About.route) {
        AboutScreen(
            onBackClick = navController::navigateUp,
            onPrivacyPolicyClick = { navController.navigate(AppDestination.PrivacyPolicy.route) },
        )
    }
    composable(AppDestination.PrivacyPolicy.route) {
        PrivacyPolicyScreen(onBackClick = navController::navigateUp)
    }
}

private fun NavGraphBuilder.taskDetailsDestination(navController: NavHostController) {
    composable(
        route = AppDestination.TaskDetails.route,
        arguments = listOf(
            navArgument(AppDestination.TaskDetails.TaskIdArg) { type = NavType.LongType },
        ),
    ) { backStackEntry ->
        val taskId = backStackEntry.arguments?.read {
            val key = AppDestination.TaskDetails.TaskIdArg
            if (contains(key)) getLong(key) else null
        } ?: return@composable
        TaskDetailsRoute(
            taskId = taskId,
            onBackClick = navController::navigateUp,
        )
    }
}

private fun NavGraphBuilder.newPhotoTaskDestination(navController: NavHostController) {
    composable(
        route = AppDestination.NewPhotoTask.route,
        arguments = listOf(
            navArgument(AppDestination.NewPhotoTask.PhotoPathArg) {
                type = NavType.StringType
            },
            navArgument(AppDestination.NewPhotoTask.CategoryArg) {
                type = NavType.StringType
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
                ?.let { runCatching { PhotoTaskCategory.valueOf(it) }.getOrNull() }
                ?: PhotoTaskCategory.Parking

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
                navController.navigate(AppDestination.Home.route) {
                    popUpTo(navController.graph.id)
                    launchSingleTop = true
                }
            },
        )
    }
}
