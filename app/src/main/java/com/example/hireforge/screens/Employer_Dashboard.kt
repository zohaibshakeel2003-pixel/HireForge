package com.example.hireforge.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.hireforge.components.HireForgePopup
import com.example.hireforge.tables.JobEntity
import com.example.hireforge.utils.MainViewModel
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EmployerHomeScreen(
    navController: NavController,
    viewModel: MainViewModel,
) {
    // Welcome Popup State
    var showWelcomePopup by remember { mutableStateOf(!viewModel.hasShownWelcomePopup.value) }

    LaunchedEffect(Unit) {
        if (!viewModel.hasShownWelcomePopup.value) {
            showWelcomePopup = true
        }
    }

    if (showWelcomePopup) {
        HireForgePopup(
            message = "Welcome back, Employer! Manage your jobs here.",
            isSuccess = true,
            onDismiss = {
                showWelcomePopup = false
                viewModel.hasShownWelcomePopup.value = true
            }
        )
    }

    val scope = rememberCoroutineScope()
    val sheetState = rememberModalBottomSheetState()
    var isSheetOpen by remember { mutableStateOf(false) }
    val currentUser = FirebaseAuth.getInstance().currentUser
    val userName = currentUser?.displayName ?: "Employer"
    var editingJob by remember { mutableStateOf<JobEntity?>(null) }
    val currentUserId = currentUser?.uid ?: ""

    // Data Observables
    val myJobs by viewModel.getEmployerJobs(currentUserId).collectAsState(initial = emptyList())
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)

    // --- LOGIC: Total Applicants Calculation ---
    // Hum har job ke applicants ko sum up kar rahe hain
    var totalApplicantsSum = 0
    myJobs.forEach { job ->
        val count by viewModel.getApplicantCount(job.jobId.toString()).collectAsState(initial = 0)
        totalApplicantsSum += count
    }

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
            floatingActionButton = {
                ExtendedFloatingActionButton(
                    onClick = {
                        editingJob = null
                        isSheetOpen = true
                    },
                    containerColor = BrandColor,
                    contentColor = Color.White,
                    shape = RoundedCornerShape(16.dp),
                    icon = { Icon(Icons.Default.Add, "Post Job") },
                    text = { Text("Post New Job") }
                )
            },
            topBar = {
                CustomTopBar(
                    userName = userName,
                    userEmail = currentUser?.email ?: "",
                    onMenuClick = { scope.launch { drawerState.open() } },
                )
            },
            containerColor = LightGreyBg
        ) { padding ->
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // --- 1. DASHBOARD HEADER ---
                item {
                    Spacer(modifier = Modifier.height(16.dp))
                    Column {
                        Text(
                            text = "Recruitment Dashboard",
                            style = MaterialTheme.typography.bodyLarge.copy(color = Color.Gray)
                        )
                        Text(
                            text = "Hello, $userName! 👋",
                            style = MaterialTheme.typography.headlineSmall.copy(
                                fontWeight = FontWeight.Bold,
                                color = Color.Black
                            )
                        )
                    }
                }

                // --- 2. LIVE STATISTICS CARDS ---
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        StatCard(
                            modifier = Modifier.weight(1f),
                            title = "Active Jobs",
                            count = myJobs.size.toString(),
                            icon = Icons.Default.WorkOutline
                        )
                    }
                }

                // --- 3. RECENT POSTINGS TITLE ---
                item {
                    Text(
                        text = "My Job Postings",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        modifier = Modifier.padding(top = 8.dp)
                    )
                }

                // --- 4. JOBS LIST ---
                if (myJobs.isEmpty()) {
                    item { EmptyEmployerState() }
                } else {
                    items(myJobs) { job ->
                        EmployerJobCard(
                            job = job,
                            navController = navController,
                            viewModel = viewModel,
                            onEdit = {
                                editingJob = job
                                isSheetOpen = true
                            },
                            onDelete = { viewModel.deleteJob(job) }
                        )
                    }
                }

                item { Spacer(modifier = Modifier.height(100.dp)) }
            }

            // --- POST/EDIT JOB FORM ---
            if (isSheetOpen) {
                ModalBottomSheet(
                    onDismissRequest = {
                        isSheetOpen = false
                        editingJob = null
                    },
                    sheetState = sheetState,
                    containerColor = Color.White
                ) {
                    PostJobForm(
                        existingJob = editingJob,
                        onPostClick = { title, desc, salary, city, category ->
                            if (editingJob != null) {
                                viewModel.updateJob(
                                    editingJob!!.copy(
                                        title = title,
                                        description = desc,
                                        salary = salary,
                                        city = city,
                                        category = category
                                    )
                                )
                            } else {
                                viewModel.postNewJob(title, desc, salary, city, category, userName)
                            }

                            scope.launch { sheetState.hide() }.invokeOnCompletion {
                                isSheetOpen = false
                                editingJob = null
                            }
                        }
                    )
                }
            }
        }
    }
}

