package com.example.psychcure.counselor.sessions

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.psychcure.network.NetworkClient
import com.example.psychcure.network.SessionRequestItem
import com.example.psychcure.network.UpdateSessionStatusRequest
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CounselorSessionRequestsScreen(
    counselorId: Int = -1,
    onBackClick: () -> Unit = {}
) {
    val textDark = MaterialTheme.colorScheme.onBackground
    val bodyGray = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
    val primaryColor = MaterialTheme.colorScheme.primary
    val screenBg = MaterialTheme.colorScheme.background

    var requests by remember { mutableStateOf<List<SessionRequestItem>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(counselorId) {
        if (counselorId != -1) {
            try {
                val response = NetworkClient.apiService.getSessionRequests(counselorId)
                if (response.isSuccessful && response.body()?.status == "success") {
                    requests = response.body()?.requests ?: emptyList()
                } else {
                    errorMessage = "Failed to load requests"
                }
            } catch (e: Exception) {
                errorMessage = e.message
            } finally {
                isLoading = false
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Session Requests", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = textDark) },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = textDark)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
            )
        },
        containerColor = screenBg
    ) { paddingValues ->
        Box(modifier = Modifier.fillMaxSize().padding(paddingValues)) {
            if (isLoading) {
                CircularProgressIndicator(modifier = Modifier.align(Alignment.Center), color = primaryColor)
            } else if (errorMessage != null) {
                Text(errorMessage!!, color = Color.Red, modifier = Modifier.align(Alignment.Center))
            } else if (requests.isEmpty()) {
                Column(
                    modifier = Modifier.align(Alignment.Center),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(Icons.Default.Inbox, contentDescription = null, modifier = Modifier.size(64.dp), tint = bodyGray)
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("No pending session requests", color = bodyGray)
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    items(requests) { request ->
                        SessionRequestCard(
                            request = request,
                            onAccept = {
                                scope.launch {
                                    try {
                                        val res = NetworkClient.apiService.updateSessionStatusPut(
                                            request.id,
                                            UpdateSessionStatusRequest(request.id, "accepted")
                                        )
                                        if (res.isSuccessful) {
                                            requests = requests.map { 
                                                if (it.id == request.id) it.copy(status = "accepted") else it 
                                            }
                                        }
                                    } catch (_: Exception) {}
                                }
                            },
                            onReject = {
                                scope.launch {
                                    try {
                                        val res = NetworkClient.apiService.updateSessionStatusPut(
                                            request.id,
                                            UpdateSessionStatusRequest(request.id, "rejected")
                                        )
                                        if (res.isSuccessful) {
                                            requests = requests.map { 
                                                if (it.id == request.id) it.copy(status = "rejected") else it 
                                            }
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
fun SessionRequestCard(
    request: SessionRequestItem,
    onAccept: () -> Unit,
    onReject: () -> Unit
) {
    var isProcessing by remember { mutableStateOf(false) }

    val statusColor = when (request.status) {
        "pending" -> Color(0xFFFFA000)
        "accepted", "confirmed" -> Color(0xFF43A047)
        "rejected" -> Color(0xFFE53935)
        else -> Color.Gray
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier.size(40.dp).background(MaterialTheme.colorScheme.primary.copy(alpha = 0.1f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        request.student_name.take(1).uppercase(),
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(request.student_name, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Text("ID: ${request.student_code}", fontSize = 12.sp, color = Color.Gray)
                }
                Surface(
                    color = statusColor.copy(alpha = 0.1f),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        request.status.replaceFirstChar { it.uppercase() },
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = statusColor
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            HorizontalDivider(color = Color(0xFFF1F3F4))
            Spacer(modifier = Modifier.height(16.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Event, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(request.session_date, fontSize = 13.sp, color = Color.DarkGray)
                Spacer(modifier = Modifier.width(16.dp))
                Icon(Icons.Default.AccessTime, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(request.session_time, fontSize = 13.sp, color = Color.DarkGray)
            }
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Person, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Mode: ${request.mode}", fontSize = 13.sp, color = Color.DarkGray)
            }

            if (!request.reason.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(12.dp))
                Text("Reason:", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                Text(request.reason, fontSize = 13.sp, color = Color.Gray)
            }

            if (request.status == "pending") {
                Spacer(modifier = Modifier.height(20.dp))
                if (isProcessing) {
                    Box(modifier = Modifier.fillMaxWidth().height(44.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(modifier = Modifier.size(24.dp), color = MaterialTheme.colorScheme.primary)
                    }
                } else {
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        OutlinedButton(
                            onClick = { isProcessing = true; onReject() },
                            modifier = Modifier.weight(1f).height(44.dp),
                            shape = RoundedCornerShape(12.dp),
                            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFEF9A9A)),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFC62828))
                        ) {
                            Text("Reject", fontWeight = FontWeight.Bold)
                        }
                        Button(
                            onClick = { isProcessing = true; onAccept() },
                            modifier = Modifier.weight(1f).height(44.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                        ) {
                            Text("Accept", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun CounselorSessionRequestsScreenPreview() {
    CounselorSessionRequestsScreen()
}
