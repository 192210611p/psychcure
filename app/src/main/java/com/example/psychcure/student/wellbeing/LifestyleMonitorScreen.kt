package com.example.psychcure.student.wellbeing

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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LifestyleMonitorScreen(
    studentId: Int = -1,
    onBackClick: () -> Unit = {},
    initialTab: Int = 0
) {
    val textDark = com.example.psychcure.ui.theme.PsychCureDark
    val bodyGray = Color(0xFF556970)
    val primaryTeal = com.example.psychcure.ui.theme.PsychCurePrimary
    val screenBg = com.example.psychcure.ui.theme.PsychCureBackground

    var selectedTabIndex by remember { mutableIntStateOf(initialTab) }

    Scaffold(
        topBar = {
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
            ) {
                TopAppBar(
                    title = {
                        Text(
                            "Lifestyle Monitor",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    },
                    navigationIcon = {
                        IconButton(onClick = onBackClick) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack, 
                                contentDescription = "Back", 
                                tint = Color.White
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent),
                    modifier = Modifier.statusBarsPadding()
                )
            }
        },

        containerColor = screenBg
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            // Tab Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                LifestyleTab(
                    text = "Sleep",
                    icon = Icons.Default.NightsStay,
                    isSelected = selectedTabIndex == 0,
                    onClick = { selectedTabIndex = 0 },
                    modifier = Modifier.weight(1f)
                )
                LifestyleTab(
                    text = "Screen",
                    icon = Icons.Default.Smartphone,
                    isSelected = selectedTabIndex == 1,
                    onClick = { selectedTabIndex = 1 },
                    modifier = Modifier.weight(1f)
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 8.dp)
            ) {
                when (selectedTabIndex) {
                    0 -> SleepTabContent(studentId)
                    1 -> ScreenTabContent(studentId)
                }
                Spacer(modifier = Modifier.height(32.dp))
            }
        }
    }
}

