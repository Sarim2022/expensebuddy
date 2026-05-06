package com.example.moneybud.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.moneybud.data.AppRepository
import com.example.moneybud.ui.LightStatusBarIconsWhileShown
import com.example.moneybud.homescreen.HomeScreen
import com.example.moneybud.settings.SettingsScreen
import com.example.moneybud.splashscreen.SplashScreen
import com.example.moneybud.userdetails.UserDetailsForm
import com.example.moneybud.R
object Routes {
    const val Splash = "splash"
    const val UserDetails = "user_details"
    const val Home = "home"
}

@Composable
fun MoneyBudNavHost(
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController()
) {
    NavHost(
        navController = navController,
        startDestination = if (AppRepository.isOnboarded) Routes.Home else Routes.Splash,
        modifier = modifier
    ) {
        composable(
            route = Routes.Splash,
            exitTransition = {
                fadeOut(animationSpec = tween(320)) +
                    slideOutVertically(animationSpec = tween(360)) { h -> -(h / 6) }
            }
        ) {
            SplashScreen(
                onNavigateToUserDetails = {
                    navController.navigate(Routes.UserDetails) {
                        popUpTo(Routes.Splash) { inclusive = true }
                    }
                },
                onNavigateToHome = {
                    navController.navigate(Routes.Home) {
                        popUpTo(Routes.Splash) { inclusive = true }
                    }
                }
            )
        }
        composable(
            route = Routes.UserDetails,
            enterTransition = {
                fadeIn(animationSpec = tween(380, delayMillis = 50)) +
                    slideInVertically(animationSpec = tween(380)) { h -> h / 5 }
            }
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                UserDetailsForm(
                    onComplete = {
                        navController.navigate(Routes.Home) {
                            popUpTo(Routes.UserDetails) { inclusive = true }
                        }
                    }
                )
            }
        }
        composable(Routes.Home) {
            Box(modifier = Modifier.fillMaxSize()) {
                HomeShell(
                    onLogout = {
                        AppRepository.logout()
                        navController.navigate(Routes.Splash) {
                            popUpTo(Routes.Splash) { inclusive = true }
                            launchSingleTop = true
                        }
                    }
                )
            }
        }
    }
}

@Composable
private fun HomeShell(onLogout: () -> Unit) {
    var showSettings by remember { mutableStateOf(false) }
    Box(Modifier.fillMaxSize()) {
        LightStatusBarIconsWhileShown()
        HomeScreen(
            modifier = Modifier.fillMaxSize(),
            onSettingsClick = { showSettings = true }
        )
        if (showSettings) {
            SettingsScreen(
                onBack = { showSettings = false },
                onLogout = {
                    showSettings = false
                    onLogout()
                }
            )
        }
    }
}
