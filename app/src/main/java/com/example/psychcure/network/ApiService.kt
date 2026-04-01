package com.example.psychcure.network

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

interface ApiService {

    // ========== STUDENT ENDPOINTS ==========

    @POST("student/register")
    suspend fun registerStudent(@Body request: RegisterRequest): Response<GenericResponse>

    @POST("student/login")
    suspend fun loginStudent(@Body request: LoginRequest): Response<LoginResponse>

    @POST("student/send_reset_code")
    suspend fun sendResetCode(@Body request: EmailRequest): Response<GenericResponse>

    @POST("student/reset_password")
    suspend fun resetPassword(@Body request: ResetPasswordRequest): Response<GenericResponse>

    @POST("student/checkin")
    suspend fun studentCheckin(@Body request: CheckinRequest): Response<GenericResponse>

    @GET("student/checkins")
    suspend fun getStudentCheckins(@Query("student_id") studentId: Int): Response<CheckinsResponse>

    @GET("student/profile")
    suspend fun getStudentProfile(@Query("student_id") studentId: Int): Response<StudentProfileResponse>

    @POST("student/update_profile")
    suspend fun updateStudentProfile(@Body request: UpdateStudentProfileRequest): Response<GenericResponse>

    @GET("student/wellbeing_reports")
    suspend fun getWellbeingReports(@Query("student_id") studentId: Int): Response<WellbeingReportsResponse>

    @POST("student/ai_insight")
    suspend fun getAIInsight(@Body request: AIInsightRequest): Response<AIInsightResponse>

    @GET("student/available_counselors")
    suspend fun getAvailableCounselors(): Response<AvailableCounselorsResponse>

    @POST("student/book_counselor")
    suspend fun bookCounselor(@Body request: BookCounselorRequest): Response<BookingResponse>

    @GET("student/sessions")
    suspend fun getStudentSessions(@Query("student_id") studentId: Int): Response<StudentSessionsResponse>

    @POST("student/submit_lifestyle")
    suspend fun submitLifestyle(@Body request: LifestyleRequest): Response<GenericResponse>

    @POST("student/save_lifestyle_data")
    suspend fun saveLifestyleData(@Body request: LifestyleLogRequest): Response<LifestyleFeedbackResponse>

    // ========== ADMIN ENDPOINTS ==========

    @POST("admin/login")
    suspend fun loginAdmin(@Body request: AdminLoginRequest): Response<AdminLoginResponse>

    @GET("admin/pending_students")
    suspend fun getPendingStudents(): Response<PendingStudentsResponse>

    @GET("admin/approved_students")
    suspend fun getApprovedStudents(): Response<PendingStudentsResponse>

    @POST("admin/approve_student")
    suspend fun approveStudent(@Body request: ApproveStudentRequest): Response<GenericResponse>

    @POST("admin/toggle_student_status")
    suspend fun toggleStudentStatus(@Body request: ToggleStudentStatusRequest): Response<GenericResponse>

    @GET("admin/counselors")
    suspend fun getCounselors(): Response<CounselorListResponse>

    @POST("admin/add_counselor")
    suspend fun addCounselor(@Body request: AddCounselorRequest): Response<GenericResponse>

    @POST("admin/toggle_counselor_status")
    suspend fun toggleCounselorStatus(@Body request: ToggleCounselorStatusRequest): Response<GenericResponse>

    @POST("admin/reset_counselor_password")
    suspend fun resetCounselorPassword(@Body request: ResetCounselorPasswordRequest): Response<GenericResponse>

    @GET("admin/dashboard_stats")
    suspend fun getAdminDashboardStats(): Response<AdminStatsResponse>

    @POST("admin/update_profile")
    suspend fun updateAdminProfile(@Body request: UpdateAdminProfileRequest): Response<UpdateAdminProfileResponse>

    // ========== COUNSELOR ENDPOINTS ==========

    @POST("counselor/login")
    suspend fun loginCounselor(@Body request: CounselorLoginRequest): Response<CounselorLoginResponse>

