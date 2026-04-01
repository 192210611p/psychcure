package com.example.psychcure.student.dashboard

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.automirrored.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.psychcure.network.NetworkClient
import com.example.psychcure.network.StudentData
import kotlinx.coroutines.launch
import coil.compose.AsyncImage
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.draw.clip

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StudentDashboardScreen(
    studentId: Int = -1,
    onDailyCheckInClick: () -> Unit = {},
    onAIFirstAidClick: () -> Unit = {},
    onMyGroupsClick: () -> Unit = {},
    onBrowseGroupsClick: () -> Unit = {},
    onWellnessClick: () -> Unit = {},
    onBookCounselorClick: () -> Unit = {},
    onAcademicStressClick: () -> Unit = {},
    onLifestyleMonitorClick: () -> Unit = {},
    onProfileClick: () -> Unit = {},
    onNotificationsClick: () -> Unit = {},
    onEmergencyClick: () -> Unit = {},
    onMySessionsClick: () -> Unit = {}
) {
    val primaryColor = MaterialTheme.colorScheme.primary
    val screenBg = MaterialTheme.colorScheme.background
    val textDark = MaterialTheme.colorScheme.onBackground
    val textSecondary = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f)

    var studentName by remember { mutableStateOf("User") }
    var studentInitials by remember { mutableStateOf("U") }
    var studentProfileUrl by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(studentId) {
        if (studentId != -1) {
            try {
                val response = NetworkClient.apiService.getStudentProfile(studentId)
                if (response.isSuccessful) {
                    val data = response.body()?.student
                    if (data != null) {
                        studentName = data.full_name.split(" ").firstOrNull() ?: data.full_name
                        studentInitials = data.full_name.split(" ")
                            .mapNotNull { it.firstOrNull()?.uppercase() }
                            .take(2)
                            .joinToString("")
                        studentProfileUrl = data.profile_image_url
                    }
                }
            } catch (e: Exception) {
                // Fail silently or use default
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "PsychCure",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = primaryColor
                    )
                },
                actions = {
                    IconButton(onClick = onNotificationsClick) {
                        Icon(
                            imageVector = Icons.Default.Notifications,
                            contentDescription = "Notifications",
                            tint = primaryColor
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Box(
                        modifier = Modifier
                            .padding(end = 16.dp)
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(primaryColor.copy(alpha = 0.1f))
                            .clickable { onProfileClick() },
                        contentAlignment = Alignment.Center
                    ) {
                        if (!studentProfileUrl.isNullOrEmpty() && studentProfileUrl != "default_profile.jpg") {
                            AsyncImage(
                                model = "http://172.29.206.34:5000$studentProfileUrl",
                                contentDescription = "Profile",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        } else {
                            Text(
                                studentInitials,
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
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 24.dp)
        ) {
            Spacer(modifier = Modifier.height(24.dp))
            
            // Vibrant Greeting Banner
            Card(
                modifier = Modifier.fillMaxWidth().padding(bottom = 24.dp),
                shape = RoundedCornerShape(24.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            brush = Brush.linearGradient(
                                colors = listOf(
                                    com.example.psychcure.ui.theme.PsychCurePrimary,
                                    com.example.psychcure.ui.theme.PsychCureSecondary
                                )
                            )
                        )
                        .padding(24.dp)
                ) {
                    Column {
                        Text(
                            text = "Hello, $studentName",
                            fontSize = 28.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Text(
                            text = "Your journey to mental clarity",
                            fontSize = 16.sp,
                            color = Color.White.copy(alpha = 0.9f),
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            val toolColor = com.example.psychcure.ui.theme.PsychCureSecondary
            val dashboardItems = listOf(
                DashboardItemData("Daily Check-In", "Log your mood", Icons.Default.SentimentSatisfiedAlt, toolColor),
                DashboardItemData("AI First-Aid", "Chat support", Icons.Default.ChatBubbleOutline, toolColor),
                DashboardItemData("My Groups", "Active sessions", Icons.Default.Groups, toolColor),
                DashboardItemData("Browse Groups", "Find support", Icons.Default.Search, toolColor),
                DashboardItemData("Book Counselor", "1-on-1 sessions", Icons.Default.EventAvailable, toolColor),
                DashboardItemData("My Sessions", "Scheduled sessions", Icons.AutoMirrored.Filled.EventNote, toolColor),
                DashboardItemData("Self-Help Tools", "Resources", Icons.AutoMirrored.Filled.MenuBook, toolColor),
                DashboardItemData("Academic Stress", "Study tools", Icons.Default.School, toolColor),
                DashboardItemData("Lifestyle Monitor", "Track habits", Icons.Default.Timeline, toolColor),
                DashboardItemData("Emergency Support", "Immediate help", Icons.Default.Call, MaterialTheme.colorScheme.error)
            )

            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(dashboardItems) { item ->
                    DashboardCard(
                        item = item,
                        onClick = {
                            if (item.title == "Daily Check-In") onDailyCheckInClick()
                            if (item.title == "AI First-Aid") onAIFirstAidClick()
                            if (item.title == "My Groups") onMyGroupsClick()
                            if (item.title == "Browse Groups") onBrowseGroupsClick()
                            if (item.title == "Self-Help Tools") onWellnessClick()
                            if (item.title == "Book Counselor") onBookCounselorClick()
                            if (item.title == "My Sessions") onMySessionsClick()
                            if (item.title == "Academic Stress") onAcademicStressClick()
                            if (item.title == "Lifestyle Monitor") onLifestyleMonitorClick()
                            if (item.title == "Emergency Support") onEmergencyClick()
                        }
                    )
                }
            }
        }
    }
}

data class DashboardItemData(
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val iconColor: Color
)

@Composable
fun DashboardCard(
    item: DashboardItemData,
    onClick: () -> Unit = {}
) {
    ElevatedCard(
        modifier = Modifier
            .fillMaxWidth()
            .height(165.dp)
            .clickable { onClick() },
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.elevatedCardColors(containerColor = Color.White), // White surface card for contrast
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 2.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    brush = Brush.linearGradient(
                        colors = listOf(
                            item.iconColor.copy(alpha = 0.08f),
                            Color.White
                        )
                    )
                )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .background(item.iconColor.copy(alpha = 0.15f), RoundedCornerShape(16.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = item.icon,
                        contentDescription = null,
                        tint = item.iconColor,
                        modifier = Modifier.size(26.dp)
                    )
                }
                Column {
                    Text(
                        text = item.title,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 2,
                        lineHeight = 18.sp,
                        overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = item.subtitle,
                        fontSize = 12.sp,
                        maxLines = 1,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                        overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun StudentDashboardScreenPreview() {
    StudentDashboardScreen()
}
