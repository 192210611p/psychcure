package com.example.psychcure.common

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PrivacyPolicyScreen(
    onBackClick: () -> Unit = {}
) {
    val textDark = MaterialTheme.colorScheme.onBackground
    val bodyGray = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
    val screenBg = MaterialTheme.colorScheme.background

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "Privacy Policy",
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
                .padding(24.dp)
        ) {
            Text(
                text = "Privacy Policy for PsychCure",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = textDark
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Text(
                text = "Last Updated: March 2026",
                fontSize = 14.sp,
                color = bodyGray
            )
            
            Spacer(modifier = Modifier.height(24.dp))
            
            PolicySection(
                title = "1. Information We Collect",
                content = "PsychCure collects information you provide directly to us, such as when you create an account, complete profile information, or engage in sessions. This may include your name, email address, department, year, and any other information you choose to provide."
            )
            
            PolicySection(
                title = "2. How We Use Your Information",
                content = "We use the information we collect to provide, maintain, and improve our services, including connecting students with counselors, managing support groups, and providing personalized self-help resources."
            )
            
            PolicySection(
                title = "3. Data Sharing and Confidentiality",
                content = "Your mental health data and session notes are highly confidential. We do not share this information with third parties without your explicit consent, except as required by law or in emergency situations where there is a risk of harm to yourself or others."
            )
            
            PolicySection(
                title = "4. Data Security",
                content = "We take reasonable measures to protect your information from loss, theft, misuse, and unauthorized access. However, no internet transmission is ever fully secure."
            )
            
            PolicySection(
                title = "5. Your Rights",
                content = "You have the right to access, correct, or delete your personal information at any time through your account settings or by contacting our support team."
            )
            
            Spacer(modifier = Modifier.height(32.dp))
            
            Text(
                text = "If you have any questions about this Privacy Policy, please contact us at support@psychcure.com",
                fontSize = 14.sp,
                color = bodyGray,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
            
            Spacer(modifier = Modifier.height(48.dp))
        }
    }
}

@Composable
fun PolicySection(title: String, content: String) {
    Column(modifier = Modifier.padding(bottom = 24.dp)) {
        Text(
            text = title,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = content,
            fontSize = 14.sp,
            color = MaterialTheme.colorScheme.onBackground,
            lineHeight = 22.sp
        )
    }
}