@Composable
fun LifestyleTab(
    text: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Button(
        onClick = onClick,
        modifier = modifier.height(44.dp),
        shape = RoundedCornerShape(12.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = if (isSelected) com.example.psychcure.ui.theme.PsychCurePrimary else Color(0xFFF3E5F5),
            contentColor = if (isSelected) Color.White else com.example.psychcure.ui.theme.PsychCureDark
        ),
        contentPadding = PaddingValues(horizontal = 8.dp)
    ) {
        Icon(icon, contentDescription = null, modifier = Modifier.size(18.dp))
        Spacer(modifier = Modifier.width(6.dp))
        Text(text, fontSize = 14.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun SleepTabContent(studentId: Int) {
    val textDark = Color(0xFF0F2630)
    val bodyGray = Color(0xFF556970)
    val primaryTeal = Color(0xFF0D8B7D)
    val context = androidx.compose.ui.platform.LocalContext.current

    var sleepHours by remember { mutableStateOf("") }
    var bedtime by remember { mutableStateOf("11:30 PM") }
    var screenTime by remember { mutableStateOf("") }
    var selectedEnergyLevel by remember { mutableIntStateOf(3) }
    var showInsight by remember { mutableStateOf(false) }
    var isSaved by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(0.dp)
    ) {
        Column(modifier = Modifier.padding(24.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.NightsStay, contentDescription = null, tint = Color(0xFFBA68C8))
                Spacer(modifier = Modifier.width(12.dp))
                Text("Sleep Data (Last 7 Days)", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = textDark)
            }
            
            Spacer(modifier = Modifier.height(24.dp))
            
            Text("Average Sleep Hours", fontSize = 14.sp, color = bodyGray)
            TextField(
                value = sleepHours,
                onValueChange = { sleepHours = it },
                placeholder = { Text("e.g. 6.5", color = Color.LightGray) },
                modifier = Modifier.fillMaxWidth(),
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = Color.Transparent,
                    unfocusedContainerColor = Color.Transparent,
                    focusedIndicatorColor = Color.LightGray,
                    unfocusedIndicatorColor = Color.LightGray
                )
            )

            Spacer(modifier = Modifier.height(24.dp))

            Text("Average Bedtime", fontSize = 14.sp, color = bodyGray)
            OutlinedButton(
                onClick = { /* In a real app, show TimePicker */ },
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                shape = RoundedCornerShape(12.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, Color.LightGray)
            ) {
                Text(bedtime, color = textDark)
                Spacer(modifier = Modifier.weight(1f))
                Icon(Icons.Default.Schedule, contentDescription = null, tint = bodyGray)
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text("Screen Time Before Sleep (mins)", fontSize = 14.sp, color = bodyGray)
            TextField(
                value = screenTime,
                onValueChange = { screenTime = it },
                placeholder = { Text("e.g. 60", color = Color.LightGray) },
                modifier = Modifier.fillMaxWidth(),
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = Color.Transparent,
                    unfocusedContainerColor = Color.Transparent,
                    focusedIndicatorColor = Color.LightGray,
                    unfocusedIndicatorColor = Color.LightGray
                )
            )

            Spacer(modifier = Modifier.height(24.dp))

            Text("Energy Level (1–5)", fontSize = 14.sp, color = bodyGray)
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                (1..5).forEach { level ->
                    val isSelected = level == selectedEnergyLevel
                    Box(
                        modifier = Modifier
                            .size(if (isSelected) 56.dp else 44.dp, 36.dp)
                            .background(
                                if (isSelected) Color(0xFFBA68C8) else Color.Transparent,
                                RoundedCornerShape(8.dp)
                            )
                            .clickable { selectedEnergyLevel = level },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = level.toString(),
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isSelected) Color.White else bodyGray
                        )
                    }
                }
            }
        }
    }

    val scope = rememberCoroutineScope()
    var isSubmitting by remember { mutableStateOf(false) }
    val simpleFeedback = remember(sleepHours) {
        val hours = sleepHours.toFloatOrNull()
        if (hours != null) {
            if (hours >= 7f) "Good sleep 👍"
            else if (hours < 6f) "Try to get more sleep 😴"
            else ""
        } else ""
    }

    Button(
        onClick = { 
            if (sleepHours.isBlank() || screenTime.isBlank()) {
                android.widget.Toast.makeText(context, "Please fill all fields", android.widget.Toast.LENGTH_SHORT).show()
                return@Button
            }
            if (studentId != -1) {
                scope.launch {
                    isSubmitting = true
                    try {
                        val response = com.example.psychcure.network.NetworkClient.apiService.saveLifestyleData(
                            com.example.psychcure.network.LifestyleLogRequest(
                                student_id = studentId,
                                sleep_hours = sleepHours.toFloatOrNull(),
                                bedtime = bedtime,
                                screen_time_before_sleep = screenTime.toIntOrNull(),
                                activity_level = null,
                                energy_level = selectedEnergyLevel
                            )
                        )
                        if (response.isSuccessful) {
                            isSaved = true
                            android.widget.Toast.makeText(context, "Saved successfully ✅", android.widget.Toast.LENGTH_SHORT).show()
                            kotlinx.coroutines.delay(2000)
                            isSaved = false
                        } else {
                            android.widget.Toast.makeText(context, "Failed to save data", android.widget.Toast.LENGTH_SHORT).show()
                        }
                    } catch (_: Exception) {
                    } finally {
                        isSubmitting = false
                    }
                }
            }
        },
        modifier = Modifier.fillMaxWidth().height(56.dp),
        shape = RoundedCornerShape(12.dp),
        colors = ButtonDefaults.buttonColors(containerColor = if (isSaved) Color(0xFF4CAF50) else primaryTeal),
        enabled = !isSubmitting && !isSaved
    ) {
        if (isSubmitting) {
            CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
        } else if (isSaved) {
            Icon(Icons.Default.Check, contentDescription = null)
            Spacer(modifier = Modifier.width(12.dp))
            Text("Saved successfully ✅", fontSize = 17.sp, fontWeight = FontWeight.Bold)
        } else {
            Icon(Icons.Default.Save, contentDescription = null)
            Spacer(modifier = Modifier.width(12.dp))
            Text("Save Sleep Data", fontSize = 17.sp, fontWeight = FontWeight.Bold)
        }
    }

    if (simpleFeedback.isNotEmpty()) {
        Spacer(modifier = Modifier.height(24.dp))
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFFE8F5E9))
        ) {
            Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(simpleFeedback, fontSize = 16.sp, fontWeight = FontWeight.Medium, color = textDark)
            }
        }
    }
}

