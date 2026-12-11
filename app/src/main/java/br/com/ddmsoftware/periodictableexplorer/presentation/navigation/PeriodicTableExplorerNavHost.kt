package br.com.ddmsoftware.periodictableexplorer.presentation.navigation

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.navigation
import androidx.navigation.compose.rememberNavController
import br.com.ddmsoftware.periodictableexplorer.R
import br.com.ddmsoftware.periodictableexplorer.presentation.screens.element_details.ElementDetailScreen
import br.com.ddmsoftware.periodictableexplorer.presentation.screens.favorites.FavoritesScreen
import br.com.ddmsoftware.periodictableexplorer.presentation.screens.periodic_table.PeriodicTableScreen
import br.com.ddmsoftware.periodictableexplorer.presentation.screens.quiz_setup.QuizScreen
import br.com.ddmsoftware.periodictableexplorer.presentation.screens.quiz_stats.QuizStatisticsScreen
import br.com.ddmsoftware.periodictableexplorer.presentation.screens.privacy.PrivacyPolicyScreen
import br.com.ddmsoftware.periodictableexplorer.presentation.screens.settings.SettingsScreen
import kotlinx.serialization.Serializable
import kotlin.reflect.KClass

// Grafos das abas
@Serializable data object TableGraph
@Serializable data object QuizGraph
@Serializable data object SettingsGraph

// Telas
@Serializable data object TableRoute
@Serializable data class ElementDetailRoute(val atomicNumber: Int)
@Serializable data object FavoritesRoute
@Serializable data object QuizRoute
@Serializable data object QuizStatisticsRoute
@Serializable data object SettingsRoute
@Serializable data object PrivacyPolicyRoute

private data class TopLevelDestination(
    val graph: Any,
    val graphClass: KClass<*>,
    @StringRes val label: Int,
    val icon: ImageVector,
    val testTag: String,
)

private val topLevelDestinations = listOf(
    TopLevelDestination(TableGraph, TableGraph::class, R.string.nav_table, Icons.Filled.Home, "nav_table"),
    TopLevelDestination(QuizGraph, QuizGraph::class, R.string.nav_quiz, Icons.Filled.Star, "nav_quiz"),
    TopLevelDestination(SettingsGraph, SettingsGraph::class, R.string.nav_settings, Icons.Filled.Settings, "nav_settings"),
)

private fun NavHostController.navigateToTab(tab: Any) = navigate(tab) {
    popUpTo(this@navigateToTab.graph.findStartDestination().id) { saveState = true }
    launchSingleTop = true
    restoreState = true
}

@Composable
fun PeriodicTableExplorerNavHost() {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = backStackEntry?.destination

    Scaffold(
        bottomBar = {
            NavigationBar {
                topLevelDestinations.forEach { dest ->
                    val selected = currentDestination?.hierarchy?.any { it.hasRoute(dest.graphClass) } == true
                    NavigationBarItem(
                        selected = selected,
                        onClick = { navController.navigateToTab(dest.graph) },
                        icon = { Icon(dest.icon, contentDescription = null) },
                        label = { Text(stringResource(dest.label)) },
                        modifier = Modifier.testTag(dest.testTag),
                    )
                }
            }
        },
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = TableGraph,
            modifier = Modifier.padding(padding),
        ) {
            navigation<TableGraph>(startDestination = TableRoute) {
                composable<TableRoute> {
                    PeriodicTableScreen(
                        onOpenElement = { navController.navigate(ElementDetailRoute(it)) },
                        onOpenFavorites = { navController.navigate(FavoritesRoute) },
                    )
                }
                composable<ElementDetailRoute> {
                    ElementDetailScreen(onBack = { navController.popBackStack() })
                }
                composable<FavoritesRoute> {
                    FavoritesScreen(
                        onBack = { navController.popBackStack() },
                        onOpenElement = { navController.navigate(ElementDetailRoute(it)) },
                    )
                }
            }
            navigation<QuizGraph>(startDestination = QuizRoute) {
                composable<QuizRoute> {
                    QuizScreen(
                        onBackToTable = { navController.navigateToTab(TableGraph) },
                        onOpenStatistics = { navController.navigate(QuizStatisticsRoute) },
                    )
                }
                composable<QuizStatisticsRoute> {
                    QuizStatisticsScreen(onBack = { navController.popBackStack() })
                }
            }
            navigation<SettingsGraph>(startDestination = SettingsRoute) {
                composable<SettingsRoute> {
                    SettingsScreen(onOpenPrivacyPolicy = { navController.navigate(PrivacyPolicyRoute) })
                }
                composable<PrivacyPolicyRoute> {
                    PrivacyPolicyScreen(onBack = { navController.popBackStack() })
                }
            }
        }
    }
}