    @GET("counselor/sessions")
    suspend fun getSessions(@Query("counselor_id") counselorId: Int): Response<SessionsResponse>

    @POST("counselor/book_session")
    suspend fun bookSession(@Body request: BookSessionRequest): Response<GenericResponse>

    @POST("counselor/update_session_status")
    suspend fun updateSessionStatus(@Body request: UpdateSessionStatusRequest): Response<GenericResponse>

    @GET("counselor/groups")
    suspend fun getCounselorGroups(@Query("counselor_id") counselorId: Int): Response<GroupsResponse>

    @POST("counselor/create_group")
    suspend fun createGroup(@Body request: CreateGroupRequest): Response<GenericResponse>

    @GET("counselor/join_requests")
    suspend fun getJoinRequests(@Query("counselor_id") counselorId: Int): Response<JoinRequestsResponse>

    @POST("counselor/handle_join_request")
    suspend fun handleJoinRequest(@Body request: HandleJoinRequestBody): Response<GenericResponse>

    @POST("counselor/add_note")
    suspend fun addSessionNote(@Body request: AddNoteRequest): Response<GenericResponse>

    @GET("counselor/notes")
    suspend fun getNotesForSession(@Query("session_id") sessionId: Int): Response<NotesResponse>

    @GET("counselor/session_requests/{counselor_id}")
    suspend fun getSessionRequests(@Path("counselor_id") counselorId: Int): Response<SessionRequestsResponse>

    @PUT("counselor/update_session_status/{session_id}")
    suspend fun updateSessionStatusPut(
        @Path("session_id") sessionId: Int,
        @Body request: UpdateSessionStatusRequest
    ): Response<GenericResponse>

    @GET("counselor/risk_alerts")
    suspend fun getRiskAlerts(@Query("counselor_id") counselorId: Int): Response<RiskAlertsResponse>

    @GET("counselor/profile")
    suspend fun getCounselorProfile(@Query("counselor_id") counselorId: Int): Response<CounselorProfileResponse>

    @POST("counselor/update_profile")
    suspend fun updateCounselorProfile(@Body request: UpdateCounselorProfileRequest): Response<GenericResponse>

    @GET("counselor/dashboard_stats")
    suspend fun getCounselorDashboardStats(@Query("counselor_id") counselorId: Int): Response<CounselorStatsResponse>

    // ========== GROUPS ENDPOINTS ==========

    @GET("groups/browse")
    suspend fun browseGroups(
        @Query("tag") tag: String = "",
        @Query("search") search: String = ""
    ): Response<BrowseGroupsResponse>

    @POST("groups/request_join")
    suspend fun requestJoinGroup(@Body request: JoinGroupRequest): Response<GenericResponse>

    @GET("groups/my_groups")
    suspend fun getMyGroups(@Query("student_id") studentId: Int): Response<MyGroupsResponse>

    @GET("groups/details")
    suspend fun getGroupDetails(@Query("group_id") groupId: Int): Response<GroupDetailsResponse>

    @POST("groups/leave")
    suspend fun leaveGroup(@Body request: JoinGroupRequest): Response<GenericResponse>

    @POST("counselor/create_group_task")
    suspend fun createGroupTask(@Body request: CreateGroupTaskRequest): Response<GenericResponse>

    @GET("student/group_tasks")
    suspend fun getGroupTasks(
        @Query("group_id") groupId: Int,
        @Query("student_id") studentId: Int
    ): Response<GroupTasksResponse>

    @POST("student/submit_group_task")
    suspend fun submitGroupTask(@Body request: SubmitGroupTaskRequest): Response<GenericResponse>

    @POST("counselor/create_group_announcement")
    suspend fun createGroupAnnouncement(@Body request: CreateGroupAnnouncementRequest): Response<GenericResponse>

    @GET("student/group_announcements")
    suspend fun getGroupAnnouncements(@Query("group_id") groupId: Int): Response<GroupAnnouncementsResponse>

    @GET("groups/posts")
    suspend fun getGroupPosts(
        @Query("group_id") groupId: Int,
        @Query("user_id") userId: Int,
        @Query("user_type") userType: String
    ): Response<GroupPostsResponse>

