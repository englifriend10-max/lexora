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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.local.ContactChannelEntity
import com.example.data.local.ExamAttemptEntity
import com.example.data.local.FinalExamQuestionEntity
import com.example.data.local.LessonDayEntity
import com.example.data.local.StaffMemberEntity
import com.example.data.local.StudentEntity
import com.example.data.model.DispatchStatus
import com.example.ui.components.EditorialCard
import com.example.ui.components.IdBadge
import com.example.ui.components.LexoraPrimaryButton
import com.example.ui.components.LexoraSecondaryButton
import com.example.ui.components.LexoraTopBar
import com.example.ui.components.StatusPill
import com.example.ui.theme.LexoraBorder
import com.example.ui.theme.LexoraBorderLavender
import com.example.ui.theme.LexoraInk
import com.example.ui.theme.LexoraInkMuted
import com.example.ui.theme.LexoraLavender
import com.example.ui.theme.LexoraPrimaryPurple
import com.example.ui.theme.LexoraSoftGrey
import com.example.ui.theme.LexoraWhite
import com.example.ui.theme.StatusGreenText
import com.example.ui.theme.StatusRedBg
import com.example.ui.theme.StatusRedBorder
import com.example.ui.theme.StatusRedText

@Composable
fun AdminGateScreen(
    onUnlock: (String, (String) -> Unit) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    var password by remember { mutableStateOf("") }
    var showPass by remember { mutableStateOf(false) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(LexoraWhite)
            .navigationBarsPadding()
    ) {
        LexoraTopBar(title = "Admin Portal", subtitle = "Protected access", onBack = onBack)
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            verticalArrangement = Arrangement.Center
        ) {
            EditorialCard {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Icon(Icons.Filled.Lock, null, tint = LexoraPrimaryPurple, modifier = Modifier.size(30.dp))
                    Text("Administrator Sign-In", style = MaterialTheme.typography.headlineMedium, color = LexoraInk)
                    Text(
                        text = "Enter the administrator password to manage curriculum, exams, contacts, security, and records.",
                        style = MaterialTheme.typography.bodySmall,
                        color = LexoraInkMuted
                    )
                    OutlinedTextField(
                        value = password,
                        onValueChange = { password = it; errorMsg = null },
                        label = { Text("Admin Password") },
                        singleLine = true,
                        visualTransformation = if (showPass) VisualTransformation.None else PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        trailingIcon = {
                            IconButton(onClick = { showPass = !showPass }) {
                                Icon(if (showPass) Icons.Filled.VisibilityOff else Icons.Filled.Visibility, "Toggle password")
                            }
                        },
                        shape = RoundedCornerShape(14.dp),
                        colors = lexoraFieldColors(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("admin_password_input")
                    )
                    if (errorMsg != null) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(StatusRedBg)
                                .border(1.dp, StatusRedBorder, RoundedCornerShape(10.dp))
                                .padding(10.dp)
                        ) {
                            Text(errorMsg.orEmpty(), style = MaterialTheme.typography.bodySmall, color = StatusRedText)
                        }
                    }
                    LexoraPrimaryButton(
                        text = "Unlock Admin Portal",
                        onClick = { onUnlock(password) { errorMsg = it } },
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "admin_unlock_button"
                    )
                }
            }
        }
    }
}

