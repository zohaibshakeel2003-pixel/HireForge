package com.example.hireforge.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.hireforge.R // Apni R file import karein
import com.example.hireforge.components.HireForgePopup
import com.example.hireforge.tables.JobEntity
import com.example.hireforge.ui.theme.HireForgeTheme
import com.example.hireforge.utils.MainViewModel
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.launch

// Brand Color from your Image
val BrandColor = Color(0xFF2C8E88)
val LightGreyBg = Color(0xFFF5F7F9)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun JobSeekerHomeScreen(
    navController: NavController,
    viewModel: MainViewModel
) {
    var showWelcomePopup by remember { mutableStateOf(!viewModel.hasShownWelcomePopup.value) }

    LaunchedEffect(Unit) {
        if(!viewModel.hasShownWelcomePopup.value) {
            showWelcomePopup = true
        }

    }

    if (showWelcomePopup) {
        HireForgePopup(
            message = "Welcome! Find your dream job today.",
            isSuccess = true,
            onDismiss = { showWelcomePopup = false
                viewModel.hasShownWelcomePopup.value = true}
        )
    }
    // States
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    var showFilterSheet by remember { mutableStateOf(false) }
    var isDarkTheme by remember { mutableStateOf(false) }

    // Data from ViewModel
    val jobsList by viewModel.filteredJobs.collectAsState(initial = emptyList())
    val searchQuery = viewModel.searchQuery.value

    // User Data
    val currentUser = FirebaseAuth.getInstance().currentUser
    val userName = currentUser?.displayName ?: "User"
    val userEmail = currentUser?.email ?: "No Email"

    // Sidebar (Drawer) Setup
    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet {
                Spacer(Modifier.height(24.dp))
                Text("HireForge Menu", modifier = Modifier.padding(16.dp), style = MaterialTheme.typography.headlineSmall)
                HorizontalDivider()
                NavigationDrawerItem(
                    label = { Text("Logout") },
                    selected = false,
                    onClick = {
                        FirebaseAuth.getInstance().signOut()
                        navController.navigate("login")
                    },
                    icon = { Icon(Icons.Default.ExitToApp, null) }
                )
            }
        }
    ) {
        Scaffold(
            topBar = {
                CustomTopBar(
                    userName = userName,
                    userEmail = userEmail,
                    onMenuClick = { scope.launch { drawerState.open() } },
                )
            },
            containerColor = if (isDarkTheme) Color.Black else LightGreyBg
        ) { paddingValues ->

            // Main Content
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(horizontal = 20.dp)
            ) {
                // 1. Search & Filter Section
                item {
                    Spacer(modifier = Modifier.height(16.dp))
                    Column(modifier = Modifier.padding(bottom = 16.dp)) {
                        Text(
                            text = "Hello, $userName 👋",
                            style = MaterialTheme.typography.bodyLarge.copy(color = Color.Gray)
                        )
                        Text(
                            text = "Find your perfect job",
                            style = MaterialTheme.typography.headlineSmall.copy(
                                fontWeight = FontWeight.Bold,
                                color = Color.Black
                            )
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        // Search Bar
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { viewModel.searchQuery.value = it},
                            modifier = Modifier
                                .weight(1f)
                                .background(Color.White, RoundedCornerShape(12.dp)),
                            placeholder = { Text("Search here...") },
                            leadingIcon = { Icon(Icons.Default.Search, null, tint = Color.Gray) },
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                unfocusedBorderColor = Color.Transparent,
                                focusedBorderColor = BrandColor
                            )
                        )

                        Spacer(modifier = Modifier.width(12.dp))

                        // Filter Button (Teal Box)
                        Box(
                            modifier = Modifier
                                .size(56.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(BrandColor)
                                .clickable { showFilterSheet = true },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.FilterList, // Add a filter icon to drawables or use Icons.Default.List
                                contentDescription = "Filter",
                                tint = Color.White
                            )
                        }
                    }
                }

                // 2. Popular Jobs (Horizontal Scroll)
                item {
                    Spacer(modifier = Modifier.height(24.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Popular Jobs", style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold))
                        Text("Show All", color = MaterialTheme.colorScheme.onSurface, fontSize = 14.sp)
                    }
                    Spacer(modifier = Modifier.height(16.dp))

                    if (jobsList.isEmpty()) {
                        EmptyStateMessage("No popular jobs right now.")
                    } else {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                            // Showing first 5 as "Popular" for demo
                            items(jobsList.take(5)) { job ->
                                PopularJobCard(job, onJobClick = { selectedJob ->
                                    navController.navigate("job_detail/${selectedJob.jobId}")
                                })
                            }
                        }
                    }
                }

                // 3. Recent/All Jobs (Vertical List)
                item {
                    Spacer(modifier = Modifier.height(24.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Recent Post", style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold))
                        Text("Show All", color = MaterialTheme.colorScheme.onSurface, fontSize = 14.sp)
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                }

                if (jobsList.isEmpty()) {
                    item { EmptyStateMessage("No jobs found matching your criteria.") }
                } else {
                    items(jobsList) { job ->
                        RecentJobRow(job, onJobClick = { selectedJob ->
                            navController.navigate("job_detail/${selectedJob.jobId}")
                        })
                        Spacer(modifier = Modifier.height(12.dp))
                    }
                }

                // Bottom padding
                item { Spacer(modifier = Modifier.height(80.dp)) }
            }
        }
    }

    // Filter Bottom Sheet Logic
    if (showFilterSheet) {
        FilterBottomSheet(
            viewModel = viewModel,
            onDismiss = { showFilterSheet = false }
        )
    }
}