    @POST("groups/create_post")
    suspend fun createGroupPost(@Body request: CreateGroupPostRequest): Response<GenericResponse>

    @POST("groups/like_post")
    suspend fun likeGroupPost(@Body request: LikePostRequest): Response<LikePostResponse>

    @POST("groups/comment_post")
    suspend fun commentGroupPost(@Body request: CommentPostRequest): Response<GenericResponse>

    @GET("counselor/task_submissions/{task_id}")
    suspend fun getTaskSubmissions(@Path("task_id") taskId: Int): Response<TaskSubmissionsResponse>

    // ========== NOTIFICATIONS ENDPOINTS ==========

    @GET("notifications")
    suspend fun getNotifications(
        @Query("user_id") userId: Int,
        @Query("user_type") userType: String = "student"
    ): Response<NotificationsResponse>

    @POST("notifications/mark_read")
    suspend fun markNotificationRead(@Body request: MarkReadRequest): Response<GenericResponse>

    @POST("notifications/send")
    suspend fun sendNotification(@Body request: SendNotificationRequest): Response<GenericResponse>

    @GET("student/session_status")
    suspend fun getSessionStatus(@Query("session_id") sessionId: Int): Response<SessionStatusResponse>

    @POST("student/generate_exam_plan")
    suspend fun generateExamPlan(@Body request: ExamPlanRequest): Response<ExamPlanResponse>

    @POST("student/save_time_management")
    suspend fun saveTimeManagement(@Body request: TimeManagementRequest): Response<TimeManagementResponse>

    @POST("student/ai_first_aid")
    suspend fun aiFirstAid(@Body request: AIFirstAidRequest): Response<AIFirstAidResponse>
    @GET("counselor/working_hours")
    suspend fun getWorkingHours(@Query("counselor_id") counselorId: Int): Response<WorkingHoursResponse>

    @POST("counselor/update_working_hours")
    suspend fun updateWorkingHours(@Body request: UpdateWorkingHoursRequest): Response<GenericResponse>

    @GET("counselor/students")
    suspend fun getApprovedStudentsCounselor(): Response<CounselorStudentsResponse>

    @GET("counselor/session_notes")
    suspend fun getSessionNotes(@Query("counselor_id") counselorId: Int): Response<SessionNotesResponse>

    @POST("student/delete_account")
    suspend fun deleteStudentAccount(@Body request: DeleteAccountRequest): Response<GenericResponse>

    @POST("counselor/delete_account")
    suspend fun deleteCounselorAccount(@Body request: DeleteAccountRequest): Response<GenericResponse>

    @POST("student/change_password")
    suspend fun changeStudentPassword(@Body request: ChangePasswordRequest): Response<GenericResponse>

    @POST("counselor/change_password")
    suspend fun changeCounselorPassword(@Body request: ChangePasswordRequest): Response<GenericResponse>
}

// ===================== COMMON =====================
data class GenericResponse(val status: String, val message: String)
data class BookingResponse(val status: String, val message: String, val session_id: Int? = null)
data class MoodDistEntry(val mood: String, val count: Int)

