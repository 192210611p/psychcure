package com.example.psychcure.student.support

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.*
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.psychcure.network.NetworkClient
import kotlinx.coroutines.delay

/**
 * Screen shown after a student taps "Confirm Booking".
 * - If sessionId == -1 (no backend / offline) → goes straight to confirmed UI.
 * - Otherwise polls /student/session_status every 5 s until the counsellor
 *   accepts ("confirmed" in DB) or rejects ("cancelled").
 */
@Composable
fun BookingSuccessScreen(
    sessionId: Int = -1,
    initialStatus: String? = null,
    onBackToDashboardClick: () -> Unit = {}
) {
    val primaryTeal = com.example.psychcure.ui.theme.PsychCurePrimary
    val screenBg    = com.example.psychcure.ui.theme.PsychCureBackground

    // ─── local state ───────────────────────────────────────────────────
    // "pending" | "accepted" | "rejected"
    var bookingStatus by remember { mutableStateOf(
        initialStatus?.let {
            when (it.lowercase()) {
                "confirmed", "accepted", "completed", "scheduled" -> "accepted"
                "cancelled", "rejected" -> "rejected"
                else -> "pending"
            }
        } ?: if (sessionId == -1) "accepted" else "pending"
    ) }
    var counselorName by remember { mutableStateOf("") }
    var sessionDate   by remember { mutableStateOf("") }
    var sessionTime   by remember { mutableStateOf("") }
    var sessionMode   by remember { mutableStateOf("") }
    var visible       by remember { mutableStateOf(false) }

    // ─── entrance animation ────────────────────────────────────────────
    val scale by animateFloatAsState(
        targetValue = if (visible) 1f else 0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness    = Spring.StiffnessLow
        ),
        label = "icon_scale"
    )

    // ─── poll until counsellor responds ───────────────────────────────
    LaunchedEffect(sessionId) {
        visible = true
        if (sessionId == -1) return@LaunchedEffect   // no session to poll

        for (attempt in 0 until 24) {
            try {
                val resp = NetworkClient.apiService.getSessionStatus(sessionId)
                if (resp.isSuccessful) {
                    val s = resp.body()?.session
                    if (s != null) {
                        counselorName = s.counselor_name
                        sessionDate   = s.session_date
                        sessionTime   = s.session_time
                        sessionMode   = if (s.mode == "offline") "In-Person" else "Virtual"

                        // DB stores 'confirmed'/'completed' when counsellor accepts, 'cancelled' when rejected
                        when (s.status) {
                            "confirmed", "accepted", "completed" -> {
                                bookingStatus = "accepted"
                                break
                            }
                            "cancelled", "rejected" -> {
                                bookingStatus = "rejected"
                                break
                            }
                        }
                    }
                }
            } catch (_: Exception) { /* swallow network errors; try again next tick */ }
            
            if (bookingStatus != "pending") break
            delay(5_000L)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(screenBg)
            .padding(horizontal = 28.dp, vertical = 40.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        // ─── icon + headline area ──────────────────────────────────────
        when (bookingStatus) {

            "pending" -> {
                Box(
                    modifier = Modifier.size(110.dp).scale(scale),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(
                        modifier   = Modifier.fillMaxSize(),
                        strokeWidth = 5.dp,
                        color      = primaryTeal,
                        trackColor = primaryTeal.copy(alpha = 0.15f)
                    )
                    Icon(
                        imageVector  = Icons.Default.HourglassTop,
                        contentDescription = null,
                        tint         = primaryTeal,
                        modifier     = Modifier.size(46.dp)
                    )
                }
                Spacer(Modifier.height(28.dp))
                AnimatedVisibility(visible = visible, enter = fadeIn() + slideInVertically()) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text       = "Request Sent!",
                            fontSize   = 24.sp,
                            fontWeight = FontWeight.Bold,
                            color      = com.example.psychcure.ui.theme.PsychCureDark
                        )
                        Spacer(Modifier.height(10.dp))
                        Text(
                            text       = "Your appointment request has been sent to the counsellor.\nWaiting for their confirmation…",
                            fontSize   = 15.sp,
                            color      = Color(0xFF556970),
                            textAlign  = TextAlign.Center,
                            lineHeight = 22.sp
                        )
                    }
                }
            }

            "accepted" -> {
                Box(
                    modifier = Modifier
                        .size(110.dp)
                        .background(Color(0xFFE8F5E9), CircleShape)
                        .scale(scale),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector  = Icons.Default.CheckCircle,
                        contentDescription = "Confirmed",
                        tint         = Color(0xFF43A047),
                        modifier     = Modifier.size(64.dp)
                    )
                }
                Spacer(Modifier.height(28.dp))
                AnimatedVisibility(visible = visible, enter = fadeIn() + slideInVertically()) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text       = "Appointment Confirmed!",
                            fontSize   = 24.sp,
                            fontWeight = FontWeight.Bold,
                            color      = Color(0xFF43A047)
                        )
                        Spacer(Modifier.height(10.dp))
                        Text(
                            text       = "The counsellor has accepted your request.\nYour session is officially booked.",
                            fontSize   = 15.sp,
                            color      = Color(0xFF556970),
                            textAlign  = TextAlign.Center,
                            lineHeight = 22.sp
                        )
                    }
                }
            }

            else -> { // "rejected" / "cancelled"
                Box(
                    modifier = Modifier
                        .size(110.dp)
                        .background(Color(0xFFFFEBEE), CircleShape)
                        .scale(scale),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector  = Icons.Default.Cancel,
                        contentDescription = "Rejected",
                        tint         = Color(0xFFE53935),
                        modifier     = Modifier.size(64.dp)
                    )
                }
                Spacer(Modifier.height(28.dp))
                AnimatedVisibility(visible = visible, enter = fadeIn() + slideInVertically()) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text       = "Request Not Accepted",
                            fontSize   = 24.sp,
                            fontWeight = FontWeight.Bold,
                            color      = Color(0xFFE53935)
                        )
                        Spacer(Modifier.height(10.dp))
                        Text(
                            text       = "The counsellor was unable to accept your request.\nPlease try booking a different slot or counsellor.",
                            fontSize   = 15.sp,
                            color      = Color(0xFF556970),
                            textAlign  = TextAlign.Center,
                            lineHeight = 22.sp
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(36.dp))

        // ─── details card ─────────────────────────────────────────────
        if (bookingStatus != "rejected" && (counselorName.isNotEmpty() || bookingStatus == "accepted")) {
            Card(
                modifier  = Modifier.fillMaxWidth(),
                shape     = RoundedCornerShape(20.dp),
                colors    = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    if (counselorName.isNotEmpty()) {
                        BookingInfoRow(Icons.Default.Person, "Counsellor", counselorName)
                    }
                    if (sessionDate.isNotEmpty()) {
                        BookingInfoRow(Icons.Default.CalendarToday, "Date", sessionDate)
                    }
                    if (sessionTime.isNotEmpty()) {
                        BookingInfoRow(Icons.Default.AccessTime, "Time", sessionTime)
                    }
                    if (sessionMode.isNotEmpty()) {
                        BookingInfoRow(Icons.Default.Groups, "Mode", sessionMode)
                    }

                    // Status badge
                    val badgeColor = if (bookingStatus == "accepted") Color(0xFF43A047) else Color(0xFFFFA000)
                    val badgeLabel = if (bookingStatus == "accepted") "Confirmed" else "Awaiting Counsellor"
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Surface(
                            color = badgeColor.copy(alpha = 0.12f),
                            shape = RoundedCornerShape(50.dp)
                        ) {
                            Text(
                                text       = badgeLabel,
                                modifier   = Modifier.padding(horizontal = 18.dp, vertical = 6.dp),
                                fontSize   = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color      = badgeColor
                            )
                        }
                    }
                }
            }
            Spacer(Modifier.height(32.dp))
        }

        Spacer(Modifier.weight(1f))

        // ─── CTA button ───────────────────────────────────────────────
        Button(
            onClick  = onBackToDashboardClick,
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp),
            shape  = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(containerColor = primaryTeal)
        ) {
            Text("Back to Dashboard", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.White)
        }

        if (bookingStatus == "pending") {
            Spacer(Modifier.height(14.dp))
            Text(
                text      = "You'll be notified once the counsellor responds.",
                fontSize  = 12.sp,
                color     = Color(0xFF90A4AE),
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun BookingInfoRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    value: String
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .background(
                    com.example.psychcure.ui.theme.PsychCurePrimary.copy(alpha = 0.1f),
                    RoundedCornerShape(8.dp)
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector        = icon,
                contentDescription = null,
                tint               = com.example.psychcure.ui.theme.PsychCurePrimary,
                modifier           = Modifier.size(18.dp)
            )
        }
        Spacer(Modifier.width(14.dp))
        Column {
            Text(label, fontSize = 11.sp, color = Color(0xFF90A4AE))
            Text(value, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFF0F2630))
        }
    }
}

@Preview(showBackground = true)
@Composable
fun BookingSuccessScreenPreview() {
    BookingSuccessScreen()
}
