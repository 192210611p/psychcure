package com.example.psychcure.counselor.groups

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.psychcure.network.HandleJoinRequestBody
import com.example.psychcure.network.JoinRequestItem
import com.example.psychcure.network.NetworkClient
import kotlinx.coroutines.launch

// Legacy data class kept for backward-compat with any preview usages
data class JoinRequestData(
    val name: String,
    val department: String,
    val year: String,
    val studentId: String,
    val groupName: String,
    val initial: String
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CounselorJoinRequestsScreen(
    counselorId: Int = -1,
    // Legacy params kept so existing navigation code compiles
    requests: List<JoinRequestData> = emptyList(),
    onBackClick: () -> Unit = {},
    onApproveClick: (JoinRequestData) -> Unit = {},
    onRejectClick: (JoinRequestData) -> Unit = {}
) {
    val textDark = MaterialTheme.colorScheme.onBackground
    val primaryTeal = MaterialTheme.colorScheme.primary
    val screenBg = MaterialTheme.colorScheme.background
    val scope = rememberCoroutineScope()

    var apiRequests by remember { mutableStateOf<List<JoinRequestItem>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    fun loadRequests() {
        // Use real counselorId if provided, else skip
    }

    LaunchedEffect(counselorId) {
        if (counselorId > 0) {
            try {
                val resp = NetworkClient.apiService.getJoinRequests(counselorId)
                if (resp.isSuccessful && resp.body()?.status == "success") {
                    apiRequests = resp.body()?.requests ?: emptyList()
                } else {
                    errorMsg = "Failed to load requests"
                }
            } catch (e: Exception) {
                errorMsg = e.message
            }
        } else {
            // No real ID: use legacy list converted to display items
            apiRequests = emptyList()
        }
        isLoading = false
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Join Requests", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = textDark) },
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
            when {
                isLoading -> CircularProgressIndicator(modifier = Modifier.align(Alignment.Center), color = primaryTeal)
                errorMsg != null && apiRequests.isEmpty() && requests.isEmpty() -> {
                    Text(errorMsg ?: "Error", color = Color.Red, modifier = Modifier.align(Alignment.Center))
                }
                apiRequests.isEmpty() && requests.isEmpty() -> {
                    Text("No pending join requests", color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f),
                        modifier = Modifier.align(Alignment.Center))
                }
                apiRequests.isNotEmpty() -> {
                    // Show real API requests
                    val displayList = remember { mutableStateOf(apiRequests) }
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(20.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        items(displayList.value) { req ->
                            ApiJoinRequestCard(
                                request = req,
                                onApprove = {
                                    scope.launch {
                                        try {
                                            NetworkClient.apiService.handleJoinRequest(
                                                HandleJoinRequestBody(req.group_id, req.student_id, "approved")
                                            )
                                            displayList.value = displayList.value.filter { it != req }
                                        } catch (_: Exception) {}
                                    }
                                },
                                onReject = {
                                    scope.launch {
                                        try {
                                            NetworkClient.apiService.handleJoinRequest(
                                                HandleJoinRequestBody(req.group_id, req.student_id, "rejected")
                                            )
                                            displayList.value = displayList.value.filter { it != req }
                                        } catch (_: Exception) {}
                                    }
                                }
                            )
                        }
                    }
                }
                else -> {
                    // Legacy fallback (hardcoded list from MainActivity)
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(20.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        items(requests) { request ->
                            JoinRequestCard(
                                request = request,
                                onApproveClick = { onApproveClick(request) },
                                onRejectClick = { onRejectClick(request) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ApiJoinRequestCard(
    request: JoinRequestItem,
    onApprove: () -> Unit,
    onReject: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier.size(48.dp).background(MaterialTheme.colorScheme.surfaceVariant, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        request.full_name.firstOrNull()?.toString() ?: "?",
                        fontSize = 18.sp, fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                Spacer(modifier = Modifier.width(16.dp))
                Column {
                    Text(request.full_name, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
                    Text("${request.department}  •  ${request.year}", fontSize = 12.sp, color = Color(0xFF90A4AE))
                    Text(request.student_code, fontSize = 11.sp, color = Color(0xFFCFD8DC))
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            Surface(color = Color(0xFFEEF2FF), shape = RoundedCornerShape(8.dp)) {
                Text(
                    request.group_name,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    fontSize = 12.sp, fontWeight = FontWeight.Medium, color = Color(0xFF3F51B5)
                )
            }
            Spacer(modifier = Modifier.height(20.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedButton(
                    onClick = onReject,
                    modifier = Modifier.weight(1f).height(48.dp),
                    shape = RoundedCornerShape(12.dp),
                    border = androidx.compose.foundation.BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.primary)
                ) {
                    Icon(Icons.Default.Close, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Reject", fontWeight = FontWeight.Bold)
                }
                Button(
                    onClick = onApprove,
                    modifier = Modifier.weight(1f).height(48.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                ) {
                    Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Approve", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun JoinRequestCard(
    request: JoinRequestData,
    onApproveClick: () -> Unit,
    onRejectClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier.size(48.dp).background(MaterialTheme.colorScheme.surfaceVariant, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(request.initial, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                }
                Spacer(modifier = Modifier.width(16.dp))
                Column {
                    Text(request.name, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color(0xFF0F2630))
                    Text("${request.department}  •  ${request.year}", fontSize = 12.sp, color = Color(0xFF90A4AE))
                    Text(request.studentId, fontSize = 11.sp, color = Color(0xFFCFD8DC))
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            Surface(color = Color(0xFFEEF2FF), shape = RoundedCornerShape(8.dp)) {
                Text(
                    request.groupName,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    fontSize = 12.sp, fontWeight = FontWeight.Medium, color = Color(0xFF3F51B5)
                )
            }
            Spacer(modifier = Modifier.height(20.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedButton(
                    onClick = onRejectClick,
                    modifier = Modifier.weight(1f).height(48.dp),
                    shape = RoundedCornerShape(12.dp),
                    border = androidx.compose.foundation.BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.primary)
                ) {
                    Icon(Icons.Default.Close, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Reject", fontWeight = FontWeight.Bold)
                }
                Button(
                    onClick = onApproveClick,
                    modifier = Modifier.weight(1f).height(48.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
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
fun CounselorJoinRequestsScreenPreview() {
    CounselorJoinRequestsScreen()
}
