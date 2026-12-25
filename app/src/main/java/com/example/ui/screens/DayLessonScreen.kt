package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.School
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.ai.WorksheetFeedback
import com.example.data.local.LessonDayEntity
import com.example.data.local.StudentEntity
import com.example.data.local.TutorMessageEntity
import com.example.data.model.WorksheetCodec
import com.example.ui.components.EditorialCard
import com.example.ui.components.FirebaseAiNoticeBanner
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
import com.example.util.PdfGenerator
import com.example.util.SecurityUtils
import kotlinx.coroutines.launch

@Composable
fun DayLessonScreen(
    day: LessonDayEntity,
    student: StudentEntity,
    tutorMessages: List<TutorMessageEntity>,
    isTutorThinking: Boolean,
    onAskTutor: (String) -> Unit,
    onExplainWorksheet: suspend (com.example.data.model.WorksheetQuestion, Int) -> WorksheetFeedback,
    onCompleteWorksheet: (Int, Int) -> Unit,
    onMarkComplete: () -> Unit,
    onNotify: (String) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("Class", "Worksheet")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(LexoraWhite)
            .navigationBarsPadding()
            .imePadding()
    ) {
        LexoraTopBar(
            title = "Day ${day.dayNumber} · ${day.cefrRange}",
            subtitle = day.title,
            onBack = onBack
        )

        TabRow(
            selectedTabIndex = selectedTab,
            containerColor = LexoraWhite,
            contentColor = LexoraPrimaryPurple,
            indicator = { tabPositions ->
                TabRowDefaults.SecondaryIndicator(
                    modifier = Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                    color = LexoraPrimaryPurple,
                    height = 3.dp
                )
            }
        ) {
            tabs.forEachIndexed { idx, title ->
                Tab(
                    selected = selectedTab == idx,
                    onClick = { selectedTab = idx },
                    text = {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.titleSmall,
                            color = if (selectedTab == idx) LexoraPrimaryPurple else LexoraInkMuted
                        )
                    },
                    modifier = Modifier.testTag("lesson_tab_${title.lowercase()}")
                )
            }
        }

        if (selectedTab == 0) {
            ClassTabContent(
                day = day,
                messages = tutorMessages,
                isThinking = isTutorThinking,
                isCompleted = student.completedDaysSet().contains(day.dayNumber),
                onAskTutor = onAskTutor,
                onMarkComplete = onMarkComplete,
                onNotify = onNotify
            )
        } else {
            WorksheetTabContent(
                day = day,
                onExplainWorksheet = onExplainWorksheet,
                onCompleteWorksheet = onCompleteWorksheet
            )
        }
    }
}

