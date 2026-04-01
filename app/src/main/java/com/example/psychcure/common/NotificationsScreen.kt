package com.example.psychcure.common

import androidx.compose.foundation.background
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.psychcure.network.NetworkClient
import com.example.psychcure.network.NotificationsResponse
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotificationsScreen(
    userId: Int = -1,
    userType: String = "student",
    onBackClick: () -> Unit = {}
) {
    val textDark = com.example.psychcure.ui.theme.PsychCureText
    val primaryColor = com.example.psychcure.ui.theme.PsychCurePrimary
    val screenBg = com.example.psychcure.ui.theme.PsychCureBackground

    var notifications by remember { mutableStateOf<NotificationsResponse?>(null) }
    var isLoading by remember { mutableStateOf(true) }

    LaunchedEffect(userId) {
        if (userId > 0) {
            try {
                val response = NetworkClient.apiService.getNotifications(userId, userType)
                if (response.isSuccessful) {
                    notifications = response.body()
                }
            } catch (_: Exception) { }
        }
        isLoading = false
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "Notifications",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = Color.White
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent),
                modifier = Modifier
                    .background(
                        brush = androidx.compose.ui.graphics.Brush.linearGradient(
                            colors = listOf(
                                com.example.psychcure.ui.theme.PsychCurePrimary,
                                com.example.psychcure.ui.theme.PsychCureSecondary
                            )
                        )
                    )
                    .statusBarsPadding()
            )
        },
        containerColor = screenBg
    ) { paddingValues ->
        val notifList = notifications?.notifications ?: emptyList()

        if (isLoading) {
            Box(modifier = Modifier.fillMaxSize().padding(paddingValues), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = primaryColor)
            }
        } else if (notifList.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize().padding(paddingValues),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Default.NotificationsNone,
                        contentDescription = null,
                        modifier = Modifier.size(64.dp),
                        tint = Color.LightGray
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        "No notifications yet",
                        color = com.example.psychcure.ui.theme.PsychCureTextSecondary,
                        fontSize = 16.sp
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(horizontal = 16.dp),
                contentPadding = PaddingValues(vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(notifList) { item ->
                    val isRead = item.is_read == 1
                    val itemScope = rememberCoroutineScope()
                    Surface(
                        modifier = Modifier.fillMaxWidth().clickable {
                            if (!isRead) {
                                itemScope.launch {
                                    try {
                                        NetworkClient.apiService.markNotificationRead(com.example.psychcure.network.MarkReadRequest(item.id))
                                        // Update state locally
                                        notifications = notifications?.copy(
                                            notifications = notifications!!.notifications.map { 
                                                if (it.id == item.id) it.copy(is_read = 1) else it 
                                            }
                                        )
                                    } catch (_: Exception) {}
                                }
                            }
                        },
                        shape = RoundedCornerShape(16.dp),
                        color = if (isRead) Color.White else primaryColor.copy(alpha = 0.05f),
                        border = BorderStroke(1.dp, if (isRead) Color.Transparent else primaryColor.copy(alpha = 0.2f))
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .background(primaryColor.copy(alpha = 0.15f), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Notifications,
                                    contentDescription = null,
                                    tint = primaryColor,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(16.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = item.title,
                                    fontSize = 16.sp,
                                    fontWeight = if (isRead) FontWeight.SemiBold else FontWeight.Bold,
                                    color = com.example.psychcure.ui.theme.PsychCureText
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = item.message,
                                    fontSize = 14.sp,
                                    color = com.example.psychcure.ui.theme.PsychCureTextSecondary,
                                    lineHeight = 20.sp
                                )
                            }
                            if (!isRead) {
                                Spacer(modifier = Modifier.width(8.dp))
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .background(primaryColor, CircleShape)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun NotificationsScreenPreview() {
    NotificationsScreen()
}
