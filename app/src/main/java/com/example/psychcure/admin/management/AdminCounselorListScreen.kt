package com.example.psychcure.admin.management

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.PersonOff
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
import com.example.psychcure.network.CounselorData
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminCounselorListScreen(
    onBackClick: () -> Unit = {}
) {
    val textDark = Color(0xFF0F2630)
    val bodyGray = Color(0xFF556970)
    val screenBg = Color(0xFFF8F9FA)

    var counselors by remember { mutableStateOf<List<CounselorData>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        try {
            val response = NetworkClient.apiService.getCounselors()
            if (response.isSuccessful && response.body()?.status == "success") {
                counselors = response.body()?.counselors ?: emptyList()
            } else {
                errorMessage = "Failed to load counselors"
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
                title = { Text("Counselors", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = textDark) },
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
        Box(modifier = Modifier.fillMaxSize().padding(paddingValues)) {
            if (isLoading) {
                CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
            } else if (errorMessage != null) {
                Text(errorMessage!!, color = Color.Red, modifier = Modifier.align(Alignment.Center))
            } else if (counselors.isEmpty()) {
                Text("No counselors found", color = bodyGray, modifier = Modifier.align(Alignment.Center))
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    items(counselors) { counselor ->
                        val scope = rememberCoroutineScope()
                        var localStatus by remember { mutableStateOf(counselor.status) }
                        CounselorListItem(
                            counselor = counselor.copy(status = localStatus),
                            onToggleStatus = {
                                scope.launch {
                                    try {
                                        val newStatus = if (localStatus == "active") "inactive" else "active"
                                        val response = NetworkClient.apiService.toggleCounselorStatus(
                                            com.example.psychcure.network.ToggleCounselorStatusRequest(counselor.id, newStatus)
                                        )
                                        if (response.isSuccessful) {
                                            localStatus = newStatus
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
fun CounselorListItem(
    counselor: CounselorData,
    onToggleStatus: () -> Unit = {}
) {
    val textDark = Color(0xFF0F2630)
    val bodyGray = Color(0xFF556970)
    val deactivatedRed = Color(0xFFFFEBEE)
    val resetBlue = Color(0xFFE8EAF6)
    val isInactive = counselor.status == "inactive"

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = if (isInactive) Color(0xFFF5F5F5) else Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier.size(48.dp).clip(CircleShape).background(Color(0xFFE8EAF6)),
                    contentAlignment = Alignment.Center
                ) {
                    val profileImageUrl = counselor.profile_image_url
                    if (!profileImageUrl.isNullOrEmpty() && profileImageUrl != "default_profile.jpg") {
                        AsyncImage(
                            model = "http://172.29.206.34:5000$profileImageUrl",
                            contentDescription = "Counselor Profile",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        Text(
                            text = counselor.full_name.firstOrNull()?.toString() ?: "C",
                            fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color(0xFF3F51B5)
                        )
                    }
                }
                Spacer(modifier = Modifier.width(16.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(text = counselor.full_name, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = textDark)
                    Text(text = counselor.specialization, fontSize = 14.sp, color = bodyGray)
                    Text(text = counselor.email, fontSize = 12.sp, color = Color.LightGray)
                }
                // Status badge
                Surface(
                    color = if (isInactive) Color(0xFFFFEBEE) else Color(0xFFE8F5E9),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = if (isInactive) "Inactive" else "Active",
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isInactive) Color(0xFFC62828) else Color(0xFF2E7D32)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            HorizontalDivider(color = Color(0xFFF1F3F4))
            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = onToggleStatus,
                modifier = Modifier.fillMaxWidth().height(44.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isInactive) Color(0xFFE8F5E9) else deactivatedRed
                )
            ) {
                Icon(
                    if (isInactive) Icons.Default.CheckCircle else Icons.Default.PersonOff, 
                    contentDescription = null, 
                    tint = if (isInactive) Color(0xFF2E7D32) else Color(0xFFC62828), 
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    if (isInactive) "Activate Counselor" else "Deactivate Counselor",
                    color = if (isInactive) Color(0xFF2E7D32) else Color(0xFFC62828), 
                    fontSize = 13.sp, 
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun AdminCounselorListScreenPreview() {
    AdminCounselorListScreen()
}
