package com.example.psychcure.counselor.sessions
import kotlinx.coroutines.launch

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CounselorNewSessionScreen(
    counselorId: Int = -1,
    onBackClick: () -> Unit = {},
    onBookClick: () -> Unit = {}
) {
    val textDark = com.example.psychcure.ui.theme.PsychCureText
    val bodyGray = com.example.psychcure.ui.theme.Gray600
    val primaryColor = com.example.psychcure.ui.theme.PsychCurePrimary
    val screenBg = com.example.psychcure.ui.theme.PsychCureBackground
    val surfaceColor = Color.White

    var sessionType by remember { mutableStateOf("In-Person") }
    var selectedStudentName by remember { mutableStateOf("") }
    var selectedStudentId by remember { mutableStateOf(-1) }
    var sessionDate by remember { mutableStateOf("") }
    var sessionTime by remember { mutableStateOf("") }
    var agenda by remember { mutableStateOf("") }

    var studentList by remember { mutableStateOf<List<com.example.psychcure.network.SimpleStudentData>>(emptyList()) }
    var expandedStudents by remember { mutableStateOf(false) }
    var isLoading by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        try {
            val res = com.example.psychcure.network.NetworkClient.apiService.getApprovedStudentsCounselor()
            if (res.isSuccessful) {
                studentList = res.body()?.students ?: emptyList()
            }
        } catch (_: Exception) {}
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "New Session",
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
                colors = TopAppBarDefaults.topAppBarColors(containerColor = surfaceColor)
            )
        },
        containerColor = screenBg
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(20.dp)
        ) {
            Text(
                "Select Student",
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                color = bodyGray
            )
            Spacer(modifier = Modifier.height(8.dp))
            
            Box {
                Surface(
                    onClick = { expandedStudents = true },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    color = surfaceColor,
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFEEEEEE))
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = if (selectedStudentName.isEmpty()) "Choose a student..." else selectedStudentName,
                            color = if (selectedStudentName.isEmpty()) Color.LightGray else textDark,
                            fontSize = 15.sp
                        )
                        Icon(
                            Icons.Default.KeyboardArrowDown,
                            contentDescription = null,
                            tint = bodyGray,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                DropdownMenu(
                    expanded = expandedStudents,
                    onDismissRequest = { expandedStudents = false },
                    modifier = Modifier.fillMaxWidth(0.9f)
                ) {
                    studentList.forEach { student ->
                        DropdownMenuItem(
                            text = { Text("${student.full_name} (${student.student_id})") },
                            onClick = {
                                selectedStudentName = student.full_name
                                selectedStudentId = student.id
                                expandedStudents = false
                            }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Row(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        "Date",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = bodyGray
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = sessionDate,
                        onValueChange = { sessionDate = it },
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = { Text("YYYY-MM-DD", fontSize = 14.sp) },
                        shape = RoundedCornerShape(12.dp),
                        trailingIcon = { Icon(Icons.Default.CalendarToday, null, modifier = Modifier.size(18.dp)) }
                    )
                }
                Spacer(modifier = Modifier.width(16.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        "Time",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = bodyGray
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = sessionTime,
                        onValueChange = { sessionTime = it },
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = { Text("HH:MM", fontSize = 14.sp) },
                        shape = RoundedCornerShape(12.dp),
                        trailingIcon = { Icon(Icons.Default.Schedule, null, modifier = Modifier.size(18.dp)) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                "Session Agenda (Optional)",
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                color = bodyGray
            )
            Spacer(modifier = Modifier.height(12.dp))
            TextField(
                value = agenda,
                onValueChange = { agenda = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(120.dp),
                placeholder = {
                    Text(
                        "Brief description of session focus...",
                        color = Color.LightGray,
                        fontSize = 14.sp
                    )
                },
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = surfaceColor,
                    unfocusedContainerColor = surfaceColor,
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent
                ),
                shape = RoundedCornerShape(12.dp)
            )

            Spacer(modifier = Modifier.weight(1f))
            Spacer(modifier = Modifier.height(32.dp))

            Button(
                onClick = {
                    if (selectedStudentId != -1 && sessionDate.isNotEmpty() && sessionTime.isNotEmpty()) {
                        scope.launch {
                            isLoading = true
                            try {
                                val res = com.example.psychcure.network.NetworkClient.apiService.bookSession(
                                    com.example.psychcure.network.BookSessionRequest(
                                        student_id = selectedStudentId,
                                        counselor_id = counselorId,
                                        session_date = sessionDate,
                                        session_time = sessionTime,
                                        notes = agenda
                                    )
                                )
                                if (res.isSuccessful) {
                                    onBookClick()
                                }
                            } catch (_: Exception) {}
                            finally { isLoading = false }
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = com.example.psychcure.ui.theme.PsychCureSecondary),
                enabled = !isLoading
            ) {
                if (isLoading) CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
                else Text("Book Session", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.White)
            }
        }
    }
}

@Composable
fun TabSelectionItem(
    icon: ImageVector,
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        color = if (isSelected) Color.White else Color.Transparent,
        shape = RoundedCornerShape(10.dp),
        modifier = modifier
            .height(44.dp)
            .clickable { onClick() },
        shadowElevation = if (isSelected) 2.dp else 0.dp
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                icon,
                contentDescription = null,
                modifier = Modifier.size(20.dp),
                tint = if (isSelected) Color(0xFF0F2630) else Color.Gray
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                label,
                fontSize = 14.sp,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                color = if (isSelected) Color(0xFF0F2630) else Color.Gray
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun CounselorNewSessionScreenPreview() {
    CounselorNewSessionScreen()
}
