package com.lawfirm.manager.ui.navigation

import androidx.compose.animation.*
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavType
import androidx.navigation.compose.*
import androidx.navigation.navArgument
import com.lawfirm.manager.ui.screens.*
import com.lawfirm.manager.ui.viewmodel.MainViewModel

data class BottomNavItem(
    val label: String,
    val icon: ImageVector,
    val route: String
)

@Composable
fun AppNavHost(viewModel: MainViewModel) {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val bottomItems = listOf(
        BottomNavItem("الرئيسية", Icons.Default.AccountBalance, Screen.Dashboard.route),
        BottomNavItem("القضايا", Icons.Default.FolderShared, Screen.CasesList.route),
        BottomNavItem("المدد القانونية", Icons.Default.Calculate, Screen.DeadlineCalculator.route),
        BottomNavItem("الإعدادات", Icons.Default.Settings, Screen.Settings.route)
    )

    val showBottomBar = currentRoute in bottomItems.map { it.route }

    Scaffold(
        bottomBar = {
            AnimatedVisibility(
                visible = showBottomBar,
                enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
                exit = slideOutVertically(targetOffsetY = { it }) + fadeOut()
            ) {
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surface,
                    contentColor = MaterialTheme.colorScheme.primary
                ) {
                    bottomItems.forEach { item ->
                        val selected = currentRoute == item.route
                        NavigationBarItem(
                            selected = selected,
                            onClick = {
                                if (!selected) {
                                    navController.navigate(item.route) {
                                        popUpTo(Screen.Dashboard.route) { saveState = true }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                }
                            },
                            icon = { Icon(item.icon, contentDescription = item.label) },
                            label = { Text(item.label) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = MaterialTheme.colorScheme.primary,
                                selectedTextColor = MaterialTheme.colorScheme.primary,
                                indicatorColor = MaterialTheme.colorScheme.secondary.copy(alpha = 0.22f)
                            )
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Splash.route,
            modifier = Modifier.padding(innerPadding),
            // Smooth RTL-aware horizontal slide + fade transitions
            enterTransition = {
                slideInHorizontally(
                    initialOffsetX = { -it / 3 },
                    animationSpec = tween(320, easing = FastOutSlowInEasing)
                ) + fadeIn(animationSpec = tween(320))
            },
            exitTransition = {
                slideOutHorizontally(
                    targetOffsetX = { it / 4 },
                    animationSpec = tween(280, easing = FastOutSlowInEasing)
                ) + fadeOut(animationSpec = tween(280))
            },
            popEnterTransition = {
                slideInHorizontally(
                    initialOffsetX = { it / 3 },
                    animationSpec = tween(320, easing = FastOutSlowInEasing)
                ) + fadeIn(animationSpec = tween(320))
            },
            popExitTransition = {
                slideOutHorizontally(
                    targetOffsetX = { -it / 4 },
                    animationSpec = tween(280, easing = FastOutSlowInEasing)
                ) + fadeOut(animationSpec = tween(280))
            }
        ) {
            composable(
                route = Screen.Splash.route,
                exitTransition = { fadeOut(animationSpec = tween(450)) + scaleOut(targetScale = 1.05f) }
            ) {
                SplashScreen(
                    viewModel = viewModel,
                    onNavigateToDashboard = {
                        navController.navigate(Screen.Dashboard.route) {
                            popUpTo(Screen.Splash.route) { inclusive = true }
                        }
                    }
                )
            }

            composable(Screen.Dashboard.route) {
                DashboardScreen(
                    viewModel = viewModel,
                    onOpenCase = { id -> navController.navigate(Screen.CaseDetails.createRoute(id)) },
                    onAddCase = { navController.navigate(Screen.AddEditCase.createRoute()) },
                    onOpenAllCases = { navController.navigate(Screen.CasesList.route) }
                )
            }

            composable(Screen.CasesList.route) {
                CasesListScreen(
                    viewModel = viewModel,
                    onOpenCase = { id -> navController.navigate(Screen.CaseDetails.createRoute(id)) },
                    onAddCase = { navController.navigate(Screen.AddEditCase.createRoute()) }
                )
            }

            composable(
                route = Screen.AddEditCase.route,
                arguments = listOf(navArgument("caseId") { type = NavType.LongType; defaultValue = -1L }),
                enterTransition = {
                    slideInVertically(initialOffsetY = { it }, animationSpec = tween(350)) + fadeIn()
                },
                popExitTransition = {
                    slideOutVertically(targetOffsetY = { it }, animationSpec = tween(300)) + fadeOut()
                }
            ) { backStack ->
                val caseId = backStack.arguments?.getLong("caseId") ?: -1L
                AddEditCaseScreen(
                    viewModel = viewModel,
                    caseId = caseId,
                    onBack = { navController.popBackStack() }
                )
            }

            composable(
                route = Screen.CaseDetails.route,
                arguments = listOf(navArgument("caseId") { type = NavType.LongType })
            ) { backStack ->
                val caseId = backStack.arguments?.getLong("caseId") ?: return@composable
                CaseDetailsScreen(
                    viewModel = viewModel,
                    caseId = caseId,
                    onBack = { navController.popBackStack() },
                    onEditCase = { navController.navigate(Screen.AddEditCase.createRoute(caseId)) }
                )
            }

            composable(Screen.DeadlineCalculator.route) {
                DeadlineCalculatorScreen()
            }

            composable(Screen.Settings.route) {
                SettingsScreen(viewModel = viewModel)
            }
        }
    }
}