@Composable
fun ScreenTabContent(studentId: Int) {
    val textDark = com.example.psychcure.ui.theme.PsychCureDark
    val bodyGray = Color(0xFF556970)
    val primaryTeal = com.example.psychcure.ui.theme.PsychCurePrimary
    val context = androidx.compose.ui.platform.LocalContext.current

    var totalScreenTime by remember { mutableStateOf("") }
    var socialMediaTime by remember { mutableStateOf("") }
    var studyScreenTime by remember { mutableStateOf("") }
    var usesAfterMidnight by remember { mutableStateOf(false) }
    var showInsight by remember { mutableStateOf(false) }
    var screenTimeBeforeSleep by remember { mutableStateOf("") }
    var isSaved by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(0.dp)
    ) {
        Column(modifier = Modifier.padding(24.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Smartphone, contentDescription = null, tint = Color(0xFFF48FB1))
                Spacer(modifier = Modifier.width(12.dp))
                Text("Screen Usage Data", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = textDark)
            }
            
            Spacer(modifier = Modifier.height(24.dp))
            
            Text("Total Daily Screen Time (hours)", fontSize = 14.sp, color = bodyGray)
            TextField(
                value = totalScreenTime,
                onValueChange = { totalScreenTime = it },
                placeholder = { Text("e.g. 7", color = Color.LightGray) },
                modifier = Modifier.fillMaxWidth(),
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = Color.Transparent,
                    unfocusedContainerColor = Color.Transparent,
                    focusedIndicatorColor = Color.LightGray,
                    unfocusedIndicatorColor = Color.LightGray
                )
            )

            Spacer(modifier = Modifier.height(24.dp))

            Text("Social Media Time (hours/day)", fontSize = 14.sp, color = bodyGray)
            TextField(
                value = socialMediaTime,
                onValueChange = { socialMediaTime = it },
                placeholder = { Text("e.g. 3", color = Color.LightGray) },
                modifier = Modifier.fillMaxWidth(),
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = Color.Transparent,
                    unfocusedContainerColor = Color.Transparent,
                    focusedIndicatorColor = Color.LightGray,
                    unfocusedIndicatorColor = Color.LightGray
                )
            )

            Spacer(modifier = Modifier.height(24.dp))

            Text("Study Screen Time (hours/day)", fontSize = 14.sp, color = bodyGray)
            TextField(
                value = studyScreenTime,
                onValueChange = { studyScreenTime = it },
                placeholder = { Text("e.g. 4", color = Color.LightGray) },
                modifier = Modifier.fillMaxWidth(),
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = Color.Transparent,
                    unfocusedContainerColor = Color.Transparent,
                    focusedIndicatorColor = Color.LightGray,
                    unfocusedIndicatorColor = Color.LightGray
                )
            )

            Spacer(modifier = Modifier.height(24.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Checkbox(
                    checked = usesAfterMidnight,
                    onCheckedChange = { usesAfterMidnight = it },
                    colors = CheckboxDefaults.colors(checkedColor = primaryTeal)
                )
                Text("Using phone after midnight regularly", fontSize = 14.sp, color = bodyGray)
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text("Screen Time Before Sleep (mins)", fontSize = 14.sp, color = bodyGray)
            TextField(
                value = screenTimeBeforeSleep,
                onValueChange = { screenTimeBeforeSleep = it },
                placeholder = { Text("e.g. 30", color = Color.LightGray) },
                modifier = Modifier.fillMaxWidth(),
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = Color.Transparent,
                    unfocusedContainerColor = Color.Transparent,
                    focusedIndicatorColor = Color.LightGray,
                    unfocusedIndicatorColor = Color.LightGray
                )
            )
        }
    }

    val scope = rememberCoroutineScope()
    var isSubmitting by remember { mutableStateOf(false) }
    val simpleFeedback = remember(totalScreenTime) {
        val hours = totalScreenTime.toFloatOrNull()
        if (hours != null) {
            if (hours <= 2f) "Screen time is good 👍"
            else if (hours > 3f) "Reduce screen time ⚠"
            else ""
        } else ""
    }

    Button(
        onClick = { 
            if (totalScreenTime.isBlank() || socialMediaTime.isBlank() || studyScreenTime.isBlank() || screenTimeBeforeSleep.isBlank()) {
                android.widget.Toast.makeText(context, "Please fill all fields", android.widget.Toast.LENGTH_SHORT).show()
                return@Button
            }
            if (studentId != -1) {
                scope.launch {
                    isSubmitting = true
                    try {
                        val response = com.example.psychcure.network.NetworkClient.apiService.saveLifestyleData(
                            com.example.psychcure.network.LifestyleLogRequest(
                                student_id = studentId,
                                sleep_hours = null,
                                bedtime = null,
                                screen_time_before_sleep = screenTimeBeforeSleep.toIntOrNull(),
                                activity_level = null,
                                energy_level = null
                            )
                        )
                        if (response.isSuccessful) {
                            isSaved = true
                            android.widget.Toast.makeText(context, "Saved successfully ✅", android.widget.Toast.LENGTH_SHORT).show()
                            kotlinx.coroutines.delay(2000)
                            isSaved = false
                        } else {
                            android.widget.Toast.makeText(context, "Failed to save data", android.widget.Toast.LENGTH_SHORT).show()
                        }
                    } catch (_: Exception) {}
                    finally { isSubmitting = false }
                }
            }
        },
        modifier = Modifier.fillMaxWidth().height(56.dp),
        shape = RoundedCornerShape(12.dp),
        colors = ButtonDefaults.buttonColors(containerColor = if (isSaved) Color(0xFF4CAF50) else primaryTeal),
        enabled = !isSubmitting && !isSaved
    ) {
        if (isSubmitting) {
            CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
        } else if (isSaved) {
            Icon(Icons.Default.Check, contentDescription = null)
            Spacer(modifier = Modifier.width(12.dp))
            Text("Saved successfully ✅", fontSize = 17.sp, fontWeight = FontWeight.Bold)
        } else {
            Icon(Icons.Default.Save, contentDescription = null)
            Spacer(modifier = Modifier.width(12.dp))
            Text("Save Screen Data", fontSize = 17.sp, fontWeight = FontWeight.Bold)
        }
    }

    if (simpleFeedback.isNotEmpty()) {
        Spacer(modifier = Modifier.height(24.dp))
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFFE8F5E9))
        ) {
            Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(simpleFeedback, fontSize = 16.sp, fontWeight = FontWeight.Medium, color = textDark)
            }
        }
    }
}


@Preview(showBackground = true)
@Composable
fun LifestyleMonitorScreenPreview() {
    LifestyleMonitorScreen()
}
