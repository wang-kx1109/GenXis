package com.genxis.app.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.navigation.NavController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.genxis.app.AppViewModel
import com.genxis.app.ui.home.HomeScreen
import com.genxis.app.ui.onboarding.OnboardingScreen
import com.genxis.app.ui.onboarding.ProfileSummaryScreen
import com.genxis.app.ui.theme.GenXisBg

private object Routes {
    const val ONBOARDING = "onboarding"
    const val SUMMARY = "summary"
    const val HOME = "home"
}

@Composable
fun AppNavHost(viewModel: AppViewModel) {
    val startRoute by viewModel.startRoute.collectAsState()
    val nav = rememberNavController()

    val route = startRoute
    if (route == null) {
        Surface(Modifier.fillMaxSize(), color = GenXisBg) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        }
        return
    }

    NavHost(navController = nav, startDestination = route) {
        composable(Routes.ONBOARDING) {
            OnboardingScreen(
                viewModel = viewModel,
                onDone = { nav.navigate(Routes.SUMMARY) { popUpTo(Routes.ONBOARDING) { inclusive = true } } }
            )
        }
        composable(Routes.SUMMARY) {
            val ui by viewModel.ui.collectAsState()
            ProfileSummaryScreen(
                outro = ui.outro,
                tags = ui.tags,
                onContinue = { nav.navigate(Routes.HOME) { popUpTo(Routes.SUMMARY) { inclusive = true } } }
            )
        }
        composable(Routes.HOME) { HomeScreen(viewModel) }
    }
}
