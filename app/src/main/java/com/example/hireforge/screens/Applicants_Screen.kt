package com.example.hireforge.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBackIosNew
//import androidx.compose.material.icons.Icons
//import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.HistoryEdu
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.PersonSearch
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.StarOutline
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButtonDefaults.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.Icon
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.hireforge.tables.ApplicationEntity
import com.example.hireforge.tables.UserEntity
import com.example.hireforge.utils.MainViewModel
import com.google.firebase.auth.FirebaseAuth

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun JobApplicantsScreen(jobId: String, viewModel: MainViewModel, navController: NavController) {
    val applicants by viewModel.getApplicantsForJob(jobId).collectAsState(initial = emptyList())

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Applicants", fontWeight = FontWeight.ExtraBold, fontSize = 20.sp)
                        Text("${applicants.size} Candidates found", fontSize = 12.sp, color = Color.Gray, fontWeight = FontWeight.Normal)
                    }
                },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(androidx.compose.material.icons.Icons.Default.ArrowBackIosNew, contentDescription = null)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
            )
        },
        containerColor = Color(0xFFF8F9FA) // Light Background
    ) { padding ->
        if (applicants.isEmpty()) {
            Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(androidx.compose.material.icons.Icons.Default.PersonSearch, null, modifier = Modifier.size(80.dp), tint = Color.LightGray)
                    Spacer(Modifier.height(16.dp))
                    Text("No applicants yet", fontWeight = FontWeight.Bold, color = Color.Gray)
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(applicants) { applicant ->
                    ApplicantCard(user = applicant, navController = navController)
                }
            }
        }
    }
}

@Composable
fun ApplicantCard(user: UserEntity, navController: NavController) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            // --- TOP HEADER: Profile & Chat ---
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(54.dp)
                            .clip(androidx.compose.foundation.shape.CircleShape)
                            .background(BrandColor.copy(alpha = 0.1f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = user.name.take(1).uppercase(),
                            color = BrandColor,
                            fontWeight = FontWeight.Bold,
                            fontSize = 22.sp
                        )
                    }

                    Spacer(modifier = Modifier.width(16.dp))

                    Column {
                        Text(user.name, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp)
                        Text(user.email, fontSize = 13.sp, color = Color.Gray)
                    }
                }

                IconButton(
                    onClick = {
                        val currentUserId = FirebaseAuth.getInstance().currentUser?.uid ?: ""
                        val seekerId = user.userId
                        val chatId = if (currentUserId < seekerId) "${currentUserId}_${seekerId}" else "${seekerId}_${currentUserId}"
                        navController.navigate("chat_detail/$chatId/$seekerId/${user.name}")
                    },
                    modifier = Modifier
                        .clip(RoundedCornerShape(14.dp))
                        .background(BrandColor)
                        .size(46.dp)
                ) {
                    Icon(Icons.Default.Chat, "Chat", tint = Color.White, modifier = Modifier.size(22.dp))
                }
            }

            Spacer(modifier = Modifier.height(20.dp))
            androidx.compose.material3.HorizontalDivider(color = Color(0xFFF1F1F1))
            Spacer(modifier = Modifier.height(20.dp))

            // --- VERTICAL DATA SECTION ---
            // Ab saari details line-by-line aayengi taake lamba text bhi fit ho sakay
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                VerticalInfoRow(label = "Education", value = user.education, icon = Icons.Default.School)
                VerticalInfoRow(label = "Experience", value = user.experience, icon = Icons.Default.HistoryEdu)
                VerticalInfoRow(label = "Key Skills", value = user.skills, icon = Icons.Default.StarOutline)
                VerticalInfoRow(label = "Location", value = user.city, icon = Icons.Default.LocationOn)
            }

            // --- BIO SECTION ---
            if (user.bio.isNotEmpty()) {
                Spacer(modifier = Modifier.height(20.dp))
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color(0xFFF8F9FA))
                        .padding(16.dp)
                ) {
                    Text(
                        "Professional Summary",
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        color = BrandColor,
                        letterSpacing = 0.5.sp
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = user.bio,
                        fontSize = 14.sp,
                        color = Color.DarkGray,
                        lineHeight = 20.sp
                    )
                }
            }
        }
    }
}

// Helper for Vertical Stacked Rows
@Composable
fun VerticalInfoRow(label: String, value: String, icon: androidx.compose.ui.graphics.vector.ImageVector) {
    Row(
        verticalAlignment = Alignment.Top,
        modifier = Modifier.fillMaxWidth()
    ) {
        Box(
            modifier = Modifier
                .size(32.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(Color(0xFFF1F1F1)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, null, tint = BrandColor, modifier = Modifier.size(18.dp))
        }

        Spacer(modifier = Modifier.width(14.dp))

        Column {
            Text(
                text = label,
                fontSize = 11.sp,
                color = Color.Gray,
                fontWeight = FontWeight.Medium
            )
            Text(
                text = if (value.isEmpty()) "Not provided" else value,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color.Black,
                lineHeight = 18.sp
            )
        }
    }
}