package com.example.data.model

data class WorksheetQuestion(
    val prompt: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String
)

object WorksheetCodec {
    private const val ITEM_SEP = ";;;"
    private const val FIELD_SEP = ":::"
    private const val OPTION_SEP = "||"

    fun decode(raw: String): List<WorksheetQuestion> {
        if (raw.isBlank()) return emptyList()
        return raw.split(ITEM_SEP).mapNotNull { chunk ->
            val parts = chunk.split(FIELD_SEP)
            if (parts.size < 4) return@mapNotNull null
            val prompt = parts[0].trim()
            val options = parts[1].split(OPTION_SEP).map { it.trim() }.filter { it.isNotEmpty() }
            val correctIndex = parts[2].trim().toIntOrNull() ?: 0
            val explanation = parts[3].trim()
            if (prompt.isEmpty() || options.size < 2) return@mapNotNull null
            WorksheetQuestion(
                prompt = prompt,
                options = options,
                correctIndex = correctIndex.coerceIn(0, options.lastIndex),
                explanation = explanation
            )
        }
    }

    fun encode(items: List<WorksheetQuestion>): String {
        return items.joinToString(ITEM_SEP) { item ->
            val cleanOptions = item.options.joinToString(OPTION_SEP) {
                it.replace(ITEM_SEP, " ").replace(FIELD_SEP, " ").replace(OPTION_SEP, " ")
            }
            listOf(
                item.prompt.replace(ITEM_SEP, " ").replace(FIELD_SEP, " "),
                cleanOptions,
                item.correctIndex.toString(),
                item.explanation.replace(ITEM_SEP, " ").replace(FIELD_SEP, " ")
            ).joinToString(FIELD_SEP)
        }
    }
}

enum class BottomTab(val label: String) {
    HOME("Home"),
    STUDENT("Student"),
    STAFF("Staff"),
    REVIEWS("Reviews")
}

enum class DispatchStatus(val label: String) {
    PENDING("Pending"),
    SET("Set"),
    APPROVED("Approved"),
    SUCCESS("Success");

    companion object {
        fun from(raw: String): DispatchStatus =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: PENDING
    }
}

sealed interface AppOverlay {
    data object None : AppOverlay
    data object Contacts : AppOverlay
    data object AdminGate : AppOverlay
    data object AdminPortal : AppOverlay
    data class DayLesson(val dayNumber: Int) : AppOverlay
    data object FinalExam : AppOverlay
    data object Certificate : AppOverlay
}

data class DispatchCandidate(
    val key: String, // "S:<id>" or "M:<id>"
    val name: String,
    val codeId: String,
    val hasMissingId: Boolean,
    val isMarketingStaff: Boolean,
    val value: Int // Student = 1, Marketing Staff = 2
)

data class SessionPreferences(
    val activeStudentId: Long? = null,
    val activeStaffCode: String? = null,
    val activeStaffRole: String? = null,
    val reviewAuthorKey: String = "guest_device",
    val splashShown: Boolean = false
)
