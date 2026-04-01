package com.example.psychcure.common

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.draw.clip
import com.example.psychcure.network.GroupDetailItem
import com.example.psychcure.network.GroupMember
import com.example.psychcure.network.NetworkClient
import kotlinx.coroutines.launch
import androidx.compose.runtime.*
import androidx.compose.material3.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GroupDetailsScreen(
    groupId: Int = -1,
    groupName: String = "Group Details",
    studentId: Int = -1,
    isCounselor: Boolean = false,
    onBackClick: () -> Unit = {},
    onTaskClick: (String, Int) -> Unit = { _, _ -> }
) {
    val textDark = MaterialTheme.colorScheme.onBackground
    val bodyGray = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
    val primaryTeal = MaterialTheme.colorScheme.primary
    val screenBg = MaterialTheme.colorScheme.background

    var groupDetails by remember { mutableStateOf<GroupDetailItem?>(null) }
    var members by remember { mutableStateOf<List<GroupMember>>(emptyList()) }
    var isLoading by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(groupId) {
        if (groupId != -1) {
            isLoading = true
            try {
                val response = NetworkClient.apiService.getGroupDetails(groupId)
                if (response.isSuccessful) {
                    groupDetails = response.body()?.group
                    members = response.body()?.members ?: emptyList()
                }
            } catch (e: Exception) {
                // Handle error
            } finally {
                isLoading = false
            }
        }
    }
    
    val displayGroupName = groupDetails?.name ?: groupName
    var selectedTab by remember { mutableStateOf(0) }
    val tabs = listOf("Feed", "Tasks", "Members", "Announcements")

    Scaffold(
        topBar = {
            Column(modifier = Modifier.background(MaterialTheme.colorScheme.surface)) {
                TopAppBar(
                    title = {
                        Text(
                            displayGroupName,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = textDark
                        )
                    },
                    navigationIcon = {
                        IconButton(onClick = onBackClick) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Back",
                                tint = textDark
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
                )
                
                ScrollableTabRow(
                    selectedTabIndex = selectedTab,
                    containerColor = MaterialTheme.colorScheme.surface,
                    contentColor = primaryTeal,
                    edgePadding = 8.dp,
                    indicator = { tabPositions ->
                        TabRowDefaults.SecondaryIndicator(
                            Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                            color = primaryTeal
                        )
                    },
                    divider = {}
                ) {
                    tabs.forEachIndexed { index, title ->
                        Tab(
                            selected = selectedTab == index,
                            onClick = { selectedTab = index },
                            text = {
                                Text(
                                    text = title,
                                    fontSize = 14.sp,
                                    fontWeight = if (selectedTab == index) FontWeight.Bold else FontWeight.Normal,
                                    color = if (selectedTab == index) primaryTeal else bodyGray
                                )
                            }
                        )
                    }
                }
            }
        },
        containerColor = screenBg
    ) { paddingValues ->
        Box(modifier = Modifier.padding(paddingValues)) {
            when (selectedTab) {
                0 -> FeedTab(groupId = groupId, userId = studentId, userType = if (isCounselor) "counselor" else "student")
                1 -> TasksTab(isCounselor = isCounselor, groupId = groupId, studentId = studentId, onTaskClick = onTaskClick)
                2 -> MembersTab(
                    isLoading = isLoading,
                    members = members,
                    counselorName = groupDetails?.counselor_name ?: "",
                    counselorInitial = (groupDetails?.counselor_name ?: "D").firstOrNull()?.toString() ?: "D",
                    onLeaveGroup = {
                        if (studentId != -1 && groupId != -1) {
                            scope.launch {
                                try {
                                    val response = NetworkClient.apiService.leaveGroup(
                                        com.example.psychcure.network.JoinGroupRequest(groupId, studentId)
                                    )
                                    if (response.isSuccessful) {
                                        onBackClick()
                                    }
                                } catch (e: Exception) {
                                    // Handle error
                                }
                            }
                        }
                    }
                )
                3 -> AnnouncementsTab(isCounselor = isCounselor, groupId = groupId, studentId = studentId)
            }
        }
    }
}

@Composable
fun FeedTab(groupId: Int, userId: Int, userType: String) {
    var posts by remember { mutableStateOf(listOf<com.example.psychcure.network.GroupPost>()) }
    var newPostContent by remember { mutableStateOf("") }
    var isPosting by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    fun fetchPosts() {
        if (groupId != -1) {
            scope.launch {
                try {
                    val response = com.example.psychcure.network.NetworkClient.apiService.getGroupPosts(groupId, userId, userType)
                    if (response.isSuccessful) {
                        posts = response.body()?.posts ?: emptyList()
                    }
                } catch (e: Exception) {}
            }
        }
    }

    LaunchedEffect(groupId) {
        fetchPosts()
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(vertical = 16.dp)
    ) {
        // Create Post Card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    OutlinedTextField(
                        value = newPostContent,
                        onValueChange = { newPostContent = it },
                        placeholder = { Text("Share an update or question...", fontSize = 14.sp) },
                        modifier = Modifier.fillMaxWidth().heightIn(min = 80.dp),
                        shape = RoundedCornerShape(12.dp)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Button(
                        onClick = {
                            if (newPostContent.isNotBlank()) {
                                scope.launch {
                                    isPosting = true
                                    try {
                                        val req = com.example.psychcure.network.CreateGroupPostRequest(groupId, userId, userType, newPostContent.trim())
                                        val response = com.example.psychcure.network.NetworkClient.apiService.createGroupPost(req)
                                        if (response.isSuccessful) {
                                            newPostContent = ""
                                            fetchPosts()
                                        }
                                    } catch (e: Exception) {} finally { isPosting = false }
                                }
                            }
                        },
                        modifier = Modifier.align(Alignment.End),
                        enabled = !isPosting,
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        if (isPosting) CircularProgressIndicator(modifier = Modifier.size(20.dp), color = Color.White, strokeWidth = 2.dp)
                        else Text("Post")
                    }
                }
            }
        }

        items(posts) { post ->
            PostCard(
                authorName = post.author_name,
                authorRole = if (post.user_type == "counselor") "Counselor" else null,
                authorInitial = post.author_name.firstOrNull()?.toString() ?: "U",
                avatarColor = if (post.user_type == "counselor") com.example.psychcure.ui.theme.PsychCureAccent.copy(alpha = 0.1f) else com.example.psychcure.ui.theme.Gray100,
                avatarTextColor = if (post.user_type == "counselor") com.example.psychcure.ui.theme.PsychCureAccent else com.example.psychcure.ui.theme.PsychCureText,
                timeText = post.created_at,
                content = post.content,
                likes = post.likes_count,
                isLiked = post.is_liked == 1,
                comments = post.comments,
                isPinned = post.is_pinned == 1,
                onLikeClick = {
                    scope.launch {
                        try {
                            val req = com.example.psychcure.network.LikePostRequest(post.id, userId, userType)
                            val response = com.example.psychcure.network.NetworkClient.apiService.likeGroupPost(req)
                            if (response.isSuccessful) {
                                fetchPosts()
                            }
                        } catch (e: Exception) {}
                    }
                },
                authorProfileImageUrl = post.author_profile_image_url,
                onAddComment = { text ->
                    scope.launch {
                        try {
                            val req = com.example.psychcure.network.CommentPostRequest(post.id, userId, userType, text)
                            val response = com.example.psychcure.network.NetworkClient.apiService.commentGroupPost(req)
                            if (response.isSuccessful) {
                                fetchPosts()
                            }
                        } catch (e: Exception) {}
                    }
                }
            )
        }
    }
}