// ===================== STUDENT =====================
data class RegisterRequest(val name: String, val email: String, val student_id: String, val department: String, val year: String, val phone: String, val password: String, val profile_image_base64: String? = null)
data class LoginRequest(val email: String, val password: String)
data class LoginResponse(val status: String, val message: String, val student: StudentData?)
data class StudentData(val id: Int, val full_name: String, val college_email: String, val department: String, val status: String, val phone: String = "", val profile_image_url: String? = null)
data class EmailRequest(val email: String)
data class DeleteAccountRequest(val user_id: Int)
data class ChangePasswordRequest(val user_id: Int, val current_password: String, val new_password: String)
data class ResetPasswordRequest(val email: String, val code: String, val password: String)
data class CheckinRequest(
    val student_id: Int, 
    val mood: String, 
    val notes: String,
    val sleep_hours: Float? = null,
    val stress_level: Int? = null,
    val energy_level: Int? = null
)
data class CheckinData(val id: Int, val student_id: Int, val mood: String, val notes: String, val created_at: String)
data class CheckinsResponse(val status: String, val checkins: List<CheckinData>)
data class StudentProfileResponse(val status: String, val student: StudentData)
data class UpdateStudentProfileRequest(val student_id: Int, val full_name: String, val phone: String, val profile_image_base64: String? = null)
data class WellbeingReportsResponse(
    val status: String, 
    val mood_distribution: List<MoodDistEntry>, 
    val recent: List<CheckinData>, 
    val lifestyle_trends: List<LifestyleTrendEntry>? = null,
    val lifestyle_logs: List<LifestyleLogEntry>? = null
)
data class LifestyleTrendEntry(val sleep_hours: Float, val stress_level: Int, val energy_level: Int? = null, val created_at: String)
data class LifestyleLogEntry(val sleep_hours: Float?, val screen_time: Int?, val activity_level: String?, val created_at: String)
data class AIInsightRequest(val student_id: Int)
data class AIInsightResponse(val status: String, val insight: String)
data class BookCounselorRequest(val student_id: Int, val counselor_id: Int, val session_date: String, val session_time: String, val reason: String, val mode: String)
data class SimpleCounselorData(val id: Int, val full_name: String, val specialization: String, val profile_image_url: String? = null)
data class AvailableCounselorsResponse(val status: String, val counselors: List<SimpleCounselorData>)
data class StudentSessionData(val id: Int, val counselor_name: String, val specialization: String, val session_date: String, val session_time: String, val status: String, val notes: String?, val profile_image_url: String? = null)
data class StudentSessionsResponse(val status: String, val sessions: List<StudentSessionData>)
data class LifestyleRequest(val student_id: Int, val sleep_hours: Float, val exercise_days: Int, val stress_level: Int, val mood_score: Int)
data class SessionStatusData(val id: Int, val status: String, val counselor_name: String, val session_date: String, val session_time: String, val mode: String)
data class SessionStatusResponse(val status: String, val session: SessionStatusData?)

// ===================== ADMIN =====================
data class AdminLoginRequest(val username: String, val password: String)
data class AdminLoginResponse(val status: String, val message: String, val admin: AdminData?)
data class AdminData(val id: Int, val username: String, val profile_image_url: String? = null)
data class PendingStudentsResponse(val status: String, val students: List<StudentApprovalData>)
data class StudentApprovalData(val id: Int, val full_name: String, val college_email: String, val student_id: String, val department: String, val year: String, val status: String, val profile_image_url: String? = null)
data class ApproveStudentRequest(val id: Int)
data class ToggleStudentStatusRequest(val id: Int, val status: String)
data class AddCounselorRequest(val name: String, val faculty_id: String, val email: String, val phone: String, val specialization: String, val password: String, val profile_image_base64: String? = null)
data class CounselorListResponse(val status: String, val counselors: List<CounselorData>)
data class CounselorData(val id: Int, val full_name: String, val faculty_id: String? = null, val email: String, val phone: String, val specialization: String, val status: String, val profile_image_url: String? = null)
data class CounselorIdRequest(val counselor_id: Int)
data class ToggleCounselorStatusRequest(val counselor_id: Int, val status: String)
data class ResetCounselorPasswordRequest(val counselor_id: Int, val new_password: String)
data class AdminStatsData(val pending_students: Int, val approved_students: Int, val active_counselors: Int, val support_groups: Int)
data class AdminStatsResponse(val status: String, val stats: AdminStatsData)

data class UpdateAdminProfileRequest(val admin_id: Int, val profile_image_base64: String)
data class UpdateAdminProfileResponse(val status: String, val message: String, val profile_image_url: String? = null)

