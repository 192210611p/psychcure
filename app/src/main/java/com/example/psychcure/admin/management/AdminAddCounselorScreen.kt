package com.example.psychcure.admin.management

import androidx.compose.foundation.background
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.psychcure.network.AddCounselorRequest
import com.example.psychcure.network.NetworkClient
import kotlinx.coroutines.launch
import android.net.Uri
import android.util.Base64
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.foundation.shape.CircleShape
import coil.compose.AsyncImage

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminAddCounselorScreen(
    onBackClick: () -> Unit = {},
    onCreateSuccess: () -> Unit = {}
) {
    val textDark = com.example.psychcure.ui.theme.PsychCureDark
    val bodyGray = Color(0xFF556970)
    val primaryColor = com.example.psychcure.ui.theme.PsychCurePrimary
    val screenBg = com.example.psychcure.ui.theme.PsychCureBackground
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var successMessage by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()
    val context = LocalContext.current

    var selectedImageUri by remember { mutableStateOf<Uri?>(null) }
    val photoPickerLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        selectedImageUri = uri
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Add Counselor", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = textDark) },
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
            var fullName by remember { mutableStateOf("") }
            val namePattern = "^[a-zA-Z\\s]*$".toRegex()
            val nameError = when {
                fullName.isEmpty() -> null
                !fullName.matches(namePattern) -> "Only letters are allowed in name"
                fullName.trim().length < 3 -> "Minimum 3 characters required"
                else -> null
            }

            var facultyId by remember { mutableStateOf("") }
            val idError = if (facultyId.isBlank()) null else if (!facultyId.matches(Regex("^[a-zA-Z0-9]+\$"))) "Only letters and numbers allowed" else if (facultyId.length !in 5..15) "Length must be 5 to 15 characters" else null

            var department by remember { mutableStateOf("") }
            var expanded by remember { mutableStateOf(false) }
            
            var email by remember { mutableStateOf("") }
            val emailError = if (email.isNotEmpty() && !android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) "Please enter a valid email address" else null

            var phone by remember { mutableStateOf("") }
            val phoneError = if (phone.isBlank()) null else if (phone.length != 10) "Phone must be exactly 10 digits" else null
            
            val isFormValid = fullName.isNotBlank() && nameError == null &&
                              facultyId.isNotBlank() && idError == null &&
                              email.isNotBlank() && emailError == null &&
                              phone.isNotBlank() && phoneError == null &&
                              department.isNotBlank()

            // Profile Photo section
            Box(modifier = Modifier.fillMaxWidth().padding(bottom = 24.dp), contentAlignment = Alignment.Center) {
                Box(contentAlignment = Alignment.BottomEnd) {
                    if (selectedImageUri != null) {
                        AsyncImage(
                            model = selectedImageUri,
                            contentDescription = "Selected Profile Image",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(100.dp)
                                .clip(CircleShape)
                                .background(Color.LightGray)
                                .clickable {
                                    photoPickerLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                                }
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .size(100.dp)
                                .clip(CircleShape)
                                .background(primaryColor.copy(alpha = 0.1f))
                                .clickable {
                                    photoPickerLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(Icons.Default.CameraAlt, contentDescription = null, tint = primaryColor, modifier = Modifier.size(32.dp))
                                Text("Add Photo", fontSize = 12.sp, color = primaryColor)
                            }
                        }
                    }
                }
            }

            val tempPassword = remember { generateStrongPassword() }

            AdminInputField("Full Name", "Dr. Jane Doe", fullName, { 
                fullName = it 
            }, isRequired = true, errorMessage = if (fullName.isNotEmpty() && nameError != null) nameError else null)
            
            AdminInputField("Faculty ID", "FAC12345", facultyId, { 
                if (it.isEmpty() || it.all { char -> char.isLetterOrDigit() }) facultyId = it 
            }, isRequired = true, errorMessage = if (facultyId.isNotEmpty() && idError != null) idError else null)
            
            Column(modifier = Modifier.padding(top = 16.dp)) {
                Row {
                    Text("Department", fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = bodyGray)
                    Text(" *", color = com.example.psychcure.ui.theme.PsychCureAccent)
                }
                Box {
                    OutlinedTextField(
                        value = department,
                        onValueChange = {},
                        readOnly = true,
                        placeholder = { Text("Select Department", color = Color.LightGray, fontSize = 15.sp) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp),
                        shape = RoundedCornerShape(12.dp),
                        trailingIcon = {
                            IconButton(onClick = { expanded = true }) {
                                Icon(Icons.Default.ArrowDropDown, contentDescription = null, tint = bodyGray)
                            }
                        },
                        colors = OutlinedTextFieldDefaults.colors(
                            unfocusedContainerColor = Color.White,
                            focusedContainerColor = Color.White,
                            unfocusedBorderColor = Color.LightGray,
                            focusedBorderColor = com.example.psychcure.ui.theme.PsychCurePrimary
                        )
                    )
                    
                    // Invisible overlay to capture click for Dropdown
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .clickable { expanded = true }
                    )

                    DropdownMenu(
                        expanded = expanded,
                        onDismissRequest = { expanded = false },
                        modifier = Modifier.fillMaxWidth(0.9f)
                    ) {
                        DropdownMenuItem(
                            text = { Text("Psychology") },
                            onClick = { department = "Psychology"; expanded = false }
                        )
                        DropdownMenuItem(
                            text = { Text("Student Welfare") },
                            onClick = { department = "Student Welfare"; expanded = false }
                        )
                        DropdownMenuItem(
                            text = { Text("General Counseling") },
                            onClick = { department = "General Counseling"; expanded = false }
                        )
                    }
                }
            }

            AdminInputField("Email", "jane.doe@college.edu", email, { email = it }, isRequired = true, errorMessage = if (email.isNotEmpty() && emailError != null) emailError else null)
            AdminInputField("Phone", "1234567890", phone, { 
                if (it.length <= 10 && it.all { char -> char.isDigit() }) phone = it 
            }, isRequired = true, errorMessage = if (phone.isNotEmpty() && phoneError != null) phoneError else null)

            Spacer(modifier = Modifier.height(32.dp))

            // Auto-Generated Credentials Box
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFE8EAF6).copy(alpha = 0.3f))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Auto-Generated Credentials", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = textDark)
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    CredentialField("Email", email.ifBlank { "(set email above)" })
                    Spacer(modifier = Modifier.height(12.dp))
                    CredentialField("Temporary Password", tempPassword)
                    
                    Text(
                        "Please securely share these credentials with the counselor.",
                        fontSize = 11.sp,
                        color = bodyGray,
                        modifier = Modifier.padding(top = 12.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            errorMessage?.let {
                Text(it, color = MaterialTheme.colorScheme.error, fontSize = 13.sp, modifier = Modifier.padding(bottom = 8.dp))
            }
            successMessage?.let {
                Text(it, color = Color(0xFF2E7D32), fontSize = 13.sp, modifier = Modifier.padding(bottom = 8.dp))
            }

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = {
                    if (fullName.isBlank() || email.isBlank() || phone.isBlank() || department.isBlank()) {
                        errorMessage = "Please fill all required fields"
                        return@Button
                    }
                    scope.launch {
                        isLoading = true
                        errorMessage = null
                        successMessage = null
                        try {
                            var base64Str: String? = null
                            if (selectedImageUri != null) {
                                try {
                                    val inputStream = context.contentResolver.openInputStream(selectedImageUri!!)
                                    val bytes = inputStream?.readBytes()
                                    if (bytes != null) {
                                        base64Str = Base64.encodeToString(bytes, Base64.NO_WRAP)
                                    }
                                    inputStream?.close()
                                } catch (e: Exception) {}
                            }

                            val resp = NetworkClient.apiService.addCounselor(
                                AddCounselorRequest(
                                    name = fullName,
                                    faculty_id = facultyId,
                                    email = email,
                                    phone = phone,
                                    specialization = department,
                                    password = tempPassword,
                                    profile_image_base64 = base64Str
                                )
                            )
                            if (resp.isSuccessful && resp.body()?.status == "success") {
                                successMessage = "Counselor created successfully!"
                                kotlinx.coroutines.delay(1200)
                                onCreateSuccess()
                            } else {
                                errorMessage = resp.body()?.message ?: "Failed to create counselor"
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
                colors = ButtonDefaults.buttonColors(
                    containerColor = com.example.psychcure.ui.theme.PsychCurePrimary,
                    disabledContainerColor = com.example.psychcure.ui.theme.PsychCurePrimary.copy(alpha = 0.5f)
                ),
                enabled = !isLoading && isFormValid
            ) {
                if (isLoading) {
                    CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
                } else {
                    Icon(Icons.Default.PersonAdd, contentDescription = null, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Create Counselor", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminInputField(
    label: String, 
    placeholder: String, 
    value: String,
    onValueChange: (String) -> Unit,
    isRequired: Boolean = false, 
    bodyGray: Color = Color(0xFF556970),
    errorMessage: String? = null
) {
    Column(modifier = Modifier.padding(top = 16.dp)) {
        Row {
            Text(label, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = bodyGray)
            if (isRequired) Text(" *", color = com.example.psychcure.ui.theme.PsychCureAccent)
        }
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            placeholder = { Text(placeholder, color = Color.LightGray, fontSize = 15.sp) },
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp),
            isError = errorMessage != null,
            shape = RoundedCornerShape(12.dp),
            singleLine = true,
            colors = OutlinedTextFieldDefaults.colors(
                unfocusedContainerColor = Color.White,
                focusedContainerColor = Color.White,
                unfocusedBorderColor = Color.LightGray,
                focusedBorderColor = com.example.psychcure.ui.theme.PsychCurePrimary
            )
        )
        if (errorMessage != null) {
            Text(
                text = errorMessage,
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(start = 16.dp, top = 4.dp)
            )
        }
    }
}

@Composable
fun CredentialField(label: String, value: String, bodyGray: Color = Color(0xFF556970)) {
    Column {
        Text(label, fontSize = 12.sp, color = bodyGray)
        Spacer(modifier = Modifier.height(4.dp))
        OutlinedCard(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(8.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White)
        ) {
            Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(value, fontSize = 14.sp, fontWeight = FontWeight.Medium, color = Color(0xFF0F2630), modifier = Modifier.weight(1f))
                Icon(Icons.Default.ContentCopy, contentDescription = "Copy", tint = Color(0xFF5C6BC0), modifier = Modifier.size(18.dp))
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun AdminAddCounselorScreenPreview() {
    AdminAddCounselorScreen()
}

fun generateStrongPassword(): String {
    val upper = "ABCDEFGHIJKLMNOPQRSTUVWXYZ"
    val lower = "abcdefghijklmnopqrstuvwxyz"
    val digits = "0123456789"
    val symbols = "!@#$%^&*"
    val mandatory = listOf(upper.random(), lower.random(), digits.random(), symbols.random())
    val remaining = (1..5).map { (upper + lower + digits + symbols).random() }
    return (mandatory + remaining).shuffled().joinToString("")
}
