package com.example.psychcure.counselor.sessions

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.*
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
import coil.compose.AsyncImage
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.draw.clip

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CounselorSessionsScreen(
    counselorId: Int = -1,
    onBackClick: () -> Unit = {},
    onRescheduleClick: () -> Unit = {},
    onNewSessionClick: () -> Unit = {},
    onViewDetailsClick: (String, Int) -> Unit = { _, _ -> }
) {
    val textDark = MaterialTheme.colorScheme.onBackground
    val bodyGray = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
    val primaryBlue = MaterialTheme.colorScheme.primary
    val screenBg = MaterialTheme.colorScheme.background
    
    var sessions by remember { mutableStateOf<List<com.example.psychcure.network.SessionData>>(emptyList()) }
    var isLoading by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }

    LaunchedEffect(counselorId) {
        if (counselorId != -1) {
            isLoading = true
            try {
                val response = com.example.psychcure.network.NetworkClient.apiService.getSessions(counselorId)
                if (response.isSuccessful) {
                    sessions = response.body()?.sessions ?: emptyList()
                }
            } catch (_: Exception) {}
            finally { isLoading = false }
        }
    }

    val filteredSessions = sessions.filter { it.student_name.contains(searchQuery, ignoreCase = true) }
    


    Scaffold(
        topBar = {
            Column(modifier = Modifier.background(MaterialTheme.colorScheme.surface)) {
                TopAppBar(
                    title = { Text("Sessions", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = textDark) },
                    navigationIcon = {
                        IconButton(onClick = onBackClick) {
                            Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = textDark)
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
                )

                // Search Bar
                TextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 8.dp)
                        .height(52.dp),
                    placeholder = { Text("Search student...", color = Color.LightGray, fontSize = 14.sp) },
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                        focusedIndicatorColor = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent,
                        focusedTextColor = MaterialTheme.colorScheme.onSurface,
                        unfocusedTextColor = MaterialTheme.colorScheme.onSurface
                    ),
                    shape = RoundedCornerShape(12.dp)
                )


            }
        },
        containerColor = screenBg
    ) { paddingValues ->
        if (isLoading) {
            Box(modifier = Modifier.fillMaxSize().padding(paddingValues), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = primaryBlue)
            }
        } else {
            Box(modifier = Modifier.padding(paddingValues)) {
                val today = java.time.LocalDate.now().toString()
                val todaySessions = filteredSessions.filter { it.session_date == today && (it.status.lowercase() == "scheduled" || it.status.lowercase() == "confirmed") }
                val upcomingSessions = filteredSessions.filter { it.session_date > today && (it.status.lowercase() == "scheduled" || it.status.lowercase() == "confirmed") }
                val pastSessions = filteredSessions.filter { it.session_date < today || it.status.lowercase() == "completed" || it.status.lowercase() == "cancelled" || it.status.lowercase() == "rejected" }

                LazyColumn(
                    contentPadding = PaddingValues(20.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    if (todaySessions.isNotEmpty()) {
                        item { SectionText("Today") }
                        items(todaySessions) { session ->
                            SessionCard(
                                name = session.student_name,
                                id = "STU-${session.student_id}",
                                time = session.session_time,
                                mode = if (session.mode == "online") "Online" else "In-Person",
                                topic = "Counseling Session",
                                initial = session.student_name.take(2).uppercase(),
                                profileImageUrl = session.profile_image_url,
                                tag = "Today",
                                tagColor = com.example.psychcure.ui.theme.PsychCurePrimary.copy(alpha = 0.1f),
                                tagTextColor = com.example.psychcure.ui.theme.PsychCurePrimary,
                                actionText = "Start",
                                actionColor = com.example.psychcure.ui.theme.PsychCureSecondary,
                                onClick = { onViewDetailsClick(session.student_name, session.id) }
                            )
                        }
                    }

                    if (upcomingSessions.isNotEmpty()) {
                        item { Spacer(modifier = Modifier.height(8.dp)) }
                        item { SectionText("Upcoming") }
                        items(upcomingSessions) { session ->
                            SessionCard(
                                name = session.student_name,
                                id = "STU-${session.student_id}",
                                date = session.session_date,
                                time = session.session_time,
                                mode = if (session.mode == "online") "Online" else "In-Person",
                                topic = "Counseling Session",
                                initial = session.student_name.take(2).uppercase(),
                                profileImageUrl = session.profile_image_url,
                                tag = "Upcoming",
                                tagColor = com.example.psychcure.ui.theme.PsychCureAccent.copy(alpha = 0.1f),
                                tagTextColor = com.example.psychcure.ui.theme.PsychCureAccent,
                                actionText = "View Details",
                                actionColor = Color.White,
                                actionTextColor = com.example.psychcure.ui.theme.PsychCurePrimary,
                                isOutlinedAction = true,
                                onClick = { onViewDetailsClick(session.student_name, session.id) }
                            )
                        }
                    }

                    if (pastSessions.isNotEmpty()) {
                        item { Spacer(modifier = Modifier.height(8.dp)) }
                        item { SectionText("Past Sessions") }
                        items(pastSessions) { session ->
                            if (session.status.lowercase() == "cancelled" || session.status.lowercase() == "rejected") {
                                CancelledSessionCard(
                                    name = session.student_name,
                                    id = "STU-${session.student_id}",
                                    date = session.session_date,
                                    time = session.session_time,
                                    mode = if (session.mode == "online") "Online" else "In-Person",
                                    topic = "Counseling Session",
                                    initial = session.student_name.take(2).uppercase(),
                                    profileImageUrl = session.profile_image_url,
                                    onRescheduleClick = onRescheduleClick,
                                    statusLabel = if (session.status.lowercase() == "rejected") "Rejected" else "Cancelled"
                                )
                            } else {
                                CompletedSessionCard(
                                    item = CompletedSessionData(
                                        name = session.student_name,
                                        id = "STU-${session.student_id}",
                                        date = session.session_date,
                                        time = session.session_time,
                                        mode = if (session.mode == "online") "Online" else "In-Person",
                                        topic = "Counseling Session",
                                        initial = session.student_name.take(2).uppercase(),
                                        profileImageUrl = session.profile_image_url,
                                        risk = "Recorded",
                                        riskBg = Color.LightGray.copy(alpha = 0.2f),
                                        riskText = Color.Gray
                                    ),
                                    onViewDetailsClick = { onViewDetailsClick(session.student_name, session.id) }
                                )
                            }
                        }
                    }

                    if (filteredSessions.isEmpty()) {
                        item {
                            Box(modifier = Modifier.fillMaxWidth().height(200.dp), contentAlignment = Alignment.Center) {
                                Text("No sessions found", color = Color.Gray)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun CancelledSessionsContent(onRescheduleClick: () -> Unit = {}) {
    LazyColumn(
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            CancelledSessionCard(
                name = "James T.",
                id = "STU-2024-032",
                date = "Mar 18, 2024",
                time = "11:30 AM",
                mode = "In-Person",
                topic = "Social Anxiety",
                initial = "JT",
                onRescheduleClick = onRescheduleClick
            )
        }
        item {
            CancelledSessionCard(
                name = "Ravi P.",
                id = "STU-2024-044",
                date = "Mar 19, 2024",
                time = "4:00 PM",
                mode = "In-Person",
                topic = "Stress Management",
                initial = "RP",
                onRescheduleClick = onRescheduleClick
            )
        }
    }
}

@Composable
fun CancelledSessionCard(
    name: String,
    id: String,
    date: String,
    time: String,
    mode: String,
    topic: String,
    initial: String,
    profileImageUrl: String? = null,
    onRescheduleClick: () -> Unit = {},
    statusLabel: String = "Cancelled"
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column {
            // Top Accent Bar
            Box(modifier = Modifier.fillMaxWidth().height(4.dp).background(com.example.psychcure.ui.theme.PsychCureSecondary.copy(alpha = 0.5f)))
            
            Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(modifier = Modifier.size(44.dp).clip(CircleShape).background(MaterialTheme.colorScheme.surfaceVariant), contentAlignment = Alignment.Center) {
                        if (!profileImageUrl.isNullOrEmpty() && profileImageUrl != "default_profile.jpg") {
                            AsyncImage(
                                model = "http://172.29.206.34:5000$profileImageUrl",
                                contentDescription = "Student Image",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        } else {
                            Text(initial, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                        }
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(name, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                        Text(id, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                    }
                    Surface(color = MaterialTheme.colorScheme.surfaceVariant, shape = RoundedCornerShape(12.dp)) {
                        Text(statusLabel, modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp), fontSize = 11.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.error)
                    }
                }
                
                Spacer(modifier = Modifier.height(16.dp))
                
                Surface(color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f), shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.CalendarToday, contentDescription = null, modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("$date  •  $time", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Groups, contentDescription = null, modifier = Modifier.size(16.dp), tint = com.example.psychcure.ui.theme.Gray500)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(mode, fontSize = 13.sp, color = com.example.psychcure.ui.theme.Gray600)
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Description, contentDescription = null, modifier = Modifier.size(16.dp), tint = com.example.psychcure.ui.theme.Gray500)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(topic, fontSize = 13.sp, color = com.example.psychcure.ui.theme.Gray600)
                        }
                    }
                }
                
                Spacer(modifier = Modifier.height(16.dp))
                
                // Cancellation Reason
                Surface(color = MaterialTheme.colorScheme.error.copy(alpha = 0.1f), shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                    Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Block, contentDescription = null, modifier = Modifier.size(18.dp), tint = MaterialTheme.colorScheme.error)
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(if (statusLabel == "Rejected") "Session rejected by you" else "Session cancelled by student", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurface)
                    }
                }
                
                Spacer(modifier = Modifier.height(16.dp))
                
                OutlinedButton(
                    onClick = onRescheduleClick,
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                    shape = RoundedCornerShape(12.dp),
                    border = androidx.compose.foundation.BorderStroke(1.5.dp, com.example.psychcure.ui.theme.PsychCurePrimary),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = com.example.psychcure.ui.theme.PsychCurePrimary)
                ) {
                    Icon(Icons.AutoMirrored.Filled.EventNote, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Reschedule", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun TodaySessionsContent() {
    LazyColumn(
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            SessionCard(
                name = "Meera S.",
                id = "STU-2024-009",
                time = "10:00 AM",
                mode = "In-Person",
                topic = "Depression Support",
                initial = "MS",
                tag = "Today",
                tagColor = com.example.psychcure.ui.theme.PsychCurePrimary.copy(alpha = 0.1f),
                tagTextColor = com.example.psychcure.ui.theme.PsychCurePrimary,
                actionText = "Join",
                actionColor = com.example.psychcure.ui.theme.PsychCureSecondary
            )
        }
        item {
            SessionCard(
                name = "Alex M.",
                id = "STU-2024-001",
                time = "2:00 PM",
                mode = "In-Person",
                topic = "Exam Anxiety",
                initial = "AM",
                tag = "Today",
                tagColor = com.example.psychcure.ui.theme.PsychCurePrimary.copy(alpha = 0.1f),
                tagTextColor = com.example.psychcure.ui.theme.PsychCurePrimary,
                actionText = "Join",
                actionColor = com.example.psychcure.ui.theme.PsychCureSecondary
            )
        }
    }
}

@Composable
fun UpcomingSessionsContent() {
    LazyColumn(
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            SessionCard(
                name = "Priya K.",
                id = "STU-2024-018",
                date = "Mar 22, 2024",
                time = "10:00 AM",
                mode = "In-Person",
                topic = "Academic Stress",
                initial = "PK",
                tag = "Upcoming",
                tagColor = com.example.psychcure.ui.theme.PsychCureAccent.copy(alpha = 0.1f),
                tagTextColor = com.example.psychcure.ui.theme.PsychCureAccent,
                actionText = "View Details",
                actionColor = Color.White,
                actionTextColor = com.example.psychcure.ui.theme.PsychCurePrimary,
                isOutlinedAction = true
            )
        }
        item {
            SessionCard(
                name = "James T.",
                id = "STU-2024-032",
                date = "Mar 23, 2024",
                time = "11:30 AM",
                mode = "In-Person",
                topic = "Social Anxiety",
                initial = "JT",
                tag = "Upcoming",
                tagColor = com.example.psychcure.ui.theme.PsychCureAccent.copy(alpha = 0.1f),
                tagTextColor = com.example.psychcure.ui.theme.PsychCureAccent,
                actionText = "View Details",
                actionColor = Color.White,
                actionTextColor = com.example.psychcure.ui.theme.PsychCurePrimary,
                isOutlinedAction = true
            )
        }
        item {
            SessionCard(
                name = "Ravi P.",
                id = "STU-2024-044",
                date = "Mar 25, 2024",
                time = "3:00 PM",
                mode = "In-Person",
                topic = "Stress Management",
                initial = "RP",
                tag = "Upcoming",
                tagColor = com.example.psychcure.ui.theme.PsychCureAccent.copy(alpha = 0.1f),
                tagTextColor = com.example.psychcure.ui.theme.PsychCureAccent,
                actionText = "View Details",
                actionColor = Color.White,
                actionTextColor = com.example.psychcure.ui.theme.PsychCurePrimary,
                isOutlinedAction = true
            )
        }
    }
}

@Composable
fun CompletedSessionsContent(
    onViewDetailsClick: (String) -> Unit = {}
) {
    val colors = MaterialTheme.colorScheme
    val completedItems = remember(colors) {
        listOf(
            CompletedSessionData("Alex M.", "STU-2024-001", "Mar 15, 2024", "10:00 AM", "In-Person", "Exam Anxiety", "AM", "Moderate Risk", colors.primary.copy(alpha = 0.1f), colors.primary),
            CompletedSessionData("Priya K.", "STU-2024-018", "Mar 13, 2024", "2:00 PM", "In-Person", "Academic Stress", "PK", "Low Risk", colors.secondary.copy(alpha = 0.1f), colors.secondary),
            CompletedSessionData("Meera S.", "STU-2024-009", "Mar 10, 2024", "11:00 AM", "In-Person", "Depression Support", "MS", "High Risk", colors.error.copy(alpha = 0.1f), colors.error),
            CompletedSessionData("Ravi P.", "STU-2024-044", "Mar 14, 2024", "3:30 PM", "In-Person", "Stress Management", "RP", "High Risk", colors.error.copy(alpha = 0.1f), colors.error, isMissed = true)
        )
    }

    LazyColumn(
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        items(completedItems) { item ->
            CompletedSessionCard(
                item = item,
                onViewDetailsClick = { onViewDetailsClick(item.name) }
            )
        }
    }
}

@Composable
fun AllSessionsContent(
    onRescheduleClick: () -> Unit = {},
    onViewDetailsClick: (String) -> Unit = {}
) {
    val colors = MaterialTheme.colorScheme
    val completedItems = remember(colors) {
        listOf(
            CompletedSessionData("Alex M.", "STU-2024-001", "Mar 15, 2024", "10:00 AM", "In-Person", "Exam Anxiety", "AM", "Moderate Risk", colors.primary.copy(alpha = 0.1f), colors.primary),
            CompletedSessionData("Priya K.", "STU-2024-018", "Mar 13, 2024", "2:00 PM", "In-Person", "Academic Stress", "PK", "Low Risk", colors.secondary.copy(alpha = 0.1f), colors.secondary)
        )
    }

    LazyColumn(
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Today Section
        item { SectionText("Today") }
        item {
            SessionCard(
                name = "Meera S.", id = "STU-2024-009", time = "10:00 AM",
                mode = "In-Person", topic = "Depression Support", initial = "MS",
                tag = "Today", 
                tagColor = colors.primary.copy(alpha = 0.1f), 
                tagTextColor = colors.primary,
                actionText = "Join", 
                actionColor = colors.secondary,
                onClick = { onViewDetailsClick("Meera S.") }
            )
        }
        item {
            SessionCard(
                name = "Alex M.", id = "STU-2024-001", time = "2:00 PM",
                mode = "In-Person", topic = "Exam Anxiety", initial = "AM",
                tag = "Today", 
                tagColor = colors.primary.copy(alpha = 0.1f), 
                tagTextColor = colors.primary,
                actionText = "Join", 
                actionColor = colors.secondary,
                onClick = { onViewDetailsClick("Alex M.") }
            )
        }

        // Upcoming Section
        item { Spacer(modifier = Modifier.height(8.dp)) }
        item { SectionText("Upcoming") }
        item {
            SessionCard(
                name = "Priya K.", id = "STU-2024-018", date = "Mar 22, 2024", time = "10:00 AM",
                mode = "In-Person", topic = "Academic Stress", initial = "PK",
                tag = "Upcoming", 
                tagColor = colors.tertiary.copy(alpha = 0.1f), 
                tagTextColor = colors.tertiary,
                actionText = "View Details", 
                actionColor = colors.surface,
                actionTextColor = colors.primary, 
                isOutlinedAction = true,
                onClick = { onViewDetailsClick("Priya K.") }
            )
        }
        item {
            SessionCard(
                name = "James T.", id = "STU-2024-032", date = "Mar 23, 2024", time = "11:30 AM",
                mode = "In-Person", topic = "Social Anxiety", initial = "JT",
                tag = "Upcoming", 
                tagColor = colors.tertiary.copy(alpha = 0.1f), 
                tagTextColor = colors.tertiary,
                actionText = "View Details", 
                actionColor = colors.surface,
                actionTextColor = colors.primary, 
                isOutlinedAction = true,
                onClick = { onViewDetailsClick("James T.") }
            )
        }

        // Completed Section
        item { Spacer(modifier = Modifier.height(8.dp)) }
        item { SectionText("Completed") }
        items(completedItems) { item -> 
            CompletedSessionCard(
                item = item,
                onViewDetailsClick = { onViewDetailsClick(item.name) }
            ) 
        }

        // Cancelled Section
        item { Spacer(modifier = Modifier.height(8.dp)) }
        item { SectionText("Cancelled") }
        item {
            CancelledSessionCard(
                name = "James T.", id = "STU-2024-032", date = "Mar 18, 2024", time = "11:30 AM",
                mode = "In-Person", topic = "Social Anxiety", initial = "JT",
                onRescheduleClick = onRescheduleClick
            )
        }
    }
}

@Composable
fun SectionText(text: String) {
    Text(
        text = text,
        fontSize = 14.sp,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(bottom = 4.dp)
    )
}

@Composable
fun SessionCard(
    name: String,
    id: String,
    date: String? = null,
    time: String,
    mode: String,
    topic: String,
    initial: String,
    tag: String,
    tagColor: Color,
    tagTextColor: Color,
    actionText: String,
    actionColor: Color,
    actionTextColor: Color = Color.White,
    isOutlinedAction: Boolean = false,
    profileImageUrl: String? = null,
    onClick: () -> Unit = {}
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(modifier = Modifier.size(44.dp).clip(CircleShape).background(Color(0xFFE8EAF6)), contentAlignment = Alignment.Center) {
                    if (!profileImageUrl.isNullOrEmpty() && profileImageUrl != "default_profile.jpg") {
                        AsyncImage(
                            model = "http://172.29.206.34:5000$profileImageUrl",
                            contentDescription = "Student Image",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        Text(initial, color = Color(0xFF3F51B5), fontWeight = FontWeight.Bold)
                    }
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(name, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                    Text(id, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                }
                Surface(color = tagColor, shape = RoundedCornerShape(12.dp)) {
                    Text(tag, modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp), fontSize = 11.sp, fontWeight = FontWeight.Bold, color = tagTextColor)
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Surface(color = Color(0xFFF8F9FA), shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.CalendarToday, contentDescription = null, modifier = Modifier.size(16.dp), tint = com.example.psychcure.ui.theme.Gray500)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(if (date != null) "$date  •  $time" else "Today  •  $time", fontSize = 13.sp, color = com.example.psychcure.ui.theme.Gray600)
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Groups, contentDescription = null, modifier = Modifier.size(16.dp), tint = com.example.psychcure.ui.theme.Gray500)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(mode, fontSize = 13.sp, color = com.example.psychcure.ui.theme.Gray600)
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Description, contentDescription = null, modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(topic, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            if (isOutlinedAction) {
                OutlinedButton(
                    onClick = onClick,
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                    shape = RoundedCornerShape(12.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFEEEEEE)),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = actionTextColor)
                ) {
                    Text(actionText, fontWeight = FontWeight.Bold)
                }
            } else {
                Button(
                    onClick = onClick,
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = actionColor)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(actionText, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.weight(1f))
                        Icon(Icons.Default.ChevronRight, contentDescription = null)
                    }
                }
            }
        }
    }
}

