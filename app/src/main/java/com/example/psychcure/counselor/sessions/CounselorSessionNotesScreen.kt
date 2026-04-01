package com.example.psychcure.counselor.sessions
import kotlinx.coroutines.launch

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CounselorSessionNotesScreen(
    counselorId: Int = -1,
    onBackClick: () -> Unit = {},
    onAddNoteClick: () -> Unit = {},
    onEditNoteClick: (String, Int) -> Unit = { _, _ -> }
) {
    val textDark = Color(0xFF0F2630)
    val bodyGray = Color(0xFF556970)
    val primaryBlue = Color(0xFF5C6BC0)
    val screenBg = Color(0xFFF8F9FA)

    var notes by remember { mutableStateOf<List<com.example.psychcure.network.SessionNoteData>>(emptyList()) }
    var isLoading by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }

    LaunchedEffect(counselorId) {
        if (counselorId != -1) {
            isLoading = true
            try {
                val res = com.example.psychcure.network.NetworkClient.apiService.getSessionNotes(counselorId)
                if (res.isSuccessful) {
                    notes = res.body()?.notes ?: emptyList()
                }
            } catch (_: Exception) {}
            finally { isLoading = false }
        }
    }

    val filteredNotes = notes.filter { 
        it.student_name.contains(searchQuery, ignoreCase = true) || 
        it.student_cid.contains(searchQuery, ignoreCase = true) 
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Session Notes", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = textDark) },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = textDark)
                    }
                },
                actions = {
                    Button(
                        onClick = onAddNoteClick,
                        colors = ButtonDefaults.buttonColors(containerColor = primaryBlue),
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 0.dp),
                        modifier = Modifier.padding(end = 12.dp).height(36.dp)
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Add Note", fontSize = 14.sp, fontWeight = FontWeight.Bold)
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
            // Search Bar
            TextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp)
                    .height(52.dp),
                placeholder = { Text("Search by student name or ID...", color = Color.LightGray, fontSize = 14.sp) },
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = Color(0xFFF1F3F4),
                    unfocusedContainerColor = Color(0xFFF1F3F4),
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent
                ),
                shape = RoundedCornerShape(12.dp),
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = Color.Gray) }
            )

            if (isLoading) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = primaryBlue)
                }
            } else if (filteredNotes.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("No session notes found", color = bodyGray)
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    items(filteredNotes) { note ->
                        SessionNoteCardV2(note, onEditNoteClick)
                    }
                }
            }
        }
    }
}

@Composable
fun SessionNoteCardV2(note: com.example.psychcure.network.SessionNoteData, onEditClick: (String, Int) -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(modifier = Modifier.size(40.dp).background(Color(0xFFE8EAF6), CircleShape), contentAlignment = Alignment.Center) {
                    Text(note.student_name.take(2).uppercase(), color = Color(0xFF3F51B5), fontWeight = FontWeight.Bold)
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(note.student_name, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color(0xFF0F2630))
                    Text(note.student_cid, fontSize = 12.sp, color = Color.Gray)
                }
            }
            
            Spacer(modifier = Modifier.height(12.dp))
            
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("${note.created_at}   •   ", fontSize = 13.sp, color = Color.Gray)
                Text(note.format.uppercase(), fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color(0xFF5C6BC0))
            }
            
            Spacer(modifier = Modifier.height(12.dp))
            
            Text(
                text = note.content,
                fontSize = 13.sp,
                color = Color.Gray,
                lineHeight = 18.sp,
                maxLines = 3
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            HorizontalDivider(color = Color(0xFFF1F3F4))
            Spacer(modifier = Modifier.height(8.dp))
            
            Row(verticalAlignment = Alignment.CenterVertically) {
                Row(
                    modifier = Modifier.clickable { onEditClick(note.student_name, note.id) },
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(16.dp), tint = Color(0xFF5C6BC0))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Edit", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color(0xFF5C6BC0))
                }

                Spacer(modifier = Modifier.weight(1f))
                IconButton(onClick = { }) {
                    Icon(Icons.Default.ChevronRight, contentDescription = null, tint = Color.LightGray)
                }
            }
        }
    }
}

