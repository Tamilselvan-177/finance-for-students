package com.hackandslash.financeforstudent.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.hackandslash.financeforstudent.ui.screens.CoachScreen
import com.hackandslash.financeforstudent.ui.screens.HomeScreen
import com.hackandslash.financeforstudent.ui.screens.LevelDetailScreen
import com.hackandslash.financeforstudent.ui.screens.LevelsScreen
import com.hackandslash.financeforstudent.ui.screens.LoginScreen
import com.hackandslash.financeforstudent.ui.screens.MainScreen
import com.hackandslash.financeforstudent.ui.screens.SignupScreen
import com.hackandslash.financeforstudent.ui.screens.TrackScreen
import com.hackandslash.financeforstudent.ui.screens.ZoneUnlockScreen
import com.hackandslash.financeforstudent.viewmodel.AuthViewModel
import com.hackandslash.financeforstudent.viewmodel.AuthViewModelFactory

@Composable
fun AppNav(modifier: Modifier = Modifier) {
    val navController = rememberNavController()
    val context = LocalContext.current
    val authVm: AuthViewModel = viewModel(factory = AuthViewModelFactory(context))
    val isLoggedIn by authVm.isLoggedIn.collectAsState()

    // Determine start destination based on login status
    val startDestination = if (isLoggedIn) Routes.Main else Routes.Login

    NavHost(
        navController = navController,
        startDestination = startDestination,
        modifier = modifier
    ) {
        composable(Routes.Login) {
            LoginScreen(
                authVm = authVm,
                onLoginSuccess = {
                    navController.navigate(Routes.Main) {
                        popUpTo(Routes.Login) { inclusive = true }
                    }
                },
                onNavigateToSignup = {
                    navController.navigate(Routes.Signup)
                }
            )
        }

        composable(Routes.Signup) {
            SignupScreen(
                authVm = authVm,
                onNavigateToLogin = {
                    navController.navigate(Routes.Login)
                },
                onSignupSuccess = {
                    navController.navigate(Routes.Main) {
                        popUpTo(Routes.Signup) { inclusive = true }
                    }
                }
            )
        }

        composable(Routes.Main) {
            MainScreen(
                onOpenLevel = { levelNumber ->
                    navController.navigate("${Routes.LevelDetail}/$levelNumber")
                },
                onShowZoneUnlock = {
                    navController.navigate(Routes.ZoneUnlock)
                },
                home = { HomeScreen() },
                track = { TrackScreen() },
                levels = { LevelsScreen(onOpenLevel = it) },
                coach = { CoachScreen() }
            )
        }

        composable(
            route = "${Routes.LevelDetail}/{levelNumber}",
            arguments = listOf(navArgument("levelNumber") { type = NavType.IntType })
        ) { backStackEntry ->
            val levelNumber = backStackEntry.arguments?.getInt("levelNumber") ?: 1
            LevelDetailScreen(
                levelNumber = levelNumber,
                onBack = { navController.popBackStack() }
            )
        }

        composable(Routes.ZoneUnlock) {
            ZoneUnlockScreen(
                onDismiss = { navController.popBackStack() }
            )
        }
    }
}
