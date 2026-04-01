package com.example.psychcure.student.support

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import android.content.Intent
import android.net.Uri
import androidx.compose.ui.platform.LocalContext

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EmergencySupportScreen(
    onBackClick: () -> Unit = {},
    onUrgentSessionClick: () -> Unit = {}
) {
    val pinkColor = com.example.psychcure.ui.theme.PsychCurePrimary
    val darkNavy = com.example.psychcure.ui.theme.PsychCureDark
    val lightPinkBg = com.example.psychcure.ui.theme.PsychCureBackground
    val textDark = com.example.psychcure.ui.theme.PsychCureDark

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Emergency", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.White)
                        Text("Support", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = pinkColor)
            )
        },
        containerColor = lightPinkBg
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 24.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Spacer(modifier = Modifier.height(24.dp))

            // Warning Icon
            Surface(
                modifier = Modifier.size(80.dp),
                color = Color.Transparent,
                border = androidx.compose.foundation.BorderStroke(2.dp, pinkColor),
                shape = RoundedCornerShape(12.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text("!", fontSize = 48.sp, fontWeight = FontWeight.Black, color = pinkColor)
                }
            }

            Text(
                text = "You're Not\nalone",
                fontSize = 28.sp,
                fontWeight = FontWeight.Black,
                color = darkNavy,
                textAlign = TextAlign.Center,
                lineHeight = 34.sp
            )

            Text(
                text = "Help is available right now. Please reach out to these resources.",
                fontSize = 14.sp,
                color = Color.Gray,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 32.dp)
            )

            Spacer(modifier = Modifier.height(8.dp))


            // Added Urgent Session Button based on previous requirement
            EmergencyActionButton(
                text = "Book Urgent\nSession",
                icon = Icons.Default.CalendarMonth,
                containerColor = com.example.psychcure.ui.theme.PsychCureAccent,
                contentColor = Color.White,
                onClick = onUrgentSessionClick
            )

            Spacer(modifier = Modifier.height(16.dp))

            val context = LocalContext.current
            
            // Emergency Contact List
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
            ) {
                Column(
                    modifier = Modifier.padding(24.dp).fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(20.dp)
                ) {
                    Text(
                        text = "Emergency Helplines",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = textDark
                    )

                    val helplines = listOf(
                        "National Suicide Prevention" to "988",
                        "Campus Emergency Security" to "011-234-5678",
                        "Police Emergency" to "911",
                        "Mental Health Crisis Line" to "1-800-273-8255"
                    )

                    helplines.forEach { (name, number) ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    val intent = Intent(Intent.ACTION_DIAL).apply {
                                        data = Uri.parse("tel:$number")
                                    }
                                    context.startActivity(intent)
                                },
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text(text = name, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = textDark)
                                Text(text = number, fontSize = 13.sp, color = Color.Gray)
                            }
                            Icon(
                                imageVector = Icons.Default.Call,
                                contentDescription = "Call",
                                tint = pinkColor,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        if (name != helplines.last().first) {
                            HorizontalDivider(color = Color(0xFFF5F5F5))
                        }
                    }
                }
            }

            // Footer
            Row(
                modifier = Modifier.padding(vertical = 24.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Security,
                    contentDescription = null,
                    tint = Color.Gray,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Aligned with World Health Organization\nguidelines",
                    fontSize = 11.sp,
                    color = Color.LightGray,
                    textAlign = TextAlign.Start,
                    lineHeight = 14.sp
                )
            }
        }
    }
}

@Composable
fun EmergencyActionButton(
    text: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    containerColor: Color,
    contentColor: Color,
    borderColor: Color? = null,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .height(80.dp),
        shape = RoundedCornerShape(16.dp),
        colors = ButtonDefaults.buttonColors(containerColor = containerColor, contentColor = contentColor),
        elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp),
        border = if (borderColor != null) androidx.compose.foundation.BorderStroke(1.dp, borderColor) else null
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Start
        ) {
            Icon(imageVector = icon, contentDescription = null, modifier = Modifier.size(28.dp))
            Spacer(modifier = Modifier.width(24.dp))
            Text(
                text = text,
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                lineHeight = 20.sp
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun EmergencySupportScreenPreview() {
    EmergencySupportScreen()
}
