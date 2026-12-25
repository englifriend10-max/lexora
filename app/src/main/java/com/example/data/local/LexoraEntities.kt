package com.example.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "app_config")
data class AppConfigEntity(
    @PrimaryKey val configKey: String,
    val configValue: String
)

@Entity(
    tableName = "students",
    indices = [Index(value = ["name"], unique = false)]
)
data class StudentEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val password: String,
    val studentCodeId: String = "None",
    val addedByStaffCode: String = "A",
    val proofImageUri: String = "",
    val proofUploadedAt: Long = 0L,
    val firstLoginAt: Long = 0L,
    val completedDaysCsv: String = "",
    val examPassed: Boolean = false,
    val examScorePercent: Int = 0,
    val certificateId: String = "",
    val examCompletedAt: Long = 0L,
    val createdAt: Long = System.currentTimeMillis()
) {
    fun completedDaysSet(): Set<Int> =
        completedDaysCsv.split(",").mapNotNull { it.trim().toIntOrNull() }.toSet()

    val hasMissingId: Boolean
        get() = studentCodeId.isBlank() || studentCodeId.equals("None", ignoreCase = true)
}

@Entity(
    tableName = "staff_members",
    indices = [Index(value = ["code"], unique = true)]
)
data class StaffMemberEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val code: String,
    val name: String,
    val role: String, // "WORKING" or "MARKETING"
    val staffIdLabel: String = "None",
    val password: String,
    val active: Boolean = true,
    val createdAt: Long = System.currentTimeMillis()
) {
    val hasMissingId: Boolean
        get() = staffIdLabel.isBlank() || staffIdLabel.equals("None", ignoreCase = true)
}

@Entity(tableName = "lesson_days")
data class LessonDayEntity(
    @PrimaryKey val dayNumber: Int,
    val phaseNumber: Int,
    val phaseTitle: String,
    val title: String,
    val cefrRange: String,
    val summary: String,
    val topicsCsv: String,
    val videoUrl: String,
    val pdfTitle: String,
    val pdfUrl: String,
    val classNotes: String,
    val worksheetData: String // Encoded pipe/newline safe quiz items for simple dependency-free editing
)

@Entity(tableName = "final_exam_questions")
data class FinalExamQuestionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val type: String, // "MCQ", "MULTI", "TEXT"
    val prompt: String,
    val optionsCsv: String, // "||" delimited options
    val correctAnswer: String, // index string for MCQ, sorted indices comma-sep for MULTI, rubric hint for TEXT
    val points: Int = 10,
    val orderIndex: Int = 0
)

@Entity(tableName = "exam_attempts")
data class ExamAttemptEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val studentId: Long,
    val studentName: String,
    val scorePercent: Int,
    val earnedPoints: Int,
    val totalPoints: Int,
    val passed: Boolean,
    val status: String, // "GRADED" or "PENDING_REVIEW"
    val answersSummary: String,
    val textResponse: String = "",
    val certificateId: String = "",
    val submittedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "dispatch_messages")
data class DispatchMessageEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val senderCode: String, // e.g., ALX
    val recipientWorkingCode: String, // e.g., A
    val selectedEntriesText: String, // human readable summary of selected people
    val studentCount: Int,
    val marketingCount: Int,
    val totalValue: Int, // MUST == 5 (student=1, marketing=2)
    val status: String, // "PENDING", "SET", "APPROVED", "SUCCESS"
    val proofImageUri: String = "",
    val workingReply: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "reviews")
data class ReviewEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val authorKey: String,
    val authorName: String,
    val rating: Int,
    val comment: String,
    val mediaUri: String = "",
    val mediaType: String = "NONE", // "NONE", "IMAGE", "VIDEO"
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "contact_channels")
data class ContactChannelEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val label: String,
    val platform: String, // "WHATSAPP", "INSTAGRAM", "EMAIL", "PHONE", "TELEGRAM", "WEB"
    val valueText: String,
    val url: String,
    val orderIndex: Int = 0
)

@Entity(tableName = "worksheet_attempts")
data class WorksheetAttemptEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val studentId: Long,
    val dayNumber: Int,
    val correctCount: Int,
    val totalCount: Int,
    val attemptedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "tutor_messages")
data class TutorMessageEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val studentId: Long,
    val dayNumber: Int,
    val isFromStudent: Boolean,
    val message: String,
    val isSampleMode: Boolean = true,
    val createdAt: Long = System.currentTimeMillis()
)
