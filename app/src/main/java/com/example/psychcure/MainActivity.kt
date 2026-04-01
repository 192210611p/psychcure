package com.example.psychcure

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Call
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.ui.input.pointer.pointerInput
import androidx.activity.compose.BackHandler
import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import kotlinx.coroutines.launch
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.psychcure.ui.theme.PsychCureTheme
import com.example.psychcure.common.*
import com.example.psychcure.student.auth.*
import com.example.psychcure.student.dashboard.*
import com.example.psychcure.student.wellbeing.*
import com.example.psychcure.student.self_help.*
import com.example.psychcure.student.academic.*
import com.example.psychcure.student.support.*
import com.example.psychcure.counselor.auth.*
import com.example.psychcure.counselor.core.*
import com.example.psychcure.counselor.sessions.*
import com.example.psychcure.counselor.groups.*
import com.example.psychcure.admin.auth.*
import com.example.psychcure.admin.core.*
import com.example.psychcure.admin.management.*


class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            PsychCureApp()
        }
    }
}

@Composable
fun PsychCureApp() {
    val context = androidx.compose.ui.platform.LocalContext.current
    val sharedPrefs = context.getSharedPreferences("PsychCurePrefs", android.content.Context.MODE_PRIVATE)

    var isDarkMode by remember { mutableStateOf(sharedPrefs.getBoolean("isDarkMode", false)) }
    
    PsychCureTheme(darkTheme = isDarkMode) {
        var screenHistory by remember { mutableStateOf(listOf("splash")) }
        val currentScreen = screenHistory.last()
        var slideDirection by remember { mutableStateOf(1) }
    
    fun navigateTo(screen: String) {
        slideDirection = 1
        screenHistory = screenHistory + screen
    }
    
    fun navigateBack() {
        if (screenHistory.size > 1) {
            slideDirection = -1
            screenHistory = screenHistory.dropLast(1)
        }
    }

    fun resetTo(screen: String, direction: Int = 1) {
        slideDirection = direction
        screenHistory = listOf(screen)
    }
    var selectedGroupName by remember { mutableStateOf("") }
    var selectedTaskTitle by remember { mutableStateOf("") }
    var resetEmail by remember { mutableStateOf("") }
    var resetCode by remember { mutableStateOf("") }
    var loggedInStudentId by remember { mutableStateOf(sharedPrefs.getInt("loggedInStudentId", -1)) }
    var loggedInCounselorId by remember { mutableStateOf(sharedPrefs.getInt("loggedInCounselorId", -1)) }
    var loggedInAdminUsername by remember { mutableStateOf(sharedPrefs.getString("loggedInAdminUsername", "Admin") ?: "Admin") }
    var loggedInAdminId by remember { mutableStateOf(sharedPrefs.getInt("loggedInAdminId", -1)) }
    var loggedInAdminProfileUrl by remember { mutableStateOf(sharedPrefs.getString("loggedInAdminProfileUrl", null)) }
    var selectedGroupId by remember { mutableStateOf(-1) }
    var selectedTaskId by remember { mutableStateOf(-1) }
    var joinedGroups by remember { mutableStateOf(listOf("Managing Exam Anxiety")) }
    var pendingGroups by remember { mutableStateOf(listOf("Mindfulness & Meditation")) }
    var bookingSessionId by remember { mutableStateOf(-1) }
    var bookingSessionStatus by remember { mutableStateOf<String?>(null) }
    var joinRequests by remember { mutableStateOf(listOf(
        JoinRequestData("Alex M.", "Computer Science", "3rd Year", "STU-2024-001", "Managing Exam Anxiety", "A"),
        JoinRequestData("Jamie L.", "Engineering", "2nd Year", "STU-2024-042", "Managing Exam Anxiety", "J"),
        JoinRequestData("Sam T.", "Arts", "1st Year", "STU-2024-089", "Mindfulness & Meditation", "S")
    )) }

    var lastBackPressTime by remember { mutableLongStateOf(0L) }

    val studentTools = listOf(
        "daily_checkin", "ai_first_aid", "my_groups", "browse_groups", 
        "self_help_tools", "book_counselor", "academic_stress_tools", 
        "lifestyle_monitor", "profile", "notifications", "emergency_support", 
        "my_sessions", "settings", "edit_profile", "wellbeing_reports", 
        "exam_stress_plan", "time_management", "breathing_exercise", 
        "night_routine", "quick_stretching", "group_details", 
        "journal_submit", "worksheet_submit", "booking_success", "privacy_policy", "change_password",
        "verification_pending"
    )
    
    val counselorTools = listOf(
        "counselor_my_groups", "counselor_join_requests", "counselor_session_requests",
        "counselor_sessions", "counselor_risk_alerts", "counselor_create_group",
        "counselor_profile", "counselor_working_hours", "counselor_session_notes",
        "counselor_new_session", "counselor_group_details", "counselor_task_submissions",
        "counselor_edit_profile", "counselor_add_note_soap", "counselor_add_note_dap",
        "counselor_add_note_free", "counselor_my_groups_success", "notifications", "settings", "change_password"
    )
    
    val adminTools = listOf(
        "admin_pending_approvals", "admin_approved_students", "admin_add_counselor",
        "admin_counselor_list", "admin_profile", "admin_edit_profile", "admin_settings"
    )

    BackHandler(enabled = true) {
        val currentTime = System.currentTimeMillis()
        val current = screenHistory.last()
        
        when {
            current in listOf("student_dashboard", "counselor_dashboard", "admin_dashboard", "role_selection") -> {
                if (currentTime - lastBackPressTime < 2000) {
                    (context as? android.app.Activity)?.finish()
                } else {
                    lastBackPressTime = currentTime
                    Toast.makeText(context, "Press back again to exit", Toast.LENGTH_SHORT).show()
                }
            }
            // Counselor context takes priority for shared tools if counselor is logged in
            current in counselorTools && loggedInCounselorId != -1 -> {
                resetTo("counselor_dashboard", direction = -1)
            }
            current in studentTools && loggedInStudentId != -1 -> {
                resetTo("student_dashboard", direction = -1)
            }
            current in adminTools && loggedInAdminId != -1 -> {
                resetTo("admin_dashboard", direction = -1)
            }
            screenHistory.size > 1 -> {
                navigateBack()
            }
            else -> {
                (context as? android.app.Activity)?.finish()
            }
        }
    }

    Surface(
        modifier = Modifier.fillMaxSize().imePadding(),
        color = MaterialTheme.colorScheme.background
    ) {
        Box(
            modifier = Modifier.fillMaxSize()
        ) {
            AnimatedContent(
                targetState = currentScreen,
                transitionSpec = {
                    slideInHorizontally { it * slideDirection } + fadeIn() togetherWith
                    slideOutHorizontally { -it * slideDirection } + fadeOut()
                }
            ) { screen ->
                when (screen) {
                "splash" -> {
                    SplashScreen(onTimeout = { 
                        if (loggedInStudentId != -1) {
                            resetTo("student_dashboard")
                        } else if (loggedInCounselorId != -1) {
                            resetTo("counselor_dashboard")
                        } else if (loggedInAdminId != -1) {
                            resetTo("admin_dashboard")
                        } else {
                            resetTo("role_selection")
                        }
                    })
                }
                "role_selection" -> {
                    LoginRoleScreen(
                        onStudentClick = { navigateTo("student_login") },
                        onCounselorClick = { navigateTo("counselor_login") },
                        onAdminClick = { navigateTo("admin_login") }
                    )
                }
                "admin_login" -> {
                    AdminLoginScreen(
                        onBackClick = { navigateBack() },
                        onLoginClick = { id, username, profileUrl -> 
                            loggedInAdminId = id
                            loggedInAdminUsername = username ?: "Admin"
                            loggedInAdminProfileUrl = profileUrl
                            sharedPrefs.edit().apply {
                                putInt("loggedInAdminId", id)
                                putString("loggedInAdminUsername", username ?: "Admin")
                                putString("loggedInAdminProfileUrl", profileUrl)
                            }.apply()
                            resetTo("admin_dashboard") 
                        }
                    )
                }
                "admin_dashboard" -> {
                    AdminDashboardScreen(
                        adminProfileUrl = loggedInAdminProfileUrl,
                        adminUsername = loggedInAdminUsername,
                        onPendingApprovalsClick = { navigateTo("admin_pending_approvals") },
                        onApprovedStudentsClick = { navigateTo("admin_approved_students") },
                        onAddCounselorClick = { navigateTo("admin_add_counselor") },
                        onCounselorListClick = { navigateTo("admin_counselor_list") },
                        onProfileClick = { navigateTo("admin_profile") },
                        onLogoutClick = { navigateTo("logout") }
                    )
                }
                "admin_pending_approvals" -> {
                    AdminPendingApprovalsScreen(
                        onBackClick = { navigateBack() }
                    )
                }
                "admin_approved_students" -> {
                    AdminApprovedStudentsScreen(
                        onBackClick = { navigateBack() }
                    )
                }
                "admin_add_counselor" -> {
                    AdminAddCounselorScreen(
                        onBackClick = { navigateBack() },
                        onCreateSuccess = { navigateTo("admin_counselor_list") }
                    )
                }
                "admin_counselor_list" -> {
                    AdminCounselorListScreen(
                        onBackClick = { navigateBack() }
                    )
                }
                "admin_profile" -> {
                    AdminProfileScreen(
                        adminProfileUrl = loggedInAdminProfileUrl,
                        adminUsername = loggedInAdminUsername,
                        onBackClick = { resetTo("admin_dashboard", direction = -1) },
                        onEditProfileClick = { navigateTo("admin_edit_profile") },
                        onSettingsClick = { navigateTo("admin_settings") },
                        onLogoutClick = { navigateTo("logout") }
                    )
                }
                "admin_edit_profile" -> {
                    EditProfileScreen(
                        adminId = loggedInAdminId,
                        adminProfileUrl = loggedInAdminProfileUrl,
                        onBackClick = { navigateBack() },
                        onUpdateSuccess = { newUrl -> loggedInAdminProfileUrl = newUrl },
                        isAdmin = true
                    )
                }
                "admin_settings" -> {
                    AdminSettingsScreen(
                        onBackClick = { navigateBack() }
                    )
                }
                "student_login" -> {
                    StudentLoginScreen(
                        onBackClick = { navigateBack() },
                        onLoginClick = { id -> 
                            loggedInStudentId = id
                            sharedPrefs.edit().putInt("loggedInStudentId", id).apply()
                            resetTo("student_dashboard") 
                        },
                        onRegisterClick = { navigateTo("student_registration") },
                        onForgotPasswordClick = { navigateTo("forgot_password") }
                    )
                }
                "forgot_password" -> {
                    ForgotPasswordScreen(
                        onBackClick = { navigateBack() },
                        onResetPasswordClick = { email -> 
                            resetEmail = email
                            navigateTo("verification_code") 
                        }
                    )
                }
                "verification_code" -> {
                    VerificationCodeScreen(
                        email = resetEmail,
                        onBackClick = { navigateBack() },
                        onVerifyClick = { code -> 
                            resetCode = code
                            navigateTo("create_new_password") 
                        }
                    )
                }
                "create_new_password" -> {
                    CreateNewPasswordScreen(
                        email = resetEmail,
                        code = resetCode,
                        onBackClick = { navigateBack() },
                        onSavePasswordClick = { resetTo("role_selection") }
                    )
                }
                "counselor_login" -> {
                    CounselorLoginScreen(
                        onBackClick = { navigateBack() },
                        onLoginClick = { id ->
                            loggedInCounselorId = id
                            sharedPrefs.edit().putInt("loggedInCounselorId", id).apply()
                            resetTo("counselor_dashboard") 
                        },
                        onForgotPasswordClick = { navigateTo("forgot_password") },
                        onBackToHomeClick = { resetTo("role_selection", direction = -1) }
                    )
                }
                "counselor_dashboard" -> {
                    CounselorDashboardScreen(
                        counselorId = loggedInCounselorId,
                        onMyGroupsClick = { navigateTo("counselor_my_groups") },
                        onJoinRequestsClick = { navigateTo("counselor_join_requests") },
                        onSessionRequestsClick = { navigateTo("counselor_session_requests") },
                        onSessionsClick = { navigateTo("counselor_sessions") },
                        onRiskAlertsClick = { navigateTo("counselor_risk_alerts") },
                        onCreateGroupClick = { navigateTo("counselor_create_group") },
                        onNotificationsClick = { navigateTo("notifications") },
                        onProfileClick = { navigateTo("counselor_profile") }
                    )
                }
                "counselor_profile" -> {
                    CounselorProfileScreen(
                        counselorId = loggedInCounselorId,
                        onBackClick = { resetTo("counselor_dashboard", direction = -1) },
                        onEditProfileClick = { navigateTo("counselor_edit_profile") },
                        onSessionHistoryClick = { navigateTo("counselor_sessions") },
                        onSessionNotesClick = { navigateTo("counselor_session_notes") },
                        onWorkingHoursClick = { navigateTo("counselor_working_hours") },
                        onSettingsClick = { navigateTo("settings") },
                        onLogoutClick = { navigateTo("logout") }
                    )
                }
                "counselor_edit_profile" -> {
                    EditProfileScreen(
                        counselorId = loggedInCounselorId,
                        onBackClick = { navigateBack() },
                        isCounselor = true
                    )
                }
                "counselor_working_hours" -> {
                    CounselorWorkingHoursScreen(
                        counselorId = loggedInCounselorId,
                        onBackClick = { navigateBack() }
                    )
                }
                "logout" -> {
                    LogoutScreen(
                        onReturnHomeClick = { 
                            loggedInStudentId = -1
                            loggedInCounselorId = -1
                            loggedInAdminId = -1
                            sharedPrefs.edit().clear().apply()
                            resetTo("role_selection") 
                        }
                    )
                }
                "counselor_add_note_soap" -> {
                    CounselorAddNoteScreen(
                        sessionId = selectedGroupId,
                        counselorId = loggedInCounselorId,
                        initialFormat = "soap",
                        onBackClick = { navigateBack() },
                        onSaveSuccess = { navigateBack() },
                        onFormatClick = { format ->
                            when(format) {
                                "soap" -> navigateTo("counselor_add_note_soap")
                                "dap" -> navigateTo("counselor_add_note_dap")
                                "free" -> navigateTo("counselor_add_note_free")
                            }
                        }
                    )
                }
                "counselor_add_note_dap" -> {
                    CounselorAddNoteScreen(
                        sessionId = selectedGroupId,
                        counselorId = loggedInCounselorId,
                        initialFormat = "dap",
                        onBackClick = { navigateBack() },
                        onSaveSuccess = { navigateBack() },
                        onFormatClick = { format ->
                            when(format) {
                                "soap" -> navigateTo("counselor_add_note_soap")
                                "dap" -> navigateTo("counselor_add_note_dap")
                                "free" -> navigateTo("counselor_add_note_free")
                            }
                        }
                    )
                }
                "counselor_add_note_free" -> {
                    CounselorAddNoteScreen(
                        sessionId = selectedGroupId,
                        counselorId = loggedInCounselorId,
                        initialFormat = "free",
                        onBackClick = { navigateBack() },
                        onSaveSuccess = { navigateBack() },
                        onFormatClick = { format ->
                            when(format) {
                                "soap" -> navigateTo("counselor_add_note_soap")
                                "dap" -> navigateTo("counselor_add_note_dap")
                                "free" -> navigateTo("counselor_add_note_free")
                            }
                        }
                    )
                }
                "counselor_session_requests" -> {
                    CounselorSessionRequestsScreen(
                        counselorId = loggedInCounselorId,
                        onBackClick = { navigateBack() }
                    )
                }
                "counselor_join_requests" -> {
                    CounselorJoinRequestsScreen(
                        counselorId = loggedInCounselorId,
                        onBackClick = { navigateBack() }
                    )
                }
                "counselor_risk_alerts" -> {
                    CounselorRiskAlertsScreen(
                        counselorId = loggedInCounselorId,
                        onBackClick = { navigateBack() },
                        onUrgentSessionClick = { navigateBack() }
                    )
                }
                "counselor_sessions" -> {
                    CounselorSessionsScreen(
                        counselorId = loggedInCounselorId,
                        onBackClick = { navigateBack() },
                        onRescheduleClick = { navigateTo("counselor_new_session") },
                        onNewSessionClick = { navigateTo("counselor_new_session") },
                        onViewDetailsClick = { name, sessionId -> 
                            selectedGroupName = name // Reusing for student name
                            selectedGroupId = sessionId // Reusing for session id
                            navigateTo("counselor_session_notes") 
                        }
                    )
                }
                "counselor_session_notes" -> {
                    CounselorSessionNotesScreen(
                        counselorId = loggedInCounselorId,
                        onBackClick = { navigateBack() },
                        onAddNoteClick = { navigateTo("counselor_add_note_soap") },
                        onEditNoteClick = { name, id -> /* Handle edit */ }
                    )
                }
                "counselor_new_session" -> {
                    CounselorNewSessionScreen(
                        counselorId = loggedInCounselorId,
                        onBackClick = { navigateBack() },
                        onBookClick = { navigateBack() }
                    )
                }
                "counselor_create_group" -> {
                    CounselorCreateGroupScreen(
                        counselorId = loggedInCounselorId,
                        onBackClick = { navigateBack() },
                        onCreateSuccess = { navigateTo("counselor_my_groups_success") }
                    )
                }
                "counselor_my_groups_success" -> {
                    CounselorGroupsScreen(
                        counselorId = loggedInCounselorId,
                        showSuccessMessage = true,
                        onBackClick = { navigateBack() },
                        onViewGroupClick = { name, id ->
                            selectedGroupName = name
                            selectedGroupId = id
                            navigateTo("counselor_group_details") 
                        },
                        onCreateGroupClick = { navigateTo("counselor_create_group") }
                    )
                }
                "counselor_my_groups" -> {
                    CounselorGroupsScreen(
                        counselorId = loggedInCounselorId,
                        onBackClick = { navigateBack() },
                        onViewGroupClick = { name, id ->
                            selectedGroupName = name
                            selectedGroupId = id
                            navigateTo("counselor_group_details") 
                    },
                        onCreateGroupClick = { navigateTo("counselor_create_group") }
                    )
                }
                "counselor_group_details" -> {
                    GroupDetailsScreen(
                        groupId = selectedGroupId,
                        groupName = selectedGroupName,
                        studentId = loggedInCounselorId,
                        isCounselor = true,
                        onBackClick = { navigateBack() },
                        onTaskClick = { taskType, taskId ->
                            // For counselor, clicking a task shows submissions
                            // We need the title too, so we might need to update the callback
                            selectedTaskId = taskId
                            navigateTo("counselor_task_submissions")
                        }
                    )
                }
                "counselor_task_submissions" -> {
                    TaskSubmissionsScreen(
                        taskId = selectedTaskId,
                        taskTitle = selectedTaskTitle,
                        onBackClick = { navigateBack() }
                    )
                }
                "student_dashboard" -> {
                    StudentDashboardScreen(
                        studentId = loggedInStudentId,
                        onDailyCheckInClick = { navigateTo("daily_checkin") },
                        onAIFirstAidClick = { navigateTo("ai_first_aid") },
                        onMyGroupsClick = { navigateTo("my_groups") },
                        onBrowseGroupsClick = { navigateTo("browse_groups") },
                        onWellnessClick = { navigateTo("self_help_tools") },
                        onBookCounselorClick = { navigateTo("book_counselor") },
                        onAcademicStressClick = { navigateTo("academic_stress_tools") },
                        onLifestyleMonitorClick = { navigateTo("lifestyle_monitor") },
                        onProfileClick = { navigateTo("profile") },
                        onNotificationsClick = { navigateTo("notifications") },
                        onEmergencyClick = { navigateTo("emergency_support") },
                        onMySessionsClick = { navigateTo("my_sessions") }
                    )
                }
                "my_sessions" -> {
                    StudentSessionsScreen(
                        studentId = loggedInStudentId,
                        onBackClick = { navigateBack() },
                        onSessionClick = { sessionId, status ->
                            bookingSessionId = sessionId
                            bookingSessionStatus = status
                            navigateTo("booking_success")
                        }
                    )
                }
                "self_help_tools" -> {
                    SelfHelpToolsScreen(
                        onBackClick = { navigateBack() },
                        onBreathingExerciseClick = { navigateTo("breathing_exercise") },
                        onNightRoutineClick = { navigateTo("night_routine") },
                        onQuickStretchingClick = { navigateTo("quick_stretching") }
                    )
                }
                "academic_stress_tools" -> {
                    AcademicStressToolsScreen(
                        onBackClick = { navigateBack() },
                        onExamStressClick = { navigateTo("exam_stress_plan") },
                        onTimeManagementClick = { navigateTo("time_management") }
                    )
                }
                "exam_stress_plan" -> {
                    ExamStressPlanScreen(
                        studentId = loggedInStudentId,
                        onBackClick = { navigateBack() }
                    )
                }
                "time_management" -> {
                    TimeManagementScreen(
                        studentId = loggedInStudentId,
                        onBackClick = { navigateBack() }
                    )
                }
                "breathing_exercise" -> {
                    BreathingExerciseScreen(
                        onBackClick = { navigateBack() }
                    )
                }
                "night_routine" -> {
                    NightRoutineScreen(
                        onBackClick = { navigateBack() }
                    )
                }
                "lifestyle_monitor" -> {
                    LifestyleMonitorScreen(
                        studentId = loggedInStudentId,
                        onBackClick = { navigateBack() }
                    )
                }
                "profile" -> {
                    ProfileScreen(
                        studentId = loggedInStudentId,
                        onBackClick = { resetTo("student_dashboard", direction = -1) },
                        onEditProfileClick = { navigateTo("edit_profile") },
                        onWellbeingReportsClick = { navigateTo("wellbeing_reports") },
                        onSettingsClick = { navigateTo("settings") },
                        onLogoutClick = { navigateTo("logout") }
                    )
                }
                "edit_profile" -> {
                    EditProfileScreen(
                        studentId = loggedInStudentId,
                        onBackClick = { navigateBack() }
                    )
                }
                "wellbeing_reports" -> {
                    WellbeingReportsScreen(
                        studentId = loggedInStudentId,
                        onBackClick = { navigateBack() }
                    )
                }
                "settings" -> {
                    val settingsScope = rememberCoroutineScope()
                    SettingsScreen(
                        onBackClick = { navigateBack() },
                        onLogoutClick = { 
                            loggedInStudentId = -1
                            loggedInCounselorId = -1
                            loggedInAdminId = -1
                            sharedPrefs.edit().clear().apply()
                            resetTo("role_selection") 
                        },
                        onPrivacyPolicyClick = { navigateTo("privacy_policy") },
                        onChangePasswordClick = { navigateTo("change_password") },
                        onDeleteAccountClick = {
                            settingsScope.launch {
                                try {
                                    if (loggedInStudentId != -1) {
                                        com.example.psychcure.network.NetworkClient.apiService.deleteStudentAccount(
                                            com.example.psychcure.network.DeleteAccountRequest(loggedInStudentId)
                                        )
                                    } else if (loggedInCounselorId != -1) {
                                        com.example.psychcure.network.NetworkClient.apiService.deleteCounselorAccount(
                                            com.example.psychcure.network.DeleteAccountRequest(loggedInCounselorId)
                                        )
                                    }
                                } catch (e: Exception) {}
                                loggedInStudentId = -1
                                loggedInCounselorId = -1
                                loggedInAdminId = -1
                                sharedPrefs.edit().clear().apply()
                                resetTo("role_selection")
                            }
                        },
                        isDarkMode = isDarkMode,
                        onDarkModeToggle = { 
                            isDarkMode = it 
                            sharedPrefs.edit().putBoolean("isDarkMode", it).apply()
                        }
                    )
                }
                "change_password" -> {
                    ChangePasswordScreen(
                        userType = if (loggedInStudentId != -1) "student" else "counselor",
                        userId = if (loggedInStudentId != -1) loggedInStudentId else loggedInCounselorId,
                        onBackClick = { navigateBack() },
                        onChangePasswordSuccess = { navigateBack() }
                    )
                }
                "privacy_policy" -> {
                    PrivacyPolicyScreen(
                        onBackClick = { navigateBack() }
                    )
                }
                "book_counselor" -> {
                    BookCounselorScreen(
                        studentId = loggedInStudentId,
                        onBackClick = { navigateBack() },
                        onConfirmBookingClick = { sessionId ->
                            bookingSessionId = sessionId
                            bookingSessionStatus = "pending"
                            navigateTo("booking_success")
                        }
                    )
                }
                "booking_success" -> {
                    BookingSuccessScreen(
                        sessionId = bookingSessionId,
                        initialStatus = bookingSessionStatus,
                        onBackToDashboardClick = { resetTo("student_dashboard") }
                    )
                }
                "quick_stretching" -> {
                    QuickStretchingScreen(
                        onBackClick = { navigateBack() }
                    )
                }
                "browse_groups" -> {
                    BrowseGroupsScreen(
                        studentId = loggedInStudentId,
                        onBackClick = { navigateBack() },
                        onJoinGroupSuccess = { navigateTo("my_groups") }
                    )
                }
                "my_groups" -> {
                    MyGroupsScreen(
                        studentId = loggedInStudentId,
                        onBackClick = { navigateBack() },
                        onEnterGroupClick = { id, name ->
                            selectedGroupName = name
                            selectedGroupId = id
                            navigateTo("group_details") 
                        }
                    )
                }
                "group_details" -> {
                    GroupDetailsScreen(
                        groupId = selectedGroupId,
                        groupName = selectedGroupName,
                        studentId = loggedInStudentId,
                        onBackClick = { navigateBack() },
                        onTaskClick = { taskType, taskId ->
                            selectedTaskId = taskId
                            if (taskType == "Journal") {
                                navigateTo("journal_submit")
                            } else if (taskType == "Worksheet") {
                                navigateTo("worksheet_submit")
                            }
                        }
                    )
                }
                "journal_submit" -> {
                    com.example.psychcure.student.support.JournalSubmitScreen(
                        taskId = selectedTaskId,
                        studentId = loggedInStudentId,
                        onBackClick = { navigateBack() },
                        onSubmitClick = { navigateBack() }
                    )
                }
                "worksheet_submit" -> {
                    com.example.psychcure.student.support.WorksheetSubmitScreen(
                        taskId = selectedTaskId,
                        studentId = loggedInStudentId,
                        onBackClick = { navigateBack() },
                        onSubmitClick = { navigateBack() }
                    )
                }
                "ai_first_aid" -> {
                    AIFirstAidScreen(
                        onBackClick = { resetTo("student_dashboard", direction = -1) },
                        onBookCounselorClick = { navigateTo("book_counselor") }
                    )
                }
                "daily_checkin" -> {
                    DailyCheckInScreen(
                        studentId = loggedInStudentId,
                        onBackClick = { navigateBack() },
                        onSaveClick = { navigateBack() }
                    )
                }
                "student_registration" -> {
                    StudentRegistrationScreen(
                        onBackClick = { navigateBack() },
                        onRegisterSuccess = { navigateTo("verification_pending") }
                    )
                }
                "verification_pending" -> {
                    VerificationPendingScreen(
                        onLogoutClick = { 
                            loggedInStudentId = -1
                            loggedInCounselorId = -1
                            loggedInAdminId = -1
                            sharedPrefs.edit().clear().apply()
                            navigateTo("role_selection") 
                        },
                        onSkipToApproved = { resetTo("student_dashboard") }
                    )
                }
                "emergency_support" -> {
                    EmergencySupportScreen(
                        onBackClick = { navigateBack() },
                        onUrgentSessionClick = { navigateTo("book_counselor") }
                    )
                }
                "notifications" -> {
                    val userId = if (loggedInCounselorId > 0) loggedInCounselorId else loggedInStudentId
                    val userType = if (loggedInCounselorId > 0) "counselor" else "student"
                    NotificationsScreen(
                        userId = userId,
                        userType = userType,
                        onBackClick = { navigateBack() }
                    )
                }
                }
            }
        }
    }
}
}


@Composable
fun Greeting(name: String, modifier: Modifier = Modifier) {
    Text(
        text = "Hello $name!",
        modifier = modifier
    )
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    PsychCureTheme {
        Greeting("Android")
    }
}