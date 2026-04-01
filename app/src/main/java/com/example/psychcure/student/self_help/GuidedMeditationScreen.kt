package com.example.psychcure.student.self_help

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GuidedMeditationScreen(
    onBackClick: () -> Unit = {}
) {
    val textDark = com.example.psychcure.ui.theme.PsychCureText
    val textSecondary = com.example.psychcure.ui.theme.PsychCureTextSecondary
    val primaryColor = com.example.psychcure.ui.theme.PsychCurePrimary
    val screenBg = com.example.psychcure.ui.theme.PsychCureBackground

    var isTimerRunning by remember { mutableStateOf(false) }
    var timeLeft by remember { mutableIntStateOf(300) } // 5 minutes in seconds

    LaunchedEffect(isTimerRunning) {
        if (isTimerRunning) {
            while (timeLeft > 0) {
                delay(1000)
                timeLeft--
            }
            isTimerRunning = false
        }
    }

    val minutes = timeLeft / 60
    val seconds = timeLeft % 60
    val timeDisplay = String.format("%02d:%02d", minutes, seconds)

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "Guided Meditation",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = primaryColor
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = primaryColor)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = com.example.psychcure.ui.theme.PsychCureSurface),
                modifier = Modifier.statusBarsPadding()
            )
        },
        containerColor = screenBg
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "5-Minute Relaxation",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = textDark
            )
            
            Spacer(modifier = Modifier.height(32.dp))

            // Pulse Animation for Breathing
            val infiniteTransition = rememberInfiniteTransition(label = "breathing")
            val scale by if (isTimerRunning) {
                infiniteTransition.animateFloat(
                    initialValue = 1f,
                    targetValue = 1.3f,
                    animationSpec = infiniteRepeatable(
                        animation = tween(4000, easing = LinearOutSlowInEasing),
                        repeatMode = RepeatMode.Reverse
                    ),
                    label = "scale"
                )
            } else {
                remember { mutableStateOf(1f) }
            }

            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.size(200.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(140.dp * scale)
                        .background(primaryColor.copy(alpha = 0.1f), CircleShape)
                )
                Box(
                    modifier = Modifier
                        .size(100.dp)
                        .background(primaryColor.copy(alpha = 0.2f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = timeDisplay,
                        fontSize = 28.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = primaryColor
                    )
                }
            }

            Spacer(modifier = Modifier.height(40.dp))

            // Instructions Card
            ElevatedCard(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.elevatedCardColors(containerColor = com.example.psychcure.ui.theme.PsychCureSurface)
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    InstructionRow("1.", "Sit comfortably")
                    InstructionRow("2.", "Close your eyes")
                    InstructionRow("3.", "Take slow deep breaths")
                    InstructionRow("4.", "Focus on breathing")
                    InstructionRow("5.", "Relax your mind")
                }
            }

            Spacer(modifier = Modifier.height(48.dp))

            Button(
                onClick = { isTimerRunning = !isTimerRunning },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isTimerRunning) Color(0xFFE57373) else primaryColor
                )
            ) {
                Icon(
                    imageVector = if (isTimerRunning) Icons.Default.Stop else Icons.Default.PlayArrow,
                    contentDescription = null
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = if (isTimerRunning) "Stop Timer" else "Start Timer",
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
fun InstructionRow(number: String, text: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(
            text = number,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = com.example.psychcure.ui.theme.PsychCurePrimary,
            modifier = Modifier.width(28.dp)
        )
        Text(
            text = text,
            fontSize = 16.sp,
            color = com.example.psychcure.ui.theme.PsychCureText
        )
    }
}

@Preview(showBackground = true)
@Composable
fun GuidedMeditationScreenPreview() {
    GuidedMeditationScreen()
}
