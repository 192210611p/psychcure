package com.example.psychcure.student.academic

import androidx.compose.foundation.clickable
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
import com.example.psychcure.network.ExamPlanRequest
import com.example.psychcure.network.ExamPlanResponse
import com.example.psychcure.network.NetworkClient
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExamStressPlanScreen(
    studentId: Int = -1,
    onBackClick: () -> Unit = {}
) {
    val textDark = MaterialTheme.colorScheme.onBackground
    val bodyGray = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
    val screenBg = MaterialTheme.colorScheme.background

    var stressLevel by remember { mutableStateOf(6f) }
    var prepLevel by remember { mutableStateOf(40f) }
    var studyHours by remember { mutableStateOf(6f) }
    var subjects by remember { mutableStateOf("") }
    var showResults by remember { mutableStateOf(false) }
    
    var showDatePicker by remember { mutableStateOf(false) }
    var selectedDateText by remember { mutableStateOf("mm/dd/yyyy") }
    val datePickerState = rememberDatePickerState(
        selectableDates = object : SelectableDates {
            override fun isSelectableDate(utcTimeMillis: Long): Boolean {
                val now = Calendar.getInstance().apply {
                    set(Calendar.HOUR_OF_DAY, 0)
                    set(Calendar.MINUTE, 0)
                    set(Calendar.SECOND, 0)
                    set(Calendar.MILLISECOND, 0)
                }.timeInMillis
                return utcTimeMillis >= now
            }
        }
    )

    val daysRemaining = remember(selectedDateText) {
        if (selectedDateText == "mm/dd/yyyy") null
        else {
            val formatter = SimpleDateFormat("MM/dd/yyyy", Locale.getDefault())
            try {
                val examDate = formatter.parse(selectedDateText)
                val calToday = Calendar.getInstance().apply {
                    set(Calendar.HOUR_OF_DAY, 0)
                    set(Calendar.MINUTE, 0)
                    set(Calendar.SECOND, 0)
                    set(Calendar.MILLISECOND, 0)
                }
                val calExam = Calendar.getInstance().apply {
                    time = examDate!!
                    set(Calendar.HOUR_OF_DAY, 0)
                    set(Calendar.MINUTE, 0)
                    set(Calendar.SECOND, 0)
                    set(Calendar.MILLISECOND, 0)
                }
                val diff = calExam.timeInMillis - calToday.timeInMillis
                java.util.concurrent.TimeUnit.MILLISECONDS.toDays(diff)
            } catch (e: Exception) {
                null
            }
        }
    }

    val dateError = if (daysRemaining != null && daysRemaining <= 0) "Please select a future exam date" else null
    val isFormValid = selectedDateText != "mm/dd/yyyy" && subjects.isNotBlank() && dateError == null

    val scope = rememberCoroutineScope()
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var examPlanResponse by remember { mutableStateOf<ExamPlanResponse?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "Exam Strategy Tools",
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
                    text = "Personalized Exam Plan",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = textDark
                )
                
                Text(
                    text = "Enter your current status to generate a custom hourly study roadmap.",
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
                    Text("Exam Date", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = bodyGray)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 12.dp)
                            .clickable { showDatePicker = true },
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(selectedDateText, fontSize = 18.sp, color = if (dateError != null) MaterialTheme.colorScheme.error else textDark)
                        Icon(Icons.Default.CalendarToday, contentDescription = "Select Date", tint = if (dateError != null) MaterialTheme.colorScheme.error else textDark)
                    }

                    if (dateError != null) {
                        Text(
                            text = dateError!!,
                            color = MaterialTheme.colorScheme.error,
                            fontSize = 12.sp,
                            modifier = Modifier.padding(start = 4.dp, bottom = 8.dp)
                        )
                    }

                    if (showDatePicker) {
                        DatePickerDialog(
                            onDismissRequest = { showDatePicker = false },
                            confirmButton = {
                                TextButton(onClick = {
                                    val millis = datePickerState.selectedDateMillis
                                    if (millis != null) {
                                        val date = Date(millis)
                                        val formatter = SimpleDateFormat("MM/dd/yyyy", Locale.getDefault())
                                        selectedDateText = formatter.format(date)
                                    }
                                    showDatePicker = false
                                }) {
                                    Text("OK")
                                }
                            },
                            dismissButton = {
                                TextButton(onClick = { showDatePicker = false }) {
                                    Text("Cancel")
                                }
                            }
                        ) {
                            DatePicker(state = datePickerState)
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    Text("Subjects", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = bodyGray)
                    TextField(
                        value = subjects,
                        onValueChange = { subjects = it },
                        placeholder = { Text("e.g. Math, Physics", color = Color.LightGray) },
                        modifier = Modifier.fillMaxWidth(),
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = Color.Transparent,
                            unfocusedContainerColor = Color.Transparent,
                            focusedIndicatorColor = MaterialTheme.colorScheme.primary
                        )
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    Text("Hours can study daily: ${studyHours.toInt()}h", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = bodyGray)
                    Slider(
                        value = studyHours,
                        onValueChange = { studyHours = it },
                        valueRange = 1f..16f,
                        steps = 14,
                        colors = SliderDefaults.colors(thumbColor = MaterialTheme.colorScheme.primary, activeTrackColor = MaterialTheme.colorScheme.primary)
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Text("Current Stress: ${stressLevel.toInt()}/10", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = bodyGray)
                    Slider(
                        value = stressLevel,
                        onValueChange = { stressLevel = it },
                        valueRange = 1f..10f,
                        steps = 8,
                        colors = SliderDefaults.colors(thumbColor = MaterialTheme.colorScheme.primary, activeTrackColor = MaterialTheme.colorScheme.primary)
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Text("Preparation Level: ${prepLevel.toInt()}%", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = bodyGray)
                    Slider(
                        value = prepLevel,
                        onValueChange = { prepLevel = it },
                        valueRange = 0f..100f,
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
                    if (!isFormValid) return@Button
                    scope.launch {
                        isLoading = true
                        errorMessage = null
                        try {
                            val request = ExamPlanRequest(
                                student_id = studentId,
                                exam_date = selectedDateText,
                                stress_level = stressLevel.toInt(),
                                subjects = subjects,
                                preparation_level = prepLevel.toInt(),
                                study_hours = studyHours.toInt()
                            )
                            val response = NetworkClient.apiService.generateExamPlan(request)
                            if (response.isSuccessful && response.body()?.status == "success") {
                                examPlanResponse = response.body()
                                showResults = true
                            } else {
                                errorMessage = response.body()?.message ?: "Failed to generate plan"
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
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    disabledContainerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)
                ),
                enabled = !isLoading && isFormValid
            ) {
                if (isLoading) {
                    CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
                } else {
                    Icon(Icons.Default.AutoAwesome, contentDescription = null)
                    Spacer(modifier = Modifier.width(12.dp))
                    Text("Generate My Hourly Plan", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                }
            }

            if (showResults && examPlanResponse != null) {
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
                        Text(
                            "⚡ YOUR PERSONAL STRATEGY",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            examPlanResponse?.stress_suggestion ?: "",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = textDark
                        )
                        Text(
                            examPlanResponse?.date_suggestion ?: "",
                            fontSize = 14.sp,
                            color = bodyGray,
                            modifier = Modifier.padding(top = 4.dp)
                        )

                        Spacer(modifier = Modifier.height(32.dp))

                        Text(
                            "📅 HOURLY STUDY PLAN",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        
                        examPlanResponse?.checklist?.forEach { item ->
                            GeneratedPlanItem(item)
                        }

                        Spacer(modifier = Modifier.height(32.dp))

                        Text(
                            "📖 SUBJECT GUIDANCE",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        
                        examPlanResponse?.subject_guidance?.forEach { (subj, guide) ->
                            Column(modifier = Modifier.padding(vertical = 6.dp)) {
                                Text(subj, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = textDark)
                                Text(guide, fontSize = 13.sp, color = bodyGray)
                            }
                        }

                        Spacer(modifier = Modifier.height(24.dp))
                        
                        Button(
                            onClick = { showResults = false },
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondaryContainer, contentColor = MaterialTheme.colorScheme.onSecondaryContainer)
                        ) {
                            Text("Adjust Details")
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun GeneratedPlanItem(text: String) {
    val isDay = text.startsWith("Day")
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (isDay) {
            Surface(
                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.1f),
                shape = CircleShape,
                modifier = Modifier.size(8.dp)
            ) {}
            Spacer(modifier = Modifier.width(12.dp))
            Text(text, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
        } else {
            Spacer(modifier = Modifier.width(20.dp))
            Text("• $text", fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Preview(showBackground = true)
@Composable
fun ExamStressPlanScreenPreview() {
    ExamStressPlanScreen()
}
