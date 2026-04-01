package com.example.psychcure.admin.core

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import androidx.compose.ui.layout.ContentScale
import com.example.psychcure.network.NetworkClient

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminDashboardScreen(
    adminProfileUrl: String? = null,
    adminUsername: String = "Admin",
    onPendingApprovalsClick: () -> Unit = {},
    onApprovedStudentsClick: () -> Unit = {},
    onAddCounselorClick: () -> Unit = {},
    onCounselorListClick: () -> Unit = {},
    onProfileClick: () -> Unit = {},
    onNotificationsClick: () -> Unit = {},
    onLogoutClick: () -> Unit = {}
) {
    val textDark = MaterialTheme.colorScheme.onBackground
    val textSecondary = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f)
    val primaryColor = MaterialTheme.colorScheme.primary
    val screenBg = MaterialTheme.colorScheme.background

    // Live stats fetched from API
    var pendingCount by remember { mutableStateOf(0) }
    var approvedCount by remember { mutableStateOf(0) }
    var counselorCount by remember { mutableStateOf(0) }
    var groupCount by remember { mutableStateOf(0) }

    LaunchedEffect(Unit) {
        try {
            val response = NetworkClient.apiService.getAdminDashboardStats()
            if (response.isSuccessful && response.body()?.status == "success") {
                val stats = response.body()!!.stats
                pendingCount   = stats.pending_students
                approvedCount  = stats.approved_students
                counselorCount = stats.active_counselors
                groupCount     = stats.support_groups
            }
        } catch (_: Exception) {}
    }


    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Admin Dashboard", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = primaryColor) },
                actions = {
                    IconButton(onClick = onNotificationsClick) {
                        Icon(Icons.Default.NotificationsNone, contentDescription = "Notifications", tint = primaryColor)
                    }
                    Box(
                        modifier = Modifier
                            .padding(end = 16.dp, start = 8.dp)
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(primaryColor.copy(alpha = 0.1f))
                            .clickable { onProfileClick() },
                        contentAlignment = Alignment.Center
                    ) {
                        if (!adminProfileUrl.isNullOrEmpty() && adminProfileUrl != "default_profile.jpg") {
                            AsyncImage(
                                model = "http://172.29.206.34:5000$adminProfileUrl",
                                contentDescription = "Admin Profile",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        } else {
                            Text("AD", color = primaryColor, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.statusBarsPadding()
            )
        },
        containerColor = screenBg
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            // Welcome Section - vibrant gradient
            Card(
                modifier = Modifier.fillMaxWidth().padding(bottom = 24.dp),
                shape = RoundedCornerShape(24.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            brush = Brush.horizontalGradient(
                                colors = listOf(
                                    com.example.psychcure.ui.theme.PsychCurePrimary,
                                    com.example.psychcure.ui.theme.PsychCureSecondary
                                )
                            )
                        )
                        .padding(24.dp)
                ) {
                    Column {
                        Text("Welcome Back,", color = Color.White.copy(alpha = 0.8f), fontSize = 14.sp)
                        Text(adminUsername, color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.ExtraBold)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("Manage your dashboard and oversee student progress today.", color = Color.White.copy(alpha = 0.9f), fontSize = 13.sp)
                    }
                }
            }

            Text("System Overview", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = textDark)
            Spacer(modifier = Modifier.height(16.dp))

            // Stats Grid
            Column {
                Row(modifier = Modifier.fillMaxWidth()) {
                    AdminStatsCard("Total Students", "$approvedCount", Icons.Default.Groups, com.example.psychcure.ui.theme.PsychCurePrimary.copy(alpha = 0.1f), com.example.psychcure.ui.theme.PsychCurePrimary, Modifier.weight(1f))
                    Spacer(modifier = Modifier.width(12.dp))
                    AdminStatsCard(
                        title = "Pending Requests",
                        value = "$pendingCount",
                        icon = Icons.Default.AccessTime,
                        bgColor = com.example.psychcure.ui.theme.PsychCureAccent.copy(alpha = 0.1f),
                        tint = com.example.psychcure.ui.theme.PsychCureAccent,
                        modifier = Modifier.weight(1f)
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
                Row(modifier = Modifier.fillMaxWidth()) {
                    AdminStatsCard("Total Counselors", "$counselorCount", Icons.Default.PersonOutline, com.example.psychcure.ui.theme.PsychCureSecondary.copy(alpha = 0.1f), com.example.psychcure.ui.theme.PsychCureSecondary, Modifier.weight(1f))
                    Spacer(modifier = Modifier.width(12.dp))
                    Spacer(modifier = Modifier.weight(1f))
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            Text("Quick Actions", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = textDark)
            Spacer(modifier = Modifier.height(16.dp))

            // Quick Action Items
            AdminActionItem("Pending Requests", onPendingApprovalsClick, badgeCount = pendingCount)
            AdminActionItem("Approved Students", onApprovedStudentsClick)
            AdminActionItem("Add Counselor", onAddCounselorClick)
            AdminActionItem("Counselor List", onCounselorListClick)

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
fun AdminStatsCard(
    title: String,
    value: String,
    icon: ImageVector,
    bgColor: Color,
    tint: Color,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null
) {
    ElevatedCard(
        modifier = modifier
            .height(125.dp)
            .then(
                if (onClick != null) Modifier.clip(RoundedCornerShape(20.dp)).clickable { onClick() }
                else Modifier
            ),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = if (onClick != null) 4.dp else 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .background(bgColor, RoundedCornerShape(10.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(20.dp))
                }
                if (onClick != null) {
                    Icon(
                        imageVector = Icons.Default.ChevronRight,
                        contentDescription = "View",
                        tint = tint,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
            Column {
                Text(value, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = title,
                    fontSize = 12.sp,
                    color = if (onClick != null) tint else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                    fontWeight = if (onClick != null) FontWeight.SemiBold else FontWeight.Normal,
                    maxLines = 2,
                    lineHeight = 14.sp,
                    overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
fun AdminActionItem(title: String, onClick: () -> Unit, badgeCount: Int? = null) {
    ElevatedCard(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 12.dp)
            .clip(RoundedCornerShape(16.dp))
            .clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 18.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = title,
                fontSize = 15.sp,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f)
            )
            if (badgeCount != null && badgeCount > 0) {
                Box(
                    modifier = Modifier
                        .padding(end = 10.dp)
                        .background(
                            com.example.psychcure.ui.theme.PsychCureAccent,
                            RoundedCornerShape(12.dp)
                        )
                        .padding(horizontal = 8.dp, vertical = 2.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "$badgeCount",
                        color = Color.White,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.05f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.ChevronRight,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun AdminDashboardScreenPreview() {
    AdminDashboardScreen()
}