@Composable
fun TasksTab(
    isCounselor: Boolean = false,
    groupId: Int,
    studentId: Int,
    onTaskClick: (String, Int) -> Unit = { _, _ -> }
) {
    // Per-task mutable state for likes and comments
    var likes1 by remember { mutableStateOf(0) }
    var liked1 by remember { mutableStateOf(false) }
    var comments1 by remember { mutableStateOf(listOf<String>()) }

    var likes2 by remember { mutableStateOf(0) }
    var liked2 by remember { mutableStateOf(false) }
    var comments2 by remember { mutableStateOf(listOf<String>()) }

    var tasks by remember { mutableStateOf(listOf<com.example.psychcure.network.GroupTaskData>()) }
    var taskTitle by remember { mutableStateOf("") }
    var taskType by remember { mutableStateOf("Journal") }
    var showError by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(groupId) {
        if (groupId != -1) {
            try {
                val response = NetworkClient.apiService.getGroupTasks(groupId, studentId)
                if (response.isSuccessful) {
                    tasks = response.body()?.tasks ?: emptyList()
                }
            } catch (e: Exception) {}
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(vertical = 20.dp)
    ) {
        if (isCounselor) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .background(
                                        com.example.psychcure.ui.theme.PsychCurePrimary.copy(alpha = 0.12f),
                                        RoundedCornerShape(12.dp)
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.AutoMirrored.Filled.Assignment, contentDescription = null, tint = com.example.psychcure.ui.theme.PsychCurePrimary, modifier = Modifier.size(22.dp))
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text("New Task", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                                Text("Assign a task", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                        
                        Spacer(modifier = Modifier.height(16.dp))
                        
                        OutlinedTextField(
                            value = taskTitle,
                            onValueChange = { taskTitle = it; showError = false },
                            label = { Text("Task Title", fontSize = 13.sp) },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            singleLine = true,
                            isError = showError && taskTitle.isBlank()
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(
                                onClick = { taskType = "Journal" },
                                modifier = Modifier.weight(1f),
                                border = androidx.compose.foundation.BorderStroke(1.dp, if (taskType == "Journal") com.example.psychcure.ui.theme.PsychCurePrimary else Color.LightGray),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = if (taskType == "Journal") com.example.psychcure.ui.theme.PsychCurePrimary else Color.Gray)
                            ) {
                                Text("Journal")
                            }
                            OutlinedButton(
                                onClick = { taskType = "Worksheet" },
                                modifier = Modifier.weight(1f),
                                border = androidx.compose.foundation.BorderStroke(1.dp, if (taskType == "Worksheet") com.example.psychcure.ui.theme.PsychCurePrimary else Color.LightGray),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = if (taskType == "Worksheet") com.example.psychcure.ui.theme.PsychCurePrimary else Color.Gray)
                            ) {
                                Text("Worksheet")
                            }
                        }
                        
                        Spacer(modifier = Modifier.height(16.dp))
                        
                        Button(
                            onClick = {
                                if (taskTitle.isBlank()) {
                                    showError = true
                                } else {
                                    scope.launch {
                                        try {
                                            val req = com.example.psychcure.network.CreateGroupTaskRequest(
                                                group_id = groupId,
                                                counselor_id = studentId, // temporarily using studentId variable for counselor
                                                title = taskTitle.trim(),
                                                task_type = taskType,
                                                due_date = "Upcoming"
                                            )
                                            val response = NetworkClient.apiService.createGroupTask(req)
                                            if (response.isSuccessful) {
                                                taskTitle = ""
                                                val res2 = NetworkClient.apiService.getGroupTasks(groupId, studentId)
                                                if (res2.isSuccessful) {
                                                    tasks = res2.body()?.tasks ?: emptyList()
                                                }
                                            }
                                        } catch (e: Exception) {}
                                    }
                                }
                            },
                            modifier = Modifier.fillMaxWidth().height(50.dp),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = com.example.psychcure.ui.theme.PsychCurePrimary)
                        ) {
                            Text("Post Task", fontSize = 15.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
        
        items(tasks) { task ->
            val displayStatus = when (task.status) {
                "assigned" -> "Assigned"
                "submitted" -> "Submitted"
                else -> task.status.replaceFirstChar { it.uppercase() }
            }
            val statusColor = if (displayStatus == "Submitted") com.example.psychcure.ui.theme.PsychCureSecondary else if (displayStatus == "Assigned") com.example.psychcure.ui.theme.PsychCurePrimary else com.example.psychcure.ui.theme.PsychCureAccent
            TaskCard(
                title = task.title,
                dueDate = task.due_date,
                status = displayStatus,
                statusColor = statusColor.copy(alpha = 0.12f),
                statusTextColor = statusColor,
                onClick = { onTaskClick(task.task_type, task.id) }
            )
        }
    }
}

@Composable
fun TaskCard(
    title: String,
    dueDate: String,
    status: String,
    statusColor: Color,
    statusTextColor: Color,
    likes: Int = 0,
    isLiked: Boolean = false,
    comments: List<String> = emptyList(),
    onClick: () -> Unit = {},
    onLikeClick: () -> Unit = {},
    onAddComment: (String) -> Unit = {}
) {
    var showCommentBox by remember { mutableStateOf(false) }
    var commentText by remember { mutableStateOf("") }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            // Title + chevron row
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Default.CalendarToday,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                            tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            "Due: $dueDate",
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                        )
                    }
                }
                Icon(Icons.Default.ChevronRight, contentDescription = null, tint = Color.LightGray)
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Status badge
            Surface(color = statusColor, shape = RoundedCornerShape(10.dp)) {
                Text(
                    text = status,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    color = statusTextColor
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Divider
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

            Spacer(modifier = Modifier.height(12.dp))

            // Like & Comment action row
            Row(verticalAlignment = Alignment.CenterVertically) {
                // Like button
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.clickable { onLikeClick() }
                ) {
                    Icon(
                        imageVector = if (isLiked) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                        contentDescription = "Like",
                        tint = if (isLiked) Color(0xFFE53935) else Color.Gray,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "$likes",
                        fontSize = 13.sp,
                        color = if (isLiked) Color(0xFFE53935) else Color.Gray,
                        fontWeight = if (isLiked) FontWeight.SemiBold else FontWeight.Normal
                    )
                }

                Spacer(modifier = Modifier.width(24.dp))

                // Comment button
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.clickable { showCommentBox = !showCommentBox }
                ) {
                    Icon(
                        imageVector = Icons.Default.ChatBubbleOutline,
                        contentDescription = "Comment",
                        tint = if (showCommentBox) MaterialTheme.colorScheme.primary else Color.Gray,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "${comments.size}",
                        fontSize = 13.sp,
                        color = if (showCommentBox) MaterialTheme.colorScheme.primary else Color.Gray,
                        fontWeight = if (showCommentBox) FontWeight.SemiBold else FontWeight.Normal
                    )
                }
            }

            // Existing comments
            if (comments.isNotEmpty()) {
                Spacer(modifier = Modifier.height(12.dp))
                comments.forEach { comment ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .background(
                                    MaterialTheme.colorScheme.primary.copy(alpha = 0.1f),
                                    CircleShape
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                "Y",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            shape = RoundedCornerShape(topStart = 0.dp, topEnd = 12.dp, bottomEnd = 12.dp, bottomStart = 12.dp)
                        ) {
                            Text(
                                text = comment,
                                fontSize = 13.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                            )
                        }
                    }
                }
            }

            // Add comment input box
            if (showCommentBox) {
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = commentText,
                        onValueChange = { commentText = it },
                        placeholder = { Text("Add a comment...", fontSize = 13.sp) },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(20.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                            unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant
                        ),
                        maxLines = 2,
                        textStyle = LocalTextStyle.current.copy(fontSize = 13.sp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            val trimmed = commentText.trim()
                            if (trimmed.isNotEmpty()) {
                                onAddComment(trimmed)
                                commentText = ""
                                showCommentBox = false
                            }
                        },
                        shape = RoundedCornerShape(20.dp),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary
                        )
                    ) {
                        Text("Post", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MembersTab(
    isLoading: Boolean,
    members: List<com.example.psychcure.network.GroupMember>,
    counselorName: String,
    counselorInitial: String,
    onLeaveGroup: () -> Unit = {}
) {
    // Holds the member whose profile sheet is open
    data class MemberInfo(val name: String, val role: String, val initial: String, val isCounselor: Boolean)

    var selectedMember by remember { mutableStateOf<MemberInfo?>(null) }
    var showLeaveDialog by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(vertical = 20.dp)
        ) {
            if (isLoading) {
                item { CircularProgressIndicator() }
            } else {
                // Add Counselor first
                if (counselorName.isNotBlank()) {
                    item {
                        MemberCard(
                            name = counselorName,
                            role = "Counselor",
                            initial = counselorInitial,
                            isCounselor = true,
                            onClick = { selectedMember = MemberInfo(counselorName, "Counselor", counselorInitial, true) }
                        )
                    }
                }
                
                items(members) { member ->
                    val initial = member.full_name.firstOrNull()?.toString() ?: "U"
                    MemberCard(
                        name = member.full_name,
                        role = "Student",
                        initial = initial,
                        isCounselor = false,
                        profileImageUrl = member.profile_image_url,
                        onClick = { selectedMember = MemberInfo(member.full_name, "Student", initial, false) }
                    )
                }
            }
        }

        Button(
            onClick = { showLeaveDialog = true },
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp)
                .height(56.dp),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = com.example.psychcure.ui.theme.PsychCureAccent)
        ) {
            Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null, modifier = Modifier.size(20.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text("Leave Group", fontSize = 16.sp, fontWeight = FontWeight.Bold)
        }
    }

    // ---- Leave Group Confirmation Dialog ----
    if (showLeaveDialog) {
        AlertDialog(
            onDismissRequest = { showLeaveDialog = false },
            icon = {
                Icon(
                    Icons.AutoMirrored.Filled.Logout,
                    contentDescription = null,
                    tint = com.example.psychcure.ui.theme.PsychCureAccent
                )
            },
            title = { Text("Leave Group?", fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    "Are you sure you want to leave this group? You will need to request to join again.",
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            },
            confirmButton = {
                Button(
                    onClick = { 
                        showLeaveDialog = false
                        onLeaveGroup()
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = com.example.psychcure.ui.theme.PsychCureAccent
                    ),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text("Leave", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                OutlinedButton(
                    onClick = { showLeaveDialog = false },
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text("Cancel")
                }
            }
        )
    }

    // ---- Member Profile Bottom Sheet ----
    selectedMember?.let { member ->
        ModalBottomSheet(
            onDismissRequest = { selectedMember = null },
            shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp)
                    .padding(bottom = 40.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Avatar
                Box(
                    modifier = Modifier
                        .size(72.dp)
                        .background(
                            if (member.isCounselor)
                                com.example.psychcure.ui.theme.PsychCureAccent.copy(alpha = 0.15f)
                            else
                                MaterialTheme.colorScheme.primary.copy(alpha = 0.12f),
                            CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = member.initial,
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (member.isCounselor)
                            com.example.psychcure.ui.theme.PsychCureAccent
                        else
                            MaterialTheme.colorScheme.primary
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Name + role badge
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = member.name,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    if (member.isCounselor) {
                        Spacer(modifier = Modifier.width(8.dp))
                        Icon(
                            Icons.Default.Star,
                            contentDescription = null,
                            tint = Color(0xFFFFC107),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                Surface(
                    color = if (member.isCounselor)
                        com.example.psychcure.ui.theme.PsychCureAccent.copy(alpha = 0.1f)
                    else
                        MaterialTheme.colorScheme.primary.copy(alpha = 0.1f),
                    shape = RoundedCornerShape(20.dp)
                ) {
                    Text(
                        text = member.role,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 5.dp),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (member.isCounselor)
                            com.example.psychcure.ui.theme.PsychCureAccent
                        else
                            MaterialTheme.colorScheme.primary
                    )
                }

                Spacer(modifier = Modifier.height(28.dp))

                // Action buttons
                if (member.isCounselor) {
                    Button(
                        onClick = { selectedMember = null },
                        modifier = Modifier.fillMaxWidth().height(52.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = com.example.psychcure.ui.theme.PsychCureAccent
                        )
                    ) {
                        Icon(Icons.Default.EventAvailable, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(10.dp))
                        Text("Book a Session", fontSize = 15.sp, fontWeight = FontWeight.Bold)
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedButton(
                        onClick = { selectedMember = null },
                        modifier = Modifier.fillMaxWidth().height(52.dp),
                        shape = RoundedCornerShape(14.dp),
                        border = androidx.compose.foundation.BorderStroke(
                            1.5.dp, com.example.psychcure.ui.theme.PsychCureAccent
                        )
                    ) {
                        Icon(
                            Icons.AutoMirrored.Filled.Chat,
                            contentDescription = null,
                            tint = com.example.psychcure.ui.theme.PsychCureAccent,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            "Send Message",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = com.example.psychcure.ui.theme.PsychCureAccent
                        )
                    }
                } else {
                    Button(
                        onClick = { selectedMember = null },
                        modifier = Modifier.fillMaxWidth().height(52.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary
                        )
                    ) {
                        Icon(Icons.AutoMirrored.Filled.Chat, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(10.dp))
                        Text("Send Message", fontSize = 15.sp, fontWeight = FontWeight.Bold)
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedButton(
                        onClick = { selectedMember = null },
                        modifier = Modifier.fillMaxWidth().height(52.dp),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Icon(
                            Icons.Default.Person,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            "View Profile",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                TextButton(
                    onClick = { selectedMember = null },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        "Close",
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
fun MemberCard(
    name: String,
    role: String,
    initial: String,
    isCounselor: Boolean = false,
    profileImageUrl: String? = null,
    onClick: () -> Unit = {}
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .then(if (isCounselor) Modifier.border(1.5.dp, com.example.psychcure.ui.theme.PsychCurePrimary, RoundedCornerShape(16.dp)) else Modifier),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(
                        if (isCounselor) com.example.psychcure.ui.theme.PsychCureAccent.copy(alpha = 0.1f)
                        else com.example.psychcure.ui.theme.Gray100
                    ),
                contentAlignment = Alignment.Center
            ) {
                if (!profileImageUrl.isNullOrEmpty() && profileImageUrl != "default_profile.jpg") {
                    coil.compose.AsyncImage(
                        model = "http://172.29.206.34:5000$profileImageUrl",
                        contentDescription = "Member Profile",
                        contentScale = androidx.compose.ui.layout.ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Text(
                        initial,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isCounselor) com.example.psychcure.ui.theme.PsychCureAccent
                        else com.example.psychcure.ui.theme.Gray500
                    )
                }
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = name,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    if (isCounselor) {
                        Spacer(modifier = Modifier.width(8.dp))
                        Icon(
                            Icons.Default.Star,
                            contentDescription = null,
                            tint = Color(0xFFFFC107),
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
                Text(role, fontSize = 12.sp, color = com.example.psychcure.ui.theme.Gray600)
            }
            // Tap indicator chevron
            Icon(
                Icons.Default.ChevronRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.outline,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
fun AnnouncementsTab(
    isCounselor: Boolean = false,
    groupId: Int = -1,
    studentId: Int = -1
) {
    var announcements by remember { mutableStateOf(listOf<com.example.psychcure.network.AnnouncementItem>()) }

    var announcementTitle by remember { mutableStateOf("") }
    var announcementMessage by remember { mutableStateOf("") }
    var showError by remember { mutableStateOf(false) }
    var isSubmitting by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    fun fetchAnnouncements() {
        if (groupId != -1) {
            scope.launch {
                try {
                    val response = NetworkClient.apiService.getGroupAnnouncements(groupId)
                    if (response.isSuccessful && response.body()?.status == "success") {
                        announcements = response.body()?.announcements ?: emptyList()
                    }
                } catch (e: Exception) {
                    // Log error
                }
            }
        }
    }

    LaunchedEffect(groupId) {
        fetchAnnouncements()
    }

    Box(modifier = Modifier.fillMaxSize()) {
        SnackbarHost(hostState = snackbarHostState, modifier = Modifier.align(Alignment.BottomCenter))
        
        LazyColumn(
            modifier = Modifier.fillMaxSize()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            contentPadding = PaddingValues(vertical = 20.dp)
        ) {
        if (isCounselor) {
            // ─── Compose New Announcement Card ───
            item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    // Header
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .background(
                                    com.example.psychcure.ui.theme.PsychCurePrimary.copy(alpha = 0.12f),
                                    RoundedCornerShape(12.dp)
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Default.Campaign,
                                contentDescription = null,
                                tint = com.example.psychcure.ui.theme.PsychCurePrimary,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                "New Announcement",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                "Post to the group",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                    Spacer(modifier = Modifier.height(16.dp))

                    // Title field
                    OutlinedTextField(
                        value = announcementTitle,
                        onValueChange = {
                            announcementTitle = it
                            showError = false
                        },
                        label = { Text("Title", fontSize = 13.sp) },
                        placeholder = { Text("e.g. Session Reminder", fontSize = 13.sp, color = Color.LightGray) },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        singleLine = true,
                        isError = showError && announcementTitle.isBlank(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = com.example.psychcure.ui.theme.PsychCurePrimary,
                            unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
                            errorBorderColor = MaterialTheme.colorScheme.error
                        )
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // Message field
                    OutlinedTextField(
                        value = announcementMessage,
                        onValueChange = {
                            announcementMessage = it
                            showError = false
                        },
                        label = { Text("Message", fontSize = 13.sp) },
                        placeholder = { Text("Write your announcement here...", fontSize = 13.sp, color = Color.LightGray) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 100.dp),
                        shape = RoundedCornerShape(12.dp),
                        maxLines = 5,
                        isError = showError && announcementMessage.isBlank(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = com.example.psychcure.ui.theme.PsychCurePrimary,
                            unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
                            errorBorderColor = MaterialTheme.colorScheme.error
                        )
                    )

                    // Validation error hint
                    if (showError) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            "Please fill in both title and message.",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.error
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Post button
                    Button(
                        onClick = {
                            if (announcementTitle.isBlank() || announcementMessage.isBlank()) {
                                showError = true
                            } else {
                                scope.launch {
                                    isSubmitting = true
                                    try {
                                        val response = NetworkClient.apiService.createGroupAnnouncement(
                                            com.example.psychcure.network.CreateGroupAnnouncementRequest(
                                                group_id = groupId,
                                                counselor_id = studentId, // studentId is loggedInCounselorId in counselor_group_details
                                                title = announcementTitle.trim(),
                                                content = announcementMessage.trim()
                                            )
                                        )
                                        if (response.isSuccessful && response.body()?.status == "success") {
                                            announcementTitle = ""
                                            announcementMessage = ""
                                            showError = false
                                            fetchAnnouncements()
                                            snackbarHostState.showSnackbar("Announcement posted successfully")
                                        } else {
                                            val errorMsg = response.body()?.message ?: "Failed to post announcement"
                                            snackbarHostState.showSnackbar(errorMsg)
                                        }
                                    } catch (e: Exception) {
                                        snackbarHostState.showSnackbar("Error: ${e.message}")
                                    } finally {
                                        isSubmitting = false
                                    }
                                }
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp),
                        enabled = !isSubmitting,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = com.example.psychcure.ui.theme.PsychCurePrimary
                        )
                    ) {
                        if (isSubmitting) {
                            CircularProgressIndicator(modifier = Modifier.size(24.dp), color = Color.White, strokeWidth = 2.dp)
                        } else {
                            Icon(
                                Icons.AutoMirrored.Filled.Send,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                "Post Announcement",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }

        // ─── Info Banner ───
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = Color(0xFFF3E5F5),
                shape = RoundedCornerShape(8.dp)
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        Icons.Default.Info,
                        contentDescription = null,
                        tint = com.example.psychcure.ui.theme.PsychCurePrimary,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        "Counselor Only Posting",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = com.example.psychcure.ui.theme.PsychCurePrimary
                    )
                }
            }
        }
        } // Closing brace for if (isCounselor)

        // ─── Announcement List ───
        if (announcements.isEmpty()) {
            item {
                Box(
                    modifier = Modifier.fillMaxWidth().padding(top = 40.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            Icons.Default.Campaign,
                            contentDescription = null,
                            modifier = Modifier.size(48.dp),
                            tint = Color.LightGray
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            "No announcements yet",
                            color = Color.Gray,
                            fontSize = 15.sp
                        )
                    }
                }
            }
        } else {
            items(announcements) { ann ->
                AnnouncementCard(
                    title = ann.title,
                    time = ann.time,
                    content = ann.content,
                    author = ann.author_name ?: "Counselor",
                    icon = Icons.Default.Campaign,
                    iconColor = com.example.psychcure.ui.theme.PsychCurePrimary
                )
            }
        }
    }
}
}

@Composable
fun AnnouncementCard(title: String, time: String, content: String, author: String, icon: androidx.compose.ui.graphics.vector.ImageVector, iconColor: Color) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(verticalAlignment = Alignment.Top) {
                Box(
                    modifier = Modifier.size(36.dp).background(iconColor.copy(alpha = 0.1f), RoundedCornerShape(8.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(icon, contentDescription = null, tint = iconColor, modifier = Modifier.size(20.dp))
                }
                Spacer(modifier = Modifier.width(16.dp))
                Column {
                    Text(
                        text = title, 
                        fontSize = 15.sp, 
                        fontWeight = FontWeight.Bold, 
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 2,
                        lineHeight = 18.sp,
                        overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text("$author • $time", fontSize = 12.sp, color = com.example.psychcure.ui.theme.Gray500)
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
            Text(content, fontSize = 14.sp, color = com.example.psychcure.ui.theme.Gray600, lineHeight = 20.sp)
        }
    }
}

@Composable
fun PostCard(
    authorName: String,
    authorRole: String?,
    authorInitial: String,
    avatarColor: Color,
    avatarTextColor: Color,
    timeText: String,
    content: String,
    likes: Int,
    isLiked: Boolean,
    isPinned: Boolean,
    authorProfileImageUrl: String? = null,
    comments: List<com.example.psychcure.network.GroupComment> = emptyList(),
    onLikeClick: () -> Unit = {},
    onAddComment: (String) -> Unit = {}
) {
    var showCommentBox by remember { mutableStateOf(false) }
    var commentText by remember { mutableStateOf("") }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Author header row
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top
            ) {
                // Avatar
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(avatarColor),
                    contentAlignment = Alignment.Center
                ) {
                    if (!authorProfileImageUrl.isNullOrEmpty() && authorProfileImageUrl != "default_profile.jpg") {
                        coil.compose.AsyncImage(
                            model = "http://172.29.206.34:5000$authorProfileImageUrl",
                            contentDescription = "Author Profile",
                            contentScale = androidx.compose.ui.layout.ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        Text(
                            text = authorInitial,
                            color = avatarTextColor,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = authorName,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.weight(1f, fill = false),
                            maxLines = 1,
                            overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                        )
                        if (authorRole != null) {
                            Spacer(modifier = Modifier.width(8.dp))
                            Surface(
                                color = Color(0xFFF3E5F5),
                                shape = RoundedCornerShape(4.dp)
                            ) {
                                Text(
                                    text = authorRole,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = com.example.psychcure.ui.theme.PsychCurePrimary
                                )
                            }
                        }
                    }
                    Text(
                        text = timeText,
                        fontSize = 12.sp,
                        color = Color.LightGray
                    )
                }

                if (isPinned) {
                    Icon(
                        imageVector = Icons.Default.PushPin,
                        contentDescription = "Pinned",
                        tint = com.example.psychcure.ui.theme.PsychCurePrimary,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                }

                Icon(
                    imageVector = Icons.Default.MoreHoriz,
                    contentDescription = "More",
                    tint = Color.LightGray,
                    modifier = Modifier.size(20.dp)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Post content
            Text(
                text = content,
                fontSize = 14.sp,
                lineHeight = 20.sp,
                color = MaterialTheme.colorScheme.onSurface
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Like & Comment action row
            Row(verticalAlignment = Alignment.CenterVertically) {
                // Like button
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.clickable { onLikeClick() }
                ) {
                    Icon(
                        imageVector = if (isLiked) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                        contentDescription = "Like",
                        tint = if (isLiked) Color(0xFFE53935) else Color.Gray,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "$likes",
                        fontSize = 13.sp,
                        color = if (isLiked) Color(0xFFE53935) else Color.Gray,
                        fontWeight = if (isLiked) FontWeight.SemiBold else FontWeight.Normal
                    )
                }

                Spacer(modifier = Modifier.width(24.dp))

                // Comment button
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.clickable { showCommentBox = !showCommentBox }
                ) {
                    Icon(
                        imageVector = Icons.Default.ChatBubbleOutline,
                        contentDescription = "Comment",
                        tint = if (showCommentBox) MaterialTheme.colorScheme.primary else Color.Gray,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "${comments.size}",
                        fontSize = 13.sp,
                        color = if (showCommentBox) MaterialTheme.colorScheme.primary else Color.Gray,
                        fontWeight = if (showCommentBox) FontWeight.SemiBold else FontWeight.Normal
                    )
                }
            }

            // Existing posted comments
            if (comments.isNotEmpty()) {
                Spacer(modifier = Modifier.height(12.dp))
                comments.forEach { comment ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        val cInitial = comment.author_name.firstOrNull()?.toString() ?: "U"
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .background(
                                    if (comment.user_type == "counselor") com.example.psychcure.ui.theme.PsychCureAccent.copy(alpha = 0.1f)
                                    else MaterialTheme.colorScheme.primary.copy(alpha = 0.1f),
                                    CircleShape
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                cInitial,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (comment.user_type == "counselor") com.example.psychcure.ui.theme.PsychCureAccent else MaterialTheme.colorScheme.primary
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Surface(
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                                shape = RoundedCornerShape(topStart = 0.dp, topEnd = 12.dp, bottomEnd = 12.dp, bottomStart = 12.dp)
                            ) {
                                Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                                    Text(comment.author_name, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                                    Text(
                                        text = comment.content,
                                        fontSize = 13.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            Text(comment.created_at, fontSize = 10.sp, color = Color.Gray, modifier = Modifier.padding(start = 4.dp, top = 2.dp))
                        }
                    }
                }
            }

            // Add comment input box
            if (showCommentBox) {
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = commentText,
                        onValueChange = { commentText = it },
                        placeholder = { Text("Add a comment...", fontSize = 13.sp) },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(20.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                            unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant
                        ),
                        maxLines = 2,
                        textStyle = LocalTextStyle.current.copy(fontSize = 13.sp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            val trimmed = commentText.trim()
                            if (trimmed.isNotEmpty()) {
                                onAddComment(trimmed)
                                commentText = ""
                                showCommentBox = false
                            }
                        },
                        shape = RoundedCornerShape(20.dp),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary
                        )
                    ) {
                        Text("Post", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun GroupDetailsScreenPreview() {
    GroupDetailsScreen()
}
