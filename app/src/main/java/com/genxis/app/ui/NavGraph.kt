package com.genxis.app.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Checklist
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.SmartToy
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.genxis.app.AppViewModel
import com.genxis.app.data.DemoContent
import com.genxis.app.ui.agents.AgentsScreen
import com.genxis.app.ui.detail.DetailScreen
import com.genxis.app.ui.home.HomeScreen
import com.genxis.app.ui.journey.JourneyScreen
import com.genxis.app.ui.onboarding.OnboardingScreen
import com.genxis.app.ui.onboarding.ProfileSummaryScreen
import com.genxis.app.ui.starmap.StarMapScreen
import com.genxis.app.ui.theme.GenXisBg

private object Routes {
    const val ONBOARDING = "onboarding"
    const val SUMMARY = "summary"
    const val HOME = "home"        // 画像
    const val STARMAP = "starmap"
    const val AGENTS = "agents"
    const val JOURNEY = "journey"
    const val DETAIL = "detail/{resourceId}"
    fun detail(id: String) = "detail/$id"
}

private data class Tab(val route: String, val label: String, val icon: @Composable () -> Unit)

private val TABS = listOf(
    Tab("home", "画像") { Icon(Icons.Filled.Home, contentDescription = null) },
    Tab("starmap", "星图") { Icon(Icons.Filled.Explore, contentDescription = null) },
    Tab("agents", "搭子") { Icon(Icons.Filled.SmartToy, contentDescription = null) },
    Tab("journey", "旅程") { Icon(Icons.Filled.Checklist, contentDescription = null) }
)

@Composable
fun AppNavHost(viewModel: AppViewModel) {
    val startRoute by viewModel.startRoute.collectAsState()
    val nav = rememberNavController()

    val route = startRoute
    if (route == null) {
        Surface(Modifier.fillMaxSize(), color = GenXisBg) {
            Box(Modifier.fillMaxSize()) { CircularProgressIndicator() }
        }
        return
    }

    val backStackEntry by nav.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val showBottomBar = currentRoute in TABS.map { it.route }

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                NavigationBar {
                    TABS.forEach { tab ->
                        NavigationBarItem(
                            selected = currentRoute == tab.route,
                            onClick = {
                                nav.navigate(tab.route) {
                                    popUpTo(Routes.HOME) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = tab.icon,
                            label = { Text(tab.label) }
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = nav,
            startDestination = route,
            modifier = Modifier.fillMaxSize()
        ) {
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
            composable(Routes.HOME) {
                Box(Modifier.fillMaxSize().padding(innerPadding)) {
                    HomeScreen(
                        viewModel = viewModel,
                        onOpenStarMap = { nav.navigate(Routes.STARMAP) },
                        onOpenAgents = { nav.navigate(Routes.AGENTS) },
                        onOpenJourney = { nav.navigate(Routes.JOURNEY) }
                    )
                }
            }
            composable(Routes.STARMAP) {
                Box(Modifier.fillMaxSize().padding(innerPadding)) {
                    StarMapScreen(onOpenDetail = { id -> nav.navigate(Routes.detail(id)) })
                }
            }
            composable(Routes.AGENTS) {
                Box(Modifier.fillMaxSize().padding(innerPadding)) { AgentsScreen() }
            }
            composable(Routes.JOURNEY) {
                Box(Modifier.fillMaxSize().padding(innerPadding)) { JourneyScreen() }
            }
            composable(
                Routes.DETAIL,
                arguments = listOf(navArgument("resourceId") { type = NavType.StringType })
            ) { entry ->
                val id = entry.arguments?.getString("resourceId").orEmpty()
                val res = DemoContent.resource(id)
                if (res != null) {
                    DetailScreen(
                        resource = res,
                        onJoinJourney = {
                            nav.navigate(Routes.JOURNEY) {
                                popUpTo(Routes.STARMAP) { inclusive = true }
                            }
                        },
                        onBack = { nav.popBackStack() }
                    )
                } else {
                    Text("资源不存在")
                }
            }
        }
    }
}
