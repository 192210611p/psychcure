package com.example.psychcure.counselor.core

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.automirrored.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import android.net.Uri
import coil.compose.AsyncImage
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.draw.clip

@Composable
fun CounselorProfileScreen(
    counselorId: Int = -1,
    onBackClick: () -> Unit = {},
    onEditProfileClick: () -> Unit = {},
    onSessionHistoryClick: () -> Unit = {},
    onSessionNotesClick: () -> Unit = {},
    onWorkingHoursClick: () -> Unit = {},
    onSettingsClick: () -> Unit = {},
    onLogoutClick: () -> Unit = {}
) {
    val primaryTeal = com.example.psychcure.ui.theme.PsychCurePrimary
    val textDark = com.example.psychcure.ui.theme.PsychCureText
    val bodyGray = com.example.psychcure.ui.theme.Gray600
    val screenBg = com.example.psychcure.ui.theme.PsychCureBackground

    var counselor by remember { mutableStateOf<com.example.psychcure.network.CounselorData?>(null) }
    var isLoading by remember { mutableStateOf(false) }

    LaunchedEffect(counselorId) {
        if (counselorId != -1) {
            isLoading = true
            try {
                val response = com.example.psychcure.network.NetworkClient.apiService.getCounselorProfile(counselorId)
                if (response.isSuccessful) {
                    counselor = response.body()?.counselor
                }
            } catch (_: Exception) {}
            finally { isLoading = false }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(screenBg)
            .verticalScroll(rememberScrollState())
    ) {
        // Teal Header Section
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(com.example.psychcure.ui.theme.PsychCurePrimary, com.example.psychcure.ui.theme.PsychCureAccent)
                    )
                )
                .padding(top = 48.dp, bottom = 32.dp),
            contentAlignment = Alignment.Center
        ) {
            // Back icon in top left
            IconButton(
                onClick = onBackClick,
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(8.dp)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = Color.White
                )
            }

            val photoPickerLauncher = rememberLauncherForActivityResult(
                ActivityResultContracts.PickVisualMedia()
            ) { uri ->
                // Handle the selected URI
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                // Profile Avatar
                Box(contentAlignment = Alignment.BottomEnd) {
                    val existingImageUrl = counselor?.profile_image_url
                    if (!existingImageUrl.isNullOrEmpty() && existingImageUrl != "default_profile.jpg") {
                        AsyncImage(
                            model = "http://172.29.206.34:5000$existingImageUrl",
                            contentDescription = "Profile Image",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(100.dp)
                                .clip(CircleShape)
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .size(100.dp)
                                .background(com.example.psychcure.ui.theme.PsychCureSecondary.copy(alpha = 0.5f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            if (isLoading) {
                                CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
                            } else {
                                Text(
                                    counselor?.full_name?.take(2)?.uppercase() ?: "SJ",
                                    color = Color.White,
                                    fontSize = 32.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                    
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .offset(y = (-4).dp, x = (-4).dp)
                            .background(Color(0xFF0D8B7D), CircleShape)
                            .clickable { onEditProfileClick() },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(imageVector = Icons.Default.CameraAlt, contentDescription = "Edit photo", tint = Color.White, modifier = Modifier.size(16.dp))
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    counselor?.full_name ?: "Dr. Sarah Johnson",
                    color = Color.White,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    counselor?.specialization ?: "Senior Counselor • Ph.D in Psychology",
                    color = Color.White.copy(alpha = 0.8f),
                    fontSize = 13.sp
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Professional Badge
                Surface(
                    color = Color.White.copy(alpha = 0.2f),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.VerifiedUser,
                            contentDescription = null,
                            tint = Color(0xFFFFD54F),
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            "Verified Professional",
                            color = Color.White,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        // List Items
        Column(
            modifier = Modifier
                .padding(20.dp)
                .fillMaxWidth()
        ) {
            ProfileMenuItem(
                icon = Icons.Default.Person,
                title = "Edit Profile",
                onClick = onEditProfileClick,
                iconTint = com.example.psychcure.ui.theme.PsychCurePrimary
            )

            ProfileMenuItem(
                icon = Icons.Default.Schedule,
                title = "Working Hours",
                onClick = onWorkingHoursClick,
                iconTint = com.example.psychcure.ui.theme.PsychCureSecondary
            )

            ProfileMenuItem(
                icon = Icons.Default.Settings,
                title = "Settings",
                onClick = onSettingsClick,
                iconTint = com.example.psychcure.ui.theme.Gray500
            )
            ProfileMenuItem(
                icon = Icons.AutoMirrored.Filled.Logout,
                title = "Logout",
                onClick = onLogoutClick,
                iconTint = Color(0xFFEF5350),
                contentColor = Color(0xFFEF5350)
            )

            Spacer(modifier = Modifier.height(24.dp))
            
            Text(
                "PsychCure v1.1 • Professional Edition",
                modifier = Modifier.align(Alignment.CenterHorizontally),
                fontSize = 12.sp,
                color = bodyGray.copy(alpha = 0.6f)
            )
            
            Spacer(modifier = Modifier.height(48.dp))
        }
    }
}

@Composable
fun ProfileMenuItem(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    onClick: () -> Unit,
    iconTint: Color,
    contentColor: Color = com.example.psychcure.ui.theme.PsychCureText
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier.size(40.dp).background(iconTint.copy(alpha = 0.1f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(20.dp))
        }
        Spacer(modifier = Modifier.width(16.dp))
        Text(title, fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = contentColor, modifier = Modifier.weight(1f))
        Icon(Icons.Default.ChevronRight, contentDescription = null, tint = Color.LightGray)
    }
}