data class CompletedSessionData(
    val name: String,
    val id: String,
    val date: String,
    val time: String,
    val mode: String,
    val topic: String,
    val initial: String,
    val risk: String,
    val riskBg: Color,
    val riskText: Color,
    val isMissed: Boolean = false,
    val profileImageUrl: String? = null
)

@Composable
fun CompletedSessionCard(
    item: CompletedSessionData,
    onViewDetailsClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        border = if (item.isMissed) androidx.compose.foundation.BorderStroke(1.dp, com.example.psychcure.ui.theme.PsychCureAccent) else null
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(modifier = Modifier.size(44.dp).clip(CircleShape).background(Color(0xFFE8EAF6)), contentAlignment = Alignment.Center) {
                    if (!item.profileImageUrl.isNullOrEmpty() && item.profileImageUrl != "default_profile.jpg") {
                        AsyncImage(
                            model = "http://172.29.206.34:5000${item.profileImageUrl}",
                            contentDescription = "Student Image",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        Text(item.initial, color = Color(0xFF3F51B5), fontWeight = FontWeight.Bold)
                    }
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(item.name, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = com.example.psychcure.ui.theme.PsychCureText)
                    Text(item.id, fontSize = 12.sp, color = com.example.psychcure.ui.theme.Gray500)
                }
                Surface(color = if (item.isMissed) com.example.psychcure.ui.theme.PsychCureBackground else com.example.psychcure.ui.theme.PsychCureSecondary.copy(alpha = 0.1f), shape = RoundedCornerShape(12.dp)) {
                    Text(if (item.isMissed) "Missed" else "Completed", modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp), fontSize = 11.sp, fontWeight = FontWeight.Bold, color = if (item.isMissed) com.example.psychcure.ui.theme.PsychCureAccent else com.example.psychcure.ui.theme.PsychCureSecondary)
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Surface(color = Color(0xFFF8F9FA), shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                Row(modifier = Modifier.padding(12.dp)) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.CalendarToday, contentDescription = null, modifier = Modifier.size(16.dp), tint = Color.Gray)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(item.date, fontSize = 12.sp, color = Color.Gray)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("•  ${item.time}", fontSize = 12.sp, color = Color.Gray)
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Schedule, contentDescription = null, modifier = Modifier.size(16.dp), tint = Color.Gray)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("55 min", fontSize = 12.sp, color = Color.Gray)
                        }
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Groups, contentDescription = null, modifier = Modifier.size(16.dp), tint = Color.Gray)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(item.mode, fontSize = 12.sp, color = Color.Gray)
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Description, contentDescription = null, modifier = Modifier.size(16.dp), tint = Color.Gray)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(item.topic, fontSize = 12.sp, color = Color.Gray)
                        }
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(12.dp))
            
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(color = item.riskBg, shape = RoundedCornerShape(10.dp)) {
                    Text(item.risk, modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp), fontSize = 11.sp, fontWeight = FontWeight.Bold, color = item.riskText)
                }
                Spacer(modifier = Modifier.weight(1f))
                Text("Mood", fontSize = 11.sp, color = Color.Gray)
                Spacer(modifier = Modifier.width(4.dp))
                Text("😔 > 🙂", fontSize = 12.sp)
            }
            
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = if (item.isMissed) "Student did not attend. Third missed session this month. Follow-up required urgently." else "Discussed cognitive reframing techniques for upcoming finals. Student showed improved awareness of anxiety.",
                fontSize = 13.sp,
                color = Color.Gray,
                lineHeight = 18.sp
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Button(
                onClick = onViewDetailsClick,
                modifier = Modifier.fillMaxWidth().height(48.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
            ) {
                Text("View Details", fontWeight = FontWeight.Bold, color = Color.White)
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun CounselorSessionsScreenPreview() {
    CounselorSessionsScreen()
}
