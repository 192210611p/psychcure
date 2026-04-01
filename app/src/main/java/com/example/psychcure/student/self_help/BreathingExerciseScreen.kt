package com.example.psychcure.student.self_help

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BreathingExerciseScreen(
    onBackClick: () -> Unit = {}
) {
    val textDark = com.example.psychcure.ui.theme.PsychCureText
    val bodyGray = com.example.psychcure.ui.theme.Gray600
    val primaryBlue = com.example.psychcure.ui.theme.PsychCurePrimary
    val secondaryGreen = com.example.psychcure.ui.theme.PsychCureSecondary
    val screenBg = com.example.psychcure.ui.theme.PsychCureBackground

    var isRunning by remember { mutableStateOf(false) }
    var phase by remember { mutableStateOf("Ready") } // Ready, Breathe In, Hold, Breathe Out
    var timeLeft by remember { mutableIntStateOf(0) }

    // Breathing Timer Logic
    LaunchedEffect(isRunning) {
        while (isRunning) {
            when (phase) {
                "Ready" -> {
                    phase = "Breathe In"
                    timeLeft = 4
                }
                "Breathe In" -> {
                    if (timeLeft > 0) {
                        delay(1000)
                        timeLeft--
                    } else {
                        phase = "Hold"
                        timeLeft = 7
                    }
                }
                "Hold" -> {
                    if (timeLeft > 0) {
                        delay(1000)
                        timeLeft--
                    } else {
                        phase = "Breathe Out"
                        timeLeft = 8
                    }
                }
                "Breathe Out" -> {
                    if (timeLeft > 0) {
                        delay(1000)
                        timeLeft--
                    } else {
                        phase = "Breathe In"
                        timeLeft = 4
                    }
                }
            }
        }
    }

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
                .padding(paddingValues),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(30.dp))
            
            Text(
                text = "4-7-8 Breathing",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = textDark
            )
            
            Text(
                text = "A calming technique to quickly reduce academic stress.\nBreathe in for 4, hold for 7, out for 8.",
                fontSize = 14.sp,
                color = bodyGray,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(24.dp)
            )

            Spacer(modifier = Modifier.height(20.dp))

            // Animated Breathing Circle
            val scale = remember { Animatable(1f) }

            // Animation Logic
            LaunchedEffect(isRunning, phase) {
                if (isRunning) {
                    when (phase) {
                        "Breathe In" -> {
                            val duration = maxOf(100, timeLeft * 1000)
                            scale.animateTo(1.5f, animationSpec = tween(duration, easing = LinearEasing))
                        }
                        "Hold" -> {
                            // Stay steady
                        }
                        "Breathe Out" -> {
                            val duration = maxOf(100, timeLeft * 1000)
                            scale.animateTo(1.0f, animationSpec = tween(duration, easing = LinearEasing))
                        }
                    }
                } else {
                    scale.stop()
                    if (phase == "Ready") {
                        scale.animateTo(1f, animationSpec = tween(500))
                    }
                }
            }

            Box(
                modifier = Modifier
                    .size(240.dp)
                    .clip(CircleShape)
                    .background(Color.White)
                    .border(8.dp, primaryBlue.copy(alpha = 0.3f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                // Expanding inner shadow
                Box(
                    modifier = Modifier
                        .size(190.dp * scale.value)
                        .background(secondaryGreen.copy(alpha = 0.25f), CircleShape)
                )

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = if (!isRunning && phase == "Ready") "Ready" else phase,
                        fontSize = 28.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = textDark
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    if (phase != "Ready") {
                        Text(
                            text = "$timeLeft s",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Medium,
                            color = primaryBlue
                        )
                    } else {
                        Text("Tap start below", fontSize = 14.sp, color = bodyGray)
                    }
                }
            }

            Spacer(modifier = Modifier.height(80.dp))

            // Controls
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Button(
                    onClick = { isRunning = !isRunning },
                    modifier = Modifier
                        .weight(1f)
                        .height(56.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isRunning) Color(0xFFEF5350) else primaryBlue
                    )
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = if (isRunning) Icons.Default.Pause else Icons.Default.PlayArrow,
                            contentDescription = null
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (isRunning) "Pause" else if (phase == "Ready") "Start" else "Resume",
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                if (phase != "Ready") {
                    OutlinedButton(
                        onClick = { 
                            isRunning = false
                            phase = "Ready"
                            timeLeft = 0
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(56.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Refresh, contentDescription = null, tint = bodyGray)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Reset",
                                fontSize = 17.sp,
                                fontWeight = FontWeight.Bold,
                                color = bodyGray
                            )
                        }
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun BreathingExerciseScreenPreview() {
    BreathingExerciseScreen()
}

