package com.example.psychcure.counselor.sessions
import kotlinx.coroutines.launch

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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CounselorAddNoteScreen(
    sessionId: Int = -1,
    counselorId: Int = -1,
    initialFormat: String = "soap",
    onBackClick: () -> Unit = {},
    onSaveSuccess: () -> Unit = {},
    onFormatClick: (String) -> Unit = {}
) {
    val textDark = Color(0xFF0F2630)
    val bodyGray = Color(0xFF556970)
    val primaryBlue = Color(0xFF5C6BC0)
    val screenBg = Color(0xFFF8F9FA)
    val primaryTeal = Color(0xFF009688)

    var selectedFormat by remember(initialFormat) { mutableStateOf(initialFormat) }
    var riskLevel by remember { mutableStateOf("low") }
    var followUpRequired by remember { mutableStateOf(false) }
    var escalationNeeded by remember { mutableStateOf(false) }
    
    // Form States
    var soapS by remember { mutableStateOf("") }
    var soapO by remember { mutableStateOf("") }
    var soapA by remember { mutableStateOf("") }
    var soapP by remember { mutableStateOf("") }
    
    var dapD by remember { mutableStateOf("") }
    var dapA by remember { mutableStateOf("") }
    var dapP by remember { mutableStateOf("") }
    
    var freeNote by remember { mutableStateOf("") }
    
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Add Note", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = textDark) },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = textDark)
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
                .verticalScroll(rememberScrollState())
                .padding(20.dp)
        ) {
            // Session Info Card
            Surface(
                color = Color(0xFFE8EAF6).copy(alpha = 0.5f),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Session ID: $sessionId", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = primaryBlue)
                    Text("New Note", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = textDark)
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text("Note Format", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = textDark)
            Spacer(modifier = Modifier.height(12.dp))
            
            // Format Tabs
            Row(
                modifier = Modifier.fillMaxWidth().height(48.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                FormatTab("soap", selectedFormat == "soap", { selectedFormat = "soap"; onFormatClick("soap") }, Modifier.weight(1f))
                FormatTab("dap", selectedFormat == "dap", { selectedFormat = "dap"; onFormatClick("dap") }, Modifier.weight(1f))
                FormatTab("free", selectedFormat == "free", { selectedFormat = "free"; onFormatClick("free") }, Modifier.weight(1f))
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Dynamic Form based on Format
            when (selectedFormat) {
                "soap" -> SOAPForm(soapS, { soapS = it }, soapO, { soapO = it }, soapA, { soapA = it }, soapP, { soapP = it })
                "dap" -> DAPForm(dapD, { dapD = it }, dapA, { dapA = it }, dapP, { dapP = it })
                "free" -> FreeForm(freeNote, { freeNote = it })
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Risk Assessment & Follow-up
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Risk Assessment & Follow-up", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = textDark)
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    Text("Risk Level", fontSize = 13.sp, color = bodyGray)
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        RiskSelectChip("low", riskLevel == "low", { riskLevel = "low" }, Color(0xFFE8F5E9), Color(0xFF2E7D32), Modifier.weight(1f))
                        RiskSelectChip("moderate", riskLevel == "moderate", { riskLevel = "moderate" }, Color(0xFFFFF3E0), Color(0xFFE65100), Modifier.weight(1f))
                        RiskSelectChip("high", riskLevel == "high", { riskLevel = "high" }, Color(0xFFFFEBEE), Color(0xFFC62828), Modifier.weight(1f))
                    }

                    Spacer(modifier = Modifier.height(20.dp))
                    
                    FollowUpSwitch("Follow-up Required", "Schedule next session within 7 days", followUpRequired, { followUpRequired = it })
                    Spacer(modifier = Modifier.height(12.dp))
                    FollowUpSwitch("Escalation Needed", "Notify supervisor or refer to psychiatry", escalationNeeded, { escalationNeeded = it })
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            errorMessage?.let {
                Text(it, color = Color.Red, fontSize = 14.sp, modifier = Modifier.padding(bottom = 8.dp))
            }

            Button(
                onClick = {
                    val content = when(selectedFormat) {
                        "soap" -> "S: $soapS\nO: $soapO\nA: $soapA\nP: $soapP"
                        "dap" -> "D: $dapD\nA: $dapA\nP: $dapP"
                        else -> freeNote
                    }
                    if (content.length < 5) {
                        errorMessage = "Please enter more content"
                        return@Button
                    }
                    scope.launch {
                        isLoading = true
                        errorMessage = null
                        try {
                            val response = com.example.psychcure.network.NetworkClient.apiService.addSessionNote(
                                com.example.psychcure.network.AddNoteRequest(sessionId, counselorId, selectedFormat, content)
                            )
                            if (response.isSuccessful) {
                                onSaveSuccess()
                            } else {
                                errorMessage = "Failed to save note"
                            }
                        } catch (e: Exception) {
                            errorMessage = "Connection error: ${e.message}"
                        } finally {
                            isLoading = false
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth().height(56.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = primaryTeal),
                enabled = !isLoading
            ) {
                if (isLoading) {
                    CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
                } else {
                    Text("Save Note", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.White)
                }
            }
        }
    }
}

@Composable
fun FormatTab(label: String, isSelected: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Surface(
        color = if (isSelected) Color(0xFF5C6BC0) else Color.White,
        shape = RoundedCornerShape(12.dp),
        border = if (isSelected) null else androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFF1F3F4)),
        modifier = modifier.clickable { onClick() }
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
            Text(
                label.uppercase(),
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = if (isSelected) Color.White else Color.Gray
            )
        }
    }
}

@Composable
fun SOAPForm(s: String, onS: (String) -> Unit, o: String, onO: (String) -> Unit, a: String, onA: (String) -> Unit, p: String, onP: (String) -> Unit) {
    Column {
        NoteSection("S", "Subjective", s, onS, "What the student reported...")
        Spacer(modifier = Modifier.height(16.dp))
        NoteSection("O", "Objective", o, onO, "Observed behavior, affect...")
        Spacer(modifier = Modifier.height(16.dp))
        NoteSection("A", "Assessment", a, onA, "Clinical assessment...")
        Spacer(modifier = Modifier.height(16.dp))
        NoteSection("P", "Plan", p, onP, "Next steps, homework...")
    }
}

@Composable
fun DAPForm(d: String, onD: (String) -> Unit, a: String, onA: (String) -> Unit, p: String, onP: (String) -> Unit) {
    Column {
        NoteSection("D", "Data", d, onD, "Session info, student reports...", Color(0xFFE0F2F1), Color(0xFF00796B))
        Spacer(modifier = Modifier.height(16.dp))
        NoteSection("A", "Assessment", a, onA, "Clinical impression...", Color(0xFFF3E5F5), Color(0xFF7B1FA2))
        Spacer(modifier = Modifier.height(16.dp))
        NoteSection("P", "Plan", p, onP, "Treatment plan...", Color(0xFFE8F5E9), Color(0xFF2E7D32))
    }
}

@Composable
fun FreeForm(value: String, onValueChange: (String) -> Unit) {
    Column {
        Text("Session Notes", fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFF556970))
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier.fillMaxWidth().height(250.dp),
            placeholder = { Text("Write your session notes here...", color = Color.LightGray) },
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                unfocusedBorderColor = Color(0xFFF1F3F4)
            )
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text("Notes are encrypted and strictly confidential.", fontSize = 11.sp, color = Color.Gray)
    }
}

