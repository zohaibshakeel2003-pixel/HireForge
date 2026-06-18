package com.example.hireforge.screens

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.ChatBubble
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Work
import androidx.compose.ui.graphics.vector.ImageVector

sealed class BottomBarScreen(
    val route: String,
    val title: String,
    val icon: ImageVector
) {
    object Home : BottomBarScreen("home", "Home", Icons.Default.Home)
    object Chat : BottomBarScreen("chat_list", "Chat", Icons.Default.ChatBubble)
    object Applications : BottomBarScreen("applications", "Applied", Icons.Default.History)
    object Profile : BottomBarScreen("profile", "Profile", Icons.Default.Person)
}

sealed class EmployerBottomScreen(val route: String, val title: String, val icon: ImageVector) {
    object Home : EmployerBottomScreen("emp_home", "My Jobs", Icons.Default.Work)
    object Chat : EmployerBottomScreen("emp_chat", "Messages", Icons.Default.Chat)
    object Profile : EmployerBottomScreen("emp_profile", "Profile", Icons.Default.Person)
}