// ===================== COUNSELOR =====================
data class CounselorLoginRequest(val faculty_id: String, val password: String)
data class CounselorLoginResponse(val status: String, val message: String, val counselor: CounselorData?)
data class SessionsResponse(val status: String, val sessions: List<SessionData>)
data class SessionData(val id: Int, val student_id: Int, val student_name: String, val college_email: String, val session_date: String, val session_time: String, val status: String, val mode: String = "offline", val notes: String?, val profile_image_url: String? = null)
data class BookSessionRequest(val student_id: Int, val counselor_id: Int, val session_date: String, val session_time: String, val notes: String = "")
data class UpdateSessionStatusRequest(val session_id: Int, val status: String)
data class GroupData(val id: Int, val name: String, val description: String, val tags: String, val max_students: Int, val frequency: String, val member_count: Int, val image_url: String? = null)
data class GroupsResponse(val status: String, val groups: List<GroupData>)
data class CreateGroupRequest(val name: String, val description: String, val counselor_id: Int, val tags: String, val max_students: Int, val frequency: String, val image_base64: String? = null)
data class JoinRequestItem(val group_id: Int, val student_id: Int, val group_name: String, val full_name: String, val department: String, val year: String, val student_code: String)
data class JoinRequestsResponse(val status: String, val requests: List<JoinRequestItem>)
data class HandleJoinRequestBody(val group_id: Int, val student_id: Int, val action: String)
data class AddNoteRequest(val session_id: Int, val counselor_id: Int, val format: String, val content: String)
data class NoteData(val id: Int, val session_id: Int, val counselor_id: Int, val format: String, val content: String, val created_at: String)
data class NotesResponse(val status: String, val notes: List<NoteData>)
data class RiskAlertData(val id: Int, val student_id: Int, val full_name: String, val department: String, val year: String, val risk_level: String, val description: String, val status: String, val created_at: String)
data class SessionRequestItem(val id: Int, val student_id: Int, val student_name: String, val student_code: String, val session_date: String, val session_time: String, val reason: String?, val status: String, val mode: String = "In-Person")
data class SessionRequestsResponse(val status: String, val requests: List<SessionRequestItem>)
data class RiskAlertsResponse(val status: String, val alerts: List<RiskAlertData>)
data class CounselorProfileResponse(val status: String, val counselor: CounselorData)
data class UpdateCounselorProfileRequest(val counselor_id: Int, val full_name: String, val phone: String, val specialization: String, val profile_image_base64: String? = null)
data class CounselorStatsData(val active_groups: Int, val pending_requests: Int, val total_sessions: Int, val risk_alerts: Int)
data class CounselorStatsResponse(val status: String, val stats: CounselorStatsData)

// ===================== GROUPS =====================
data class BrowseGroupItem(val id: Int, val name: String, val description: String, val tags: String, val counselor_name: String, val member_count: Int, val max_students: Int, val image_url: String? = null)
data class BrowseGroupsResponse(val status: String, val groups: List<BrowseGroupItem>)
data class JoinGroupRequest(val group_id: Int, val student_id: Int)
data class MyGroupItem(val id: Int, val name: String, val description: String, val tags: String, val membership_status: String, val counselor_name: String, val member_count: Int, val image_url: String? = null, val counselor_profile_image_url: String? = null)
data class MyGroupsResponse(val status: String, val groups: List<MyGroupItem>)
data class GroupDetailItem(val id: Int, val name: String, val description: String, val tags: String, val counselor_name: String, val specialization: String, val max_students: Int, val frequency: String, val counselor_profile_image_url: String? = null)
data class GroupMember(val full_name: String, val department: String, val year: String, val profile_image_url: String? = null)
data class GroupDetailsResponse(val status: String, val group: GroupDetailItem, val members: List<GroupMember>)
data class CreateGroupTaskRequest(val group_id: Int, val counselor_id: Int, val title: String, val task_type: String, val due_date: String)
data class GroupTaskData(val id: Int, val title: String, val task_type: String, val due_date: String, val status: String)
data class GroupTasksResponse(val status: String, val tasks: List<GroupTaskData>)
data class SubmitGroupTaskRequest(val task_id: Int, val student_id: Int, val submission_text: String)

data class CreateGroupAnnouncementRequest(val group_id: Int, val counselor_id: Int, val title: String, val content: String)
data class AnnouncementItem(val title: String, val content: String, val time: String, val author_name: String? = null)
data class GroupAnnouncementsResponse(val status: String, val announcements: List<AnnouncementItem>)

