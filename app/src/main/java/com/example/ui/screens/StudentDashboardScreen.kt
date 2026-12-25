package com.example.ui.screens

import androidx.compose.animation.core.animateFloatAsState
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.LessonDayEntity
import com.example.data.local.StudentEntity
import com.example.ui.components.EditorialCard
import com.example.ui.components.LexoraLogoLockup
import com.example.ui.components.LexoraPrimaryButton
import com.example.ui.components.LexoraSecondaryButton
import com.example.ui.theme.LexoraBorder
import com.example.ui.theme.LexoraBorderLavender
import com.example.ui.theme.LexoraInk
import com.example.ui.theme.LexoraInkMuted
import com.example.ui.theme.LexoraLavender
import com.example.ui.theme.LexoraPrimaryPurple
import com.example.ui.theme.LexoraSecondaryPurple
import com.example.ui.theme.LexoraSoftGrey
import com.example.ui.theme.LexoraWhite
import com.example.ui.theme.StatusGreenBg
import com.example.ui.theme.StatusGreenBorder
import com.example.ui.theme.StatusGreenText
import com.example.ui.theme.StatusRedBg
import com.example.ui.theme.StatusRedBorder
import com.example.ui.theme.StatusRedText
import com.example.util.SecurityUtils

@Composable
fun StudentPortalScreen(
    activeStudent: StudentEntity?,
    lessonDays: List<LessonDayEntity>,
    nowMillis: Long,
    unlockedCountProvider: (StudentEntity, Long) -> Int,
    millisUntilUnlockProvider: (StudentEntity, Int, Long) -> Long,
    onLogin: (String, String, (String) -> Unit) -> Unit,
    onLogout: () -> Unit,
    onGetPasswordClick: () -> Unit,
    onOpenDay: (Int) -> Unit,
    onOpenFinalExam: () -> Unit,
    onOpenCertificate: () -> Unit
) {
    if (activeStudent == null) {
        StudentLoginView(
            onLogin = onLogin,
            onGetPasswordClick = onGetPasswordClick
        )
    } else {
        StudentDashboardView(
            student = activeStudent,
            lessonDays = lessonDays,
            nowMillis = nowMillis,
            unlockedDayCount = unlockedCountProvider(activeStudent, nowMillis),
            millisUntilUnlock = { day -> millisUntilUnlockProvider(activeStudent, day, nowMillis) },
            onLogout = onLogout,
            onOpenDay = onOpenDay,
            onOpenFinalExam = onOpenFinalExam,
            onOpenCertificate = onOpenCertificate
        )
    }
}

@Composable
private fun StudentLoginView(
    onLogin: (String, String, (String) -> Unit) -> Unit,
    onGetPasswordClick: () -> Unit
) {
    var name by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var showPassword by remember { mutableStateOf(false) }
    var errorMsg by remember { mutableStateOf<String?>(null) }
    var loading by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(LexoraWhite)
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 520.dp)
                .align(Alignment.TopCenter)
                .statusBarsPadding(),
            contentPadding = PaddingValues(horizontal = 24.dp, vertical = 28.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            item {
                LexoraLogoLockup(iconSize = 28.dp, fontSizeSp = 22f)
                Spacer(Modifier.height(22.dp))
                Text(
                    text = "STUDENT ACCESS",
                    style = MaterialTheme.typography.labelSmall,
                    color = LexoraPrimaryPurple
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "Sign in to your 30-day studio",
                    style = MaterialTheme.typography.headlineLarge,
                    color = LexoraInk
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "Enter only the Name and Password issued to you by our team. No staff ID is needed.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = LexoraInkMuted
                )
            }

            item {
                EditorialCard {
                    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        OutlinedTextField(
                            value = name,
                            onValueChange = { name = it; errorMsg = null },
                            label = { Text("Full Name") },
                            placeholder = { Text("e.g. Amina Farooq") },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            colors = lexoraFieldColors(),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("student_name_input")
                        )
                        OutlinedTextField(
                            value = password,
                            onValueChange = { password = it; errorMsg = null },
                            label = { Text("Password") },
                            placeholder = { Text("Enter your assigned password") },
                            singleLine = true,
                            visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                            trailingIcon = {
                                IconButton(onClick = { showPassword = !showPassword }) {
                                    Icon(
                                        imageVector = if (showPassword) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                                        contentDescription = if (showPassword) "Hide password" else "Show password",
                                        tint = LexoraInkMuted
                                    )
                                }
                            },
                            shape = RoundedCornerShape(14.dp),
                            colors = lexoraFieldColors(),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("student_password_input")
                        )

                        if (errorMsg != null) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(StatusRedBg)
                                    .border(1.dp, StatusRedBorder, RoundedCornerShape(10.dp))
                                    .padding(horizontal = 12.dp, vertical = 10.dp)
                            ) {
                                Text(
                                    text = errorMsg.orEmpty(),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = StatusRedText
                                )
                            }
                        }

                        Spacer(Modifier.height(4.dp))
                        LexoraPrimaryButton(
                            text = "Open Dashboard",
                            onClick = {
                                loading = true
                                errorMsg = null
                                onLogin(name, password) { err ->
                                    loading = false
                                    errorMsg = err
                                }
                            },
                            loading = loading,
                            icon = Icons.AutoMirrored.Rounded.ArrowForward,
                            modifier = Modifier.fillMaxWidth(),
                            testTag = "student_login_button"
                        )
                        LexoraSecondaryButton(
                            text = "Get Your Password",
                            onClick = onGetPasswordClick,
                            icon = Icons.Filled.Key,
                            modifier = Modifier.fillMaxWidth(),
                            testTag = "login_get_password_button"
                        )
                    }
                }
            }

            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(LexoraSoftGrey)
                        .border(1.dp, LexoraBorder, RoundedCornerShape(16.dp))
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "PREVIEW ACCOUNTS",
                        style = MaterialTheme.typography.labelSmall,
                        color = LexoraPrimaryPurple
                    )
                    Text(
                        text = "Day 1–30 Unlocked (Exam Ready): Amina Farooq / lexora123",
                        style = MaterialTheme.typography.bodySmall,
                        color = LexoraInkMuted
                    )
                    Text(
                        text = "Day 1–3 Drip Active: Rohan Kulkarni / learn2027",
                        style = MaterialTheme.typography.bodySmall,
                        color = LexoraInkMuted
                    )
                }
            }
        }
    }
}

