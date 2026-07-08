package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.data.WorkspaceRepository
import com.example.data.db.WorkspaceDatabase
import com.example.ui.screens.*
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.theme.SpaceDark
import com.example.ui.theme.CyberViolet
import com.example.ui.theme.MutedSlate

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Initialize Room Database & DAO Repository
        val database = WorkspaceDatabase.getDatabase(this)
        val dao = database.workspaceDao()
        val repository = WorkspaceRepository(dao)

        setContent {
            val darkThemeState = remember { mutableStateOf(true) }

            MyApplicationTheme(darkTheme = darkThemeState.value) {
                val navController = rememberNavController()
                val navBackStackEntry by navController.currentBackStackEntryAsState()
                val currentDestination = navBackStackEntry?.destination

                // Custom condition to hide the bottom navigation bar on workshop detail sub-pages
                val shouldShowBottomBar = remember(currentDestination) {
                    val route = currentDestination?.route ?: ""
                    !route.startsWith("workshop/")
                }

                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    bottomBar = {
                        if (shouldShowBottomBar) {
                            NavigationBar(
                                modifier = Modifier
                                    .testTag("app_bottom_bar")
                                    .navigationBarsPadding()
                                    .padding(horizontal = 12.dp, vertical = 6.dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .border(0.5.dp, Color(0x14FFFFFF), RoundedCornerShape(16.dp)),
                                containerColor = SpaceDark,
                                tonalElevation = 8.dp
                            ) {
                                val navItems = listOf(
                                    Triple("dashboard", "Explore", Icons.Default.Dashboard),
                                    Triple("agent_workspace", "Crew AI", Icons.Default.Groups),
                                    Triple("analytics", "Database", Icons.Default.Folder),
                                    Triple("settings", "Metrics", Icons.Default.Settings)
                                )

                                navItems.forEach { (route, label, icon) ->
                                    val isSelected = currentDestination?.hierarchy?.any { it.route == route } == true

                                    NavigationBarItem(
                                        selected = isSelected,
                                        onClick = {
                                            navController.navigate(route) {
                                                popUpTo(navController.graph.findStartDestination().id) {
                                                    saveState = true
                                                }
                                                launchSingleTop = true
                                                restoreState = true
                                            }
                                        },
                                        icon = {
                                            Icon(
                                                imageVector = icon,
                                                contentDescription = label,
                                                tint = if (isSelected) CyberViolet else MutedSlate
                                            )
                                        },
                                        label = {
                                            Text(
                                                text = label,
                                                fontSize = 10.sp,
                                                color = if (isSelected) Color.White else MutedSlate
                                            )
                                        },
                                        colors = NavigationBarItemDefaults.colors(
                                            indicatorColor = CyberViolet.copy(alpha = 0.15f)
                                        )
                                    )
                                }
                            }
                        }
                    },
                    containerColor = SpaceDark
                ) { innerPadding ->
                    NavHost(
                        navController = navController,
                        startDestination = "dashboard",
                        modifier = Modifier.padding(
                            bottom = if (shouldShowBottomBar) innerPadding.calculateBottomPadding() else 0.dp,
                            top = innerPadding.calculateTopPadding()
                        )
                    ) {
                        composable("dashboard") {
                            DashboardScreen(
                                repository = repository,
                                onNavigate = { route -> navController.navigate(route) }
                            )
                        }

                        composable("agent_workspace") {
                            AgentWorkspaceScreen(
                                repository = repository,
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable("analytics") {
                            AnalyticsScreen(
                                repository = repository,
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable("settings") {
                            SettingsScreen(
                                repository = repository,
                                darkThemeState = darkThemeState,
                                onBack = { navController.popBackStack() }
                            )
                        }

                        // Dynamic Workshop detail route
                        composable(
                            route = "workshop/{creationType}",
                            arguments = listOf(navArgument("creationType") { type = NavType.StringType })
                        ) { backStackEntry ->
                            val creationType = backStackEntry.arguments?.getString("creationType") ?: "chat"
                            WorkshopScreen(
                                creationType = creationType,
                                repository = repository,
                                onBack = { navController.popBackStack() }
                            )
                        }
                    }
                }
            }
        }
    }
}
