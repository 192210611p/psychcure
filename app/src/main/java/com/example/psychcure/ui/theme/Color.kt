package com.example.psychcure.ui.theme

import androidx.compose.ui.graphics.Color

// PsychCure Minimalism & Calm Theme - Specified by USER
val PsychCurePrimary = Color(0xFF4A90E2)    // Soft Blue
val PsychCureSecondary = Color(0xFF6FCF97)  // Light Green
val PsychCureAccent = Color(0xFF4A90E2)     // Primary as accent
val PsychCureBackground = Color(0xFFF5FAFF) // Very Soft Blue Tint (Instead of Pure White)
val PsychCureSurface = Color(0xFFFFFFFF)    // Pure White Surface (Keep cards crisp white on tinted bg)
val PsychCureText = Color(0xFF333333)       // Dark Grey Text
val PsychCureDark = Color(0xFF333333)       // Alias
val PsychCureTextSecondary = Color(0xFF777777)

// Common Gradients for a colourful feel
val PsychCureGradientPrimary = listOf(PsychCurePrimary, PsychCureSecondary)
val PsychCureSoftGradient = listOf(PsychCurePrimary.copy(alpha = 0.05f), PsychCureSecondary.copy(alpha = 0.05f))

// Support Grays - Restored for compatibility
val Gray100 = Color(0xFFF8F9FA)
val Gray200 = Color(0xFFE9ECEF)
val Gray300 = Color(0xFFDEE2E6)
val Gray400 = Color(0xFFCED4DA)
val Gray500 = Color(0xFFADB5BD)
val Gray600 = Color(0xFF6C757D)
val Gray700 = Color(0xFF495057)
val Gray800 = Color(0xFF343A40)
val Gray900 = Color(0xFF212529)

// Theme Colors for consistency
val SplashPrimary = PsychCurePrimary
val SplashSecondary = PsychCureSecondary
val SplashBackground = PsychCureBackground
val SplashText = PsychCureText
val SplashAccent = PsychCurePrimary