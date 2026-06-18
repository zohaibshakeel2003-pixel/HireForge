package com.example.hireforge.screens

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.example.hireforge.R
import com.example.hireforge.components.HireForgePopup
import com.example.hireforge.components.LoadingOverlay
import com.example.hireforge.ui.theme.HireForgeTheme
import com.example.hireforge.utils.MainViewModel
import com.google.firebase.auth.FirebaseAuth


@Composable
fun LoginScreen(navController: NavHostController, viewModel: MainViewModel) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var popupMessage by remember { mutableStateOf("") }
    var isSuccessAction by remember { mutableStateOf(false) }
    val isLoading by viewModel.isLoading

    val tealColor = Color(0xFF2C8E88)

    if (popupMessage.isNotEmpty()) {
        HireForgePopup(
            message = popupMessage,
            isSuccess = isSuccessAction,
            onDismiss = {
                if (isSuccessAction) {
                    // Logic remains same
                    navController.navigate("home_screen") {
                        popUpTo("login_screen") { inclusive = true }
                    }
                }
                popupMessage = ""
            }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 30.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        // 1. Logo Section
        Image(
            painter = painterResource(id = R.drawable.hireforge_logo),
            contentDescription = "App Logo",
            modifier = Modifier
                .size(120.dp)
                .padding(bottom = 16.dp)
        )

        // 2. Welcome Header
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.Start
        ) {
            Text(
                text = "Welcome Back!",
                fontSize = 32.sp,
                fontWeight = FontWeight.ExtraBold,
                color = tealColor
            )
            Text(
                text = "Continue your journey to success",
                fontSize = 16.sp,
                color = Color.Gray,
                modifier = Modifier.padding(bottom = 32.dp)
            )
        }

        // 3. Email Input
        OutlinedTextField(
            value = email,
            onValueChange = { email = it },
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text("Email Address", color = Color.Gray) },
            leadingIcon = { Icon(Icons.Default.Email, contentDescription = null, tint = tealColor) },
            shape = RoundedCornerShape(16.dp),
            colors = OutlinedTextFieldDefaults.colors(
                unfocusedContainerColor = Color(0xFFF8F9FA),
                focusedContainerColor = Color.White,
                unfocusedBorderColor = Color(0xFFE0E0E0),
                focusedBorderColor = tealColor,
                cursorColor = tealColor
            ),
            singleLine = true
        )

        Spacer(modifier = Modifier.height(16.dp))

        // 4. Password Input
        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text("Password", color = Color.Gray) },
            leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null, tint = tealColor) },
            visualTransformation = PasswordVisualTransformation(),
            shape = RoundedCornerShape(16.dp),
            colors = OutlinedTextFieldDefaults.colors(
                unfocusedContainerColor = Color(0xFFF8F9FA),
                focusedContainerColor = Color.White,
                unfocusedBorderColor = Color(0xFFE0E0E0),
                focusedBorderColor = tealColor,
                cursorColor = tealColor
            ),
            singleLine = true
        )

        Spacer(modifier = Modifier.height(32.dp))

        // 5. Login Button
        Button(
            onClick = {
                if (email.isNotEmpty() && password.isNotEmpty()) {
                    viewModel.setLoading(true)
                    handleLogin(
                        email = email,
                        pass = password,
                        onSuccess = {
                            val userId = FirebaseAuth.getInstance().currentUser?.uid ?: ""
                            viewModel.getUserRole(userId) { role ->
                                viewModel.setLoading(false)
                                if (role == "Employer") {
                                    navController.navigate("employer_main") {
                                        popUpTo("login") { inclusive = true }
                                    }
                                } else {
                                    navController.navigate("seeker_main_flow") {
                                        popUpTo("login") { inclusive = true }
                                    }
                                }
                            }
                            isSuccessAction = true
                        },
                        onShowPopup = { message, success ->
                            viewModel.setLoading(false)
                            popupMessage = message
                            isSuccessAction = success
                        }
                    )
                } else {
                    popupMessage = "Please fill all fields!"
                    isSuccessAction = false
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = tealColor)
        ) {
                Text("Login", fontSize = 18.sp, fontWeight = FontWeight.Bold)
        }

        Spacer(modifier = Modifier.height(24.dp))

        // 6. Footer
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("New to HireForge?", color = Color.Gray)
            TextButton(onClick = { navController.navigate("signup") }) {
                Text(
                    text = "Sign Up",
                    fontWeight = FontWeight.Bold,
                    color = tealColor
                )
            }
        }
    }
    if (isLoading) {
        LoadingOverlay()
    }
}
fun handleLogin(
    email: String,
    pass: String,
    onSuccess: () -> Unit,
    onShowPopup: (String, Boolean) -> Unit
) {
    val auth = FirebaseAuth.getInstance()

    auth.signInWithEmailAndPassword(email, pass)
        .addOnCompleteListener { task ->
            if (task.isSuccessful) {
                onSuccess()
            } else {
                // Error handling
                val errorMessage = task.exception?.message ?: "Login failed"
                onShowPopup(errorMessage, false)
            }
        }
}

//@Preview(showBackground = true)
//@Composable
//fun LoginScreenPreview() {
//    HireForgeTheme {
//        LoginScreen(navController)
//    }
//}