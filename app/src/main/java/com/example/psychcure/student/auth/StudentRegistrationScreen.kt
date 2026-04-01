package com.example.psychcure.student.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.psychcure.network.NetworkClient
import com.example.psychcure.network.RegisterRequest
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StudentRegistrationScreen(
    onBackClick: () -> Unit = {},
    onRegisterSuccess: () -> Unit = {}
) {
    val scrollState = rememberScrollState()
    val textDark = Color(0xFF1A1C1E)
    val primaryBlue = Color(0xFF4285F4)
    val screenBg = Color.White // Matches the clean white look in the image

    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var studentId by remember { mutableStateOf("") }
    var department by remember { mutableStateOf("") }
    var year by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }

    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()

    val namePattern = "^[a-zA-Z\\s]*$".toRegex()
    val nameError = when {
        name.isEmpty() -> null
        !name.matches(namePattern) -> "Only letters are allowed in name"
        name.trim().length < 3 -> "Minimum 3 characters required"
        else -> null
    }
    val emailError = if (email.isNotEmpty() && !android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) "Please enter a valid email address" else null
    val studentIdError = if (studentId.isNotEmpty() && (studentId.length < 5 || studentId.length > 15)) "Length must be between 5 and 15 characters" else null
    val phoneError = if (phone.isNotEmpty() && phone.length != 10) "Phone must be exactly 10 digits" else null

    val isFormValid = name.isNotEmpty() && name.trim().length >= 3 && nameError == null &&
            email.isNotEmpty() && emailError == null &&
            studentId.length in 5..15 && studentIdError == null &&
            phone.length == 10 && phoneError == null &&
            department.isNotBlank() &&
            year.isNotBlank()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "Student Registration",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = textDark
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = textDark
                        )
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
                .verticalScroll(scrollState)
                .padding(horizontal = 24.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.Start
        ) {
            // 1. Personal Details Section
            RegistrationSectionTitle("Personal Details")
            RegistrationField(
                value = name,
                onValueChange = { name = it },
                label = "Full Name",
                placeholder = "John Doe",
                errorMessage = nameError
            )
            Spacer(modifier = Modifier.height(24.dp))
            RegistrationField(
                value = email,
                onValueChange = { email = it },
                label = "College Email",
                placeholder = "john@college.edu",
                keyboardType = KeyboardType.Email,
                errorMessage = emailError
            )
            Spacer(modifier = Modifier.height(24.dp))
            RegistrationField(
                value = studentId,
                onValueChange = { if (it.all { char -> char.isLetterOrDigit() }) studentId = it },
                label = "Student ID Number",
                placeholder = "STU2024001",
                errorMessage = studentIdError
            )

            Spacer(modifier = Modifier.height(32.dp))

            // 2. Academic Details Section
            RegistrationSectionTitle("Academic Details")
            RegistrationDropdownField(
                value = department,
                onValueChange = { department = it },
                label = "Department",
                placeholder = "Select Department",
                options = listOf("Computer Science", "Information Technology", "Mechanical Engineering", "Civil Engineering", "Electronics Engineering")
            )
            Spacer(modifier = Modifier.height(24.dp))
            RegistrationDropdownField(
                value = year,
                onValueChange = { year = it },
                label = "Year",
                placeholder = "Select Year",
                options = listOf("1st Year", "2nd Year", "3rd Year", "4th Year")
            )

            Spacer(modifier = Modifier.height(32.dp))

            // 3. Contact Section
            RegistrationSectionTitle("Contact")
            RegistrationField(
                value = phone,
                onValueChange = { if (it.length <= 10 && it.all { char -> char.isDigit() }) phone = it },
                label = "Phone Number",
                placeholder = "5550000000",
                keyboardType = KeyboardType.Phone,
                errorMessage = phoneError
            )

            Spacer(modifier = Modifier.height(40.dp))

            if (errorMessage != null) {
                Text(
                    text = errorMessage!!,
                    color = Color.Red,
                    fontSize = 14.sp,
                    modifier = Modifier.padding(bottom = 16.dp)
                )
            }

            Button(
                onClick = {
                    if (!isFormValid) return@Button
                    scope.launch {
                        isLoading = true
                        errorMessage = null
                        try {
                            val response = NetworkClient.apiService.registerStudent(
                                RegisterRequest(name, email, studentId, department, year, phone, "", null)
                            )
                            if (response.isSuccessful && response.body()?.status == "success") {
                                onRegisterSuccess()
                            } else {
                                errorMessage = response.body()?.message ?: "Registration failed"
                            }
                        } catch (e: Exception) {
                            errorMessage = "Connection error: ${e.message}"
                        } finally {
                            isLoading = false
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = primaryBlue,
                    disabledContainerColor = primaryBlue.copy(alpha = 0.5f)
                ),
                enabled = !isLoading && isFormValid
            ) {
                if (isLoading) {
                    CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
                } else {
                    Text(
                        text = "Register",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(40.dp))
        }
    }
}

@Composable
fun RegistrationSectionTitle(title: String) {
    Text(
        text = title,
        fontSize = 16.sp,
        fontWeight = FontWeight.ExtraBold,
        color = Color(0xFF1A1C1E),
        modifier = Modifier.padding(bottom = 16.dp)
    )
}

@Composable
fun RegistrationLabelWithAsterisk(label: String) {
    Row {
        Text(
            text = label,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF49454F)
        )
        Text(
            text = " *",
            color = Color.Red,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun RegistrationField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    placeholder: String,
    keyboardType: KeyboardType = KeyboardType.Text,
    isPassword: Boolean = false,
    passwordVisible: Boolean = false,
    onTogglePassword: () -> Unit = {},
    errorMessage: String? = null
) {
    Column {
        RegistrationLabelWithAsterisk(label = label)
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier.fillMaxWidth(),
            isError = errorMessage != null,
            placeholder = { Text(placeholder, color = Color(0xFFC4C7C5)) },
            shape = RoundedCornerShape(12.dp),
            visualTransformation = if (isPassword && !passwordVisible) PasswordVisualTransformation() else VisualTransformation.None,
            keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
            trailingIcon = if (isPassword) {
                {
                    IconButton(onClick = onTogglePassword) {
                        Icon(
                            imageVector = if (passwordVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                            contentDescription = null,
                            tint = Color(0xFF747775)
                        )
                    }
                }
            } else null,
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Color(0xFF4285F4),
                unfocusedBorderColor = Color(0xFFF1F3F4), // Light gray border as in image
                focusedContainerColor = Color(0xFFFAFBFC), // Slightly off-white field background
                unfocusedContainerColor = Color(0xFFFAFBFC),
                focusedTextColor = Color(0xFF1A1C1E),
                unfocusedTextColor = Color(0xFF1A1C1E)
            ),
            singleLine = true
        )
        if (errorMessage != null) {
            Text(
                text = errorMessage,
                color = Color.Red,
                fontSize = 12.sp,
                modifier = Modifier.padding(start = 16.dp, top = 4.dp)
            )
        }
    }
}

@Composable
fun RegistrationDropdownField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    placeholder: String,
    options: List<String> = emptyList()
) {
    var expanded by remember { mutableStateOf(false) }

    Column {
        RegistrationLabelWithAsterisk(label = label)
        Spacer(modifier = Modifier.height(8.dp))
        Box {
            OutlinedTextField(
                value = value,
                onValueChange = {},
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text(placeholder, color = Color(0xFF49454F)) },
                readOnly = true,
                trailingIcon = {
                    Icon(
                        imageVector = Icons.Default.KeyboardArrowDown,
                        contentDescription = null,
                        tint = Color(0xFF747775)
                    )
                },
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Color(0xFF4285F4),
                    unfocusedBorderColor = Color(0xFFF1F3F4),
                    focusedContainerColor = Color(0xFFFAFBFC),
                    unfocusedContainerColor = Color(0xFFFAFBFC),
                    focusedTextColor = Color(0xFF1A1C1E),
                    unfocusedTextColor = Color(0xFF1A1C1E)
                ),
            )
            
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .clickable { expanded = true }
            )

            DropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false },
                modifier = Modifier.fillMaxWidth(0.85f).background(Color.White)
            ) {
                options.forEach { option ->
                    DropdownMenuItem(
                        text = { Text(option) },
                        onClick = { 
                            onValueChange(option)
                            expanded = false 
                        }
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun StudentRegistrationScreenPreview() {
    StudentRegistrationScreen()
}
