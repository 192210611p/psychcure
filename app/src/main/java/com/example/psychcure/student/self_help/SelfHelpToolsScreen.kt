package com.example.psychcure.student.self_help

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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
fun SelfHelpToolsScreen(
    onBackClick: () -> Unit = {},
    onBreathingExerciseClick: () -> Unit = {},
    onNightRoutineClick: () -> Unit = {},
    onQuickStretchingClick: () -> Unit = {}
) {
    val textDark = com.example.psychcure.ui.theme.PsychCureText
    val bodyGray = com.example.psychcure.ui.theme.Gray600
    val primaryBlue = com.example.psychcure.ui.theme.PsychCurePrimary
    val screenBg = com.example.psychcure.ui.theme.PsychCureBackground

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "Self-Help Tools",
                        fontSize = 20.sp,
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
        ) {
            Text(
                text = "Evidence-based tools to help you manage stress, anxiety, and sleep — available anytime, anywhere.",
                fontSize = 14.sp,
                color = bodyGray,
                modifier = Modifier.padding(20.dp),
                lineHeight = 20.sp
            )

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item {
                    ToolItem(
                        title = "Breathing Exercise",
                        subtitle = "4-7-8 calming technique",
                        icon = Icons.Default.Air,
                        iconColor = primaryBlue,
                        onClick = onBreathingExerciseClick
                    )
                }
                item {
                    ToolItem(
                        title = "Night Routine",
                        subtitle = "10-min wind-down plan",
                        icon = Icons.Default.NightsStay,
                        iconColor = primaryBlue,
                        onClick = onNightRoutineClick
                    )
                }
                item {
                    ToolItem(
                        title = "Quick Stretching Exercise",
                        subtitle = "5-minute body relaxation exercises",
                        icon = Icons.Default.DirectionsRun,
                        iconColor = primaryBlue,
                        onClick = onQuickStretchingClick
                    )
                }
            }
        }
    }
}

@Composable
fun ToolItem(
    title: String,
    subtitle: String,
    icon: ImageVector,
    iconColor: Color,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .padding(20.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .background(iconColor.copy(alpha = 0.1f), RoundedCornerShape(16.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconColor,
                    modifier = Modifier.size(28.dp)
                )
            }
            
            Spacer(modifier = Modifier.width(16.dp))
            
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    color = com.example.psychcure.ui.theme.PsychCureText
                )
                Text(
                    text = subtitle,
                    fontSize = 13.sp,
                    color = com.example.psychcure.ui.theme.Gray600
                )
            }
            
            Icon(
                imageVector = Icons.Default.ChevronRight,
                contentDescription = null,
                tint = Color(0xFFCFD8DC)
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun SelfHelpToolsScreenPreview() {
    SelfHelpToolsScreen()
}
