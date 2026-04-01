package com.example.psychcure.student.support

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.psychcure.network.AIFirstAidRequest
import com.example.psychcure.network.NetworkClient
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AIFirstAidScreen(
    onBackClick: () -> Unit = {},
    onBookCounselorClick: () -> Unit = {}
) {
    val textDark = MaterialTheme.colorScheme.onBackground
    val primaryBlue = MaterialTheme.colorScheme.primary
    val accentLavender = MaterialTheme.colorScheme.tertiary
    val screenBg = MaterialTheme.colorScheme.background
    val inputBg = MaterialTheme.colorScheme.surface

    var messageText by remember { mutableStateOf("") }
    val focusManager = LocalFocusManager.current
    val coroutineScope = rememberCoroutineScope()
    val listState = rememberLazyListState()

    val messages = remember {
        mutableStateListOf(
            ChatMessage("Hi! I'm your PsychCure Virtual Assistant. How can I help you navigate the app or support your wellbeing today?", isFromAI = true)
        )
    }

    var isTyping by remember { mutableStateOf(false) }

    fun sendMessage(text: String) {
        if (text.isNotBlank()) {
            messages.add(ChatMessage(text, isFromAI = false))
            messageText = ""
            focusManager.clearFocus()
            
            coroutineScope.launch {
                delay(100)
                listState.animateScrollToItem(messages.size - 1)
                
                isTyping = true
                try {
                    val response = NetworkClient.apiService.aiFirstAid(AIFirstAidRequest(text))
                    if (response.isSuccessful && response.body()?.status == "success") {
                        delay(1000) // Simulate AI thinking
                        messages.add(ChatMessage(response.body()?.response ?: "I'm having trouble connecting right now.", isFromAI = true))
                    } else {
                        messages.add(ChatMessage("I'm sorry, I couldn't process that. Please try again later.", isFromAI = true))
                    }
                } catch (e: Exception) {
                    messages.add(ChatMessage("Connection error. Please check your internet.", isFromAI = true))
                } finally {
                    isTyping = false
                    delay(100)
                    listState.animateScrollToItem(messages.size - 1)
                }
            }
        }
    }

    Scaffold(
        topBar = {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        brush = Brush.horizontalGradient(
                            colors = listOf(
                                com.example.psychcure.ui.theme.PsychCurePrimary,
                                com.example.psychcure.ui.theme.PsychCureSecondary
                            )
                        )
                    )
            ) {
                TopAppBar(
                    title = {
                        Text(
                            "AI Assistant",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    },
                    navigationIcon = {
                        IconButton(onClick = onBackClick) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Back",
                                tint = Color.White
                            )
                        }
                    },
                    actions = {
                        Button(
                            onClick = onBookCounselorClick,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color.White.copy(alpha = 0.2f),
                                contentColor = Color.White
                            ),
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                            modifier = Modifier.padding(end = 16.dp).height(36.dp),
                            border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.3f))
                        ) {
                            Icon(
                                imageVector = Icons.Default.CalendarToday,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Book Counselor", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent),
                    modifier = Modifier.statusBarsPadding()
                )
            }
        },
        bottomBar = {
            Column {
                if (isTyping) {
                    Text(
                        "AI is typing...",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.7f),
                        modifier = Modifier.padding(start = 24.dp, bottom = 4.dp)
                    )
                }
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    modifier = Modifier.padding(bottom = 24.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TextField(
                            value = messageText,
                            onValueChange = { messageText = it },
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp),
                            placeholder = { Text("Ask about booking, stress, groups...", color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)) },
                            colors = TextFieldDefaults.colors(
                                focusedTextColor = textDark,
                                unfocusedTextColor = textDark,
                                focusedContainerColor = inputBg,
                                unfocusedContainerColor = inputBg,
                                disabledContainerColor = inputBg,
                                focusedIndicatorColor = Color.Transparent,
                                unfocusedIndicatorColor = Color.Transparent,
                                cursorColor = primaryBlue
                            ),
                            shape = RoundedCornerShape(24.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        IconButton(
                            onClick = { sendMessage(messageText) },
                            modifier = Modifier
                                .size(48.dp)
                                .background(primaryBlue, CircleShape),
                            enabled = !isTyping
                        ) {
                            Icon(
                                imageVector = Icons.Default.Send,
                                contentDescription = "Send",
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }
        },
        containerColor = screenBg
    ) { paddingValues ->
        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 20.dp),
            contentPadding = PaddingValues(vertical = 20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            items(messages) { message ->
                ChatBubble(message, accentLavender, textDark, primaryBlue)
            }

            item {
                Spacer(modifier = Modifier.height(16.dp))
                Text("Suggested Questions", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = bodyGray())
                Spacer(modifier = Modifier.height(8.dp))
                FlowRow(
                    mainAxisSpacing = 8.dp,
                    crossAxisSpacing = 8.dp
                ) {
                    QuickResponseChip(text = "How to book a counselor?") { sendMessage("How to book a counselor?") }
                    QuickResponseChip(text = "Track lifestyle history") { sendMessage("Track lifestyle history") }
                    QuickResponseChip(text = "Feeling anxious") { sendMessage("I'm feeling anxious") }
                    QuickResponseChip(text = "Join support groups") { sendMessage("How to join support groups?") }
                }
            }
        }
    }
}

