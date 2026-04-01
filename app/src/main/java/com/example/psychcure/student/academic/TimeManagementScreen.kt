package com.example.psychcure.student.academic

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.automirrored.filled.ArrowBack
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
import com.example.psychcure.network.NetworkClient
import com.example.psychcure.network.ScheduleItemData
import com.example.psychcure.network.TimeManagementRequest
import com.example.psychcure.network.TimeManagementResponse
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TimeManagementScreen(
    studentId: Int = -1,
    onBackClick: () -> Unit = {}
) {
    val textDark = MaterialTheme.colorScheme.onBackground
    val bodyGray = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
    val screenBg = MaterialTheme.colorScheme.background

    var classesPerWeek by remember { mutableStateOf(20f) }
    var pendingAssignments by remember { mutableStateOf(3f) }
    var studyHoursPerDay by remember { mutableStateOf(4f) }
    var sleepHoursPerNight by remember { mutableStateOf(7f) }
    var showResults by remember { mutableStateOf(false) }

    val scope = rememberCoroutineScope()
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var timeMgmtResponse by remember { mutableStateOf<TimeManagementResponse?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "Time Management Tools",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = textDark
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = textDark)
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
                .verticalScroll(rememberScrollState())
                .padding(bottom = 32.dp)
        ) {
            Spacer(modifier = Modifier.height(24.dp))
            
            Column(modifier = Modifier.padding(horizontal = 20.dp)) {
                Text(
                    text = "Smart Time Planner",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = textDark
                )
                
                Text(
                    text = "Enter your current academic load for personalized time suggestions.",
                    fontSize = 14.sp,
                    color = bodyGray,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }

            Spacer(modifier = Modifier.height(32.dp))

            // Input Card
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(0.dp)
            ) {
                Column(modifier = Modifier.padding(24.dp)) {
                    // Classes per week
                    Text("Classes per week: ${classesPerWeek.toInt()} hours", fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = bodyGray)
                    Slider(
                        value = classesPerWeek,
                        onValueChange = { classesPerWeek = it },
                        valueRange = 0f..50f,
                        steps = 49,
                        colors = SliderDefaults.colors(thumbColor = MaterialTheme.colorScheme.primary, activeTrackColor = MaterialTheme.colorScheme.primary)
                    )

                    Spacer(modifier = Modifier.height(20.dp))

                    // Pending Assignments
                    Text("Pending Assignments: ${pendingAssignments.toInt()}", fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = bodyGray)
                    Slider(
                        value = pendingAssignments,
                        onValueChange = { pendingAssignments = it },
                        valueRange = 0f..20f,
                        steps = 19,
                        colors = SliderDefaults.colors(thumbColor = MaterialTheme.colorScheme.primary, activeTrackColor = MaterialTheme.colorScheme.primary)
                    )

                    Spacer(modifier = Modifier.height(20.dp))

                    // Study Hours
                    Text("Study Hours per Day: ${studyHoursPerDay.toInt()} hours", fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = bodyGray)
                    Slider(
                        value = studyHoursPerDay,
                        onValueChange = { studyHoursPerDay = it },
                        valueRange = 0f..15f,
                        steps = 14,
                        colors = SliderDefaults.colors(thumbColor = MaterialTheme.colorScheme.primary, activeTrackColor = MaterialTheme.colorScheme.primary)
                    )

                    Spacer(modifier = Modifier.height(20.dp))

                    // Sleep Hours
                    Text("Sleep Hours per Night: ${sleepHoursPerNight.toInt()} hours", fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = bodyGray)
                    Slider(
                        value = sleepHoursPerNight,
                        onValueChange = { sleepHoursPerNight = it },
                        valueRange = 0f..12f,
                        steps = 11,
                        colors = SliderDefaults.colors(thumbColor = MaterialTheme.colorScheme.primary, activeTrackColor = MaterialTheme.colorScheme.primary)
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            if (errorMessage != null) {
                Text(
                    text = errorMessage!!,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp),
                    fontSize = 14.sp
                )
            }

            Button(
                onClick = {
                    scope.launch {
                        isLoading = true
                        errorMessage = null
                        try {
                            val request = TimeManagementRequest(
                                student_id = studentId,
                                classes_per_week = classesPerWeek.toInt(),
                                pending_assignments = pendingAssignments.toInt(),
                                study_hours_per_day = studyHoursPerDay,
                                sleep_hours_per_night = sleepHoursPerNight
                            )
                            val response = NetworkClient.apiService.saveTimeManagement(request)
                            if (response.isSuccessful && response.body()?.status == "success") {
                                timeMgmtResponse = response.body()
                                showResults = true
                            } else {
                                errorMessage = response.body()?.message ?: "Failed to save data"
                            }
                        } catch (e: Exception) {
                            errorMessage = "Error: ${e.message}"
                        } finally {
                            isLoading = false
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .height(56.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                enabled = !isLoading
            ) {
                if (isLoading) {
                    CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
                } else {
                    Icon(Icons.Default.AutoAwesome, contentDescription = null)
                    Spacer(modifier = Modifier.width(12.dp))
                    Text("Show Suggestions & Schedule", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                }
            }

            if (showResults && timeMgmtResponse != null) {
                Spacer(modifier = Modifier.height(24.dp))
                
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(0.dp)
                ) {
                    Column(modifier = Modifier.padding(24.dp)) {
                        // Workload Status
                        val workloadColor = when (timeMgmtResponse?.workload_status) {
                            "High Workload" -> Color(0xFFE57373)
                            "Moderate Workload" -> Color(0xFFFFB74D)
                            else -> Color(0xFF81C784)
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Surface(
                                shape = CircleShape,
                                color = workloadColor.copy(alpha = 0.2f),
                                modifier = Modifier.size(12.dp)
                            ) {
                                Box(modifier = Modifier.size(8.dp), contentAlignment = Alignment.Center) {
                                    Surface(shape = CircleShape, color = workloadColor, modifier = Modifier.size(6.dp)) {}
                                }
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Current Status: ${timeMgmtResponse?.workload_status}",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = workloadColor
                            )
                        }

                        Spacer(modifier = Modifier.height(24.dp))

                        Text(
                            "✨ SMART SUGGESTIONS",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        
                        timeMgmtResponse?.suggestions?.forEach { sugg ->
                            TimeSuggestionItem(
                                if (sugg.contains("balanced")) Icons.Default.CheckCircle else Icons.Default.Lightbulb, 
                                sugg
                            )
                        }

                        Spacer(modifier = Modifier.height(32.dp))

                        Text(
                            "📅 DAILY SCHEDULE PLAN",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        
                        timeMgmtResponse?.schedule?.forEach { item ->
                            ScheduleItem(item.time, item.task)
                        }

                        Spacer(modifier = Modifier.height(24.dp))
                        
                        Button(
                            onClick = { showResults = false },
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondaryContainer, contentColor = MaterialTheme.colorScheme.onSecondaryContainer)
                        ) {
                            Text("Update Details")
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun TimeSuggestionItem(icon: androidx.compose.ui.graphics.vector.ImageVector, text: String) {
    Row(modifier = Modifier.padding(vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
        Spacer(modifier = Modifier.width(12.dp))
        Text(text, fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
fun ScheduleItem(time: String, task: String) {
    Row(modifier = Modifier.padding(vertical = 10.dp)) {
        Column(modifier = Modifier.width(110.dp)) {
            Text(time, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
        }
        Text("•", modifier = Modifier.padding(horizontal = 8.dp), color = MaterialTheme.colorScheme.primary)
        Text(task, fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Preview(showBackground = true)
@Composable
fun TimeManagementScreenPreview() {
    TimeManagementScreen()
}
