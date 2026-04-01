package com.example.psychcure.common
import retrofit2.Response

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.*
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import kotlinx.coroutines.delay
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import android.net.Uri
import android.util.Base64
import androidx.compose.ui.platform.LocalContext
import coil.compose.AsyncImage
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditProfileScreen(
    studentId: Int = -1,
    counselorId: Int = -1,
    adminId: Int = -1,
    adminProfileUrl: String? = null,
    onBackClick: () -> Unit = {},
    onUpdateSuccess: (String) -> Unit = {},
    isCounselor: Boolean = false,
    isAdmin: Boolean = false
) {
    val textDark = MaterialTheme.colorScheme.onBackground
    val bodyGray = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
    val primaryColor = MaterialTheme.colorScheme.primary
    val screenBg = MaterialTheme.colorScheme.background

    val genderExpanded = remember { mutableStateOf(false) }
    val selectedGender = remember { mutableStateOf("Prefer not to say") }
    val genderOptions = listOf("Male", "Female", "Prefer not to say")

    // Dynamic states
    var fullName by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var specialization by remember { mutableStateOf("") }
    
    var isLoading by remember { mutableStateOf(false) }
    var isSaving by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    
    var imageUri by remember { mutableStateOf<Uri?>(null) }
    var existingImageUrl by remember { mutableStateOf<String?>(null) }
    val photoPickerLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        imageUri = uri
    }

    LaunchedEffect(studentId, counselorId) {
        if (!isAdmin && !isCounselor && studentId != -1) {
            isLoading = true
            try {
                val response = com.example.psychcure.network.NetworkClient.apiService.getStudentProfile(studentId)
                if (response.isSuccessful) {
                    val student = response.body()?.student
                    fullName = student?.full_name ?: ""
                    email = student?.college_email ?: ""
                    phone = student?.phone ?: ""
                    existingImageUrl = student?.profile_image_url
                }
            } catch (_: Exception) {} finally { isLoading = false }
        } else if (isCounselor && counselorId != -1) {
            isLoading = true
            try {
                val response = com.example.psychcure.network.NetworkClient.apiService.getCounselorProfile(counselorId)
                if (response.isSuccessful) {
                    val c = response.body()?.counselor
                    fullName = c?.full_name ?: ""
                    email = c?.email ?: ""
                    phone = c?.phone ?: ""
                    specialization = c?.specialization ?: ""
                    existingImageUrl = c?.profile_image_url
                }
            } catch (_: Exception) {} finally { isLoading = false }
        } else if (isAdmin && adminId != -1) {
            fullName = "Admin"
            email = "admin@psychcure.edu"
            existingImageUrl = adminProfileUrl
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Edit Profile", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = textDark) },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(imageVector = androidx.compose.material.icons.Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = textDark)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
            )
        },
        containerColor = screenBg
    ) { paddingValues ->
        if (isLoading) {
            Box(modifier = Modifier.fillMaxSize().padding(paddingValues), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = primaryColor)
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp)
            ) {
                // Profile Photo section
                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    Box {
                        if (imageUri != null || (!existingImageUrl.isNullOrEmpty() && existingImageUrl != "default_profile.jpg")) {
                            AsyncImage(
                                model = imageUri ?: ("http://172.29.206.34:5000" + existingImageUrl),
                                contentDescription = "Profile Image",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(100.dp)
                                    .clip(CircleShape)
                                    .clickable {
                                        photoPickerLauncher.launch(androidx.activity.result.PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                                    }
                            )
                        } else {
                            Box(
                                modifier = Modifier
                                    .size(100.dp)
                                    .background(primaryColor.copy(alpha = 0.8f), CircleShape)
                                    .clickable {
                                        photoPickerLauncher.launch(androidx.activity.result.PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                val initials = if (fullName.isNotEmpty()) {
                                    fullName.split(" ").filter { it.isNotEmpty() }.take(2).map { it[0] }.joinToString("").uppercase()
                                } else if (isAdmin) "AD" else if (isCounselor) "SJ" else "AM"
                                
                                Text(
                                    initials, 
                                    color = Color.White, 
                                    fontSize = 32.sp, 
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .background(primaryColor, CircleShape)
                                .align(Alignment.BottomEnd)
                                .padding(6.dp)
                                .clickable {
                                    photoPickerLauncher.launch(androidx.activity.result.PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.PhotoCamera, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                        }
                    }
                }
                Text(
                    "Tap to change photo",
                    fontSize = 12.sp,
                    color = bodyGray,
                    modifier = Modifier.padding(top = 8.dp).align(Alignment.CenterHorizontally)
                )

                Spacer(modifier = Modifier.height(32.dp))

                // Personal Information
                EditProfileSectionHeader("Personal Information")
                
                if (!isAdmin) {
                    OutlinedTextField(
                        value = fullName,
                        onValueChange = { if (it.length <= 50) fullName = it },
                        label = { Text("Full Name") },
                        modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = primaryColor)
                    )
                    OutlinedTextField(
                        value = phone,
                        onValueChange = { if (it.length <= 15) phone = it },
                        label = { Text("Phone Number") },
                        modifier = Modifier.fillMaxWidth().padding(top = 16.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = primaryColor),
                        keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.Phone)
                    )
                    
                    if (isCounselor) {
                        OutlinedTextField(
                            value = specialization,
                            onValueChange = { specialization = it },
                            label = { Text("Specialization") },
                            modifier = Modifier.fillMaxWidth().padding(top = 16.dp),
                            shape = RoundedCornerShape(12.dp)
                        )
                    }
                } else {
                    OutlinedTextField(
                        value = fullName,
                        onValueChange = { fullName = it },
                        label = { Text("Admin Name") },
                        modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                        shape = RoundedCornerShape(12.dp)
                    )
                    OutlinedTextField(
                        value = email,
                        onValueChange = {},
                        label = { Text("Email (ReadOnly)") },
                        modifier = Modifier.fillMaxWidth().padding(top = 16.dp),
                        shape = RoundedCornerShape(12.dp),
                        enabled = false
                    )
                }
            
            Spacer(modifier = Modifier.height(24.dp))
            
            Text("Gender (Optional)", fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = bodyGray, modifier = Modifier.padding(top = 16.dp))
            Box(modifier = Modifier.fillMaxWidth()) {
                OutlinedCard(
                    onClick = { genderExpanded.value = true },
                    modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text(selectedGender.value, fontSize = 15.sp, color = textDark, modifier = Modifier.weight(1f))
                        Icon(Icons.Default.ArrowDropDown, contentDescription = null, tint = bodyGray)
                    }
                }
                DropdownMenu(
                    expanded = genderExpanded.value,
                    onDismissRequest = { genderExpanded.value = false },
                    modifier = Modifier.fillMaxWidth(0.9f)
                ) {
                    genderOptions.forEach { option ->
                        DropdownMenuItem(
                            text = { Text(option) },
                            onClick = {
                                selectedGender.value = option
                                genderExpanded.value = false
                            }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            if (isCounselor) {
                // Professional Details
                EditProfileSectionHeader("Professional Details")
                EditField("Faculty ID", "FAC-1029")
                
                Text("Specialization", fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = bodyGray, modifier = Modifier.padding(top = 16.dp))
                OutlinedCard(
                    modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text("Psychology & Stress Management", fontSize = 15.sp, color = textDark, modifier = Modifier.weight(1f))
                        Icon(Icons.Default.ArrowDropDown, contentDescription = null, tint = bodyGray)
                    }
                }

                EditField("Qualifications", "Ph.D. in Clinical Psychology")
                EditField("Years of Experience", "12 Years")
                
                Text("Bio", fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = bodyGray, modifier = Modifier.padding(top = 16.dp))
                EditField("", "Dedicated to helping students manage stress and achieve their full potential through evidence-based practices.", placeholder = "Brief bio...")
            } else if (isAdmin) {
                // Administrative Details
                EditProfileSectionHeader("Administrative Details")
                EditField("Faculty ID", "ADMIN-001")
                EditField("Role", "Super Administrator")
            } else {
                // Academic Details
                EditProfileSectionHeader("Academic Details")
                EditField("University", "State University")
                
                Text("Department", fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = bodyGray, modifier = Modifier.padding(top = 16.dp))
                OutlinedCard(
                    modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text("Computer Science", fontSize = 15.sp, color = textDark, modifier = Modifier.weight(1f))
                        Icon(Icons.Default.ArrowDropDown, contentDescription = null, tint = bodyGray)
                    }
                }

                Text("Year of Study", fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = bodyGray, modifier = Modifier.padding(top = 16.dp))
                OutlinedCard(
                    modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text("3rd Year", fontSize = 15.sp, color = textDark, modifier = Modifier.weight(1f))
                        Icon(Icons.Default.ArrowDropDown, contentDescription = null, tint = bodyGray)
                    }
                }

                Spacer(modifier = Modifier.height(32.dp))

                // Emergency Contact
                EditProfileSectionHeader("Emergency Contact")
                EditField("Contact Name", "", placeholder = "Parent / Guardian name")
                EditField("Contact Phone", "", placeholder = "+1 (555) 000-0000")
            }

            Spacer(modifier = Modifier.height(32.dp))

            // Info Box
            Surface(
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.2f),
                shape = RoundedCornerShape(12.dp)
            ) {
                Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.Top) {
                    Icon(Icons.Default.Info, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        if (isCounselor) "Profile changes are reviewed by the administration for verification." 
                        else "Profile changes are reviewed for security. Student ID and email cannot be changed here.",
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            if (message != null) {
                Text(message!!, color = if (message!!.contains("Success", true)) Color(0xFF4CAF50) else Color.Red, 
                    fontSize = 14.sp, modifier = Modifier.padding(bottom = 8.dp).align(Alignment.CenterHorizontally))
            }

            // Save Button
            Button(
                onClick = {
                    val scopeContext = context
                    scope.launch {
                        isSaving = true
                        message = null
                        try {
                            var base64Str: String? = null
                            if (imageUri != null) {
                                try {
                                    val inputStream = scopeContext.contentResolver.openInputStream(imageUri!!)
                                    val bytes = inputStream?.readBytes()
                                    if (bytes != null) {
                                        base64Str = Base64.encodeToString(bytes, Base64.NO_WRAP)
                                    }
                                    inputStream?.close()
                                } catch (e: Exception) {}
                            }

                            val response: Response<out Any>? = if (!isAdmin && !isCounselor && studentId != -1) {
                                com.example.psychcure.network.NetworkClient.apiService.updateStudentProfile(
                                    com.example.psychcure.network.UpdateStudentProfileRequest(studentId, fullName, phone, base64Str)
                                )
                            } else if (isCounselor && counselorId != -1) {
                                com.example.psychcure.network.NetworkClient.apiService.updateCounselorProfile(
                                    com.example.psychcure.network.UpdateCounselorProfileRequest(counselorId, fullName, phone, specialization, base64Str)
                                )
                            } else if (isAdmin && adminId != -1 && base64Str != null) {
                                com.example.psychcure.network.NetworkClient.apiService.updateAdminProfile(
                                    com.example.psychcure.network.UpdateAdminProfileRequest(adminId, base64Str)
                                )
                            } else {
                                message = "Response empty or No changes"
                                null
                            }
                            if (response?.isSuccessful == true) {
                                message = "Profile Updated Successfully"
                                val newUrl = if (isAdmin) { (response!!.body() as? com.example.psychcure.network.UpdateAdminProfileResponse)?.profile_image_url } else null
                                if (newUrl != null) onUpdateSuccess(newUrl)
                                kotlinx.coroutines.delay(1000)
                                onBackClick()
                            } else {
                                message = "Update Failed"
                            }
                        } catch (e: Exception) {
                            message = "Error: ${e.message}"
                        } finally {
                            isSaving = false
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth().height(56.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = primaryColor),
                enabled = !isSaving
            ) {
                if (isSaving) {
                    CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
                } else {
                    Text("Save Changes", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.White)
                }
            }
            
            Spacer(modifier = Modifier.height(32.dp))
        }
    }
  }
}

@Composable
fun EditProfileSectionHeader(title: String) {
    Text(
        text = title,
        fontSize = 13.sp,
        fontWeight = FontWeight.Bold,
        color = Color(0xFF5C6BC0),
        modifier = Modifier.padding(bottom = 12.dp)
    )
}

@Composable
fun EditField(label: String, value: String, isRequired: Boolean = false, placeholder: String = "") {
    Column(modifier = Modifier.padding(top = 16.dp)) {
        Row {
            Text(label, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFF556970))
            if (isRequired) Text(" *", color = Color.Red)
        }
        OutlinedCard(
            modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White)
        ) {
            Box(modifier = Modifier.padding(16.dp)) {
                if (value.isEmpty()) {
                    Text(placeholder, color = Color.LightGray, fontSize = 15.sp)
                } else {
                    Text(value, color = Color(0xFF0F2630), fontSize = 15.sp)
                }
            }
        }
    }
}

@Composable
fun EditFieldWithIcon(label: String, value: String, icon: androidx.compose.ui.graphics.vector.ImageVector) {
    Column(modifier = Modifier.padding(top = 16.dp)) {
        Text(label, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFF556970))
        OutlinedCard(
            modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White)
        ) {
            Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(value, fontSize = 15.sp, color = Color(0xFF0F2630), modifier = Modifier.weight(1f))
                Icon(icon, contentDescription = null, tint = Color(0xFF0F2630), modifier = Modifier.size(20.dp))
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun EditProfileScreenPreview() {
    EditProfileScreen()
}
