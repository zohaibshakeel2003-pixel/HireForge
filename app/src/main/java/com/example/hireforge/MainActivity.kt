package com.example.hireforge

import JobDetailScreen
import android.R.attr.name
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.hireforge.components.HireForgePopup
import com.example.hireforge.navigation.EmployerHome
import com.example.hireforge.navigation.JobSeekerHome
import com.example.hireforge.navigation.Login
import com.example.hireforge.navigation.Signup
import com.example.hireforge.screens.ChatDetailScreen
import com.example.hireforge.screens.EmployerHomeScreen
import com.example.hireforge.screens.EmployerMainScreen
import com.example.hireforge.screens.JobApplicantsScreen
//import com.example.hireforge.screens.JobDetailScreen
import com.example.hireforge.screens.JobSeekerHomeScreen
import com.example.hireforge.screens.LoginScreen
import com.example.hireforge.screens.SeekerMainScreen
import com.example.hireforge.screens.SignupScreen
import com.example.hireforge.screens.SplashScreen
import com.example.hireforge.screens.handleSignup
import com.example.hireforge.ui.theme.HireForgeTheme
import com.example.hireforge.utils.HireForgeDatabase
import com.example.hireforge.utils.HireForgeRepository
import com.example.hireforge.utils.MainViewModel
import com.example.hireforge.utils.MainViewModelFactory
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()
        setContent {
            HireForgeTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) {innerPadding ->
                    myNavigation(modifier = Modifier.padding(innerPadding))
                }
            }
        }
    }
}

@Composable
fun myNavigation(modifier: Modifier = Modifier)
{
//    val viewModel: MainViewModel = viewModel()
    val context = LocalContext.current
    val database = HireForgeDatabase.getDatabase(context)
    val repository = HireForgeRepository(database.hireForgeDao()) // Apne DAO ka sahi naam likhein

    // Ab factory use karke ViewModel banayein
    val viewModel: MainViewModel = viewModel(
        factory = MainViewModelFactory(repository)
    )
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = "splash_screen", modifier = modifier)
    {
        composable(Login.route)
        {
            LoginScreen(navController, viewModel)
        }
        composable("splash_screen")
        {
            SplashScreen(navController)
        }
        composable(Signup.route) {
            var popupMessage by remember { mutableStateOf("") }
            var isSuccessAction by remember { mutableStateOf(false) }

            // Popup UI yahan rahay ga (Jo aapne likha hai)
            if (popupMessage.isNotEmpty()) {
                HireForgePopup(
                    message = popupMessage,
                    isSuccess = isSuccessAction,
                    onDismiss = {
                        if (isSuccessAction) {
                            navController.navigate(Login.route) {
                                popUpTo(Signup.route) { inclusive = true }
                            }
                        }
                        popupMessage = ""
                    }
                )
            }

            SignupScreen(
                navController = navController,
                viewModel = viewModel,
                onShowPopup = { message, success ->
                    popupMessage = message
                    isSuccessAction = success
                }
            )
        }
        composable(JobSeekerHome.route)
        {
            JobSeekerHomeScreen(
                navController = navController,
                viewModel = viewModel // Wahi purana instance
            )
        }
        // NavHost ke andar ye add karein:
        composable(EmployerHome.route) {
            EmployerHomeScreen(
                navController = navController,
                viewModel = viewModel
            )
        }
        composable(
            route = "job_detail/{jobId}",
            arguments = listOf(navArgument("jobId") { type = NavType.StringType })
        ) { backStackEntry ->
            val jobId = backStackEntry.arguments?.getString("jobId") ?: ""

            // Direct jobId pass karein, screen khud ViewModel se data utha legi
            JobDetailScreen(
                jobId = jobId,
                navController = navController,
                viewModel = viewModel
            )
        }

        // Main Navigation Graph mein
        composable("seeker_main_flow") {
            SeekerMainScreen(viewModel = viewModel,navController) // Ye wahi screen hai jo Bottom Bar handle karti hai
        }

        composable(
            route = "chat_detail/{chatId}/{otherUserId}/{otherUserName}",
            arguments = listOf(
                navArgument("chatId") { type = NavType.StringType },
                navArgument("otherUserId") { type = NavType.StringType },
                navArgument("otherUserName") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val chatId = backStackEntry.arguments?.getString("chatId") ?: ""
            val otherUserId = backStackEntry.arguments?.getString("otherUserId") ?: ""
            val otherUserName = backStackEntry.arguments?.getString("otherUserName") ?: ""

            ChatDetailScreen(
                chatId = chatId,
                otherUserId = otherUserId,
                otherUserName = otherUserName,
                viewModel = viewModel,
                navController = navController
            )
        }
        composable("employer_main") {
            EmployerMainScreen(viewModel,navController)
        }

        composable(
            route = "job_insights/{jobId}",
            arguments = listOf(navArgument("jobId") { type = NavType.StringType })
        ) { backStackEntry ->
            val jobId = backStackEntry.arguments?.getString("jobId") ?: ""
            JobApplicantsScreen(jobId, viewModel, navController)
        }

    }
}
