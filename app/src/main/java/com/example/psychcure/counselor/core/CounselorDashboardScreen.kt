package com.example.psychcure.counselor.core

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.automirrored.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.draw.clip

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CounselorDashboardScreen(
    counselorId: Int = -1,
    onMyGroupsClick: () -> Unit = {},
    onJoinRequestsClick: () -> Unit = {},
    onSessionRequestsClick: () -> Unit = {},
    onSessionsClick: () -> Unit = {},
    onRiskAlertsClick: () -> Unit = {},
    onCreateGroupClick: () -> Unit = {},
    onNotificationsClick: () -> Unit = {},
    onProfileClick: () -> Unit = {}
) {
    val textDark = MaterialTheme.colorScheme.onBackground
    val textSecondary = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f)
    val bodyGray = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
    val primaryColor = MaterialTheme.colorScheme.primary
    val screenBg = MaterialTheme.colorScheme.background

    var counselorName by remember { mutableStateOf("Counselor") }
    var stats by remember { mutableStateOf<com.example.psychcure.network.CounselorStatsData?>(null) }
    var isLoading by remember { mutableStateOf(false) }
    var counselorProfileUrl by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(counselorId) {
        if (counselorId != -1) {
            isLoading = true
            try {
                val profileRes = com.example.psychcure.network.NetworkClient.apiService.getCounselorProfile(counselorId)
                if (profileRes.isSuccessful) {
                    val c = profileRes.body()?.counselor
                    counselorName = c?.full_name ?: "Counselor"
                    counselorProfileUrl = c?.profile_image_url
                }
                val statsRes = com.example.psychcure.network.NetworkClient.apiService.getCounselorDashboardStats(counselorId)
                if (statsRes.isSuccessful) {
                    stats = statsRes.body()?.stats
                }
            } catch (_: Exception) {}
            finally { isLoading = false }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "Counselor Dashboard",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = primaryColor
                    )
                },
                actions = {
                    IconButton(
                        onClick = onNotificationsClick,
                        modifier = Modifier.padding(end = 4.dp)
                    ) {
                        Box {
                            Icon(
                                imageVector = Icons.Default.Notifications,
                                contentDescription = "Notifications",
                                tint = primaryColor,
                                modifier = Modifier.size(28.dp)
                            )
                            // Notification dot
                            Box(
                                modifier = Modifier
                                    .size(10.dp)
                                    .background(com.example.psychcure.ui.theme.PsychCureSecondary, CircleShape)
                                    .align(Alignment.TopEnd)
                                    .offset(x = (-2).dp, y = (2).dp)
                            )
                        }
                    }
                    Box(
                        modifier = Modifier
                            .padding(end = 16.dp)
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(primaryColor.copy(alpha = 0.1f))
                            .clickable { onProfileClick() },
                        contentAlignment = Alignment.Center
                    ) {
                        if (!counselorProfileUrl.isNullOrEmpty() && counselorProfileUrl != "default_profile.jpg") {
                            AsyncImage(
                                model = "http://172.29.206.34:5000$counselorProfileUrl",
                                contentDescription = "Profile",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        } else {
                            Text(
                                counselorName.take(2).uppercase(),
                                color = primaryColor,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.statusBarsPadding()
            )
        },
        containerColor = screenBg
    ) { paddingValues ->
        if (isLoading) {
            Box(modifier = Modifier.fillMaxSize().padding(paddingValues), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = primaryColor)
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp)
            ) {
                Spacer(modifier = Modifier.height(16.dp))
                
                // Greeting
                Text(
                    text = "Hello, $counselorName",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = textDark
                )
                Text(
                    text = "Empowering mental clarity together.",
                    fontSize = 16.sp,
                    color = bodyGray,
                    modifier = Modifier.padding(top = 4.dp)
                )

                Spacer(modifier = Modifier.height(24.dp))

                Row(modifier = Modifier.fillMaxWidth()) {
                    StatsCard("Active Groups", (stats?.active_groups ?: 0).toString(), Modifier.weight(1f))
                    Spacer(modifier = Modifier.width(12.dp))
                    StatsCard("Pending Requests", (stats?.pending_requests ?: 0).toString(), Modifier.weight(1f))
                }
                Spacer(modifier = Modifier.height(12.dp))
                Row(modifier = Modifier.fillMaxWidth()) {
                    StatsCard("Total Sessions", (stats?.total_sessions ?: 0).toString(), Modifier.fillMaxWidth())
                }

            Spacer(modifier = Modifier.height(32.dp))

            Text(
                text = "Quick Actions",
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = textDark
            )

            Spacer(modifier = Modifier.height(16.dp))

            val toolColor = com.example.psychcure.ui.theme.PsychCureSecondary
            val actionItems = listOf(
                ActionItemData("My Groups", Icons.Default.Groups, toolColor, onMyGroupsClick),
                ActionItemData("Join Requests", Icons.Default.PersonAdd, toolColor, onJoinRequestsClick),
                ActionItemData("Session Requests", Icons.AutoMirrored.Filled.Assignment, toolColor, onSessionRequestsClick),
                ActionItemData("Sessions", Icons.Default.CalendarToday, toolColor, onSessionsClick),
                ActionItemData("Create Group", Icons.Default.AddCircleOutline, toolColor, onCreateGroupClick)
            )

                Column {
                    actionItems.chunked(2).forEach { rowItems ->
                        Row(modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)) {
                            rowItems.forEachIndexed { index, item ->
                                ActionCard(item, Modifier.weight(1f))
                                if (index == 0) Spacer(modifier = Modifier.width(12.dp))
                            }
                        }
                    }
                }
                
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

@Composable
fun StatsCard(title: String, value: String, modifier: Modifier = Modifier, hasAlert: Boolean = false, onClick: () -> Unit = {}) {
    ElevatedCard(
        modifier = modifier.height(115.dp).clickable { onClick() },
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize().padding(16.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = title, 
                fontSize = 13.sp, 
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                maxLines = 2,
                lineHeight = 16.sp,
                overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(text = value, fontSize = 24.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface, modifier = Modifier.weight(1f))
                if (hasAlert) {
                    Box(
                        modifier = Modifier
                            .size(24.dp)
                            .background(com.example.psychcure.ui.theme.PsychCureSecondary.copy(alpha = 0.2f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(modifier = Modifier.size(12.dp).background(com.example.psychcure.ui.theme.PsychCureSecondary, CircleShape))
                    }
                }
            }
        }
    }
}

data class ActionItemData(
    val title: String,
    val icon: ImageVector,
    val iconBgColor: Color,
    val onClick: () -> Unit
)

@Composable
fun ActionCard(item: ActionItemData, modifier: Modifier = Modifier) {
    ElevatedCard(
        modifier = modifier
            .height(125.dp)
            .clickable { item.onClick() },
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize().padding(16.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .background(item.iconBgColor.copy(alpha = 0.1f), RoundedCornerShape(14.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = item.icon,
                    contentDescription = null,
                    tint = item.iconBgColor,
                    modifier = Modifier.size(24.dp)
                )
            }
            Text(
                text = item.title,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 2,
                lineHeight = 18.sp,
                overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun CounselorDashboardScreenPreview() {
    CounselorDashboardScreen()
}