@Composable
private fun ClassTabContent(
    day: LessonDayEntity,
    messages: List<TutorMessageEntity>,
    isThinking: Boolean,
    isCompleted: Boolean,
    onAskTutor: (String) -> Unit,
    onMarkComplete: () -> Unit,
    onNotify: (String) -> Unit
) {
    val context = LocalContext.current
    var tutorInput by remember { mutableStateOf("") }

    Column(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Text(
                    text = "PHASE ${day.phaseNumber} · ${day.phaseTitle.uppercase()}",
                    style = MaterialTheme.typography.labelSmall,
                    color = LexoraPrimaryPurple
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = day.title,
                    style = MaterialTheme.typography.headlineMedium,
                    color = LexoraInk
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = day.summary,
                    style = MaterialTheme.typography.bodyMedium,
                    color = LexoraInkMuted
                )
            }

            // Video + PDF actions
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    LexoraPrimaryButton(
                        text = "Watch Class",
                        onClick = {
                            if (!SecurityUtils.openSafeUrl(context, day.videoUrl)) {
                                onNotify("No valid video link configured yet for Day ${day.dayNumber}.")
                            }
                        },
                        icon = Icons.Filled.PlayCircle,
                        modifier = Modifier.weight(1f),
                        testTag = "watch_class_video_button"
                    )
                    LexoraSecondaryButton(
                        text = "PDF Guide",
                        onClick = {
                            PdfGenerator.generateAndShareLessonPdf(context, day)
                                .onFailure { onNotify(it.message ?: "Could not export PDF.") }
                        },
                        icon = Icons.Filled.Download,
                        modifier = Modifier.weight(1f),
                        testTag = "download_day_pdf_button"
                    )
                }
            }

            // Teacher's Desk Notes
            item {
                EditorialCard(
                    containerColor = LexoraLavender.copy(alpha = 0.55f),
                    borderColor = LexoraBorderLavender
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "TEACHER'S DESK NOTES",
                            style = MaterialTheme.typography.labelSmall,
                            color = LexoraPrimaryPurple
                        )
                        Text(
                            text = day.classNotes,
                            style = MaterialTheme.typography.bodyLarge,
                            color = LexoraInk
                        )
                        Spacer(Modifier.height(4.dp))
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (!isCompleted) {
                                LexoraSecondaryButton(
                                    text = "Mark Lesson Read",
                                    onClick = {
                                        onMarkComplete()
                                        onNotify("Day ${day.dayNumber} marked complete.")
                                    },
                                    icon = Icons.Filled.CheckCircle,
                                    testTag = "mark_day_read_button"
                                )
                            } else {
                                Row(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(999.dp))
                                        .background(StatusGreenBg)
                                        .border(1.dp, StatusGreenBorder, RoundedCornerShape(999.dp))
                                        .padding(horizontal = 12.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Icon(Icons.Filled.CheckCircle, null, tint = StatusGreenText, modifier = Modifier.size(16.dp))
                                    Text("Lesson Completed", style = MaterialTheme.typography.labelMedium, color = StatusGreenText)
                                }
                            }
                        }
                    }
                }
            }

            // Day-Scoped AI Tutor Header
            item {
                Spacer(Modifier.height(4.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(LexoraPrimaryPurple),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Filled.School, null, tint = LexoraWhite, modifier = Modifier.size(20.dp))
                    }
                    Column {
                        Text(
                            text = "Day ${day.dayNumber} AI Grammar Tutor",
                            style = MaterialTheme.typography.titleMedium,
                            color = LexoraInk
                        )
                        Text(
                            text = "Warm 50-year veteran teacher · Scoped to ${day.cefrRange}",
                            style = MaterialTheme.typography.bodySmall,
                            color = LexoraInkMuted
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))
                FirebaseAiNoticeBanner()
            }

            // Quick prompts
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf("Give an example", "Common mistake", "Quick summary").forEach { prompt ->
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = LexoraSoftGrey,
                            border = BorderStroke(1.dp, LexoraBorder),
                            modifier = Modifier.clickable { onAskTutor(prompt) }
                        ) {
                            Text(
                                text = prompt,
                                style = MaterialTheme.typography.labelMedium,
                                color = LexoraInk,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                            )
                        }
                    }
                }
            }

            if (messages.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(LexoraSoftGrey)
                            .padding(16.dp)
                    ) {
                        Text(
                            text = "Ask me anything about Day ${day.dayNumber} (${day.title}). I will stay focused strictly on today's grammar rule and CEFR level.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = LexoraInkMuted
                        )
                    }
                }
            }

            items(messages, key = { it.id }) { msg ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = if (msg.isFromStudent) Arrangement.End else Arrangement.Start
                ) {
                    Box(
                        modifier = Modifier
                            .clip(
                                RoundedCornerShape(
                                    topStart = 16.dp,
                                    topEnd = 16.dp,
                                    bottomStart = if (msg.isFromStudent) 16.dp else 4.dp,
                                    bottomEnd = if (msg.isFromStudent) 4.dp else 16.dp
                                )
                            )
                            .background(if (msg.isFromStudent) LexoraPrimaryPurple else LexoraLavender)
                            .border(
                                1.dp,
                                if (msg.isFromStudent) LexoraPrimaryPurple else LexoraBorderLavender,
                                RoundedCornerShape(
                                    topStart = 16.dp,
                                    topEnd = 16.dp,
                                    bottomStart = if (msg.isFromStudent) 16.dp else 4.dp,
                                    bottomEnd = if (msg.isFromStudent) 4.dp else 16.dp
                                )
                            )
                            .padding(horizontal = 14.dp, vertical = 12.dp)
                            .fillMaxWidth(0.88f)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            if (!msg.isFromStudent && msg.isSampleMode) {
                                Text(
                                    text = "SAMPLE TUTOR REPLY",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = LexoraPrimaryPurple
                                )
                            }
                            Text(
                                text = msg.message,
                                style = MaterialTheme.typography.bodyMedium,
                                color = if (msg.isFromStudent) LexoraWhite else LexoraInk
                            )
                        }
                    }
                }
            }

            if (isThinking) {
                item {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(vertical = 4.dp)
                    ) {
                        CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp, color = LexoraPrimaryPurple)
                        Text("Your teacher is composing a reply…", style = MaterialTheme.typography.bodySmall, color = LexoraInkMuted)
                    }
                }
            }
        }

        // Composer
        Surface(
            color = LexoraWhite,
            shadowElevation = 4.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = tutorInput,
                    onValueChange = { tutorInput = it },
                    placeholder = { Text("Ask about Day ${day.dayNumber}…") },
                    maxLines = 3,
                    shape = RoundedCornerShape(14.dp),
                    colors = lexoraFieldColors(),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("tutor_message_input")
                )
                IconButton(
                    onClick = {
                        val trimmed = tutorInput.trim()
                        if (trimmed.isNotEmpty() && !isThinking) {
                            onAskTutor(trimmed)
                            tutorInput = ""
                        }
                    },
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(LexoraPrimaryPurple)
                        .testTag("tutor_send_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.Send,
                        contentDescription = "Send question",
                        tint = LexoraWhite,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun WorksheetTabContent(
    day: LessonDayEntity,
    onExplainWorksheet: suspend (com.example.data.model.WorksheetQuestion, Int) -> WorksheetFeedback,
    onCompleteWorksheet: (Int, Int) -> Unit
) {
    val scope = rememberCoroutineScope()
    var shuffleKey by remember { mutableIntStateOf(0) }
    val questions = remember(day.worksheetData, shuffleKey) {
        val decoded = WorksheetCodec.decode(day.worksheetData)
        if (shuffleKey == 0) decoded else decoded.shuffled()
    }
    val selections = remember(shuffleKey) { mutableStateMapOf<Int, Int>() }
    val feedbacks = remember(shuffleKey) { mutableStateMapOf<Int, WorksheetFeedback>() }
    var submitted by remember(shuffleKey) { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            FirebaseAiNoticeBanner()
            Spacer(Modifier.height(10.dp))
            Text(
                text = "Day ${day.dayNumber} Practice Worksheet",
                style = MaterialTheme.typography.headlineMedium,
                color = LexoraInk
            )
            Text(
                text = "Select an answer for instant teacher-style explanation and fix tips.",
                style = MaterialTheme.typography.bodyMedium,
                color = LexoraInkMuted
            )
        }

        if (questions.isEmpty()) {
            item {
                EditorialCard {
                    Text(
                        text = "No worksheet questions configured for this day yet. Admin can add them inside the Curriculum Editor.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = LexoraInkMuted
                    )
                }
            }
        }

        questions.forEachIndexed { qIdx, q ->
            item(key = "ws_${shuffleKey}_$qIdx") {
                val chosen = selections[qIdx]
                val fb = feedbacks[qIdx]
                EditorialCard {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = "QUESTION ${qIdx + 1}",
                            style = MaterialTheme.typography.labelSmall,
                            color = LexoraPrimaryPurple
                        )
                        Text(
                            text = q.prompt,
                            style = MaterialTheme.typography.titleMedium,
                            color = LexoraInk
                        )

                        q.options.forEachIndexed { optIdx, optionText ->
                            val isSelected = chosen == optIdx
                            val isRightOpt = fb != null && optIdx == q.correctIndex
                            val isWrongChoice = fb != null && isSelected && optIdx != q.correctIndex

                            val bg = when {
                                isRightOpt -> StatusGreenBg
                                isWrongChoice -> StatusRedBg
                                isSelected -> LexoraLavender
                                else -> LexoraSoftGrey
                            }
                            val border = when {
                                isRightOpt -> StatusGreenBorder
                                isWrongChoice -> StatusRedBorder
                                isSelected -> LexoraPrimaryPurple
                                else -> LexoraBorder
                            }
                            val textColor = when {
                                isRightOpt -> StatusGreenText
                                isWrongChoice -> StatusRedText
                                else -> LexoraInk
                            }

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(bg)
                                    .border(1.dp, border, RoundedCornerShape(12.dp))
                                    .clickable {
                                        selections[qIdx] = optIdx
                                        scope.launch {
                                            feedbacks[qIdx] = onExplainWorksheet(q, optIdx)
                                        }
                                    }
                                    .padding(horizontal = 14.dp, vertical = 14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text(
                                    text = ('A' + optIdx).toString(),
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = textColor
                                )
                                Text(
                                    text = optionText,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = textColor,
                                    modifier = Modifier.weight(1f)
                                )
                                if (isRightOpt) {
                                    Icon(Icons.Filled.CheckCircle, "Correct", tint = StatusGreenText, modifier = Modifier.size(18.dp))
                                } else if (isWrongChoice) {
                                    Icon(Icons.Filled.ErrorOutline, "Incorrect", tint = StatusRedText, modifier = Modifier.size(18.dp))
                                }
                            }
                        }

                        AnimatedVisibility(visible = fb != null) {
                            fb?.let {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(if (it.isCorrect) StatusGreenBg else StatusRedBg)
                                        .border(1.dp, if (it.isCorrect) StatusGreenBorder else StatusRedBorder, RoundedCornerShape(12.dp))
                                        .padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = if (it.isCorrect) "TEACHER FEEDBACK · CORRECT" else "TEACHER FEEDBACK · FIX IT",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (it.isCorrect) StatusGreenText else StatusRedText
                                    )
                                    Text(
                                        text = it.explanation,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = LexoraInk
                                    )
                                    Text(
                                        text = it.fixTip,
                                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                                        color = if (it.isCorrect) StatusGreenText else StatusRedText
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        if (questions.isNotEmpty()) {
            item {
                val correctCount = questions.indices.count { selections[it] == questions[it].correctIndex }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    LexoraPrimaryButton(
                        text = if (submitted) "Saved: $correctCount/${questions.size}" else "Save Progress",
                        onClick = {
                            submitted = true
                            onCompleteWorksheet(correctCount, questions.size)
                        },
                        enabled = selections.size == questions.size,
                        icon = Icons.Filled.CheckCircle,
                        modifier = Modifier.weight(1f),
                        testTag = "save_worksheet_button"
                    )
                    LexoraSecondaryButton(
                        text = "Try Again",
                        onClick = { shuffleKey++ },
                        icon = Icons.Filled.Refresh,
                        testTag = "retry_worksheet_button"
                    )
                }
            }
        }
    }
}
