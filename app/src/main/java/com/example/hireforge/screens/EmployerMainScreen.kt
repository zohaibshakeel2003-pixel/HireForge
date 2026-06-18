package com.example.hireforge.screens

import android.net.http.SslCertificate.restoreState
import android.net.http.SslCertificate.saveState
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.hireforge.utils.MainViewModel

@Composable
fun EmployerMainScreen(viewModel: MainViewModel,navController: NavHostController) {
    val bottomNavController = rememberNavController()
    Scaffold(
        bottomBar = {
            NavigationBar(containerColor = Color.White) {
                val navBackStackEntry by bottomNavController.currentBackStackEntryAsState()
                val currentDestination = navBackStackEntry?.destination
                val screens = listOf(EmployerBottomScreen.Home, EmployerBottomScreen.Chat, EmployerBottomScreen.Profile)

                screens.forEach { screen ->
                    NavigationBarItem(
                        selected = currentDestination?.hierarchy?.any { it.route == screen.route } == true,
                        onClick = {
                            bottomNavController.navigate(screen.route) {
                                popUpTo(bottomNavController.graph.findStartDestination().id) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        label = { Text(screen.title) },
                        icon = { Icon(screen.icon, contentDescription = null) }
                    )
                }
            }
        }
    ) { innerPadding ->
        NavHost(bottomNavController, startDestination = EmployerBottomScreen.Home.route, Modifier.padding(innerPadding)) {
            composable(EmployerBottomScreen.Home.route) { EmployerHomeScreen(navController, viewModel) }
            composable(EmployerBottomScreen.Chat.route) { ChatListScreen(viewModel, navController) } // Wahi same ChatListScreen reuse hogi!
            composable(EmployerBottomScreen.Profile.route) { EmployerProfileScreen(viewModel, navController) }
        }
    }
}