package com.example.psychcure.counselor.groups

import androidx.compose.foundation.background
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.draw.clip

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CounselorGroupsScreen(
    counselorId: Int = -1,
    showSuccessMessage: Boolean = false,
    onBackClick: () -> Unit = {},
    onViewGroupClick: (String, Int) -> Unit = { _, _ -> },
    onCreateGroupClick: () -> Unit = {}
) {
    val textDark = Color(0xFF0F2630)
    val bodyGray = Color(0xFF556970)
    val primaryTeal = Color(0xFF0D8B7D)
    val screenBg = Color(0xFFF8F9FA)

    var groups by remember { mutableStateOf<List<com.example.psychcure.network.GroupData>>(emptyList()) }
    var isLoading by remember { mutableStateOf(false) }

    LaunchedEffect(counselorId) {
        if (counselorId != -1) {
            isLoading = true
            try {
                val response = com.example.psychcure.network.NetworkClient.apiService.getCounselorGroups(counselorId)
                if (response.isSuccessful) {
                    groups = response.body()?.groups ?: emptyList()
                }
            } catch (_: Exception) {}
            finally { isLoading = false }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("My Managed Groups", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = textDark) },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = textDark)
                    }
                },
                actions = {
                    IconButton(onClick = onCreateGroupClick) {
                        Icon(imageVector = Icons.Default.Add, contentDescription = "Create Group", tint = primaryTeal)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
            )
        },
        containerColor = screenBg
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            if (showSuccessMessage) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 12.dp),
                    color = Color(0xFFE8F5E9),
                    shape = RoundedCornerShape(12.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFA5D6A7))
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .background(Color.White, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Default.Check,
                                contentDescription = null,
                                tint = Color(0xFF2E7D32),
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(16.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                "Group created successfully!",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF1B5E20)
                            )
                            Text(
                                "It now appears below.",
                                fontSize = 13.sp,
                                color = Color(0xFF2E7D32)
                            )
                        }
                        IconButton(onClick = { /* Dismiss logic could go here */ }) {
                            Icon(Icons.Default.Close, contentDescription = null, tint = Color(0xFF2E7D32), modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }
            
            // Groups List
            if (isLoading) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = primaryTeal)
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(20.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    item {
                        Text(
                            "Currently Managing",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = textDark,
                            modifier = Modifier.padding(bottom = 8.dp)
                        )
                    }

                    items(groups) { group ->
                        CounselorGroupCard(
                            group = CounselorGroupData(
                                name = group.name,
                                studentCount = "${group.member_count} students",
                                nextSession = group.frequency,
                                themeColor = Color(0xFF5C6BC0),
                                imageUrl = group.image_url
                            ),
                            onClick = { onViewGroupClick(group.name, group.id) }
                        )
                    }

                    if (groups.isEmpty()) {
                        item {
                            Box(modifier = Modifier.fillMaxWidth().height(200.dp), contentAlignment = Alignment.Center) {
                                Text("You are not managing any groups yet.", color = bodyGray)
                            }
                        }
                    }
                }
            }
        }
    }
}

data class CounselorGroupData(
    val name: String,
    val studentCount: String,
    val nextSession: String,
    val themeColor: Color,
    val imageUrl: String? = null
)

@Composable
fun CounselorGroupCard(
    group: CounselorGroupData,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFEEEEEE))
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (!group.imageUrl.isNullOrEmpty() && group.imageUrl != "default_group.jpg") {
                    coil.compose.AsyncImage(
                        model = "http://172.29.206.34:5000" + group.imageUrl,
                        contentDescription = "Group Image",
                        contentScale = androidx.compose.ui.layout.ContentScale.Crop,
                        modifier = Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(12.dp))
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .background(group.themeColor.copy(alpha = 0.1f), RoundedCornerShape(12.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.Groups, contentDescription = null, tint = group.themeColor, modifier = Modifier.size(24.dp))
                    }
                }
                Spacer(modifier = Modifier.width(16.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(group.name, fontSize = 17.sp, fontWeight = FontWeight.Bold, color = Color(0xFF0F2630))
                    Text(group.studentCount, fontSize = 13.sp, color = Color(0xFF90A4AE))
                }
                Icon(Icons.Default.ChevronRight, contentDescription = null, tint = Color(0xFFCFD8DC))
            }

            Spacer(modifier = Modifier.height(20.dp))
            HorizontalDivider(color = Color(0xFFF5F5F5), thickness = 1.dp)
            Spacer(modifier = Modifier.height(16.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Schedule, contentDescription = null, tint = Color(0xFF90A4AE), modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text("Next Session:", fontSize = 12.sp, color = Color(0xFF90A4AE))
                    Text(
                        group.nextSession, 
                        fontSize = 13.sp, 
                        fontWeight = FontWeight.SemiBold, 
                        color = Color(0xFF556970),
                        maxLines = 1,
                        overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                    )
                }
                
                Spacer(modifier = Modifier.width(8.dp))
                
                TextButton(
                    onClick = onClick,
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                    modifier = Modifier.height(36.dp),
                    shape = RoundedCornerShape(18.dp),
                    colors = ButtonDefaults.textButtonColors(containerColor = Color(0xFF0D8B7D).copy(alpha = 0.1f))
                ) {
                    Text("Manage", color = Color(0xFF0D8B7D), fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(Icons.Default.Settings, contentDescription = null, modifier = Modifier.size(14.dp), tint = Color(0xFF0D8B7D))
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun CounselorGroupsScreenPreview() {
    CounselorGroupsScreen()
}
