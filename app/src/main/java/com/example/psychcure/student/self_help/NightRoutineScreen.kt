package com.example.psychcure.student.self_help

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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NightRoutineScreen(
    onBackClick: () -> Unit = {}
) {
    val textDark = com.example.psychcure.ui.theme.PsychCureDark
    val bodyGray = Color(0xFF556970)
    val screenBg = com.example.psychcure.ui.theme.PsychCureBackground

    val routineSteps = listOf(
        "Put away digital screens" to "2 mins",
        "Prepare for tomorrow (clothes/bag)" to "3 mins",
        "Gentle stretching" to "3 mins",
        "Quick reflection or prayer" to "2 mins"
    )

    val checkedStates = remember { mutableStateListOf(false, false, false, false) }
    var isDone by remember { mutableStateOf(false) }
    var completedCount by remember { mutableIntStateOf(0) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "Self-Help Tools",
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
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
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
                    text = "10-Minute Night Routine",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = textDark
                )
                
                Text(
                    text = "A simple wind-down plan to improve your sleep quality.",
                    fontSize = 14.sp,
                    color = bodyGray,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }

            Spacer(modifier = Modifier.height(32.dp))

            routineSteps.forEachIndexed { index, pair ->
                val isChecked = checkedStates[index]
                
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 8.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isChecked) Color(0xFFE8EAF6) else Color.White
                    ),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .padding(20.dp)
                            .fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = isChecked,
                            onCheckedChange = { if (!isDone) checkedStates[index] = it },
                            colors = CheckboxDefaults.colors(
                                checkedColor = Color(0xFF4CAF50), // Green with tick
                                checkmarkColor = Color.White
                            )
                        )
                        
                        Spacer(modifier = Modifier.width(12.dp))
                        
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = pair.first,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = textDark
                            )
                            Text(
                                text = pair.second,
                                fontSize = 12.sp,
                                color = bodyGray
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            Button(
                onClick = {
                    completedCount = checkedStates.count { it }
                    isDone = true
                },
                enabled = !isDone,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .height(56.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = com.example.psychcure.ui.theme.PsychCurePrimary,
                    disabledContainerColor = Color.Gray
                )
            ) {
                Text(if (isDone) "Done" else "Complete Routine", fontSize = 18.sp, fontWeight = FontWeight.Bold)
            }

            if (isDone) {
                Spacer(modifier = Modifier.height(24.dp))
                
                val feedbackMessage = when (completedCount) {
                    4 -> "Great job! Routine completed 🎉"
                    2, 3 -> "Good effort! Try to complete all steps for better sleep 😊"
                    else -> "Try to follow the full routine for better results 🌙"
                }
                
                val feedbackColor = when (completedCount) {
                    4 -> Color(0xFF2E7D32)
                    2, 3 -> Color(0xFFF57C00)
                    else -> Color(0xFF6A1B9A)
                }

                Card(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = feedbackColor.copy(alpha = 0.1f)
                    ),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                ) {
                    Text(
                        text = feedbackMessage,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = feedbackColor,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun NightRoutineScreenPreview() {
    NightRoutineScreen()
}
