package com.example.psychcure.student.support

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WorksheetSubmitScreen(
    taskId: Int = -1,
    studentId: Int = -1,
    onBackClick: () -> Unit = {},
    onSubmitClick: () -> Unit = {}
) {
    var worksheetAnswers by remember { mutableStateOf("") }
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    var isSubmitting by remember { mutableStateOf(false) }
    
    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = { Text("Submit Worksheet", fontSize = 18.sp, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(20.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(
                    text = "Stress Trigger Worksheet",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Answer the following questions to identify the root cause of your stress.",
                    fontSize = 14.sp,
                    color = Color.Gray
                )
                
                Spacer(modifier = Modifier.height(24.dp))
                
                Text("1. What situations trigger your anxiety most frequently?", fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                Spacer(modifier = Modifier.height(8.dp))
                
                OutlinedTextField(
                    value = worksheetAnswers,
                    onValueChange = { worksheetAnswers = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f, fill = false)
                        .height(200.dp),
                    placeholder = { Text("Type your answers here...") },
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = Color.LightGray
                    ),
                    enabled = !isSubmitting
                )
            }
            
            Button(
                onClick = {
                    if (worksheetAnswers.isBlank()) {
                        scope.launch { snackbarHostState.showSnackbar("Please answer the questions before submitting") }
                        return@Button
                    }
                    if (taskId == -1 || studentId == -1) {
                        scope.launch { snackbarHostState.showSnackbar("Error: Task or Student ID missing") }
                        return@Button
                    }

                    scope.launch {
                        isSubmitting = true
                        try {
                            val response = com.example.psychcure.network.NetworkClient.apiService.submitGroupTask(
                                com.example.psychcure.network.SubmitGroupTaskRequest(
                                    task_id = taskId,
                                    student_id = studentId,
                                    submission_text = worksheetAnswers.trim()
                                )
                            )
                            if (response.isSuccessful && response.body()?.status == "success") {
                                onSubmitClick()
                            } else {
                                snackbarHostState.showSnackbar("Failed to submit task")
                            }
                        } catch (e: Exception) {
                            snackbarHostState.showSnackbar("Error: ${e.message}")
                        } finally {
                            isSubmitting = false
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                enabled = !isSubmitting
            ) {
                if (isSubmitting) {
                    CircularProgressIndicator(modifier = Modifier.size(24.dp), color = Color.White, strokeWidth = 2.dp)
                } else {
                    Text("Submit Worksheet", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
