package com.example.psychcure.common

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.MedicalServices
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun LoginRoleScreen(
    onStudentClick: () -> Unit = {},
    onCounselorClick: () -> Unit = {},
    onAdminClick: () -> Unit = {}
) {
    val primaryColor = MaterialTheme.colorScheme.primary
    val secondaryColor = MaterialTheme.colorScheme.secondary
    val textDark = MaterialTheme.colorScheme.onBackground
    val screenBg = MaterialTheme.colorScheme.background

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        com.example.psychcure.ui.theme.PsychCurePrimary,
                        com.example.psychcure.ui.theme.PsychCureSecondary
                    )
                )
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(60.dp))

            // Logo - Use the brand logo image
            androidx.compose.material3.Card(
                modifier = Modifier.size(100.dp),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Box(
                    modifier = Modifier.fillMaxSize().padding(12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    androidx.compose.foundation.Image(
                        painter = androidx.compose.ui.res.painterResource(id = com.example.psychcure.R.drawable.app_logo),
                        contentDescription = "Logo",
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            // Title - Matching Splash style
            Text(
                text = "PsychCure",
                fontSize = 40.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color.White,
                fontFamily = androidx.compose.ui.text.font.FontFamily.Serif
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Subtitle
            Text(
                text = "Your journey to mental clarity",
                fontSize = 17.sp,
                color = Color.White.copy(alpha = 0.9f),
                textAlign = TextAlign.Center,
                lineHeight = 22.sp,
                fontWeight = FontWeight.Normal,
                fontStyle = androidx.compose.ui.text.font.FontStyle.Italic
            )

            Spacer(modifier = Modifier.height(48.dp))

            Text(
                text = "Select your role",
                fontSize = 16.sp,
                color = Color.White.copy(alpha = 0.9f),
                fontWeight = FontWeight.SemiBold
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Role buttons with specific colors
            RoleButton(
                text = "Student",
                icon = Icons.Filled.School,
                backgroundColor = Color.White,
                contentColor = com.example.psychcure.ui.theme.PsychCurePrimary,
                onClick = onStudentClick
            )

            Spacer(modifier = Modifier.height(16.dp))

            RoleButton(
                text = "Counselor",
                icon = Icons.Filled.MedicalServices,
                backgroundColor = Color.White,
                contentColor = com.example.psychcure.ui.theme.PsychCureSecondary,
                isOutlined = false,
                onClick = onCounselorClick
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Administrator Link
            RoleButton(
                text = "Administrator",
                icon = Icons.Filled.Shield,
                backgroundColor = Color.White,
                contentColor = Color(0xFF333333),
                onClick = onAdminClick
            )
        }
    }
}

@Composable
fun RoleButton(
    text: String,
    icon: ImageVector,
    backgroundColor: Color,
    contentColor: Color,
    isOutlined: Boolean = false,
    onClick: () -> Unit = {}
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth(0.9f)
            .height(60.dp)
            .clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        color = backgroundColor,
        border = if (isOutlined) BorderStroke(1.5.dp, contentColor) else null,
        shadowElevation = if (!isOutlined) 4.dp else 0.dp
    ) {
        Row(
            modifier = Modifier.fillMaxSize(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(24.dp),
                tint = contentColor
            )
            
            Spacer(modifier = Modifier.width(14.dp))
            Text(
                text = text,
                fontSize = 17.sp,
                fontWeight = FontWeight.ExtraBold,
                color = contentColor
            )
        }
    }
}


@Preview(showBackground = true)
@Composable
fun LoginRoleScreenPreview() {
    LoginRoleScreen()
}
