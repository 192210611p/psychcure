package com.example.psychcure.student.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun VerificationPendingScreen(
    onContactSupportClick: () -> Unit = {},
    onLogoutClick: () -> Unit = {},
    onSkipToApproved: () -> Unit = {}
) {
    val textDark = com.example.psychcure.ui.theme.PsychCureDark
    val bodyGray = Color(0xFF556970)
    val primaryTeal = com.example.psychcure.ui.theme.PsychCurePrimary
    val iconBg = Color(0xFFF3E5F5) // Soft Purple
    val iconColor = com.example.psychcure.ui.theme.PsychCurePrimary

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        // Icon Circle
        Box(
            modifier = Modifier
                .size(100.dp)
                .background(iconBg, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Outlined.Schedule,
                contentDescription = null,
                modifier = Modifier.size(48.dp),
                tint = iconColor
            )
        }

        Spacer(modifier = Modifier.height(32.dp))

        // Title
        Text(
            text = "Verification Pending",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = textDark,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Description
        Text(
            text = "Your account is currently under admin verification. This usually takes 24-48 hours.",
            fontSize = 15.sp,
            color = bodyGray,
            textAlign = TextAlign.Center,
            lineHeight = 22.sp,
            modifier = Modifier.padding(horizontal = 16.dp)
        )

        Spacer(modifier = Modifier.height(48.dp))

        // Contact Support Button
        OutlinedButton(
            onClick = onContactSupportClick,
            modifier = Modifier
                .fillMaxWidth(0.85f)
                .height(56.dp),
            shape = RoundedCornerShape(12.dp),
            border = androidx.compose.foundation.BorderStroke(1.5.dp, primaryTeal),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = primaryTeal)
        ) {
            Text(
                text = "Contact Support",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Logout Text Button
        Text(
            text = "Logout",
            fontSize = 16.sp,
            fontWeight = FontWeight.SemiBold,
            color = textDark,
            modifier = Modifier.clickable { onLogoutClick() }
        )

        Spacer(modifier = Modifier.height(48.dp))

        // Developer Helper Link (Skipping)
        Text(
            text = "[Demo: Skip to Approved]",
            fontSize = 12.sp,
            color = Color.LightGray.copy(alpha = 0.6f),
            modifier = Modifier.clickable { onSkipToApproved() }
        )
    }
}

@Preview(showBackground = true)
@Composable
fun VerificationPendingScreenPreview() {
    VerificationPendingScreen()
}
