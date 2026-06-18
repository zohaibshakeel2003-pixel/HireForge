package com.example.hireforge.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.example.hireforge.R
import com.example.hireforge.components.HireForgePopup
import com.example.hireforge.components.LoadingOverlay
import com.example.hireforge.utils.MainViewModel
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.UserProfileChangeRequest

@Composable
fun SignupScreen(
    navController: NavHostController,
    viewModel: MainViewModel,
    onShowPopup: (String, Boolean) -> Unit
) {
    var fullName by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var isEmployer by remember { mutableStateOf(false) }

    val roleText = if (isEmployer) "Employer" else "Job Seeker"
    val isLoading by viewModel.isLoading
    val tealColor = Color(0xFF2C8E88)

    Box(modifier = Modifier.fillMaxSize().background(Color.White)) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 30.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Spacer(modifier = Modifier.height(60.dp))

            // 1. App Logo (Optional but recommended for branding)
            Image(
                painter = painterResource(id = R.drawable.hireforge_logo),
                contentDescription = null,
                modifier = Modifier.size(100.dp)
            )

            Spacer(modifier = Modifier.height(16.dp))

            // 2. Header
            Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = Alignment.Start) {
                Text(
                    text = "Create Account",
                    fontSize = 32.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = tealColor
                )
                Text(
                    text = "Start your journey with HireForge",
                    fontSize = 16.sp,
                    color = Color.Gray,
                    modifier = Modifier.padding(bottom = 32.dp)
                )
            }

            // 3. Full Name Field
            OutlinedTextField(
                value = fullName,
                onValueChange = { fullName = it },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("Full Name", color = Color.Gray) },
                leadingIcon = { Icon(Icons.Default.Person, contentDescription = null, tint = tealColor) },
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    unfocusedContainerColor = Color(0xFFF8F9FA),
                    focusedContainerColor = Color.White,
                    unfocusedBorderColor = Color(0xFFE0E0E0),
                    focusedBorderColor = tealColor
                ),
                singleLine = true
            )

            Spacer(modifier = Modifier.height(12.dp))

            // 4. Email Field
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
                    focusedBorderColor = tealColor
                ),
                singleLine = true
            )

            Spacer(modifier = Modifier.height(12.dp))

            // 5. Password Field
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
                    focusedBorderColor = tealColor
                ),
                singleLine = true
            )

            Spacer(modifier = Modifier.height(24.dp))

            // 6. Role Selection Switch (Modern Look)
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = Color(0xFFF8F9FA),
                border = BorderStroke(1.dp, Color(0xFFE0E0E0))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text("Account Type", fontSize = 12.sp, color = Color.Gray)
                        Text(roleText, fontWeight = FontWeight.Bold, color = tealColor, fontSize = 16.sp)
                    }
                    Switch(
                        checked = isEmployer,
                        onCheckedChange = { isEmployer = it },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = tealColor,
                            uncheckedThumbColor = Color.Gray,
                            uncheckedTrackColor = Color(0xFFE0E0E0)
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            // 7. Signup Button
            Button(
                onClick = {
                    if (fullName.trim().isNotEmpty() && email.trim().isNotEmpty() && password.trim().isNotEmpty()) {
                        viewModel.setLoading(true)
                        handleSignup(
                            name = fullName,
                            email = email,
                            pass = password,
                            role = roleText,
                            onSuccess = { userId ->
                                viewModel.saveInitialSignupData(userId, email, roleText, fullName)
                                viewModel.setLoading(false)
                                onShowPopup("Account Created Successfully!", true)
                            },
                            onShowPopup = { errorMsg ->
                                viewModel.setLoading(false)
                                onShowPopup(errorMsg, false)
                            }
                        )
                    } else {
                        onShowPopup("Please fill all fields", false)
                    }
                },
                modifier = Modifier.fillMaxWidth().height(56.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = tealColor)
            ) {
                Text("Join HireForge", fontWeight = FontWeight.Bold, fontSize = 18.sp)
            }

            Spacer(modifier = Modifier.height(20.dp))

            // 8. Footer Login Link
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Already have an account?", color = Color.Gray)
                TextButton(onClick = { navController.navigate("login") }) {
                    Text("Login", fontWeight = FontWeight.Bold, color = tealColor)
                }
            }

            Spacer(modifier = Modifier.height(40.dp))
        }

        if (isLoading) {
            LoadingOverlay()
        }
    }
}

fun handleSignup(
    name: String, email: String, pass: String, role: String,
    onSuccess: (String) -> Unit, // User ID return karein
    onShowPopup: (String) -> Unit
) {
    val auth = FirebaseAuth.getInstance()

    auth.createUserWithEmailAndPassword(email, pass)
        .addOnCompleteListener { task ->
            if (task.isSuccessful) {
                val user = auth.currentUser
                val userId = user?.uid ?: ""

                // 1. Pehle Display Name update karein
                val profileUpdates = UserProfileChangeRequest.Builder()
                    .setDisplayName(name)
                    .build()

                user?.updateProfile(profileUpdates)?.addOnCompleteListener {
                    // Chahay name update ho ya na ho, hum Room mein data save lazmi karein ge
                    onSuccess(userId)
                }
            } else {
                onShowPopup("Error: ${task.exception?.message}")
            }
        }
}

//@Preview(showBackground = true)
//@Composable
//fun SignupScreenPreview() {
//    SignupScreen(onSignupClick = { _, _, _, _ -> }, navController = navController)
//}