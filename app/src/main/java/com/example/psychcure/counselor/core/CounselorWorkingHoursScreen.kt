package com.example.psychcure.counselor.core
import kotlinx.coroutines.launch

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Schedule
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
fun CounselorWorkingHoursScreen(
    counselorId: Int = -1,
    onBackClick: () -> Unit = {}
) {
    val textDark = Color(0xFF0F2630)
    val bodyGray = Color(0xFF556970)
    val screenBg = Color(0xFFF8F9FA)
    val primaryTeal = com.example.psychcure.ui.theme.PsychCurePrimary
    
    val scope = rememberCoroutineScope()
    var slots by remember { mutableStateOf<List<com.example.psychcure.network.WorkingHourSlotData>>(emptyList()) }
    var isLoading by remember { mutableStateOf(false) }

    LaunchedEffect(counselorId) {
        if (counselorId != -1) {
            isLoading = true
            try {
                val res = com.example.psychcure.network.NetworkClient.apiService.getWorkingHours(counselorId)
                if (res.isSuccessful) {
                    slots = res.body()?.working_hours ?: emptyList()
                }
            } catch (_: Exception) {}
            finally { isLoading = false }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Working Hours", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = textDark) },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = textDark)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
            )
        },
        containerColor = screenBg
    ) { paddingValues ->
        if (isLoading) {
            Box(modifier = Modifier.fillMaxSize().padding(paddingValues), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = primaryTeal)
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = "Manage your availability",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = textDark
                )
                
                slots.forEachIndexed { index, slot ->
                    WorkingHourSlot(
                        day = slot.day_of_week, 
                        time = "${slot.start_time} - ${slot.end_time}", 
                        initialAvailability = slot.is_available,
                        onAvailabilityChange = { available ->
                            slots = slots.toMutableList().also {
                                it[index] = it[index].copy(is_available = available)
                            }
                        }
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))

                Button(
                    onClick = {
                        scope.launch {
                            try {
                                com.example.psychcure.network.NetworkClient.apiService.updateWorkingHours(
                                    com.example.psychcure.network.UpdateWorkingHoursRequest(counselorId, slots)
                                )
                                onBackClick()
                            } catch (_: Exception) {}
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = primaryTeal)
                ) {
                    Text("Save Changes", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun WorkingHourSlot(day: String, time: String, initialAvailability: Boolean, onAvailabilityChange: (Boolean) -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFEEEEEE))
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(Color(0xFFF3F4F6), RoundedCornerShape(10.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.Schedule, contentDescription = null, tint = if (initialAvailability) Color(0xFF0D8B7D) else Color.Gray, modifier = Modifier.size(20.dp))
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(text = day, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color(0xFF0F2630))
                Text(text = time, fontSize = 14.sp, color = if (initialAvailability) Color.DarkGray else Color.Gray)
            }
            Switch(
                checked = initialAvailability,
                onCheckedChange = onAvailabilityChange,
                colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = Color(0xFF0D8B7D))
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun CounselorWorkingHoursScreenPreview() {
    CounselorWorkingHoursScreen()
}
