package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckBox
import androidx.compose.material.icons.filled.CheckBoxOutlineBlank
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.local.ExamAttemptEntity
import com.example.data.local.FinalExamQuestionEntity
import com.example.data.local.StudentEntity
import com.example.ui.components.EditorialCard
import com.example.ui.components.LexoraPrimaryButton
import com.example.ui.components.LexoraSecondaryButton
import com.example.ui.components.LexoraTopBar
import com.example.ui.theme.LexoraBorder
import com.example.ui.theme.LexoraBorderLavender
import com.example.ui.theme.LexoraInk
import com.example.ui.theme.LexoraInkMuted
import com.example.ui.theme.LexoraLavender
import com.example.ui.theme.LexoraPrimaryPurple
import com.example.ui.theme.LexoraSoftGrey
import com.example.ui.theme.LexoraWhite
import com.example.ui.theme.StatusGreenBg
import com.example.ui.theme.StatusGreenBorder
import com.example.ui.theme.StatusGreenText
import com.example.ui.theme.StatusRedBg
import com.example.ui.theme.StatusRedBorder
import com.example.ui.theme.StatusRedText
import com.example.util.SecurityUtils
import kotlinx.coroutines.delay

@Composable
fun FinalExamScreen(
    student: StudentEntity,
    questions: List<FinalExamQuestionEntity>,
    timerMinutes: Int,
    passPercent: Int,
    onSubmit: (Map<Long, Int>, Map<Long, Set<Int>>, Map<Long, String>, (Result<ExamAttemptEntity>) -> Unit) -> Unit,
    onOpenCertificate: () -> Unit,
    onExit: () -> Unit
) {
    var result by remember { mutableStateOf<ExamAttemptEntity?>(null) }
    var submitting by remember { mutableStateOf(false) }
    var showBackWarning by remember { mutableStateOf(false) }
    var remainingMs by remember(timerMinutes) { mutableLongStateOf(timerMinutes * 60_000L) }

    val mcqAnswers = remember { mutableStateMapOf<Long, Int>() }
    val multiAnswers = remember { mutableStateMapOf<Long, Set<Int>>() }
    val textAnswers = remember { mutableStateMapOf<Long, String>() }

    fun triggerSubmit() {
        if (submitting || result != null) return
        submitting = true
        onSubmit(mcqAnswers.toMap(), multiAnswers.toMap(), textAnswers.toMap()) { res ->
            submitting = false
            res.onSuccess { result = it }
        }
    }

    // Restrict casual back navigation while exam is active
    BackHandler {
        if (result != null) onExit() else showBackWarning = true
    }

    // Countdown timer with automatic submission on timeout
    LaunchedEffect(result) {
        while (result == null && remainingMs > 0L) {
            delay(1000L)
            remainingMs = (remainingMs - 1000L).coerceAtLeast(0L)
            if (remainingMs == 0L) {
                triggerSubmit()
            }
        }
    }

    if (showBackWarning) {
        AlertDialog(
            onDismissRequest = { showBackWarning = false },
            containerColor = LexoraWhite,
            title = { Text("Exam In Progress", color = LexoraInk) },
            text = {
                Text(
                    "Back navigation is restricted during the timed Final Exam. Submit your answers to finish, or stay to complete the remaining questions.",
                    color = LexoraInkMuted
                )
            },
            confirmButton = {
                TextButton(onClick = { showBackWarning = false }) {
                    Text("Continue Exam", color = LexoraPrimaryPurple)
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    showBackWarning = false
                    triggerSubmit()
                }) {
                    Text("Submit Now", color = StatusRedText)
                }
            }
        )
    }

    val timerUrgent = remainingMs < 120_000L

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(LexoraWhite)
            .navigationBarsPadding()
    ) {
        LexoraTopBar(
            title = "Final Examination",
            subtitle = "Pass threshold: $passPercent%",
            onBack = { if (result != null) onExit() else showBackWarning = true },
            trailing = {
                if (result == null) {
                    Row(
                        modifier = Modifier
                            .padding(end = 12.dp)
                            .clip(RoundedCornerShape(999.dp))
                            .background(if (timerUrgent) StatusRedBg else LexoraLavender)
                            .border(1.dp, if (timerUrgent) StatusRedBorder else LexoraBorderLavender, RoundedCornerShape(999.dp))
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Timer,
                            contentDescription = "Remaining time",
                            tint = if (timerUrgent) StatusRedText else LexoraPrimaryPurple,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = SecurityUtils.formatDuration(remainingMs),
                            style = MaterialTheme.typography.labelSmall,
                            color = if (timerUrgent) StatusRedText else LexoraPrimaryPurple
                        )
                    }
                }
            }
        )

        val currentResult = result
        if (currentResult != null) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item {
                    EditorialCard(
                        containerColor = if (currentResult.passed) StatusGreenBg else StatusRedBg,
                        borderColor = if (currentResult.passed) StatusGreenBorder else StatusRedBorder
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(
                                imageVector = if (currentResult.passed) Icons.Filled.CheckCircle else Icons.Filled.ErrorOutline,
                                contentDescription = null,
                                tint = if (currentResult.passed) StatusGreenText else StatusRedText,
                                modifier = Modifier.size(44.dp)
                            )
                            Text(
                                text = if (currentResult.passed) "Congratulations, ${student.name}!" else "Threshold Not Met Yet",
                                style = MaterialTheme.typography.headlineMedium,
                                color = LexoraInk
                            )
                            Text(
                                text = "${currentResult.scorePercent}% (${currentResult.earnedPoints}/${currentResult.totalPoints} pts)",
                                style = MaterialTheme.typography.displayMedium,
                                color = if (currentResult.passed) StatusGreenText else StatusRedText
                            )
                            if (currentResult.status == "PENDING_REVIEW") {
                                Text(
                                    text = "Written answer submitted for teacher final review. Provisional score shown above.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = LexoraInkMuted
                                )
                            }
                            if (currentResult.passed && currentResult.certificateId.isNotBlank()) {
                                Text(
                                    text = "Verified Certificate ID: ${currentResult.certificateId}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = LexoraPrimaryPurple
                                )
                            }
                        }
                    }
                }

                item {
                    EditorialCard {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text("BREAKDOWN", style = MaterialTheme.typography.labelSmall, color = LexoraPrimaryPurple)
                            Text(
                                text = currentResult.answersSummary,
                                style = MaterialTheme.typography.bodyMedium,
                                color = LexoraInk
                            )
                        }
                    }
                }

                item {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        if (currentResult.passed) {
                            LexoraPrimaryButton(
                                text = "View & Export Certificate",
                                onClick = onOpenCertificate,
                                icon = Icons.Filled.WorkspacePremium,
                                modifier = Modifier.fillMaxWidth(),
                                testTag = "exam_result_certificate_button"
                            )
                        }
                        LexoraSecondaryButton(
                            text = "Back to Dashboard",
                            onClick = onExit,
                            modifier = Modifier.fillMaxWidth(),
                            testTag = "exam_return_dashboard_button"
                        )
                    }
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                if (questions.isEmpty()) {
                    item {
                        EditorialCard {
                            Text("No exam questions are configured yet.", style = MaterialTheme.typography.bodyMedium, color = LexoraInkMuted)
                        }
                    }
                }

                questions.forEachIndexed { idx, q ->
                    item(key = "exam_q_${q.id}") {
                        val options = q.optionsCsv.split("||").map { it.trim() }.filter { it.isNotEmpty() }
                        EditorialCard {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = "Q${idx + 1} · ${q.type}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = LexoraPrimaryPurple
                                    )
                                    Text(
                                        text = "${q.points} pts",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = LexoraInkMuted
                                    )
                                }
                                Text(
                                    text = q.prompt,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = LexoraInk
                                )

                                when (q.type.uppercase()) {
                                    "MCQ" -> {
                                        val selected = mcqAnswers[q.id]
                                        options.forEachIndexed { optIdx, text ->
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .clip(RoundedCornerShape(12.dp))
                                                    .background(if (selected == optIdx) LexoraLavender else LexoraSoftGrey)
                                                    .border(
                                                        1.dp,
                                                        if (selected == optIdx) LexoraPrimaryPurple else LexoraBorder,
                                                        RoundedCornerShape(12.dp)
                                                    )
                                                    .clickable { mcqAnswers[q.id] = optIdx }
                                                    .padding(horizontal = 10.dp, vertical = 10.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                RadioButton(
                                                    selected = selected == optIdx,
                                                    onClick = { mcqAnswers[q.id] = optIdx },
                                                    colors = RadioButtonDefaults.colors(selectedColor = LexoraPrimaryPurple)
                                                )
                                                Text(
                                                    text = text,
                                                    style = MaterialTheme.typography.bodyMedium,
                                                    color = LexoraInk
                                                )
                                            }
                                        }
                                    }
                                    "MULTI" -> {
                                        val currentSet = multiAnswers[q.id].orEmpty()
                                        options.forEachIndexed { optIdx, text ->
                                            val checked = currentSet.contains(optIdx)
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .clip(RoundedCornerShape(12.dp))
                                                    .background(if (checked) LexoraLavender else LexoraSoftGrey)
                                                    .border(
                                                        1.dp,
                                                        if (checked) LexoraPrimaryPurple else LexoraBorder,
                                                        RoundedCornerShape(12.dp)
                                                    )
                                                    .clickable {
                                                        multiAnswers[q.id] = if (checked) currentSet - optIdx else currentSet + optIdx
                                                    }
                                                    .padding(horizontal = 14.dp, vertical = 14.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                                            ) {
                                                Icon(
                                                    imageVector = if (checked) Icons.Filled.CheckBox else Icons.Filled.CheckBoxOutlineBlank,
                                                    contentDescription = null,
                                                    tint = if (checked) LexoraPrimaryPurple else LexoraInkMuted
                                                )
                                                Text(
                                                    text = text,
                                                    style = MaterialTheme.typography.bodyMedium,
                                                    color = LexoraInk
                                                )
                                            }
                                        }
                                    }
                                    else -> {
                                        OutlinedTextField(
                                            value = textAnswers[q.id].orEmpty(),
                                            onValueChange = { textAnswers[q.id] = it },
                                            placeholder = { Text("Compose your answer here…") },
                                            minLines = 3,
                                            shape = RoundedCornerShape(12.dp),
                                            colors = lexoraFieldColors(),
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                if (questions.isNotEmpty()) {
                    item {
                        Spacer(Modifier.height(6.dp))
                        LexoraPrimaryButton(
                            text = "Submit Final Exam",
                            onClick = { triggerSubmit() },
                            loading = submitting,
                            icon = Icons.Filled.CheckCircle,
                            modifier = Modifier.fillMaxWidth(),
                            testTag = "submit_final_exam_button"
                        )
                    }
                }
            }
        }
    }
}