// --- COMPONENT 1: Custom Top Bar ---
@Composable
fun CustomTopBar(
    userName: String,
    userEmail: String,
    onMenuClick: () -> Unit,
) {
    var menuExpanded by remember { mutableStateOf(false) }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 16.dp, start = 20.dp, end = 20.dp, bottom = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Left: Sidebar Button
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(BrandColor)
                .clickable { onMenuClick() },
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Default.Menu, contentDescription = "Menu", tint = Color.White)
        }

        // --- BRANDING SECTION (Logo + Name) ---
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier.weight(1f) // Center mein jagah le lega
        ) {
            Image(
                painter = painterResource(id = R.drawable.hireforge_logo), // Apna logo resource use karein
                contentDescription = null,
                modifier = Modifier.size(32.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "HireForge",
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.ExtraBold,
                    color = BrandColor,
                    letterSpacing = 0.5.sp
                )
            )
        }

        // Right side: Profile
        Box {
            Surface(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .clickable { menuExpanded = true }
                    .border(1.dp, BrandColor.copy(alpha = 0.2f), CircleShape),
                color = BrandColor
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = userName.take(1).uppercase(),
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White
                    )
                }
            }

            // Dropdown Menu (Wahi purana logic)
            DropdownMenu(
                expanded = menuExpanded,
                onDismissRequest = { menuExpanded = false },
                modifier = Modifier.background(Color.White)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(userName, fontWeight = FontWeight.Bold)
                    Text(userEmail, style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                    Spacer(modifier = Modifier.height(8.dp))
                    HorizontalDivider()
                    TextButton(onClick = { menuExpanded = false }) {
                        Text("View Profile", color = BrandColor)
                    }
                }
            }
        }
    }
}