@Composable
private fun StudentDashboardView(
    student: StudentEntity,
    lessonDays: List<LessonDayEntity>,
    nowMillis: Long,
    unlockedDayCount: Int,
    millisUntilUnlock: (Int) -> Long,
    onLogout: () -> Unit,
    onOpenDay: (Int) -> Unit,
    onOpenFinalExam: () -> Unit,
    onOpenCertificate: () -> Unit
) {
    val completedSet = remember(student.completedDaysCsv) { student.completedDaysSet() }
    val progressFloat = (completedSet.size / 30f).coerceIn(0f, 1f)
    val animatedProgress by animateFloatAsState(targetValue = progressFloat, label = "course_progress")
    val examUnlocked = unlockedDayCount >= 30 || completedSet.size >= 30
    val groupedPhases = remember(lessonDays) {
        lessonDays.groupBy { it.phaseNumber }.toSortedMap()
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(LexoraWhite)
            .statusBarsPadding(),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 18.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Header Row
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "WELCOME BACK",
                        style = MaterialTheme.typography.labelSmall,
                        color = LexoraPrimaryPurple
                    )
                    Text(
                        text = student.name,
                        style = MaterialTheme.typography.headlineMedium,
                        color = LexoraInk,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                TextButton(
                    onClick = onLogout,
                    modifier = Modifier.testTag("student_logout_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.Logout,
                        contentDescription = "Sign out",
                        tint = LexoraInkMuted,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text("Sign Out", color = LexoraInkMuted, style = MaterialTheme.typography.labelLarge)
                }
            }
        }

        // Progress Overview Strip
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .background(
                        Brush.linearGradient(
                            colors = listOf(LexoraPrimaryPurple, LexoraSecondaryPurple)
                        )
                    )
                    .padding(20.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "30-Day Grammar Journey",
                                style = MaterialTheme.typography.titleMedium,
                                color = LexoraWhite
                            )
                            Text(
                                text = "${completedSet.size} of 30 completed · $unlockedDayCount unlocked",
                                style = MaterialTheme.typography.bodySmall,
                                color = LexoraWhite.copy(alpha = 0.88f)
                            )
                        }
                        Text(
                            text = "${(progressFloat * 100).toInt()}%",
                            style = MaterialTheme.typography.headlineMedium,
                            color = LexoraWhite
                        )
                    }
                    LinearProgressIndicator(
                        progress = { animatedProgress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(999.dp)),
                        color = LexoraWhite,
                        trackColor = LexoraWhite.copy(alpha = 0.28f)
                    )
                }
            }
        }

        // Top Final Exam Card (Locked until 30 days complete)
        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("final_exam_banner"),
                shape = RoundedCornerShape(20.dp),
                color = if (student.examPassed) StatusGreenBg else if (examUnlocked) LexoraLavender else LexoraSoftGrey,
                border = BorderStroke(
                    1.2.dp,
                    if (student.examPassed) StatusGreenBorder else if (examUnlocked) LexoraBorderLavender else LexoraBorder
                )
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(
                                    if (student.examPassed) StatusGreenText
                                    else if (examUnlocked) LexoraPrimaryPurple
                                    else LexoraBorder
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = when {
                                    student.examPassed -> Icons.Filled.WorkspacePremium
                                    examUnlocked -> Icons.Filled.EmojiEvents
                                    else -> Icons.Filled.Lock
                                },
                                contentDescription = null,
                                tint = LexoraWhite,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = when {
                                    student.examPassed -> "Certificate Unlocked"
                                    examUnlocked -> "Final Exam Ready"
                                    else -> "Final Exam Locked"
                                },
                                style = MaterialTheme.typography.titleMedium,
                                color = if (student.examPassed) StatusGreenText else LexoraInk
                            )
                            Text(
                                text = when {
                                    student.examPassed -> "Passed with ${student.examScorePercent}% · ID ${student.certificateId}"
                                    examUnlocked -> "Timed assessment · 30% pass threshold for verified PDF certificate"
                                    else -> "Unlocks automatically once all 30 daily lessons are complete ($unlockedDayCount/30 unlocked)."
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = LexoraInkMuted
                            )
                        }
                    }

                    if (student.examPassed) {
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            LexoraPrimaryButton(
                                text = "View Certificate",
                                onClick = onOpenCertificate,
                                icon = Icons.Filled.WorkspacePremium,
                                modifier = Modifier.weight(1f),
                                testTag = "open_certificate_button"
                            )
                            LexoraSecondaryButton(
                                text = "Retake Exam",
                                onClick = onOpenFinalExam,
                                testTag = "retake_exam_button"
                            )
                        }
                    } else if (examUnlocked) {
                        LexoraPrimaryButton(
                            text = "Start Final Exam",
                            onClick = onOpenFinalExam,
                            icon = Icons.Filled.PlayArrow,
                            modifier = Modifier.fillMaxWidth(),
                            testTag = "start_final_exam_button"
                        )
                    }
                }
            }
        }

        // 30-Day Syllabus Grid grouped by Phase
        groupedPhases.forEach { (phaseNum, days) ->
            item(key = "dash_phase_$phaseNum") {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "PHASE $phaseNum",
                            style = MaterialTheme.typography.labelSmall,
                            color = LexoraPrimaryPurple
                        )
                        Text(
                            text = days.firstOrNull()?.phaseTitle.orEmpty(),
                            style = MaterialTheme.typography.titleSmall,
                            color = LexoraInk,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    days.forEach { day ->
                        val isUnlocked = day.dayNumber <= unlockedDayCount
                        val isDone = completedSet.contains(day.dayNumber)
                        val isNextUp = isUnlocked && !isDone && day.dayNumber == (completedSet.maxOrNull()?.plus(1) ?: 1)
                        val waitMs = if (!isUnlocked) millisUntilUnlock(day.dayNumber) else 0L

                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .alpha(if (isUnlocked) 1f else 0.72f)
                                .testTag("day_button_${day.dayNumber}"),
                            shape = RoundedCornerShape(16.dp),
                            color = when {
                                isDone -> StatusGreenBg.copy(alpha = 0.65f)
                                isNextUp -> LexoraLavender
                                else -> LexoraWhite
                            },
                            border = BorderStroke(
                                if (isNextUp) 1.5.dp else 1.dp,
                                when {
                                    isDone -> StatusGreenBorder
                                    isNextUp -> LexoraPrimaryPurple
                                    else -> LexoraBorder
                                }
                            )
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable(enabled = isUnlocked) { onOpenDay(day.dayNumber) }
                                    .padding(horizontal = 14.dp, vertical = 14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(
                                            when {
                                                isDone -> StatusGreenText
                                                isNextUp -> LexoraPrimaryPurple
                                                isUnlocked -> LexoraLavender
                                                else -> LexoraSoftGrey
                                            }
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    when {
                                        isDone -> Icon(Icons.Filled.CheckCircle, "Completed", tint = LexoraWhite, modifier = Modifier.size(20.dp))
                                        !isUnlocked -> Icon(Icons.Filled.Lock, "Locked", tint = LexoraInkMuted, modifier = Modifier.size(18.dp))
                                        else -> Text(
                                            text = day.dayNumber.toString().padStart(2, '0'),
                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                            color = if (isNextUp) LexoraWhite else LexoraPrimaryPurple
                                        )
                                    }
                                }

                                Column(modifier = Modifier.weight(1f)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(
                                            text = "Day ${day.dayNumber}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (isDone) StatusGreenText else LexoraPrimaryPurple
                                        )
                                        Text(
                                            text = "[${day.cefrRange}]",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = LexoraInkMuted
                                        )
                                    }
                                    Text(
                                        text = day.title,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = LexoraInk,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    if (!isUnlocked && waitMs > 0L) {
                                        Text(
                                            text = "Unlocks in ${SecurityUtils.formatDuration(waitMs)}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = LexoraInkMuted
                                        )
                                    }
                                }

                                if (isUnlocked) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                        contentDescription = "Open Day ${day.dayNumber}",
                                        tint = if (isDone) StatusGreenText else LexoraPrimaryPurple,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun lexoraFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = LexoraPrimaryPurple,
    unfocusedBorderColor = LexoraBorder,
    focusedLabelColor = LexoraPrimaryPurple,
    unfocusedLabelColor = LexoraInkMuted,
    focusedContainerColor = LexoraWhite,
    unfocusedContainerColor = LexoraSoftGrey,
    cursorColor = LexoraPrimaryPurple,
    focusedTextColor = LexoraInk,
    unfocusedTextColor = LexoraInk
)
