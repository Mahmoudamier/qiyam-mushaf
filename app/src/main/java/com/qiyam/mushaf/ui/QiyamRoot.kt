package com.qiyam.mushaf.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.qiyam.mushaf.ui.reader.ReaderScreen
import com.qiyam.mushaf.ui.screens.AboutScreen
import com.qiyam.mushaf.ui.screens.BookmarksScreen
import com.qiyam.mushaf.ui.screens.HomeScreen
import com.qiyam.mushaf.ui.screens.PickerScreen
import com.qiyam.mushaf.ui.screens.SettingsScreen
import kotlinx.coroutines.flow.StateFlow

object Routes {
    const val HOME = "home"
    const val READER = "reader/{page}/{end}/{kind}"
    const val PICKER = "picker/{tab}"
    const val BOOKMARKS = "bookmarks"
    const val SETTINGS = "settings"
    const val ABOUT = "about"

    fun reader(page: Int, end: Int = 0, kind: Int = 0) = "reader/$page/$end/$kind"
    fun picker(tab: String) = "picker/$tab"
}

@Composable
fun QiyamRoot(
    continueRequests: StateFlow<Int>,
    viewModel: QiyamViewModel = viewModel(),
) {
    val nav = rememberNavController()
    val requests by continueRequests.collectAsStateWithLifecycle()
    val lastReadState by viewModel.lastReadState.collectAsStateWithLifecycle()
    var pendingContinue by remember { mutableStateOf(false) }

    LaunchedEffect(requests) {
        if (requests > 0) pendingContinue = true
    }
    // Wait until the stored last-read position is loaded before jumping, so that a cold
    // start from the widget lands on the real last page instead of page 1.
    LaunchedEffect(pendingContinue, lastReadState) {
        if (pendingContinue && lastReadState !is LastReadState.Loading) {
            pendingContinue = false
            val page = (lastReadState as? LastReadState.Present)?.data?.page ?: 1
            nav.navigate(Routes.reader(page)) { launchSingleTop = true }
        }
    }

    // Short, quiet transitions: the default 700ms fade washed a white veil over the mushaf
    // page whenever the reader opened.
    NavHost(
        navController = nav,
        startDestination = Routes.HOME,
        enterTransition = { androidx.compose.animation.fadeIn(androidx.compose.animation.core.tween(180)) },
        exitTransition = { androidx.compose.animation.fadeOut(androidx.compose.animation.core.tween(180)) },
        popEnterTransition = { androidx.compose.animation.fadeIn(androidx.compose.animation.core.tween(180)) },
        popExitTransition = { androidx.compose.animation.fadeOut(androidx.compose.animation.core.tween(180)) },
    ) {
        composable(Routes.HOME) {
            HomeScreen(
                viewModel = viewModel,
                onContinue = { page -> nav.navigate(Routes.reader(page)) { launchSingleTop = true } },
                onStart = { tab -> nav.navigate(Routes.picker(tab)) { launchSingleTop = true } },
                onOpenSession = { page, end, kind ->
                    nav.navigate(Routes.reader(page, end, kind)) { launchSingleTop = true }
                },
                onOpenBookmarks = { nav.navigate(Routes.BOOKMARKS) { launchSingleTop = true } },
                onOpenSettings = { nav.navigate(Routes.SETTINGS) { launchSingleTop = true } },
            )
        }
        composable(
            route = Routes.READER,
            arguments = listOf(
                navArgument("page") { type = NavType.IntType },
                navArgument("end") { type = NavType.IntType; defaultValue = 0 },
                navArgument("kind") { type = NavType.IntType; defaultValue = 0 },
            ),
        ) { entry ->
            val page = entry.arguments?.getInt("page") ?: 1
            val end = entry.arguments?.getInt("end") ?: 0
            val kind = entry.arguments?.getInt("kind") ?: 0
            ReaderScreen(
                viewModel = viewModel,
                startPage = page,
                onBack = { nav.popBackStack() },
                endPage = end,
                sessionKind = kind,
            )
        }
        composable(
            route = Routes.PICKER,
            arguments = listOf(navArgument("tab") { type = NavType.StringType }),
        ) { entry ->
            PickerScreen(
                viewModel = viewModel,
                initialTab = entry.arguments?.getString("tab") ?: "surah",
                onBack = { nav.popBackStack() },
                onOpenPage = { page, end, kind ->
                    nav.navigate(Routes.reader(page, end, kind)) { launchSingleTop = true }
                },
            )
        }
        composable(Routes.BOOKMARKS) {
            BookmarksScreen(
                viewModel = viewModel,
                onBack = { nav.popBackStack() },
                onOpenPage = { page -> nav.navigate(Routes.reader(page)) { launchSingleTop = true } },
            )
        }
        composable(Routes.SETTINGS) {
            SettingsScreen(
                viewModel = viewModel,
                onBack = { nav.popBackStack() },
                onOpenAbout = { nav.navigate(Routes.ABOUT) { launchSingleTop = true } },
            )
        }
        composable(Routes.ABOUT) {
            AboutScreen(onBack = { nav.popBackStack() })
        }
    }
}
