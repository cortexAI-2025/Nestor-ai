package com.nestor.app.presentation.navigation

import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.nestor.app.presentation.budget.BudgetScreen
import com.nestor.app.presentation.chat.ChatScreen
import com.nestor.app.presentation.document.DocumentScreen
import com.nestor.app.presentation.home.HomeScreen
import com.nestor.app.presentation.splash.SplashScreen

sealed class Screen(val route: String) {
    data object Splash : Screen("splash")
    data object Home : Screen("home")
    data object Chat : Screen("chat")
    data object Document : Screen("document")
    data object Budget : Screen("budget")
}

@Composable
fun NestorNavGraph(navController: NavHostController) {
    NavHost(
        navController = navController,
        startDestination = Screen.Splash.route,
        enterTransition = { slideInHorizontally(initialOffsetX = { it }) + fadeIn() },
        exitTransition = { slideOutHorizontally(targetOffsetX = { -it }) + fadeOut() },
        popEnterTransition = { slideInHorizontally(initialOffsetX = { -it }) + fadeIn() },
        popExitTransition = { slideOutHorizontally(targetOffsetX = { it }) + fadeOut() },
    ) {
        composable(Screen.Splash.route) {
            SplashScreen(onNavigateToHome = {
                navController.navigate(Screen.Home.route) {
                    popUpTo(Screen.Splash.route) { inclusive = true }
                }
            })
        }
        composable(Screen.Home.route) {
            HomeScreen(
                onNavigateToChat = { navController.navigate(Screen.Chat.route) },
                onNavigateToDocument = { navController.navigate(Screen.Document.route) },
                onNavigateToBudget = { navController.navigate(Screen.Budget.route) },
            )
        }
        composable(Screen.Chat.route) {
            ChatScreen(onNavigateBack = { navController.popBackStack() })
        }
        composable(Screen.Document.route) {
            DocumentScreen(onNavigateBack = { navController.popBackStack() })
        }
        composable(Screen.Budget.route) {
            BudgetScreen(onNavigateBack = { navController.popBackStack() })
        }
    }
}