data class CreateGroupPostRequest(val group_id: Int, val user_id: Int, val user_type: String, val content: String, val is_pinned: Int = 0)
data class GroupPost(
    val id: Int,
    val user_id: Int,
    val user_type: String,
    val content: String,
    val is_pinned: Int,
    val created_at: String,
    val author_name: String,
    val author_profile_image_url: String? = null,
    val likes_count: Int,
    val is_liked: Int,
    val comments: List<GroupComment>
)
data class GroupComment(
    val id: Int,
    val user_id: Int,
    val user_type: String,
    val content: String,
    val created_at: String,
    val author_name: String,
    val author_profile_image_url: String? = null
)
data class GroupPostsResponse(val status: String, val posts: List<GroupPost>)
data class LikePostRequest(val post_id: Int, val user_id: Int, val user_type: String)
data class LikePostResponse(val status: String, val message: String, val action: String)
data class CommentPostRequest(val post_id: Int, val user_id: Int, val user_type: String, val content: String)

data class TaskSubmission(
    val id: Int,
    val student_id: Int,
    val student_name: String,
    val submission_text: String,
    val status: String,
    val submitted_at: String
)
data class TaskSubmissionsResponse(val status: String, val submissions: List<TaskSubmission>)

// ===================== NOTIFICATIONS =====================
data class NotificationItem(val id: Int, val user_id: Int, val user_type: String, val title: String, val message: String, val is_read: Int, val created_at: String)
data class NotificationsResponse(val status: String, val notifications: List<NotificationItem>)
data class MarkReadRequest(val notification_id: Int)
data class SendNotificationRequest(val user_id: Int, val user_type: String, val title: String, val message: String)

data class LifestyleLogRequest(
    val student_id: Int,
    val sleep_hours: Float?,
    val bedtime: String?,
    val screen_time_before_sleep: Int?,
    val activity_level: String?,
    val energy_level: Int?
)

data class LifestyleFeedbackResponse(
    val status: String,
    val message: String,
    val feedback: List<String>
)

data class ExamPlanRequest(
    val student_id: Int,
    val exam_date: String,
    val stress_level: Int,
    val subjects: String,
    val preparation_level: Int,
    val study_hours: Int
)

data class ExamPlanResponse(
    val status: String,
    val stress_suggestion: String? = null,
    val preparation_suggestion: String? = null,
    val date_suggestion: String? = null,
    val checklist: List<String>? = null,
    val subject_guidance: Map<String, String>? = null,
    val message: String? = null
)

data class TimeManagementRequest(
    val student_id: Int,
    val classes_per_week: Int,
    val pending_assignments: Int,
    val study_hours_per_day: Float,
    val sleep_hours_per_night: Float
)

data class TimeManagementResponse(
    val status: String,
    val workload_status: String? = null,
    val suggestions: List<String>? = null,
    val schedule: List<ScheduleItemData>? = null,
    val message: String? = null
)

data class ScheduleItemData(
    val time: String,
    val task: String
)

data class AIFirstAidRequest(val message: String)
data class AIFirstAidResponse(val status: String, val response: String)

data class WorkingHourSlotData(
    val day_of_week: String,
    val start_time: String,
    val end_time: String,
    val is_available: Boolean
)
data class WorkingHoursResponse(val status: String, val working_hours: List<WorkingHourSlotData>)
data class UpdateWorkingHoursRequest(val counselor_id: Int, val working_hours: List<WorkingHourSlotData>)

data class SimpleStudentData(val id: Int, val full_name: String, val student_id: String)
data class CounselorStudentsResponse(val status: String, val students: List<SimpleStudentData>)

data class SessionNoteData(
    val id: Int,
    val student_id: Int,
    val counselor_id: Int,
    val format: String,
    val content: String,
    val created_at: String,
    val student_name: String,
    val student_cid: String
)
data class SessionNotesResponse(val status: String, val notes: List<SessionNoteData>)
