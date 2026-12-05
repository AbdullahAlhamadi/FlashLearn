package com.group6.flashlearn.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Insights
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Style
import androidx.compose.material.icons.rounded.Insights
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Style
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.group6.flashlearn.FlashViewModel
import com.group6.flashlearn.profile.ProfileViewModel
import com.group6.flashlearn.ui.components.GlassBarItem
import com.group6.flashlearn.ui.components.GlassBottomBar
import com.group6.flashlearn.ui.components.LocalBottomBarClearance
import com.group6.flashlearn.ui.screens.AllDecksRoute
import com.group6.flashlearn.ui.screens.DeckScreen
import com.group6.flashlearn.ui.screens.HomeRoute
import com.group6.flashlearn.ui.screens.PersonalInfoRoute
import com.group6.flashlearn.ui.screens.ProfileRoute
import com.group6.flashlearn.ui.screens.ProgressRoute
import com.group6.flashlearn.ui.screens.QuizScreen
import com.group6.flashlearn.ui.screens.SettingsRoute
import com.group6.flashlearn.ui.screens.StudyScreen
import com.group6.flashlearn.ui.theme.Spacing
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.haze
import kotlinx.coroutines.launch

private val tabs = listOf(
    GlassBarItem("home", "Decks", Icons.Outlined.Style, Icons.Rounded.Style),
    GlassBarItem("progress", "Progress", Icons.Outlined.Insights, Icons.Rounded.Insights),
    GlassBarItem("settings", "Settings", Icons.Outlined.Settings, Icons.Rounded.Settings),
)

@Composable
fun FlashLearnApp(vm: FlashViewModel = viewModel()) {
    val profileVm: ProfileViewModel = viewModel()
    val nav = rememberNavController()
    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val backStack by nav.currentBackStackEntryAsState()
    val route = backStack?.destination?.route

    val hazeState = remember { HazeState() }
    val density = LocalDensity.current
    var barHeight by remember { mutableStateOf(0.dp) }
    // Profile, Personal info and the other pushed screens are not tabs, so they get no bottom bar.
    val showBar = tabs.any { it.key == route }
    // Tab screens leave this much room under their content so the floating bar never covers it.
    val clearance = if (barHeight > 0.dp) barHeight + Spacing.lg else Spacing.bottomBarClearance

    Box(
        Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
      CompositionLocalProvider(
          LocalBottomBarClearance provides clearance,
          LocalContentColor provides MaterialTheme.colorScheme.onBackground,
      ) {
        NavHost(
            nav,
            startDestination = "home",
            modifier = Modifier
                .fillMaxSize()
                .haze(hazeState),
        ) {
            composable("home") {
                HomeRoute(
                    vm = vm,
                    profileVm = profileVm,
                    onOpenDeck = { nav.navigate("deck/$it") },
                    onStudyAll = { nav.navigate("study/-1") },
                    onOpenProfile = { nav.navigate("profile") },
                    onOpenPersonalInfo = { nav.navigate("personal_info") },
                    onSeeAllDecks = { nav.navigate("decks") },
                )
            }
            composable("decks") {
                AllDecksRoute(vm = vm, onBack = { nav.popBackStack() }, onOpenDeck = { nav.navigate("deck/$it") })
            }
            composable("deck/{id}", arguments = listOf(navArgument("id") { type = NavType.LongType })) {
                val id = it.arguments?.getLong("id") ?: 0L
                DeckScreen(
                    vm = vm,
                    deckId = id,
                    onBack = { nav.popBackStack() },
                    onStudy = { all -> nav.navigate("study/$id?all=$all") },
                    onQuiz = { nav.navigate("quiz/$id") },
                )
            }
            composable(
                "study/{id}?all={all}",
                arguments = listOf(
                    navArgument("id") { type = NavType.LongType },
                    navArgument("all") { type = NavType.BoolType; defaultValue = false },
                ),
            ) {
                val id = it.arguments?.getLong("id") ?: -1L
                val all = it.arguments?.getBoolean("all") ?: false
                StudyScreen(vm = vm, deckId = id.takeIf { d -> d >= 0 }, studyAll = all, onDone = { nav.popBackStack() })
            }
            composable("quiz/{id}", arguments = listOf(navArgument("id") { type = NavType.LongType })) {
                val id = it.arguments?.getLong("id") ?: 0L
                QuizScreen(vm = vm, deckId = id, onExit = { nav.popBackStack() })
            }
            composable("progress") { ProgressRoute(vm) }
            composable("settings") {
                SettingsRoute(vm, profileVm, onOpenPersonalInfo = { nav.navigate("personal_info") })
            }
            composable("profile") {
                ProfileRoute(
                    vm = vm,
                    profileVm = profileVm,
                    onBack = { nav.popBackStack() },
                    onEdit = { nav.navigate("personal_info") },
                )
            }
            composable("personal_info") {
                PersonalInfoRoute(
                    profileVm = profileVm,
                    onBack = { nav.popBackStack() },
                    onSaved = {
                        nav.popBackStack()
                        scope.launch { snackbar.showSnackbar("Saved") }
                    },
                )
            }
        }
      }
        if (showBar) {
            GlassBottomBar(
                items = tabs,
                selectedKey = route,
                onSelect = { target ->
                    nav.navigate(target) {
                        popUpTo("home") { saveState = true }
                        launchSingleTop = true
                        restoreState = true
                    }
                },
                hazeState = hazeState,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .onSizeChanged { barHeight = with(density) { it.height.toDp() } },
            )
        }
        SnackbarHost(
            snackbar,
            Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = if (showBar) clearance else 0.dp),
        )
    }
}