@Composable
fun RiskFilterChip(label: String, isSelected: Boolean, color: Color, textColor: Color = Color.White) {
    Surface(
        color = if (isSelected) color else color.copy(alpha = 0.5f),
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier.height(32.dp)
    ) {
        Box(
            modifier = Modifier.padding(horizontal = 12.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = label,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = if (isSelected) textColor else textColor.copy(alpha = 0.7f)
            )
        }
    }
}

@Composable
fun SessionNoteCard(note: NoteData, onEditClick: (String) -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(modifier = Modifier.size(40.dp).background(Color(0xFFE8EAF6), CircleShape), contentAlignment = Alignment.Center) {
                    Text(note.initials, color = Color(0xFF3F51B5), fontWeight = FontWeight.Bold)
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(note.studentName, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color(0xFF0F2630))
                    Text(note.studentId, fontSize = 12.sp, color = Color.Gray)
                }
                RiskBadge(note.riskLevel)
            }
            
            Spacer(modifier = Modifier.height(12.dp))
            
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("${note.date}   •   ${note.duration} min   •   ", fontSize = 13.sp, color = Color.Gray)
                Text(note.format, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color(0xFF5C6BC0))
            }
            
            Spacer(modifier = Modifier.height(12.dp))
            
            Text(
                text = note.preview,
                fontSize = 13.sp,
                color = Color.Gray,
                lineHeight = 18.sp,
                maxLines = 2
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            HorizontalDivider(color = Color(0xFFF1F3F4))
            Spacer(modifier = Modifier.height(8.dp))
            
            Row(verticalAlignment = Alignment.CenterVertically) {
                Row(
                    modifier = Modifier.clickable { onEditClick(note.studentName) },
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(16.dp), tint = Color(0xFF5C6BC0))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Edit", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color(0xFF5C6BC0))
                }

                Spacer(modifier = Modifier.weight(1f))
                IconButton(onClick = { }) {
                    Icon(Icons.Default.ChevronRight, contentDescription = null, tint = Color.LightGray)
                }
            }
        }
    }
}

@Composable
fun RiskBadge(level: String) {
    val (bgColor, textColor, icon) = when (level) {
        "High" -> Triple(Color(0xFFFFEBEE), Color(0xFFC62828), Icons.Default.Warning)
        "Moderate" -> Triple(Color(0xFFFFF3E0), Color(0xFFE65100), Icons.Default.AccessTime)
        else -> Triple(Color(0xFFE8F5E9), Color(0xFF2E7D32), Icons.Default.CheckCircle)
    }
    
    Surface(color = bgColor, shape = RoundedCornerShape(12.dp)) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(14.dp), tint = textColor)
            Spacer(modifier = Modifier.width(4.dp))
            Text(level, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = textColor)
        }
    }
}

data class NoteData(
    val studentName: String,
    val studentId: String,
    val initials: String,
    val date: String,
    val duration: Int,
    val format: String,
    val riskLevel: String,
    val preview: String
)

val sampleNotes = listOf(
    NoteData("Alex M.", "STU-2024-001", "AM", "Mar 15, 2024", 45, "soap", "Moderate", "Student reported increased anxiety around upcoming finals. Discussed cognitive reframing techniques..."),
    NoteData("Meera S.", "STU-2024-009", "MS", "Mar 14, 2024", 50, "dap", "High", "Expressed persistent low mood and difficulty concentrating. Sleep disruption noted. Escalation..."),
    NoteData("Priya K.", "STU-2024-018", "PK", "Mar 13, 2024", 45, "soap", "Low", "Positive progress noted. Student demonstrated improved coping strategies. Academic performance stabilizing..."),
    NoteData("James T.", "STU-2024-032", "JT", "Mar 12, 2024", 40, "free", "Low", "Initial session. Student presented with social anxiety symptoms. Rapport established successfully...")
)

@Preview(showBackground = true)
@Composable
fun CounselorSessionNotesScreenPreview() {
    CounselorSessionNotesScreen()
}
