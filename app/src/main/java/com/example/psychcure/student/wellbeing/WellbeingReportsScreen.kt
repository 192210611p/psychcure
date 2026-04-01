package com.example.psychcure.student.wellbeing

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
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
import com.example.psychcure.network.CheckinData
import com.example.psychcure.network.LifestyleLogEntry
import com.example.psychcure.network.LifestyleTrendEntry
import com.example.psychcure.network.NetworkClient

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WellbeingReportsScreen(
    studentId: Int = -1,
    onBackClick: () -> Unit = {}
) {
    val textDark = Color(0xFF0F2630)
    val bodyGray = Color(0xFF556970)
    val screenBg = Color(0xFFF8F9FA)
    
    var isLoading by remember { mutableStateOf(false) }
    var recentCheckins by remember { mutableStateOf<List<CheckinData>>(emptyList()) }
    var lifestyleTrends by remember { mutableStateOf<List<LifestyleTrendEntry>>(emptyList()) }
    var lifestyleLogs by remember { mutableStateOf<List<LifestyleLogEntry>>(emptyList()) }
    
    LaunchedEffect(studentId) {
        if (studentId != -1) {
            isLoading = true
            try {
                val response = NetworkClient.apiService.getWellbeingReports(studentId)
                if (response.isSuccessful) {
                    val body = response.body()
                    if (body != null) {
                        recentCheckins = body.recent ?: emptyList()
                        lifestyleTrends = body.lifestyle_trends ?: emptyList()
                        lifestyleLogs = body.lifestyle_logs ?: emptyList()
                    }
                }
            } catch (e: Exception) {
                // Silently handle
            } finally {
                isLoading = false
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Wellbeing Reports", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = textDark) },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = textDark)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White),
                windowInsets = WindowInsets(0, 0, 0, 0)
            )
        },
        containerColor = screenBg
    ) { paddingValues ->
        if (isLoading) {
            Box(modifier = Modifier.fillMaxSize().padding(paddingValues), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = Color(0xFF0D8B7D), strokeWidth = 3.dp)
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(24.dp)
            ) {
                // Determine latest values
                val latestCheckin = recentCheckins.maxByOrNull { it.created_at }
                val latestTrend = lifestyleTrends.maxByOrNull { it.created_at }
                val latestLog = lifestyleLogs.maxByOrNull { it.created_at }

                val currentMood = latestCheckin?.mood ?: "No Data"
                val currentStressLevel = latestTrend?.stress_level?.toString() ?: "No Data"
                val currentSleepHours = latestTrend?.sleep_hours?.let { "$it h" } ?: "No Data"
                val currentEnergyLevel = latestTrend?.energy_level?.toString() ?: "No Data"

                // Section A: Today's Status
                Column {
                    Text("Today's Status", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = textDark)
                    Spacer(modifier = Modifier.height(12.dp))
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        elevation = CardDefaults.cardElevation(0.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            StatusRow("Mood", currentMood)
                            HorizontalDivider(color = screenBg)
                            StatusRow("Stress Level", "$currentStressLevel/10")
                            HorizontalDivider(color = screenBg)
                            StatusRow("Sleep Hours", currentSleepHours)
                            HorizontalDivider(color = screenBg)
                            StatusRow("Energy Level", "$currentEnergyLevel/3")
                        }
                    }
                }

                // Calculations for Section B & C
                val sleepList = lifestyleTrends.map { it.sleep_hours }
                val stressList = lifestyleTrends.map { it.stress_level }
                val energyList = lifestyleTrends.mapNotNull { it.energy_level }

                val avgSleep = if (sleepList.isNotEmpty()) sleepList.average() else 0.0
                val avgStress = if (stressList.isNotEmpty()) stressList.average() else 0.0
                val avgEnergy = if (energyList.isNotEmpty()) energyList.average() else 0.0

                // Simple Labels logic
                val sleepLabel = when {
                    avgSleep == 0.0 -> "No Data"
                    avgSleep >= 7.0 -> "Good"
                    avgSleep >= 5.0 -> "Moderate"
                    else -> "Needs Improvement"
                }
                
                val stressLabel = when {
                    avgStress == 0.0 -> "No Data"
                    avgStress < 4 -> "Good"
                    avgStress < 7 -> "Moderate"
                    else -> "High"
                }

                val energyLabel = when {
                    avgEnergy == 0.0 -> "No Data"
                    avgEnergy >= 2.5 -> "Good"
                    avgEnergy >= 1.5 -> "Moderate"
                    else -> "Low"
                }

                // Section B: This Week Summary
                Column {
                    Text("This Week Summary", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = textDark)
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        SummaryCard("Sleep", String.format("%.1f h", avgSleep), sleepLabel, Modifier.weight(1f))
                        SummaryCard("Stress", String.format("%.1f", avgStress), stressLabel, Modifier.weight(1f))
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        SummaryCard("Energy", String.format("%.1f", avgEnergy), energyLabel, Modifier.weight(1f))
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }

                // Section C: Insights Section (2-3 suggestions)
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text("Insights", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = textDark)
                    Spacer(modifier = Modifier.height(12.dp))
                    
                    val insights = mutableListOf<String>()
                    
                    if (sleepList.isNotEmpty()) {
                        when (sleepLabel) {
                            "Good" -> insights.add("Your sleep is good. Keep up the healthy routine!")
                            "Moderate" -> insights.add("Your sleep is moderate. Try going to bed slightly earlier.")
                            "Needs Improvement" -> insights.add("Your sleep is poor. A consistent night routine could help.")
                        }
                    } else {
                        insights.add("Log your sleep to get insights.")
                    }

                    if (stressList.isNotEmpty() && stressLabel == "High") {
                        insights.add("Your stress has been high. Try a 5-minute breathing exercise.")
                    } else if (stressList.isNotEmpty() && stressLabel == "Good") {
                        insights.add("Your stress levels are well-managed.")
                    }

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFE8F5E9)),
                        elevation = CardDefaults.cardElevation(0.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            insights.take(3).forEach { insight ->
                                Row(verticalAlignment = Alignment.Top) {
                                    Text("💡", fontSize = 16.sp, modifier = Modifier.padding(end = 8.dp))
                                    Text(insight, fontSize = 14.sp, color = textDark, lineHeight = 20.sp)
                                }
                            }
                        }
                    }
                }
                
                Spacer(modifier = Modifier.height(30.dp))
            }
        }
    }
}

@Composable
fun StatusRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, fontSize = 15.sp, color = Color(0xFF556970))
        Text(value, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Color(0xFF0F2630))
    }
}

@Composable
fun SummaryCard(title: String, value: String, label: String, modifier: Modifier = Modifier) {
    val labelColor = when (label) {
        "Good" -> Color(0xFF4CAF50)
        "Moderate" -> Color(0xFFFFA726)
        "High", "Needs Improvement" -> Color(0xFFEF5350)
        else -> Color.Gray
    }

    Card(
        modifier = modifier.height(100.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(0.dp)
    ) {
        Column(
            modifier = Modifier.padding(12.dp).fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Text(title, fontSize = 13.sp, fontWeight = FontWeight.Medium, color = Color.Gray)
            Text(value, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color(0xFF0F2630))
            Text(label, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = labelColor)
        }
    }
}

@Preview(showBackground = true)
@Composable
fun WellbeingReportsScreenPreview() {
    WellbeingReportsScreen()
}
