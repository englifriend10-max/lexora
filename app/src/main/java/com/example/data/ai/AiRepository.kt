package com.example.data.ai

import com.example.data.local.LessonDayEntity
import com.example.data.model.WorksheetQuestion
import kotlinx.coroutines.delay

data class TutorReply(
    val text: String,
    val isSampleMode: Boolean = true
)

data class WorksheetFeedback(
    val isCorrect: Boolean,
    val explanation: String,
    val fixTip: String,
    val isSampleMode: Boolean = true
)

interface AiRepository {
    val isLiveAiConnected: Boolean
    suspend fun askDayTutor(day: LessonDayEntity, question: String): TutorReply
    suspend fun explainWorksheetAnswer(
        day: LessonDayEntity,
        item: WorksheetQuestion,
        chosenIndex: Int
    ): WorksheetFeedback
}

/**
 * Sample implementation used while Firebase AI Logic is disabled.
 * Enable Firebase in AI Studio to replace this with live Gemini responses via Firebase.ai.
 */
class PlaceholderAiRepository : AiRepository {
    override val isLiveAiConnected: Boolean = false

    override suspend fun askDayTutor(day: LessonDayEntity, question: String): TutorReply {
        delay(350) // Gentle editorial typing cadence
        val lower = question.lowercase()
        val firstTopic = day.topicsCsv.split(",").firstOrNull()?.trim().orEmpty().ifEmpty { day.title }
        val response = when {
            "example" in lower || "sentence" in lower -> {
                "Here is a clean classroom illustration for Day ${day.dayNumber} (${day.title}, ${day.cefrRange}): " +
                    "Start by anchoring your core idea cleanly around $firstTopic. " +
                    "${day.classNotes.substringBefore(".").trim()}. " +
                    "Read your draft aloud once—if the rhythm breathes naturally without extra words, the grammar is working for you."
            }
            "mistake" in lower || "error" in lower || "trap" in lower -> {
                "In fifty years of marking essays, the most frequent slip in Day ${day.dayNumber} (${day.title}) happens when learners rush past the core rule: " +
                    "${day.summary} " +
                    "Slow down for two seconds before locking your verb or connector, and always test the sentence in plain simple order first."
            }
            "summary" in lower || "quick" in lower || "short" in lower -> {
                "In one breath, Day ${day.dayNumber} (${day.cefrRange}) asks you to master: ${day.topicsCsv}. " +
                    "Hold this single anchor in mind: ${day.classNotes}"
            }
            else -> {
                "That is a thoughtful question on Day ${day.dayNumber} — ${day.title} [${day.cefrRange}]. " +
                    "Focusing strictly on today's scope (${day.topicsCsv}): ${day.classNotes} " +
                    "Try composing one sentence of your own in your notebook using this exact pattern, then check it against the Day ${day.dayNumber} worksheet."
            }
        }
        return TutorReply(text = response, isSampleMode = true)
    }

    override suspend fun explainWorksheetAnswer(
        day: LessonDayEntity,
        item: WorksheetQuestion,
        chosenIndex: Int
    ): WorksheetFeedback {
        val correct = chosenIndex == item.correctIndex
        val rightText = item.options.getOrNull(item.correctIndex).orEmpty()
        val chosenText = item.options.getOrNull(chosenIndex).orEmpty()
        return if (correct) {
            WorksheetFeedback(
                isCorrect = true,
                explanation = "Well done — \"$rightText\" is spot-on for Day ${day.dayNumber} [${day.cefrRange}]. ${item.explanation}",
                fixTip = "Keep this exact rhythm in your speaking and writing today.",
                isSampleMode = true
            )
        } else {
            WorksheetFeedback(
                isCorrect = false,
                explanation = "Not quite yet — you selected \"$chosenText\", which misses today's rule. The clean form is \"$rightText\". ${item.explanation}",
                fixTip = "Quick fix: rewrite the corrected sentence once aloud to lock the pattern into ear memory.",
                isSampleMode = true
            )
        }
    }
}
