package com.example.psychcure.student.support

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.draw.clip
import com.example.psychcure.network.BrowseGroupItem
import com.example.psychcure.network.JoinGroupRequest
import com.example.psychcure.network.NetworkClient
import kotlinx.coroutines.launch
import androidx.compose.runtime.*
import androidx.compose.material3.*

data class SupportGroup(
    val title: String,
    val counselor: String,
    val description: String,
    val memberCount: String,
    val tags: List<String>
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BrowseGroupsScreen(
    studentId: Int = -1,
    onBackClick: () -> Unit = {},
    onJoinGroupSuccess: () -> Unit = {}
) {
    val textDark = MaterialTheme.colorScheme.onBackground
    val bodyGray = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
    val primaryTeal = MaterialTheme.colorScheme.primary
    val screenBg = MaterialTheme.colorScheme.background
    val cardBg = MaterialTheme.colorScheme.surface
    val filterBg = MaterialTheme.colorScheme.surfaceVariant

    var groups by remember { mutableStateOf<List<BrowseGroupItem>>(emptyList()) }
    var isLoading by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }
    var selectedFilter by remember { mutableStateOf("All") }
    val filters = listOf("All", "Anxiety", "Depression", "Academic Stress", "Wellness")
    val scope = rememberCoroutineScope()

    LaunchedEffect(selectedFilter, searchQuery) {
        isLoading = true
        try {
            val tag = if (selectedFilter == "All") "" else selectedFilter
            val response = NetworkClient.apiService.browseGroups(tag, searchQuery)
            if (response.isSuccessful) {
                groups = response.body()?.groups ?: emptyList()
            }
        } catch (e: Exception) {
            // Handle error
        } finally {
            isLoading = false
        }
    }

    val allGroups = listOf(
        SupportGroup(
            title = "Managing Exam Anxiety",
            counselor = "Dr. Sarah Johnson",
            description = "A safe space to discuss and manage stress related to upcoming finals.",
            memberCount = "12/15",
            tags = listOf("Anxiety", "Academic Stress")
        ),
        SupportGroup(
            title = "Mindfulness & Meditation",
            counselor = "Prof. Mark Davis",
            description = "Weekly guided meditation sessions and mindfulness practices.",
            memberCount = "8/20",
            tags = listOf("Wellness")
        ),
        SupportGroup(
            title = "Overcoming Depression",
            counselor = "Dr. Emily Chen",
            description = "Support group for students dealing with depressive symptoms.",
            memberCount = "14/15",
            tags = listOf("Depression")
        )
    )

    val filteredGroups = allGroups.filter { group ->
        val matchesFilter = selectedFilter == "All" || group.tags.contains(selectedFilter)
        val matchesSearch = group.title.contains(searchQuery, ignoreCase = true) || 
                          group.counselor.contains(searchQuery, ignoreCase = true) ||
                          group.description.contains(searchQuery, ignoreCase = true)
        matchesFilter && matchesSearch
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "Browse Groups",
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
        },
        containerColor = screenBg
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            // Search and Filter Section (Pinned at top)
            Column(
                modifier = Modifier
                    .background(MaterialTheme.colorScheme.surface)
                    .padding(horizontal = 24.dp, vertical = 16.dp)
            ) {
                // Search Field
                TextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    placeholder = { Text("Search groups...", color = Color.LightGray, fontSize = 14.sp) },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = Color.LightGray) },
                    shape = RoundedCornerShape(12.dp),
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = filterBg,
                        unfocusedContainerColor = filterBg,
                        focusedIndicatorColor = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent,
                        focusedTextColor = MaterialTheme.colorScheme.onSurface,
                        unfocusedTextColor = MaterialTheme.colorScheme.onSurface
                    ),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Filter Chips
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(filters) { filter ->
                        FilterChip(
                            selected = selectedFilter == filter,
                            onClick = { selectedFilter = filter },
                            label = { Text(filter) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = primaryTeal,
                                selectedLabelColor = Color.White,
                                containerColor = filterBg,
                                labelColor = bodyGray
                            ),
                            border = null,
                            shape = RoundedCornerShape(20.dp)
                        )
                    }
                }
            }

            // Groups List
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
            if (isLoading) {
                item {
                    Box(modifier = Modifier.fillParentMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = primaryTeal)
                    }
                }
            } else {
                items(groups) { group ->
                    BrowseGroupCard(
                        title = group.name,
                        counselor = group.counselor_name,
                        description = group.description,
                        memberCount = "${group.member_count}/${group.max_students}",
                        tags = group.tags.split(",").filter { it.isNotBlank() },
                        imageUrl = group.image_url,
                        onJoinClick = {
                            if (studentId == -1) return@BrowseGroupCard
                            scope.launch {
                                try {
                                    val resp = NetworkClient.apiService.requestJoinGroup(
                                        JoinGroupRequest(group.id, studentId)
                                    )
                                    if (resp.isSuccessful) {
                                        onJoinGroupSuccess()
                                    }
                                } catch (e: Exception) {}
                            }
                        }
                    )
                }

                if (groups.isEmpty()) {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(32.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("No groups found match your search.", color = bodyGray)
                        }
                    }
                }
            }
            }
        }
    }
}

@Composable
fun BrowseGroupCard(
    title: String,
    counselor: String,
    description: String,
    memberCount: String,
    tags: List<String>,
    imageUrl: String? = null,
    onJoinClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                if (!imageUrl.isNullOrEmpty() && imageUrl != "default_group.jpg") {
                    coil.compose.AsyncImage(
                        model = "http://172.29.206.34:5000$imageUrl",
                        contentDescription = "Group Image",
                        contentScale = androidx.compose.ui.layout.ContentScale.Crop,
                        modifier = Modifier
                            .size(60.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .padding(end = 12.dp)
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .size(60.dp)
                            .background(Color(0xFF5C6BC0).copy(alpha = 0.1f), RoundedCornerShape(12.dp))
                            .padding(end = 12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.Groups, contentDescription = null, tint = Color(0xFF5C6BC0), modifier = Modifier.size(30.dp))
                    }
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = counselor,
                        fontSize = 14.sp,
                        color = com.example.psychcure.ui.theme.PsychCurePrimary,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
                
                Surface(
                    color = Color(0xFFF1F3F4),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Groups,
                            contentDescription = null,
                            modifier = Modifier.size(14.dp),
                            tint = Color(0xFF556970)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = memberCount,
                            fontSize = 12.sp,
                            color = Color(0xFF556970)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            
            Text(
                text = description,
                fontSize = 14.sp,
                color = Color(0xFF556970),
                lineHeight = 20.sp
            )

            Spacer(modifier = Modifier.height(20.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    tags.forEach { tag ->
                        Surface(
                            color = Color(0xFFF3E5F5),
                            shape = RoundedCornerShape(4.dp)
                        ) {
                            Text(
                                text = tag,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                fontSize = 11.sp,
                                color = Color(0xFF90A4AE)
                            )
                        }
                    }
                }
                
                Button(
                    onClick = onJoinClick,
                    colors = ButtonDefaults.buttonColors(containerColor = com.example.psychcure.ui.theme.PsychCurePrimary),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.height(40.dp),
                    contentPadding = PaddingValues(horizontal = 16.dp)
                ) {
                    Text("Join Group", fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun BrowseGroupsScreenPreview() {
    BrowseGroupsScreen()
}