@Composable
fun AdminPortalScreen(
    lessonDays: List<LessonDayEntity>,
    examQuestions: List<FinalExamQuestionEntity>,
    examAttempts: List<ExamAttemptEntity>,
    examTimerMinutes: Int,
    examPassPercent: Int,
    contacts: List<ContactChannelEntity>,
    allStaff: List<StaffMemberEntity>,
    marketingStaff: List<StaffMemberEntity>,
    allStudents: List<StudentEntity>,
    onSaveLessonDay: (LessonDayEntity) -> Unit,
    onSaveExamSettings: (Int, Int, (Result<Unit>) -> Unit) -> Unit,
    onSaveExamQuestion: (FinalExamQuestionEntity) -> Unit,
    onDeleteExamQuestion: (Long) -> Unit,
    onGradeAttempt: (ExamAttemptEntity, Int) -> Unit,
    onSaveContact: (ContactChannelEntity, (Result<Unit>) -> Unit) -> Unit,
    onDeleteContact: (Long) -> Unit,
    onChangeAdminPassword: (String, (Result<Unit>) -> Unit) -> Unit,
    onSaveStaff: (Long, String, String, String, String, String, Boolean, (Result<Unit>) -> Unit) -> Unit,
    onDeleteStaff: (Long) -> Unit,
    onNotify: (String) -> Unit,
    onLockAndExit: () -> Unit
) {
    BackHandler(onBack = onLockAndExit)
    var selectedModule by remember { mutableIntStateOf(0) }
    val modules = listOf(
        "Curriculum",
        "Final Exam",
        "Contacts",
        "Security",
        "Students & Proofs",
        "Marketing Staff"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(LexoraWhite)
            .navigationBarsPadding()
    ) {
        LexoraTopBar(
            title = "Admin Portal",
            subtitle = "6 management modules",
            onBack = onLockAndExit,
            trailing = {
                TextButton(onClick = onLockAndExit) {
                    Text("Lock", color = StatusRedText)
                }
            }
        )

        LazyRow(
            modifier = Modifier
                .fillMaxWidth()
                .background(LexoraSoftGrey)
                .padding(vertical = 10.dp),
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(modules.size) { idx ->
                val active = selectedModule == idx
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = if (active) LexoraPrimaryPurple else LexoraWhite,
                    border = BorderStroke(1.dp, if (active) LexoraPrimaryPurple else LexoraBorder),
                    modifier = Modifier
                        .clickable { selectedModule = idx }
                        .testTag("admin_module_$idx")
                ) {
                    Text(
                        text = modules[idx],
                        style = MaterialTheme.typography.labelLarge,
                        color = if (active) LexoraWhite else LexoraInk,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)
                    )
                }
            }
        }

        when (selectedModule) {
            0 -> AdminCurriculumModule(lessonDays, onSaveLessonDay)
            1 -> AdminExamModule(examQuestions, examAttempts, examTimerMinutes, examPassPercent, onSaveExamSettings, onSaveExamQuestion, onDeleteExamQuestion, onGradeAttempt, onNotify)
            2 -> AdminContactsModule(contacts, onSaveContact, onDeleteContact, onNotify)
            3 -> AdminSecurityModule(allStaff, onChangeAdminPassword, onSaveStaff, onDeleteStaff, onNotify)
            4 -> AdminStudentsProofsModule(allStudents)
            5 -> AdminMarketingStaffModule(marketingStaff, onSaveStaff, onDeleteStaff, onNotify)
        }
    }
}

