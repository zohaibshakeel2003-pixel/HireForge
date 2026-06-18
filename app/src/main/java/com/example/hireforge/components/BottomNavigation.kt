package com.example.hireforge.components

import androidx.compose.runtime.Composable
import androidx.navigation.NavController
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.example.hireforge.screens.BottomBarScreen
import com.example.hireforge.screens.ChatListScreen
import com.example.hireforge.screens.JobSeekerHomeScreen
import com.example.hireforge.screens.MyApplicationsScreen
import com.example.hireforge.screens.ProfileScreen
import com.example.hireforge.utils.MainViewModel

@Composable
fun BottomNavGraph(navController: NavHostController, viewModel: MainViewModel,mainNavController: NavController) {
    NavHost(
        navController = navController,
        startDestination = BottomBarScreen.Home.route
    ) {
        composable(route = BottomBarScreen.Home.route) {
            JobSeekerHomeScreen(mainNavController,viewModel) // Aapki Home Screen
        }
        composable(route = BottomBarScreen.Chat.route) {
            ChatListScreen(viewModel, mainNavController) // Chat list (abhi banani hai)
        }
        composable(route = BottomBarScreen.Applications.route) {
            MyApplicationsScreen(viewModel, mainNavController) // Jo humne banayi thi
        }
        composable(route = BottomBarScreen.Profile.route) {
            ProfileScreen(viewModel, mainNavController) // Jo humne banayi thi
        }
    }
}