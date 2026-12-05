package com.group6.flashlearn.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Insights
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Style
import androidx.compose.material.icons.rounded.Insights
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Style
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.group6.flashlearn.FlashViewModel
import com.group6.flashlearn.ui.components.FLDivider
import com.group6.flashlearn.ui.screens.DeckScreen
import com.group6.flashlearn.ui.screens.HomeScreen
import com.group6.flashlearn.ui.screens.ProgressScreen
import com.group6.flashlearn.ui.screens.QuizScreen
import com.group6.flashlearn.ui.screens.SettingsScreen
import com.group6.flashlearn.ui.screens.StudyScreen

private data class Tab(val route: String, val label: String, val icon: ImageVector, val selectedIcon: ImageVector)

private val tabs = listOf(
    Tab("home", "Decks", Icons.Outlined.Style, Icons.Rounded.Style),
    Tab("progress", "Progress", Icons.Outlined.Insights, Icons.Rounded.Insights),
    Tab("settings", "Settings", Icons.Outlined.Settings, Icons.Rounded.Settings),
)

@Composable
fun FlashLearnApp(vm: FlashViewModel = viewModel()) {
    val nav = rememberNavController()
    val backStack by nav.currentBackStackEntryAsState()
    val route = backStack?.destination?.route

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            if (tabs.any { it.route == route }) {
                Column {
                    FLDivider()
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface,
                        tonalElevation = 0.dp,
                    ) {
                        tabs.forEach { tab ->
                            val selected = route == tab.route
                            NavigationBarItem(
                                selected = selected,
                                onClick = {
                                    nav.navigate(tab.route) {
                                        popUpTo("home") { saveState = true }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                },
                                icon = {
                                    Icon(if (selected) tab.selectedIcon else tab.icon, contentDescription = null)
                                },
                                label = { Text(tab.label, style = MaterialTheme.typography.labelMedium) },
                                alwaysShowLabel = true,
                                colors = NavigationBarItemDefaults.colors(
                                    indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                    selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                    selectedTextColor = MaterialTheme.colorScheme.onSurface,
                                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                ),
                            )
                        }
                    }
                }
            }
        },
    ) { padding ->
        NavHost(nav, startDestination = "home", modifier = Modifier.padding(padding)) {
            composable("home") {
                HomeScreen(
                    vm = vm,
                    onOpenDeck = { nav.navigate("deck/$it") },
                    onStudyAll = { nav.navigate("study/-1") },
                )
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
            composable("progress") { ProgressScreen(vm) }
            composable("settings") { SettingsScreen(vm) }
        }
    }
}
