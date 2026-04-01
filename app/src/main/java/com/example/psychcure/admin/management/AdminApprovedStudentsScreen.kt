package com.example.psychcure.admin.management

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateOf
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.background

import com.example.psychcure.network.NetworkClient
import com.example.psychcure.network.StudentApprovalData
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminApprovedStudentsScreen(
    onBackClick: () -> Unit = {}
) {
    val textDark = com.example.psychcure.ui.theme.PsychCureDark
    val bodyGray = Color(0xFF556970)
    val screenBg = com.example.psychcure.ui.theme.PsychCureBackground

    var searchQuery by remember { mutableStateOf("") }
    var approvedStudents by remember { mutableStateOf<List<StudentApprovalData>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }

    LaunchedEffect(Unit) {
        try {
            val response = NetworkClient.apiService.getApprovedStudents()
            if (response.isSuccessful && response.body()?.status == "success") {
                approvedStudents = response.body()?.students ?: emptyList()
            }
        } catch (_: Exception) { }
        isLoading = false
    }

    val filteredStudents = approvedStudents.filter {
        it.full_name.contains(searchQuery, ignoreCase = true) || it.department.contains(searchQuery, ignoreCase = true)
    }


    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Approved Students", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = textDark) },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = textDark)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
            )
        },
        containerColor = screenBg
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            // Search Bar
            TextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                placeholder = { Text("Search students...", color = Color.LightGray) },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = Color.LightGray) },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(Icons.Default.Close, contentDescription = "Clear", tint = Color.LightGray)
                        }
                    }
                },
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = Color(0xFFF3E5F5),
                    unfocusedContainerColor = Color(0xFFF3E5F5),
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent
                ),
                shape = RoundedCornerShape(12.dp),
                singleLine = true
            )

            if (isLoading) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            } else if (filteredStudents.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("No students found", color = bodyGray)
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    items(filteredStudents) { student ->
                        val scope = rememberCoroutineScope()
                        var currentStatus by remember { mutableStateOf(student.status) }

                        ApprovedStudentCard(
                            name = student.full_name,
                            dept = "${student.department} • ${student.year}",
                            status = currentStatus.replaceFirstChar { it.uppercase() },
                            profileImageUrl = student.profile_image_url,
                            onBlockClick = {
                                scope.launch {
                                    try {
                                        val newStatus = if (currentStatus.equals("approved", true)) "rejected" else "approved"
                                        val response = NetworkClient.apiService.toggleStudentStatus(
                                            com.example.psychcure.network.ToggleStudentStatusRequest(student.id, newStatus)
                                        )
                                        if (response.isSuccessful) {
                                            currentStatus = newStatus
                                        }
                                    } catch (_: Exception) {}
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
fun ApprovedStudentCard(name: String, dept: String, status: String, profileImageUrl: String? = null, onBlockClick: () -> Unit = {}) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier.padding(20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier.size(44.dp).clip(CircleShape).background(Color(0xFFE8EAF6)),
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
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(name, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color(0xFF0F2630))
                Text(dept, fontSize = 13.sp, color = Color.Gray, modifier = Modifier.padding(top = 4.dp))
                Spacer(modifier = Modifier.height(12.dp))
                
                Surface(
                    color = when (status) {
                        "Approved" -> Color(0xFFE8F5E9)
                        "Suspended", "Rejected" -> Color(0xFFFFEBEE)
                        else -> Color(0xFFF1F3F4)
                    },
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        status,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = when (status) {
                            "Approved" -> Color(0xFF2E7D32)
                            "Suspended", "Rejected" -> Color(0xFFC62828)
                            else -> Color(0xFF556970)
                        }
                    )
                }
            }
            
            IconButton(onClick = onBlockClick) {
                Icon(
                    imageVector = if (status == "Suspended" || status == "Rejected") Icons.Default.CheckCircle else Icons.Default.Block,
                    contentDescription = if (status == "Suspended" || status == "Rejected") "Unblock" else "Block",
                    tint = if (status == "Suspended" || status == "Rejected") Color(0xFF4CAF50) else Color(0xFFEF5350),
                    modifier = Modifier.size(24.dp)
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun AdminApprovedStudentsScreenPreview() {
    AdminApprovedStudentsScreen()
}
