package com.example.hireforge.screens

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.hireforge.tables.UserEntity
import com.example.hireforge.utils.MainViewModel
import com.google.firebase.auth.FirebaseAuth

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(viewModel: MainViewModel, navController: NavController) {
    val context = LocalContext.current
    val userId = FirebaseAuth.getInstance().currentUser?.uid ?: ""
    val userFlow by viewModel.getUserById(userId).collectAsState(initial = null)

    // Editing States (Har field ka alag control)
    var isEditingName by remember { mutableStateOf(false) }
    var isEditingBio by remember { mutableStateOf(false) }
    var isEditingExperience by remember { mutableStateOf(false) }
    var isEditingSkills by remember { mutableStateOf(false) }
    var isEditingEducation by remember { mutableStateOf(false) }
    var isEditingCity by remember { mutableStateOf(false) }
    var isEditingContact by remember { mutableStateOf(false) }
    var isEditingEmail by remember { mutableStateOf(false) }


    // Form States
    var name by remember { mutableStateOf("") }
    var contact by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var bio by remember { mutableStateOf("") }
    var experience by remember { mutableStateOf("") }
    var skills by remember { mutableStateOf("") }
    var education by remember { mutableStateOf("") }
    var city by remember { mutableStateOf("") }


    // Database se data load karna
    LaunchedEffect(userFlow) {
        userFlow?.let {
            if (name.isEmpty()) name = it.name
            if (email.isEmpty()) email = it.email
            if (contact.isEmpty()) contact = it.contact
            if (city.isEmpty()) city = it.city
            if (bio.isEmpty()) bio = it.bio
            if (experience.isEmpty()) experience = it.experience
            if (skills.isEmpty()) skills = it.skills
            if (education.isEmpty()) education = it.education
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("My Profile", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        },
        bottomBar = {
            // Save Changes Button
            Button(
                onClick = {
                        val updatedUser = UserEntity(
                            userId = userId, // FirebaseAuth se li gayi ID
                            email = email,
                            name = name,
                            contact = contact,
                            role = userFlow?.role ?: "Seeker", // Purana role rakhein ya default
                            city = city,
                            bio = bio,
                            experience = experience,
                            skills = skills,
                            education = education
                        )
                        viewModel.updateUser(updatedUser)

                        // Toast Message
                        Toast.makeText(context, "Profile updated successfully!", Toast.LENGTH_SHORT).show()

                        // Editing Modes Off
                        isEditingName = false
                        isEditingContact = false
                        isEditingEmail = false
                        isEditingCity = false
                        isEditingBio = false
                        isEditingExperience = false
                        isEditingSkills = false
                        isEditingEducation = false


                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp)
                    .height(56.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2C8E88)) // Teal Brand Color
            ) {
                Text("Save All Changes", fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Header Image/Icon Section
            item {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.fillMaxWidth().padding(vertical = 20.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(100.dp)
                            .background(Color(0xFF2C8E88).copy(0.1f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if(name.isNotEmpty()) name.take(1).uppercase() else "U",
                            fontSize = 40.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF2C8E88)
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(userFlow?.email ?: "No Email", color = Color.Gray, fontSize = 14.sp)
                    Text(
                        text = "Role: ${userFlow?.role ?: "Seeker"}",
                        fontWeight = FontWeight.Medium,
                        color = Color(0xFF2C8E88)
                    )
                }
            }

            // Cards for each field
            item {
                ProfileFieldCard("Full Name", name, isEditingName, onEditToggle = { isEditingName = !isEditingName }) { name = it }
            }
            item {
                ProfileFieldCard("Email", email, isEditingEmail, onEditToggle = { isEditingEmail = !isEditingEmail }) { email = it }
            }
            item {
                ProfileFieldCard("Contact", contact, isEditingContact, onEditToggle = { isEditingContact = !isEditingContact }) { contact = it }
            }
            item {
                ProfileFieldCard("City", city, isEditingCity, onEditToggle = { isEditingCity = !isEditingCity }) { city = it }
            }
            item {
                ProfileFieldCard("Bio", bio, isEditingBio, onEditToggle = { isEditingBio = !isEditingBio }) { bio = it }
            }
            item {
                ProfileFieldCard("Experience", experience, isEditingExperience, onEditToggle = { isEditingExperience = !isEditingExperience }) { experience = it }
            }
            item {
                ProfileFieldCard("Skills", skills, isEditingSkills, onEditToggle = { isEditingSkills = !isEditingSkills }) { skills = it }
            }
            item {
                ProfileFieldCard("Education", education, isEditingEducation, onEditToggle = { isEditingEducation = !isEditingEducation }) { education = it }
            }


            // Bottom Padding
            item { Spacer(modifier = Modifier.height(80.dp)) }
        }
    }
}

@Composable
fun ProfileFieldCard(
    label: String,
    value: String,
    isEditing: Boolean,
    onEditToggle: () -> Unit,
    onValueChange: (String) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(label, fontWeight = FontWeight.SemiBold, color = Color(0xFF2C8E88), fontSize = 14.sp)
                IconButton(onClick = onEditToggle, modifier = Modifier.size(24.dp)) {
                    Icon(
                        imageVector = if (isEditing) Icons.Default.Check else Icons.Default.Edit,
                        contentDescription = "Action",
                        tint = Color(0xFF2C8E88),
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            if (isEditing) {
                OutlinedTextField(
                    value = value,
                    onValueChange = onValueChange,
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color(0xFF2C8E88),
                        unfocusedBorderColor = Color.LightGray
                    ),
                    singleLine = label == "Full Name"
                )
            } else {
                Text(
                    text = if (value.isEmpty()) "No data entered" else value,
                    style = MaterialTheme.typography.bodyLarge,
                    color = if (value.isEmpty()) Color.LightGray else Color.Black
                )
            }
        }
    }
}