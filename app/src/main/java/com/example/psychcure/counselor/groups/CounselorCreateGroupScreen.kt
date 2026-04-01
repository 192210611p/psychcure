package com.example.psychcure.counselor.groups
import kotlinx.coroutines.launch

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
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
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import android.net.Uri

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CounselorCreateGroupScreen(
    counselorId: Int = -1,
    onBackClick: () -> Unit = {},
    onCreateSuccess: () -> Unit = {}
) {
    val textDark = Color(0xFF0F2630)
    val bodyGray = Color(0xFF556970)
    val primaryTeal = Color(0xFF0D8B7D)
    val screenBg = Color(0xFFF8F9FA)

    var groupName by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var selectedDept by remember { mutableStateOf("All Departments") }
    var selectedYear by remember { mutableStateOf("All Years") }
    var selectedFreq by remember { mutableStateOf("Weekly") }
    var maxStudents by remember { mutableStateOf("15") }
    var imageUri by remember { mutableStateOf<Uri?>(null) }
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()
    val context = androidx.compose.ui.platform.LocalContext.current

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Create Group", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = textDark) },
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
            
            val photoPickerLauncher = rememberLauncherForActivityResult(
                ActivityResultContracts.PickVisualMedia()
            ) { uri ->
                imageUri = uri
            }

            InputLabel("Group Name", isRequired = true)
            OutlinedTextField(
                value = groupName,
                onValueChange = { groupName = it },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("e.g. Managing Exam Anxiety", color = Color.LightGray) },
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    unfocusedBorderColor = Color(0xFFF0F0F0),
                    focusedBorderColor = primaryTeal,
                    focusedTextColor = textDark,
                    unfocusedTextColor = textDark,
                    cursorColor = primaryTeal
                )
            )

            Spacer(modifier = Modifier.height(20.dp))

            InputLabel("Description", isRequired = true)
            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                modifier = Modifier.fillMaxWidth().height(120.dp),
                placeholder = { Text("What is the purpose of this group?", color = Color.LightGray) },
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    unfocusedBorderColor = Color(0xFFF0F0F0),
                    focusedBorderColor = primaryTeal,
                    focusedTextColor = textDark,
                    unfocusedTextColor = textDark,
                    cursorColor = primaryTeal
                )
            )

            Spacer(modifier = Modifier.height(20.dp))

            Row(modifier = Modifier.fillMaxWidth()) {
                Box(modifier = Modifier.weight(1f)) {
                    SimpleDropdown(
                        label = "Department (Optional)",
                        options = listOf("All Departments", "Computer Science", "Electronics", "Psychology", "Mechanical", "Arts & Humanities"),
                        selected = selectedDept,
                        onSelectedChange = { selectedDept = it }
                    )
                }
                Spacer(modifier = Modifier.width(16.dp))
                Box(modifier = Modifier.weight(1f)) {
                    SimpleDropdown(
                        label = "Year (Optional)",
                        options = listOf("All Years", "1st Year", "2nd Year", "3rd Year", "4th Year"),
                        selected = selectedYear,
                        onSelectedChange = { selectedYear = it }
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            Row(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.weight(1f)) {
                    InputLabel("Max Students Limit", isRequired = true)
                    OutlinedTextField(
                        value = maxStudents,
                        onValueChange = { maxStudents = it },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            unfocusedBorderColor = Color(0xFFF0F0F0),
                            focusedBorderColor = primaryTeal,
                            focusedTextColor = textDark,
                            unfocusedTextColor = textDark,
                            cursorColor = primaryTeal
                        )
                    )
                }
                Spacer(modifier = Modifier.width(16.dp))
                Box(modifier = Modifier.weight(1f)) {
                    SimpleDropdown(
                        label = "Session Frequency",
                        options = listOf("Weekly", "Bi-weekly", "Monthly"),
                        selected = selectedFreq,
                        onSelectedChange = { selectedFreq = it }
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            InputLabel("Upload Cover Image")
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(160.dp)
                    .border(1.dp, Color(0xFFCFD8DC), RoundedCornerShape(12.dp))
                    .background(Color(0xFFFCFDFF), RoundedCornerShape(12.dp))
                    .clickable { photoPickerLauncher.launch(androidx.activity.result.PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    if (imageUri != null) {
                        Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(40.dp), tint = Color(0xFF4CAF50))
                        Spacer(modifier = Modifier.height(12.dp))
                        Text("Image Selected", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color(0xFF4CAF50))
                    } else {
                        Icon(Icons.Default.CloudUpload, contentDescription = null, modifier = Modifier.size(40.dp), tint = Color(0xFF5C6BC0))
                        Spacer(modifier = Modifier.height(12.dp))
                        Text("Upload Image", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color(0xFF0F2630))
                        Text("PNG, JPG up to 5MB", fontSize = 11.sp, color = Color.Gray)
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            errorMessage?.let {
                Text(it, color = Color.Red, fontSize = 14.sp, modifier = Modifier.padding(bottom = 8.dp))
            }

            Button(
                onClick = {
                    if (groupName.isBlank() || description.isBlank()) {
                        errorMessage = "Please fill name and description"
                        return@Button
                    }
                    val scopeContext = context
                    scope.launch {
                        isLoading = true
                        errorMessage = null
                        try {
                            var base64Str: String? = null
                            if (imageUri != null) {
                                try {
                                    val inputStream = scopeContext.contentResolver.openInputStream(imageUri!!)
                                    val bytes = inputStream?.readBytes()
                                    if (bytes != null) {
                                        base64Str = android.util.Base64.encodeToString(bytes, android.util.Base64.NO_WRAP)
                                    }
                                    inputStream?.close()
                                } catch (e: Exception) {
                                    e.printStackTrace()
                                }
                            }

                            val tags = if (selectedDept == "All Departments") "" else selectedDept
                            val response = com.example.psychcure.network.NetworkClient.apiService.createGroup(
                                com.example.psychcure.network.CreateGroupRequest(
                                    name = groupName,
                                    description = description,
                                    counselor_id = counselorId,
                                    tags = tags,
                                    max_students = maxStudents.toIntOrNull() ?: 15,
                                    frequency = selectedFreq,
                                    image_base64 = base64Str
                                )
                            )
                            if (response.isSuccessful) {
                                onCreateSuccess()
                            } else {
                                errorMessage = "Failed to create group"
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
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0D9488)),
                enabled = !isLoading
            ) {
                if (isLoading) {
                    CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
                } else {
                    Icon(Icons.Default.Groups, contentDescription = null)
                    Spacer(modifier = Modifier.width(12.dp))
                    Text("Create Group", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun InputLabel(text: String, isRequired: Boolean = false) {
    Text(
        text = buildAnnotatedString {
            append(text)
            if (isRequired) {
                withStyle(SpanStyle(color = Color.Red)) {
                    append("  *")
                }
            }
        },
        fontSize = 13.sp,
        fontWeight = FontWeight.Bold,
        color = Color(0xFF556970),
        modifier = Modifier.padding(bottom = 8.dp)
    )
}

@Composable
fun SimpleDropdown(label: String, options: List<String>, selected: String, onSelectedChange: (String) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    Column(modifier = Modifier.fillMaxWidth()) {
        InputLabel(label)
        OutlinedCard(
            onClick = { expanded = true },
            shape = RoundedCornerShape(12.dp),
            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFF0F0F0))
        ) {
            Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(selected, fontSize = 14.sp, color = Color(0xFF0F2630), modifier = Modifier.weight(1f))
                Icon(Icons.Default.KeyboardArrowDown, contentDescription = null, tint = Color.Gray)
            }
        }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            options.forEach { option ->
                DropdownMenuItem(
                    text = { Text(option) },
                    onClick = {
                        onSelectedChange(option)
                        expanded = false
                    }
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun CounselorCreateGroupScreenPreview() {
    CounselorCreateGroupScreen()
}
