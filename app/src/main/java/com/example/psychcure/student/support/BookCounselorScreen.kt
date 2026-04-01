package com.example.psychcure.student.support

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.psychcure.network.BookCounselorRequest
import com.example.psychcure.network.NetworkClient
import com.example.psychcure.network.SimpleCounselorData
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookCounselorScreen(
    studentId: Int = -1,
    onBackClick: () -> Unit = {},
    onConfirmBookingClick: (sessionId: Int) -> Unit = {}
) {
    val textDark = MaterialTheme.colorScheme.onBackground
    val bodyGray = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
    val primaryTeal = MaterialTheme.colorScheme.primary
    val lightTeal = MaterialTheme.colorScheme.secondary
    val screenBg = MaterialTheme.colorScheme.background
    val scope = rememberCoroutineScope()

    var counselorList by remember { mutableStateOf<List<SimpleCounselorData>>(emptyList()) }
    var selectedCounselor by remember { mutableStateOf<SimpleCounselorData?>(null) }
    
    val today = remember { LocalDate.now() }
    val upcomingDates = remember { (0..6).map { today.plusDays(it.toLong()) } }
    
    var selectedDate by remember { mutableStateOf(upcomingDates[0]) }
    var selectedTime by remember { mutableStateOf("10:00 AM") }
    var selectedMode by remember { mutableStateOf("In-Person") }
    var reason by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }
    var isBooking by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    // Load available counselors
    LaunchedEffect(Unit) {
        isLoading = true
        try {
            val resp = NetworkClient.apiService.getAvailableCounselors()
            if (resp.isSuccessful && resp.body()?.status == "success") {
                counselorList = resp.body()?.counselors ?: emptyList()
                if (counselorList.isNotEmpty()) selectedCounselor = counselorList[0]
            }
        } catch (_: Exception) { }
        isLoading = false
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Book Appointment", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = textDark) },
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
                .padding(bottom = 24.dp)
        ) {
            // Select Counselor
            SectionHeader("Select Counselor")
            if (isLoading) {
                Box(modifier = Modifier.fillMaxWidth().height(80.dp), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(modifier = Modifier.size(32.dp), color = primaryTeal)
                }
            } else if (counselorList.isEmpty()) {
                // Fallback static counselors
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    listOf("Dr. Sarah Johnson" to "Anxiety & Stress", "Prof. Mark Davis" to "Academic Counseling").forEach { (name, spec) ->
                        CounselorCard(
                            name = name,
                            specialty = spec,
                            isSelected = selectedCounselor?.full_name == name,
                            onClick = { selectedCounselor = SimpleCounselorData(0, name, spec) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            } else {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    items(counselorList.size) { idx ->
                        val c = counselorList[idx]
                        CounselorCard(
                            name = c.full_name,
                            specialty = c.specialization,
                            isSelected = selectedCounselor?.id == c.id,
                            onClick = { selectedCounselor = c },
                            modifier = Modifier.width(160.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            // Select Date
            Row(
                modifier = Modifier.padding(horizontal = 20.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Default.CalendarToday, contentDescription = null, tint = bodyGray, modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Select Date", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = textDark)
            }
            LazyRow(
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(upcomingDates.size) { index ->
                    val date = upcomingDates[index]
                    val dayStr = date.dayOfMonth.toString()
                    val monthStr = date.month.getDisplayName(TextStyle.SHORT, Locale.getDefault())
                    
                    DateChip(
                        day = dayStr, 
                        month = monthStr, 
                        isSelected = selectedDate == date, 
                        onClick = { selectedDate = date }
                    )
                }
            }

            // Select Time
            SectionHeader("Select Time")
            LazyRow(
                contentPadding = PaddingValues(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                val availableTimes = listOf("09:00 AM", "10:00 AM", "11:00 AM", "01:00 PM", "02:00 PM", "03:00 PM", "04:00 PM", "05:00 PM")
                items(availableTimes.size) { index ->
                    val time = availableTimes[index]
                    TimeChip(
                        time = time,
                        isSelected = selectedTime == time,
                        onClick = { selectedTime = time },
                        modifier = Modifier.width(100.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            // Mode Toggle
            SectionHeader("Session Mode")
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                listOf("In-Person" to Icons.Default.Person).forEach { (mode, icon) ->
                    ModeToggleItem(
                        title = mode,
                        icon = icon,
                        isSelected = selectedMode == mode,
                        onClick = { selectedMode = mode },
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            // Reason
            SectionHeader("Reason (Optional)")
            TextField(
                value = reason,
                onValueChange = { reason = it },
                modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp).height(120.dp),
                placeholder = { Text("Briefly describe what you'd like to discuss...", color = Color.LightGray, fontSize = 14.sp) },
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = MaterialTheme.colorScheme.surface,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent,
                    focusedTextColor = MaterialTheme.colorScheme.onSurface,
                    unfocusedTextColor = MaterialTheme.colorScheme.onSurface
                ),
                shape = RoundedCornerShape(12.dp)
            )

            Spacer(modifier = Modifier.height(16.dp))

            errorMessage?.let {
                Text(it, color = MaterialTheme.colorScheme.error, fontSize = 13.sp,
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 4.dp))
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Confirm Booking Button
            Button(
                onClick = {
                    if (selectedCounselor == null) { errorMessage = "Please select a counselor"; return@Button }
                    if (selectedMode.isEmpty()) { errorMessage = "Please select a session mode"; return@Button }
                    if (studentId == -1) { errorMessage = "Student not logged in"; return@Button }
                    scope.launch {
                        isBooking = true
                        errorMessage = null
                        try {
                            val dateStr = selectedDate.format(DateTimeFormatter.ofPattern("yyyy-MM-dd"))
                            // Convert "10:00 AM" -> "10:00"
                            val timeParts = selectedTime.replace(" AM", "").replace(" PM", "").split(":")
                            val hour = timeParts[0].toIntOrNull() ?: 10
                            val min = timeParts.getOrNull(1)?.toIntOrNull() ?: 0
                            val adjustedHour = if (selectedTime.contains("PM") && hour != 12) hour + 12
                                              else if (selectedTime.contains("AM") && hour == 12) 0 else hour
                            val timeStr = String.format("%02d:%02d", adjustedHour, min)
                            val resp = NetworkClient.apiService.bookCounselor(
                                BookCounselorRequest(
                                    student_id = studentId,
                                    counselor_id = selectedCounselor!!.id,
                                    session_date = dateStr,
                                    session_time = timeStr,
                                    reason = reason,
                                    mode = selectedMode
                                )
                            )
                            if (resp.isSuccessful && resp.body()?.status == "success") {
                                val sessionId = resp.body()?.session_id ?: -1
                                onConfirmBookingClick(sessionId)
                            } else {
                                errorMessage = resp.body()?.message ?: "Booking failed"
                            }
                        } catch (e: Exception) {
                            errorMessage = "Connection error: ${e.message}"
                        } finally {
                            isBooking = false
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp).height(56.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = lightTeal),
                enabled = !isBooking
            ) {
                if (isBooking) {
                    CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
                } else {
                    Text("Confirm Booking", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.White)
                }
            }
        }
    }
}

@Composable
fun SectionHeader(title: String) {
    Text(
        text = title,
        fontSize = 16.sp,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.onBackground,
        modifier = Modifier.padding(horizontal = 20.dp, vertical = 16.dp)
    )
}

@Composable
fun CounselorCard(
    name: String,
    specialty: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .border(
                width = if (isSelected) 2.dp else 0.dp,
                color = if (isSelected) com.example.psychcure.ui.theme.PsychCurePrimary else Color.Transparent,
                shape = RoundedCornerShape(16.dp)
            )
            .clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Box(
                modifier = Modifier.size(56.dp).background(MaterialTheme.colorScheme.surfaceVariant, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(name.firstOrNull()?.toString() ?: "?", fontSize = 20.sp, fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text(text = name, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
            Text(text = specialty, fontSize = 12.sp, color = Color(0xFF90A4AE))
        }
    }
}

@Composable
fun DateChip(day: String, month: String, isSelected: Boolean, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(12.dp),
        shadowElevation = if (isSelected) 4.dp else 0.dp
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = month, fontSize = 12.sp, color = if (isSelected) Color.White.copy(alpha = 0.8f) else Color.Gray)
            Text(text = day, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = if (isSelected) Color.White else Color(0xFF0F2630))
        }
    }
}

@Composable
fun TimeChip(time: String, isSelected: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Surface(
        onClick = onClick,
        color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(8.dp),
        modifier = modifier
    ) {
        Box(modifier = Modifier.padding(vertical = 12.dp), contentAlignment = Alignment.Center) {
            Text(text = time, fontSize = 14.sp, color = if (isSelected) Color.White else Color(0xFF0F2630))
        }
    }
}

@Composable
fun ModeToggleItem(
    title: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .background(
                color = if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent,
                shape = RoundedCornerShape(12.dp)
            )
            .border(
                width = 1.dp,
                color = if (isSelected) MaterialTheme.colorScheme.primary else Color.LightGray,
                shape = RoundedCornerShape(12.dp)
            )
            .clickable { onClick() }
            .padding(vertical = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon, 
                contentDescription = null, 
                modifier = Modifier.size(20.dp),
                tint = if (isSelected) Color.White else Color.Gray
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = title, 
                fontSize = 14.sp, 
                fontWeight = FontWeight.Medium,
                color = if (isSelected) Color.White else Color.Gray
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun BookCounselorScreenPreview() {
    BookCounselorScreen()
}