// --- HELPER COMPONENTS (Wahi purany modern UI wale) ---

@Composable
fun StatCard(modifier: Modifier, title: String, count: String, icon: androidx.compose.ui.graphics.vector.ImageVector) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Icon(icon, contentDescription = null, tint = BrandColor, modifier = Modifier.size(28.dp))
            Spacer(modifier = Modifier.height(12.dp))
            Text(text = count, fontSize = 24.sp, fontWeight = FontWeight.ExtraBold, color = Color.Black)
            Text(text = title, fontSize = 12.sp, color = Color.Gray, fontWeight = FontWeight.Medium)
        }
    }
}

@Composable
fun EmployerJobCard(
    job: JobEntity,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    navController: NavController,
    viewModel: MainViewModel
) {
    // Har individual card pe bhi applicants count
    val applicantCount by viewModel.getApplicantCount(job.jobId.toString()).collectAsState(initial = 0)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { navController.navigate("job_insights/${job.jobId}") },
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(text = job.title, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    Text(text = "${job.category} • ${job.city}", color = Color.Gray, fontSize = 13.sp)
                }

            }

            Spacer(modifier = Modifier.height(16.dp))
            HorizontalDivider(color = Color(0xFFF1F1F1))
            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text = "$${job.salary}/mo", fontWeight = FontWeight.Bold, color = BrandColor, fontSize = 16.sp)

                Row {
                    IconButton(onClick = onEdit, modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(LightGreyBg)) {
                        Icon(Icons.Default.Edit, null, tint = Color.Gray, modifier = Modifier.size(18.dp))
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    IconButton(onClick = onDelete, modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFFFEBEE))) {
                        Icon(Icons.Default.Delete, null, tint = Color(0xFFE57373), modifier = Modifier.size(18.dp))
                    }
                }
            }
        }
    }
}

@Composable
fun PostJobForm(
    existingJob: JobEntity? = null,
    onPostClick: (String, String, Double, String, String) -> Unit
) {
    var title by remember { mutableStateOf(existingJob?.title ?: "") }
    var category by remember { mutableStateOf(existingJob?.category ?: "") }
    var city by remember { mutableStateOf(existingJob?.city ?: "") }
    var salary by remember { mutableStateOf(existingJob?.salary?.toString() ?: "") }
    var desc by remember { mutableStateOf(existingJob?.description ?: "") }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(24.dp)
            .padding(bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = if (existingJob != null) "Edit Job Post" else "Post a New Job",
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = BrandColor
        )

        OutlinedTextField(
            value = title,
            onValueChange = { title = it },
            label = { Text("Job Title") },
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = category,
            onValueChange = { category = it },
            label = { Text("Category") },
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = city,
            onValueChange = { city = it },
            label = { Text("City") },
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = salary,
            onValueChange = { salary = it },
            label = { Text("Salary ($)") },
            modifier = Modifier.fillMaxWidth(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
        )
        OutlinedTextField(
            value = desc,
            onValueChange = { desc = it },
            label = { Text("Description") },
            modifier = Modifier.fillMaxWidth(),
            minLines = 3
        )

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = {
                if (title.isNotBlank() && salary.isNotBlank()) {
                    onPostClick(title, desc, salary.toDoubleOrNull() ?: 0.0, city, category)
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp),
            colors = ButtonDefaults.buttonColors(containerColor = BrandColor),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text(if (existingJob != null) "Save Changes" else "Post Job", color = Color.White)
        }
    }
}

@Composable
fun EmptyEmployerState() {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(Icons.Default.PostAdd, contentDescription = null, modifier = Modifier.size(100.dp), tint = Color.LightGray)
            Spacer(modifier = Modifier.height(16.dp))
            Text("No active job posts", fontWeight = FontWeight.Bold, color = Color.Gray)
            Text("Tap the + button to create one", color = Color.LightGray)
        }
    }
}