// --- COMPONENT 2: Popular Job Card (Horizontal) ---
@Composable
fun PopularJobCard(job: JobEntity, onJobClick: (JobEntity) -> Unit) {
    Card(
        modifier = Modifier
            .width(280.dp) // Thora sa width barha di
            .height(180.dp)
            .clickable { onJobClick(job) },
        shape = RoundedCornerShape(24.dp),
        // Gradient background ke liye hum colors ko background modifier mein handle karenge
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    brush = androidx.compose.ui.graphics.Brush.linearGradient(
                        colors = listOf(BrandColor, Color(0xFF1D635F)) // Darker Teal to Brand Teal
                    )
                )
                .padding(20.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Header: Logo & Favorite
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Glassy Logo Background
                Box(
                    modifier = Modifier
                        .size(45.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color.White.copy(alpha = 0.2f)), // Glass effect
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = job.title.take(1).uppercase(),
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        fontSize = 20.sp
                    )
                }

                // Favorite Icon
                Icon(
                    imageVector = Icons.Default.Favorite,
                    contentDescription = null,
                    tint = Color.White.copy(alpha = 0.8f),
                    modifier = Modifier.size(24.dp)
                )
            }

            // Body: Job Info
            Column {
                Text(
                    text = job.title,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    maxLines = 1
                )
                Text(
                    text = job.employerName,
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White.copy(alpha = 0.7f)
                )
            }

            // Footer: Salary & Location
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                // Salary Tag
                Surface(
                    color = Color.White.copy(alpha = 0.2f),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = "$${job.salary}/m",
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        fontSize = 14.sp
                    )
                }

                // Location
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.LocationOn,
                        contentDescription = null,
                        tint = Color.White.copy(alpha = 0.7f),
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = job.city,
                        color = Color.White.copy(alpha = 0.7f),
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(start = 2.dp)
                    )
                }
            }
        }
    }
}

// --- COMPONENT 3: Recent Job Row (Vertical) ---
@Composable
fun RecentJobRow(job: JobEntity, onJobClick: (JobEntity) -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(100.dp) // Thori height barha di hai taake details fit ho saken
            .padding(vertical = 4.dp)
            .clickable { onJobClick(job) },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(2.dp) // Slight shadow for depth
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Logo / Initial
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFFF0F0F0)), // Light background for logo area
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = job.title.take(1).uppercase(),
                    color = Color(0xFF2C8E88),
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 20.sp
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            // Details
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = job.title,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    maxLines = 1
                )

                // Employer Name
                Text(
                    text = job.employerName,
                    color = Color(0xFF2C8E88), // Brand color for employer
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium
                )

                // City & Job Type
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.LocationOn,
                        contentDescription = null,
                        tint = Color.Gray,
                        modifier = Modifier.size(12.dp)
                    )
                    Text(
                        text = " ${job.city} • Full Time",
                        color = Color.Gray,
                        fontSize = 12.sp
                    )
                }
            }

            // Salary Section
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "$${job.salary}",
                    fontWeight = FontWeight.Bold,
                    color = Color.Black,
                    fontSize = 16.sp
                )
                Text(
                    text = "/month",
                    color = Color.Gray,
                    fontSize = 10.sp
                )
            }
        }
    }
}


// --- COMPONENT 4: Filter Bottom Sheet ---
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FilterBottomSheet(viewModel: MainViewModel, onDismiss: () -> Unit) {
    ModalBottomSheet(onDismissRequest = { onDismiss() }) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp)
        ) {
            Text("Filter Jobs", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(16.dp))

            // City Filter
            OutlinedTextField(
                value = viewModel.selectedCity.value ?: "",
                onValueChange = { viewModel.selectedCity.value = it },
                label = { Text("City") },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Salary Filter
            var salaryText by remember { mutableStateOf(viewModel.minSalary.value?.toString() ?: "") }
            OutlinedTextField(
                value = salaryText,
                onValueChange = {
                    salaryText = it
                    viewModel.minSalary.value = it.toDoubleOrNull()
                },
                label = { Text("Min Salary") },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = {
//                    viewModel.applyFilters()
                    onDismiss()
                },
                modifier = Modifier.fillMaxWidth().height(50.dp),
                colors = ButtonDefaults.buttonColors(containerColor = BrandColor)
            ) {
                Text("Apply Filter")
            }
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

// --- Helper: Empty State ---
@Composable
fun EmptyStateMessage(msg: String) {
    Column(
        modifier = Modifier.fillMaxWidth().padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(Icons.Default.Info, null, tint = Color.Gray, modifier = Modifier.size(40.dp))
        Spacer(modifier = Modifier.height(8.dp))
        Text(msg, color = Color.Gray)
    }
}