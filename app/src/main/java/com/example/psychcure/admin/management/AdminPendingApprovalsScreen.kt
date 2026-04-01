package com.example.psychcure.admin.management

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.automirrored.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.draw.clip
import com.example.psychcure.network.NetworkClient
import com.example.psychcure.network.ApproveStudentRequest
import com.example.psychcure.network.StudentApprovalData
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminPendingApprovalsScreen(
    onBackClick: () -> Unit = {}
) {
    val textDark = com.example.psychcure.ui.theme.PsychCureDark
    val bodyGray = Color(0xFF556970)
    val screenBg = com.example.psychcure.ui.theme.PsychCureBackground

    var pendingStudents by remember { mutableStateOf<List<StudentApprovalData>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        try {
            val response = NetworkClient.apiService.getPendingStudents()
            if (response.isSuccessful && response.body()?.status == "success") {
                pendingStudents = response.body()?.students ?: emptyList()
            } else {
                errorMessage = "Failed to load students"
            }
        } catch (e: Exception) {
            errorMessage = e.message
        } finally {
            isLoading = false
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Pending Approvals", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = textDark) },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = textDark)
                    }
                },
                actions = {
                    if (pendingStudents.isNotEmpty()) {
                        Box(
                            modifier = Modifier
                                .padding(end = 16.dp)
                                .size(24.dp)
                                .background(Color(0xFFF3E5F5), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("${pendingStudents.size}", color = com.example.psychcure.ui.theme.PsychCurePrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
            )
        },
        containerColor = screenBg
    ) { paddingValues ->
        Box(modifier = Modifier.fillMaxSize().padding(paddingValues)) {
            if (isLoading) {
                CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
            } else if (errorMessage != null) {
                Text(errorMessage!!, color = Color.Red, modifier = Modifier.align(Alignment.Center))
            } else if (pendingStudents.isEmpty()) {
                Text("No pending approvals", color = bodyGray, modifier = Modifier.align(Alignment.Center))
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    items(pendingStudents) { student ->
                        var showIdDialog by remember { mutableStateOf(false) }
                        
                        if (showIdDialog) {
                            StudentIdDialog(
                                student = student,
                                onDismiss = { showIdDialog = false }
                            )
                        }

                        PendingApprovalCard(
                            name = student.full_name,
                            id = student.student_id,
                            dept = student.department,
                            year = student.year,
                            profileImageUrl = student.profile_image_url,
                            onViewId = { showIdDialog = true },
                            onApprove = {
                                scope.launch {
                                    try {
                                        NetworkClient.apiService.approveStudent(ApproveStudentRequest(student.id))
                                        pendingStudents = pendingStudents.filter { it.id != student.id }
                                    } catch (e: Exception) {}
                                }
                            },
                            onReject = {
                                scope.launch {
                                    try {
                                        // For now, rejection can just remove it from local list if no reject API exists.
                                        // Or we could create a 'reject_student' API later as per requirements.
                                        pendingStudents = pendingStudents.filter { it.id != student.id }
                                    } catch (e: Exception) {}
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun StudentIdDialog(student: StudentApprovalData, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Close") }
        },
        title = { Text("Student Identity Verification") },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Mock ID Card
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFE3F2FD))
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(80.dp)
                                .background(Color.White, RoundedCornerShape(8.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Person, contentDescription = null, modifier = Modifier.size(40.dp), tint = Color.LightGray)
                        }
                        Spacer(modifier = Modifier.width(16.dp))
                        Column {
                            Text(student.full_name, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                            Text("ID: ${student.student_id}", fontSize = 13.sp)
                            Text(student.department, fontSize = 13.sp)
                            Text(student.year, fontSize = 13.sp)
                            Spacer(modifier = Modifier.height(8.dp))
                            Text("UNIVERSITY STUDENT ID", fontWeight = FontWeight.Black, fontSize = 10.sp, color = Color.Gray)
                        }
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
                Text("Verification image would appear here in a real deployment.", fontSize = 12.sp, color = Color.Gray)
            }
        }
    )
}

@Composable
fun PendingApprovalCard(
    name: String,
    id: String,
    dept: String,
    year: String,
    profileImageUrl: String? = null,
    onViewId: () -> Unit = {},
    onApprove: () -> Unit = {},
    onReject: () -> Unit = {}
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier.size(50.dp).clip(CircleShape).background(Color(0xFFE8EAF6)),
                    contentAlignment = Alignment.Center
                ) {
                    if (!profileImageUrl.isNullOrEmpty() && profileImageUrl != "default_profile.jpg") {
                        AsyncImage(
                            model = "http://172.29.206.34:5000$profileImageUrl",
                            contentDescription = "Student Profile",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        Text(name.take(1), fontWeight = FontWeight.Bold, color = com.example.psychcure.ui.theme.PsychCurePrimary)
                    }
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(name, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color(0xFF0F2630))
                    Text(id, fontSize = 13.sp, color = Color.Gray)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("$dept  •  $year", fontSize = 13.sp, color = Color.Gray)
                }
                Surface(
                    color = Color(0xFFF1F3F4),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier
                        .size(56.dp)
                        .clickable { onViewId() }
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Default.Image, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(20.dp))
                            Text("View ID", fontSize = 9.sp, color = Color.Gray)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedButton(
                    onClick = onReject,
                    modifier = Modifier.weight(1f).height(48.dp),
                    shape = RoundedCornerShape(12.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFF48FB1)),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFC2185B))
                ) {
                    Icon(Icons.Default.Close, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Reject", fontWeight = FontWeight.Bold)
                }

                Button(
                    onClick = onApprove,
                    modifier = Modifier.weight(1f).height(48.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = com.example.psychcure.ui.theme.PsychCurePrimary)
                ) {
                    Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Approve", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun AdminPendingApprovalsScreenPreview() {
    AdminPendingApprovalsScreen()
}