@Composable
private fun AdminCurriculumModule(
    days: List<LessonDayEntity>,
    onSave: (LessonDayEntity) -> Unit
) {
    var editingDay by remember { mutableStateOf<LessonDayEntity?>(null) }

    editingDay?.let { day ->
        var videoUrl by remember(day) { mutableStateOf(day.videoUrl) }
        var pdfTitle by remember(day) { mutableStateOf(day.pdfTitle) }
        var notes by remember(day) { mutableStateOf(day.classNotes) }
        AlertDialog(
            onDismissRequest = { editingDay = null },
            containerColor = LexoraWhite,
            title = { Text("Edit Day ${day.dayNumber}", color = LexoraInk) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(value = videoUrl, onValueChange = { videoUrl = it }, label = { Text("Class Video URL") }, singleLine = true, colors = lexoraFieldColors(), modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = pdfTitle, onValueChange = { pdfTitle = it }, label = { Text("PDF Guide Title") }, singleLine = true, colors = lexoraFieldColors(), modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = notes, onValueChange = { notes = it }, label = { Text("Class Notes") }, minLines = 3, colors = lexoraFieldColors(), modifier = Modifier.fillMaxWidth())
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    onSave(day.copy(videoUrl = videoUrl.trim(), pdfTitle = pdfTitle.trim(), classNotes = notes.trim()))
                    editingDay = null
                }) { Text("Save", color = LexoraPrimaryPurple) }
            },
            dismissButton = {
                TextButton(onClick = { editingDay = null }) { Text("Cancel", color = LexoraInkMuted) }
            }
        )
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        items(days, key = { it.dayNumber }) { d ->
            EditorialCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Day ${d.dayNumber} · P${d.phaseNumber} · [${d.cefrRange}]", style = MaterialTheme.typography.labelSmall, color = LexoraPrimaryPurple)
                        Text(d.title, style = MaterialTheme.typography.titleSmall, color = LexoraInk)
                        Text(d.summary, style = MaterialTheme.typography.bodySmall, color = LexoraInkMuted, maxLines = 2)
                    }
                    IconButton(onClick = { editingDay = d }) {
                        Icon(Icons.Filled.Edit, "Edit Day ${d.dayNumber}", tint = LexoraPrimaryPurple)
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminExamModule(
    questions: List<FinalExamQuestionEntity>,
    attempts: List<ExamAttemptEntity>,
    timerMinutes: Int,
    passPercent: Int,
    onSaveSettings: (Int, Int, (Result<Unit>) -> Unit) -> Unit,
    onSaveQuestion: (FinalExamQuestionEntity) -> Unit,
    onDeleteQuestion: (Long) -> Unit,
    onGradeAttempt: (ExamAttemptEntity, Int) -> Unit,
    onNotify: (String) -> Unit
) {
    var timerInput by remember(timerMinutes) { mutableStateOf(timerMinutes.toString()) }
    var passInput by remember(passPercent) { mutableStateOf(passPercent.toString()) }
    var newPrompt by remember { mutableStateOf("") }
    var newOptions by remember { mutableStateOf("Option A||Option B||Option C||Option D") }
    var newCorrect by remember { mutableStateOf("0") }
    var newType by remember { mutableStateOf("MCQ") }
    var gradingAttempt by remember { mutableStateOf<ExamAttemptEntity?>(null) }
    var gradeScore by remember { mutableStateOf("80") }

    gradingAttempt?.let { att ->
        AlertDialog(
            onDismissRequest = { gradingAttempt = null },
            containerColor = LexoraWhite,
            title = { Text("Grade ${att.studentName}", color = LexoraInk) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (att.textResponse.isNotBlank()) {
                        Text(att.textResponse, style = MaterialTheme.typography.bodySmall, color = LexoraInkMuted)
                    }
                    OutlinedTextField(
                        value = gradeScore,
                        onValueChange = { gradeScore = it.filter(Char::isDigit) },
                        label = { Text("Final Score (%)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        colors = lexoraFieldColors(),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    val num = gradeScore.toIntOrNull() ?: att.scorePercent
                    onGradeAttempt(att, num)
                    gradingAttempt = null
                }) { Text("Save Grade", color = LexoraPrimaryPurple) }
            },
            dismissButton = {
                TextButton(onClick = { gradingAttempt = null }) { Text("Cancel", color = LexoraInkMuted) }
            }
        )
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            EditorialCard(containerColor = LexoraLavender.copy(alpha = 0.45f), borderColor = LexoraBorderLavender) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("EXAM SETTINGS", style = MaterialTheme.typography.labelSmall, color = LexoraPrimaryPurple)
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedTextField(value = timerInput, onValueChange = { timerInput = it.filter(Char::isDigit) }, label = { Text("Timer (min)") }, singleLine = true, colors = lexoraFieldColors(), modifier = Modifier.weight(1f))
                        OutlinedTextField(value = passInput, onValueChange = { passInput = it.filter(Char::isDigit) }, label = { Text("Pass (%)") }, singleLine = true, colors = lexoraFieldColors(), modifier = Modifier.weight(1f))
                    }
                    LexoraPrimaryButton(
                        text = "Save Settings",
                        icon = Icons.Filled.Save,
                        onClick = {
                            onSaveSettings(timerInput.toIntOrNull() ?: 15, passInput.toIntOrNull() ?: 30) { res ->
                                res.onSuccess { onNotify("Exam settings updated.") }
                                    .onFailure { onNotify(it.message ?: "Invalid values.") }
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }

        item {
            EditorialCard {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("ADD QUESTION", style = MaterialTheme.typography.labelSmall, color = LexoraPrimaryPurple)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("MCQ", "MULTI", "TEXT").forEach { t ->
                            val selected = newType == t
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = if (selected) LexoraPrimaryPurple else LexoraSoftGrey,
                                modifier = Modifier.clickable { newType = t }
                            ) {
                                Text(t, style = MaterialTheme.typography.labelMedium, color = if (selected) LexoraWhite else LexoraInk, modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp))
                            }
                        }
                    }
                    OutlinedTextField(value = newPrompt, onValueChange = { newPrompt = it }, label = { Text("Question Prompt") }, colors = lexoraFieldColors(), modifier = Modifier.fillMaxWidth())
                    if (newType != "TEXT") {
                        OutlinedTextField(value = newOptions, onValueChange = { newOptions = it }, label = { Text("Options (separated by ||)") }, colors = lexoraFieldColors(), modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(value = newCorrect, onValueChange = { newCorrect = it }, label = { Text("Correct Index (0-based, comma for MULTI)") }, colors = lexoraFieldColors(), modifier = Modifier.fillMaxWidth())
                    }
                    LexoraSecondaryButton(
                        text = "Add Question",
                        icon = Icons.Filled.Add,
                        onClick = {
                            if (newPrompt.isNotBlank()) {
                                onSaveQuestion(
                                    FinalExamQuestionEntity(
                                        type = newType,
                                        prompt = newPrompt.trim(),
                                        optionsCsv = if (newType == "TEXT") "" else newOptions.trim(),
                                        correctAnswer = newCorrect.trim(),
                                        points = 15,
                                        orderIndex = questions.size + 1
                                    )
                                )
                                newPrompt = ""
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }

        items(questions, key = { it.id }) { q ->
            EditorialCard {
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("${q.type} · ${q.points} pts", style = MaterialTheme.typography.labelSmall, color = LexoraPrimaryPurple)
                        Text(q.prompt, style = MaterialTheme.typography.bodyMedium, color = LexoraInk)
                    }
                    IconButton(onClick = { onDeleteQuestion(q.id) }) {
                        Icon(Icons.Filled.DeleteOutline, "Delete question", tint = StatusRedText)
                    }
                }
            }
        }

        if (attempts.isNotEmpty()) {
            item { Text("TEACHER GRADING QUEUE (${attempts.size})", style = MaterialTheme.typography.labelSmall, color = LexoraPrimaryPurple) }
            items(attempts, key = { it.id }) { att ->
                EditorialCard {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(att.studentName, style = MaterialTheme.typography.titleSmall, color = LexoraInk)
                            Text("${att.scorePercent}% · ${att.status}", style = MaterialTheme.typography.labelSmall, color = if (att.passed) StatusGreenText else StatusRedText)
                        }
                        if (att.textResponse.isNotBlank()) {
                            Text(att.textResponse, style = MaterialTheme.typography.bodySmall, color = LexoraInkMuted, maxLines = 3)
                        }
                        LexoraSecondaryButton(
                            text = "Adjust Grade",
                            onClick = {
                                gradingAttempt = att
                                gradeScore = att.scorePercent.toString()
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminContactsModule(
    contacts: List<ContactChannelEntity>,
    onSave: (ContactChannelEntity, (Result<Unit>) -> Unit) -> Unit,
    onDelete: (Long) -> Unit,
    onNotify: (String) -> Unit
) {
    var label by remember { mutableStateOf("") }
    var platform by remember { mutableStateOf("WHATSAPP") }
    var valueText by remember { mutableStateOf("") }
    var url by remember { mutableStateOf("https://") }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            EditorialCard(containerColor = LexoraLavender.copy(alpha = 0.45f), borderColor = LexoraBorderLavender) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("ADD CONTACT CHANNEL", style = MaterialTheme.typography.labelSmall, color = LexoraPrimaryPurple)
                    OutlinedTextField(value = label, onValueChange = { label = it }, label = { Text("Label (e.g. WhatsApp Desk)") }, singleLine = true, colors = lexoraFieldColors(), modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = platform, onValueChange = { platform = it.uppercase() }, label = { Text("Platform (WHATSAPP, INSTAGRAM, EMAIL…)") }, singleLine = true, colors = lexoraFieldColors(), modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = valueText, onValueChange = { valueText = it }, label = { Text("Display Value / Handle") }, singleLine = true, colors = lexoraFieldColors(), modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = url, onValueChange = { url = it }, label = { Text("Deep Link URL") }, singleLine = true, colors = lexoraFieldColors(), modifier = Modifier.fillMaxWidth())
                    LexoraPrimaryButton(
                        text = "Save Contact",
                        icon = Icons.Filled.Add,
                        onClick = {
                            onSave(ContactChannelEntity(label = label.trim(), platform = platform.trim(), valueText = valueText.trim(), url = url.trim())) { res ->
                                res.onSuccess {
                                    label = ""; valueText = ""; url = "https://"
                                    onNotify("Contact saved.")
                                }.onFailure { onNotify(it.message ?: "Invalid contact.") }
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
        items(contacts, key = { it.id }) { c ->
            EditorialCard {
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("${c.label} · ${c.platform}", style = MaterialTheme.typography.titleSmall, color = LexoraInk)
                        Text(c.valueText, style = MaterialTheme.typography.bodySmall, color = LexoraInkMuted)
                    }
                    IconButton(onClick = { onDelete(c.id) }) {
                        Icon(Icons.Filled.DeleteOutline, "Delete contact", tint = StatusRedText)
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminSecurityModule(
    allStaff: List<StaffMemberEntity>,
    onChangeAdminPassword: (String, (Result<Unit>) -> Unit) -> Unit,
    onSaveStaff: (Long, String, String, String, String, String, Boolean, (Result<Unit>) -> Unit) -> Unit,
    onDeleteStaff: (Long) -> Unit,
    onNotify: (String) -> Unit
) {
    var newAdminPass by remember { mutableStateOf("") }
    var code by remember { mutableStateOf("") }
    var name by remember { mutableStateOf("") }
    var role by remember { mutableStateOf("WORKING") }
    var idLabel by remember { mutableStateOf("") }
    var staffPass by remember { mutableStateOf("") }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            EditorialCard(containerColor = LexoraLavender.copy(alpha = 0.45f), borderColor = LexoraBorderLavender) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("CHANGE ADMIN PASSWORD", style = MaterialTheme.typography.labelSmall, color = LexoraPrimaryPurple)
                    OutlinedTextField(value = newAdminPass, onValueChange = { newAdminPass = it }, label = { Text("New Admin Password (min 6 chars)") }, singleLine = true, visualTransformation = PasswordVisualTransformation(), colors = lexoraFieldColors(), modifier = Modifier.fillMaxWidth())
                    LexoraPrimaryButton(
                        text = "Update Admin Secret",
                        icon = Icons.Filled.Lock,
                        onClick = {
                            onChangeAdminPassword(newAdminPass) { res ->
                                res.onSuccess {
                                    newAdminPass = ""
                                    onNotify("Admin password rotated and re-hashed.")
                                }.onFailure { onNotify(it.message ?: "Update failed.") }
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }

        item {
            EditorialCard {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("ADD / UPDATE STAFF CODE", style = MaterialTheme.typography.labelSmall, color = LexoraPrimaryPurple)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("WORKING", "MARKETING").forEach { r ->
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = if (role == r) LexoraPrimaryPurple else LexoraSoftGrey,
                                modifier = Modifier.clickable { role = r }
                            ) {
                                Text(r, style = MaterialTheme.typography.labelMedium, color = if (role == r) LexoraWhite else LexoraInk, modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp))
                            }
                        }
                    }
                    OutlinedTextField(value = code, onValueChange = { code = it.uppercase() }, label = { Text("Code (e.g. E or DLX)") }, singleLine = true, colors = lexoraFieldColors(), modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Name") }, singleLine = true, colors = lexoraFieldColors(), modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = idLabel, onValueChange = { idLabel = it }, label = { Text("Optional ID (blank = None)") }, singleLine = true, colors = lexoraFieldColors(), modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = staffPass, onValueChange = { staffPass = it }, label = { Text("Password") }, singleLine = true, colors = lexoraFieldColors(), modifier = Modifier.fillMaxWidth())
                    LexoraSecondaryButton(
                        text = "Save Staff Account",
                        icon = Icons.Filled.Add,
                        onClick = {
                            onSaveStaff(0L, code, name, role, idLabel, staffPass, true) { res ->
                                res.onSuccess {
                                    code = ""; name = ""; idLabel = ""; staffPass = ""
                                    onNotify("Staff account saved.")
                                }.onFailure { onNotify(it.message ?: "Error saving staff.") }
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }

        items(allStaff, key = { it.id }) { s ->
            EditorialCard {
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("${s.code} · ${s.name} (${s.role})", style = MaterialTheme.typography.titleSmall, color = LexoraInk)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                            IdBadge(s.staffIdLabel)
                            Text("Pass: ${s.password}", style = MaterialTheme.typography.labelSmall, color = LexoraInkMuted)
                        }
                    }
                    Switch(
                        checked = s.active,
                        onCheckedChange = { checked ->
                            onSaveStaff(s.id, s.code, s.name, s.role, s.staffIdLabel, s.password, checked) {}
                        },
                        colors = SwitchDefaults.colors(checkedTrackColor = LexoraPrimaryPurple)
                    )
                    IconButton(onClick = { onDeleteStaff(s.id) }) {
                        Icon(Icons.Filled.DeleteOutline, "Delete staff", tint = StatusRedText)
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminStudentsProofsModule(students: List<StudentEntity>) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                text = "Synced directly from Working Staff. Marketing↔Working Staff internal messages are intentionally excluded from Admin Portal.",
                style = MaterialTheme.typography.bodySmall,
                color = LexoraInkMuted
            )
        }
        items(students, key = { it.id }) { s ->
            EditorialCard {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(s.name, style = MaterialTheme.typography.titleMedium, color = LexoraInk)
                            IdBadge(s.studentCodeId)
                        }
                        if (s.examPassed) StatusPill(DispatchStatus.SUCCESS)
                    }
                    Text(
                        text = "Added by ${s.addedByStaffCode} · Days done: ${s.completedDaysSet().size}/30 · Exam: ${if (s.examPassed) "${s.examScorePercent}%" else "Pending"}",
                        style = MaterialTheme.typography.bodySmall,
                        color = LexoraInkMuted
                    )
                    if (s.proofImageUri.isNotBlank()) {
                        AsyncImage(
                            model = s.proofImageUri,
                            contentDescription = "Proof submission for ${s.name}",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(160.dp)
                                .clip(RoundedCornerShape(12.dp))
                        )
                    } else {
                        Text("No proof uploaded yet.", style = MaterialTheme.typography.labelSmall, color = LexoraInkMuted)
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminMarketingStaffModule(
    marketingStaff: List<StaffMemberEntity>,
    onSaveStaff: (Long, String, String, String, String, String, Boolean, (Result<Unit>) -> Unit) -> Unit,
    onDeleteStaff: (Long) -> Unit,
    onNotify: (String) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var code by remember { mutableStateOf("") }
    var idLabel by remember { mutableStateOf("") }
    var pass by remember { mutableStateOf("") }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            EditorialCard(containerColor = LexoraLavender.copy(alpha = 0.45f), borderColor = LexoraBorderLavender) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("PROVISION MARKETING STAFF", style = MaterialTheme.typography.labelSmall, color = LexoraPrimaryPurple)
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Full Name") }, singleLine = true, colors = lexoraFieldColors(), modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = code, onValueChange = { code = it.uppercase() }, label = { Text("Marketing Code (e.g. DLX)") }, singleLine = true, colors = lexoraFieldColors(), modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = idLabel, onValueChange = { idLabel = it }, label = { Text("Optional ID (defaults to None)") }, singleLine = true, colors = lexoraFieldColors(), modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = pass, onValueChange = { pass = it }, label = { Text("Password") }, singleLine = true, colors = lexoraFieldColors(), modifier = Modifier.fillMaxWidth())
                    LexoraPrimaryButton(
                        text = "Add Marketing Staff",
                        icon = Icons.Filled.Add,
                        onClick = {
                            onSaveStaff(0L, code, name, "MARKETING", idLabel, pass, true) { res ->
                                res.onSuccess {
                                    name = ""; code = ""; idLabel = ""; pass = ""
                                    onNotify("Marketing Staff provisioned.")
                                }.onFailure { onNotify(it.message ?: "Could not add staff.") }
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
        items(marketingStaff, key = { it.id }) { m ->
            EditorialCard {
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("${m.name} (${m.code})", style = MaterialTheme.typography.titleMedium, color = LexoraInk)
                        IdBadge(m.staffIdLabel)
                        Text("Password: ${m.password}", style = MaterialTheme.typography.labelSmall, color = LexoraInkMuted)
                    }
                    IconButton(onClick = { onDeleteStaff(m.id) }) {
                        Icon(Icons.Filled.DeleteOutline, "Remove marketing staff", tint = StatusRedText)
                    }
                }
            }
        }
    }
}