@Composable
fun bodyGray() = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)

data class ChatMessage(val text: String, val isFromAI: Boolean)

@Composable
fun ChatBubble(message: ChatMessage, accentLavender: Color, textDark: Color, primaryBlue: Color) {
    val isAI = message.isFromAI
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (isAI) Arrangement.Start else Arrangement.End
    ) {
        Surface(
            color = if (isAI) accentLavender.copy(alpha = 0.15f) else primaryBlue.copy(alpha = 0.1f),
            shape = RoundedCornerShape(
                topStart = if (isAI) 4.dp else 20.dp,
                topEnd = if (isAI) 20.dp else 4.dp,
                bottomEnd = 20.dp,
                bottomStart = 20.dp
            ),
            modifier = Modifier.fillMaxWidth(if (message.text.length < 20) 0.5f else 0.85f),
            border = if (!isAI) androidx.compose.foundation.BorderStroke(1.dp, primaryBlue.copy(alpha = 0.1f)) else null
        ) {
            Text(
                text = message.text,
                fontSize = 15.sp,
                color = textDark,
                modifier = Modifier.padding(16.dp)
            )
        }
    }
}

@Composable
fun QuickResponseChip(text: String, onClick: () -> Unit) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(12.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)),
        modifier = Modifier.clickable { onClick() }
    ) {
        Text(
            text = text,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
            fontSize = 13.sp,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
fun FlowRow(
    mainAxisSpacing: androidx.compose.ui.unit.Dp,
    crossAxisSpacing: androidx.compose.ui.unit.Dp,
    content: @Composable () -> Unit
) {
    androidx.compose.ui.layout.Layout(content = content) { measurables, constraints ->
        val placeables = measurables.map { it.measure(constraints) }
        var rowWidth = 0
        var rowHeight = 0
        var totalHeight = 0
        val rows = mutableListOf<List<androidx.compose.ui.layout.Placeable>>()
        var currentRow = mutableListOf<androidx.compose.ui.layout.Placeable>()

        placeables.forEach { placeable ->
            if (rowWidth + placeable.width + mainAxisSpacing.roundToPx() > constraints.maxWidth) {
                rows.add(currentRow)
                totalHeight += rowHeight + crossAxisSpacing.roundToPx()
                currentRow = mutableListOf()
                rowWidth = 0
                rowHeight = 0
            }
            currentRow.add(placeable)
            rowWidth += placeable.width + mainAxisSpacing.roundToPx()
            rowHeight = maxOf(rowHeight, placeable.height)
        }
        rows.add(currentRow)
        totalHeight += rowHeight

        layout(constraints.maxWidth, totalHeight) {
            var y = 0
            rows.forEach { row ->
                var x = 0
                var maxHeight = 0
                row.forEach { placeable ->
                    placeable.place(x, y)
                    x += placeable.width + mainAxisSpacing.roundToPx()
                    maxHeight = maxOf(maxHeight, placeable.height)
                }
                y += maxHeight + crossAxisSpacing.roundToPx()
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun AIFirstAidScreenPreview() {
    AIFirstAidScreen()
}