@Composable
fun NoteSection(initial: String, title: String, value: String, onValueChange: (String) -> Unit, placeholder: String, circleColor: Color = Color(0xFFE0F7FA), textColor: Color = Color(0xFF00838F)) {
    Column {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(modifier = Modifier.size(24.dp).background(circleColor, CircleShape), contentAlignment = Alignment.Center) {
                Text(initial, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = textColor)
            }
            Spacer(modifier = Modifier.width(12.dp))
            Text(title, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = textColor)
        }
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier.fillMaxWidth().height(80.dp),
            placeholder = { Text(placeholder, color = Color.LightGray, fontSize = 14.sp) },
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                unfocusedBorderColor = Color(0xFFF1F3F4)
            )
        )
    }
}

@Composable
fun RiskSelectChip(label: String, isSelected: Boolean, onClick: () -> Unit, bgColor: Color, textColor: Color, modifier: Modifier = Modifier) {
    Surface(
        color = if (isSelected) bgColor else Color.White,
        border = androidx.compose.foundation.BorderStroke(1.dp, if (isSelected) bgColor else Color(0xFFF1F3F4)),
        shape = RoundedCornerShape(10.dp),
        modifier = modifier.height(40.dp).clickable { onClick() }
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(label.uppercase(), fontSize = 11.sp, fontWeight = FontWeight.Bold, color = if (isSelected) textColor else Color.Gray)
        }
    }
}

@Composable
fun FollowUpSwitch(title: String, subtitle: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color(0xFF0F2630))
            Text(subtitle, fontSize = 11.sp, color = Color.Gray)
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = Color(0xFF5C6BC0))
        )
    }
}

@Preview(showBackground = true)
@Composable
fun CounselorAddNoteScreenPreview() {
    CounselorAddNoteScreen()
}
