package com.example.psychcure.counselor.core

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CounselorRiskAlertsScreen(
    counselorId: Int = -1,
    onBackClick: () -> Unit = {},
    onUrgentSessionClick: () -> Unit = {}
) {
    val textDark = Color(0xFF0F2630)
    val alertRed = Color(0xFFE91E63)
    val screenBg = Color(0xFFF8F9FA)

    var alerts by remember { mutableStateOf<List<com.example.psychcure.network.RiskAlertData>>(emptyList()) }
    var isLoading by remember { mutableStateOf(false) }

    LaunchedEffect(counselorId) {
        if (counselorId != -1) {
            isLoading = true
            try {
                val response = com.example.psychcure.network.NetworkClient.apiService.getRiskAlerts(counselorId)
                if (response.isSuccessful) {
                    alerts = response.body()?.alerts ?: emptyList()
                }
            } catch (_: Exception) {}
            finally { isLoading = false }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("High Risk Alerts", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = textDark) },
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
        if (isLoading) {
            Box(modifier = Modifier.fillMaxSize().padding(paddingValues), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = alertRed)
            }
        } else {
            Column(modifier = Modifier.padding(paddingValues)) {
                // Summary Header
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = Color.White,
                    shadowElevation = 1.dp
                ) {
                    Row(
                        modifier = Modifier.padding(20.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .background(alertRed.copy(alpha = 0.1f), RoundedCornerShape(12.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Warning, contentDescription = null, tint = alertRed, modifier = Modifier.size(24.dp))
                        }
                        Spacer(modifier = Modifier.width(16.dp))
                        Column {
                            Text(
                                text = "Immediate Attention Required",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = textDark
                            )
                            Text(
                                text = "${alerts.count()} Active Alerts Found",
                                fontSize = 13.sp,
                                color = Color.Gray
                            )
                        }
                    }
                }

                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    items(alerts) { alert ->
                        HighRiskAlertCard(
                            RiskAlertDisplayData(
                                studentName = alert.full_name,
                                studentId = "STU-${alert.student_id}",
                                score = alert.risk_level.uppercase(),
                                description = alert.description,
                                time = alert.created_at,
                                severity = alert.risk_level
                            ),
                            onUrgentSessionClick
                        )
                    }

                    if (alerts.isEmpty()) {
                        item {
                            Box(modifier = Modifier.fillMaxWidth().height(200.dp), contentAlignment = Alignment.Center) {
                                Text("No risk alerts at this time.", color = Color.Gray)
                            }
                        }
                    }
                }
            }
        }
    }
}

data class RiskAlertDisplayData(
    val studentName: String,
    val studentId: String,
    val score: String,
    val description: String,
    val time: String,
    val severity: String = "High"
)

@Composable
fun HighRiskAlertCard(alert: RiskAlertDisplayData, onUrgentSessionClick: () -> Unit) {
    val severityColor = if (alert.severity == "Critical") Color(0xFFE91E63) else Color(0xFFFFA726)
    
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = alert.studentName,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF0F2630),
                        maxLines = 1,
                        overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                    )
                    Text(
                        text = "ID: ${alert.studentId}",
                        fontSize = 12.sp,
                        color = Color.Gray,
                        modifier = Modifier.padding(top = 2.dp)
                    )
                }
                
                Surface(
                    color = severityColor.copy(alpha = 0.1f),
                    shape = RoundedCornerShape(8.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, severityColor.copy(alpha = 0.2f))
                ) {
                    Text(
                        text = alert.severity,
                        color = severityColor,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Score and Info Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFFF8F9FA), RoundedCornerShape(12.dp))
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1.1f)) {
                    Text("Risk Score", fontSize = 10.sp, color = Color.Gray, fontWeight = FontWeight.SemiBold)
                    Text(alert.score, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = severityColor)
                }
                VerticalDivider(modifier = Modifier.height(24.dp).width(1.dp), color = Color(0xFFEEEEEE))
                Column(modifier = Modifier.weight(1.2f).padding(start = 12.dp)) {
                    Text("Last Updated", fontSize = 10.sp, color = Color.Gray, fontWeight = FontWeight.SemiBold)
                    Text(alert.time, fontSize = 13.sp, fontWeight = FontWeight.Medium, color = Color.DarkGray, maxLines = 1)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = alert.description,
                fontSize = 14.sp,
                color = Color(0xFF455A64),
                lineHeight = 20.sp
            )

            Spacer(modifier = Modifier.height(20.dp))

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = { /* Contact */ },
                    modifier = Modifier.weight(1f).height(44.dp),
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 4.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFF0D8B7D)),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF0D8B7D))
                ) {
                    Text("View History", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                }

                Button(
                    onClick = onUrgentSessionClick,
                    modifier = Modifier.weight(1f).height(44.dp),
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 4.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = severityColor)
                ) {
                    Icon(imageVector = Icons.Default.CalendarMonth, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Urgent Call", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun CounselorRiskAlertsScreenPreview() {
    CounselorRiskAlertsScreen()
}

