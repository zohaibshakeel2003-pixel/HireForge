package com.example.hireforge.screens

import android.net.http.SslCertificate.restoreState
import android.net.http.SslCertificate.saveState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.hireforge.components.BottomNavGraph
import com.example.hireforge.utils.MainViewModel

@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
fun SeekerMainScreen(viewModel: MainViewModel, mainNavController: NavController) {
    val navController = rememberNavController()

    Scaffold(
        bottomBar = {
            NavigationBar(containerColor = Color.White) {
                val navBackStackEntry by navController.currentBackStackEntryAsState()
                val currentDestination = navBackStackEntry?.destination

                val screens = listOf(
                    BottomBarScreen.Home,
                    BottomBarScreen.Chat,
                    BottomBarScreen.Applications,
                    BottomBarScreen.Profile
                )

                screens.forEach { screen ->
                    NavigationBarItem(
                        label = { Text(screen.title) },
                        icon = {
                            // Badge Logic Start
                            if (screen is BottomBarScreen.Chat) {
                                androidx.compose.material3.BadgedBox(
                                    badge = {
                                        if (viewModel.unreadCount > 0) {
                                            androidx.compose.material3.Badge(
                                                containerColor = BrandColor, // Badge ka color red
                                                modifier = Modifier.size(8.dp)
                                            )
                                        }
                                    }
                                ) {
                                    // Ye wo icon hai jispe badge lagega
                                    Icon(screen.icon, contentDescription = null)
                                }
                            } else {
                                // Baqi screens ke liye simple icon
                                Icon(screen.icon, contentDescription = null)
                            }
                            // Badge Logic End
                        },
                        selected = currentDestination?.hierarchy?.any { it.route == screen.route } == true,
                        onClick = {
                            navController.navigate(screen.route) {
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = Color(0xFF2C8E88),
                            selectedTextColor = Color(0xFF2C8E88),
                            indicatorColor = Color(0xFF2C8E88).copy(alpha = 0.1f)
                        )
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(modifier = Modifier.padding(innerPadding)) {
            BottomNavGraph(navController = navController, viewModel = viewModel, mainNavController)
        }
    }
}