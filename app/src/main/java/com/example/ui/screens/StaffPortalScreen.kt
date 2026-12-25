package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckBox
import androidx.compose.material.icons.filled.CheckBoxOutlineBlank
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.MarkEmailRead
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.AlertDialog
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
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.local.DispatchMessageEntity
import com.example.data.local.StaffMemberEntity
import com.example.data.local.StudentEntity
import com.example.data.model.DispatchCandidate
import com.example.data.model.DispatchStatus
import com.example.data.repository.LexoraRepository
import com.example.ui.components.EditorialCard
import com.example.ui.components.IdBadge
import com.example.ui.components.LexoraLogoLockup
import com.example.ui.components.LexoraPrimaryButton
import com.example.ui.components.LexoraSecondaryButton
import com.example.ui.components.StatusPill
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

@Composable
fun StaffPortalScreen(
    activeStaff: StaffMemberEntity?,
    allStudents: List<StudentEntity>,
    dispatchCandidates: List<DispatchCandidate>,
    workingInbox: List<DispatchMessageEntity>,
    marketingSent: List<DispatchMessageEntity>,
    onLogin: (String, String, String, (String) -> Unit) -> Unit,
    onLogout: () -> Unit,
    onAddStudent: (String, String, String, String, (Result<StudentEntity>) -> Unit) -> Unit,
    onDeleteStudent: (Long) -> Unit,
    onUpdateStudentId: (Long, String) -> Unit,
    onAttachStudentProof: (Long, Uri) -> Unit,
    onWorkingSet: (Long) -> Unit,
    onWorkingApprove: (Long, Uri) -> Unit,
    onSendDispatch: (String, List<DispatchCandidate>, (Result<DispatchMessageEntity>) -> Unit) -> Unit,
    onAcknowledgeSuccess: (Long) -> Unit,
    onNotify: (String) -> Unit
) {
    if (activeStaff == null) {
        StaffLoginView(onLogin = onLogin)
    } else if (activeStaff.role.equals("WORKING", ignoreCase = true)) {
        WorkingStaffWorkspace(
            staff = activeStaff,
            students = allStudents,
            inbox = workingInbox,
            onLogout = onLogout,
            onAddStudent = onAddStudent,
            onDeleteStudent = onDeleteStudent,
            onUpdateStudentId = onUpdateStudentId,
            onAttachStudentProof = onAttachStudentProof,
            onWorkingSet = onWorkingSet,
            onWorkingApprove = onWorkingApprove,
            onNotify = onNotify
        )
    } else {
        MarketingStaffWorkspace(
            staff = activeStaff,
            candidates = dispatchCandidates,
            sentMessages = marketingSent,
            onLogout = onLogout,
            onSendDispatch = onSendDispatch,
            onAcknowledgeSuccess = onAcknowledgeSuccess,
            onNotify = onNotify
        )
    }
}

@Composable
private fun StaffLoginView(
    onLogin: (String, String, String, (String) -> Unit) -> Unit
) {
    var selectedRole by remember { mutableStateOf("WORKING") }
    var code by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var showPass by remember { mutableStateOf(false) }
    var errorMsg by remember { mutableStateOf<String?>(null) }
    var loading by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(LexoraWhite)
            .statusBarsPadding(),
        contentPadding = PaddingValues(horizontal = 24.dp, vertical = 28.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        item {
            LexoraLogoLockup(iconSize = 28.dp, fontSizeSp = 22f)
            Spacer(Modifier.height(20.dp))
            Text("INTERNAL OPERATIONS", style = MaterialTheme.typography.labelSmall, color = LexoraPrimaryPurple)
            Text("Staff Portal", style = MaterialTheme.typography.headlineLarge, color = LexoraInk)
            Text(
                text = "Role, code, and password gated workspace for Working Staff and Marketing Staff.",
                style = MaterialTheme.typography.bodyMedium,
                color = LexoraInkMuted
            )
        }

        item {
            EditorialCard {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(LexoraSoftGrey)
                            .padding(4.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        listOf("WORKING" to "Working Staff", "MARKETING" to "Marketing Staff").forEach { (role, label) ->
                            val selected = selectedRole == role
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (selected) LexoraPrimaryPurple else LexoraSoftGrey)
                                    .clickable { selectedRole = role; errorMsg = null }
                                    .padding(vertical = 12.dp)
                                    .testTag("staff_role_${role.lowercase()}"),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (selected) LexoraWhite else LexoraInkMuted
                                )
                            }
                        }
                    }

                    OutlinedTextField(
                        value = code,
                        onValueChange = { code = it.uppercase(); errorMsg = null },
                        label = { Text(if (selectedRole == "WORKING") "Working Code (e.g. A, B, C, D)" else "Marketing Code (e.g. ALX, BLX)") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        colors = lexoraFieldColors(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("staff_code_input")
                    )

                    OutlinedTextField(
                        value = password,
                        onValueChange = { password = it; errorMsg = null },
                        label = { Text("Password") },
                        singleLine = true,
                        visualTransformation = if (showPass) VisualTransformation.None else PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        trailingIcon = {
                            IconButton(onClick = { showPass = !showPass }) {
                                Icon(
                                    imageVector = if (showPass) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                                    contentDescription = "Toggle password",
                                    tint = LexoraInkMuted
                                )
                            }
                        },
                        shape = RoundedCornerShape(14.dp),
                        colors = lexoraFieldColors(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("staff_password_input")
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
                        text = "Enter Portal",
                        onClick = {
                            loading = true
                            errorMsg = null
                            onLogin(code, password, selectedRole) { err ->
                                loading = false
                                errorMsg = err
                            }
                        },
                        loading = loading,
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "staff_login_button"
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
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Text("SEEDED STAFF CODES", style = MaterialTheme.typography.labelSmall, color = LexoraPrimaryPurple)
                Text("Working: A / workA2027 · B / workB2027 · C / workC2027 · D / workD2027", style = MaterialTheme.typography.bodySmall, color = LexoraInkMuted)
                Text("Marketing: ALX / mktALX2027 · BLX / mktBLX2027 · CLX / mktCLX2027", style = MaterialTheme.typography.bodySmall, color = LexoraInkMuted)
            }
        }
    }
}

@Composable
private fun WorkingStaffWorkspace(
    staff: StaffMemberEntity,
    students: List<StudentEntity>,
    inbox: List<DispatchMessageEntity>,
    onLogout: () -> Unit,
    onAddStudent: (String, String, String, String, (Result<StudentEntity>) -> Unit) -> Unit,
    onDeleteStudent: (Long) -> Unit,
    onUpdateStudentId: (Long, String) -> Unit,
    onAttachStudentProof: (Long, Uri) -> Unit,
    onWorkingSet: (Long) -> Unit,
    onWorkingApprove: (Long, Uri) -> Unit,
    onNotify: (String) -> Unit
) {
    var tabIndex by remember { mutableIntStateOf(0) }
    val tabs = listOf("Students", "Inbox (${inbox.size})", "Proofs")
    var pendingProofStudentId by remember { mutableStateOf<Long?>(null) }
    var pendingApproveMessageId by remember { mutableStateOf<Long?>(null) }

    val studentProofPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        val id = pendingProofStudentId
        if (uri != null && id != null) {
            onAttachStudentProof(id, uri)
        }
        pendingProofStudentId = null
    }

    val approveProofPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        val msgId = pendingApproveMessageId
        if (uri != null && msgId != null) {
            onWorkingApprove(msgId, uri)
        }
        pendingApproveMessageId = null
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(LexoraWhite)
            .statusBarsPadding()
    ) {
        StaffHeader(
            title = "Working Staff · Code ${staff.code}",
            subtitle = staff.name,
            onLogout = onLogout
        )
        TabRow(
            selectedTabIndex = tabIndex,
            containerColor = LexoraWhite,
            contentColor = LexoraPrimaryPurple,
            indicator = { TabRowDefaults.SecondaryIndicator(Modifier.tabIndicatorOffset(it[tabIndex]), color = LexoraPrimaryPurple, height = 3.dp) }
        ) {
            tabs.forEachIndexed { idx, label ->
                Tab(
                    selected = tabIndex == idx,
                    onClick = { tabIndex = idx },
                    text = { Text(label, style = MaterialTheme.typography.labelLarge, color = if (tabIndex == idx) LexoraPrimaryPurple else LexoraInkMuted) }
                )
            }
        }

        when (tabIndex) {
            0 -> WorkingStudentsTab(
                staffCode = staff.code,
                students = students,
                onAddStudent = onAddStudent,
                onDeleteStudent = onDeleteStudent,
                onUpdateStudentId = onUpdateStudentId,
                onNotify = onNotify
            )
            1 -> WorkingInboxTab(
                inbox = inbox,
                onSet = onWorkingSet,
                onApproveWithProof = { msgId ->
                    pendingApproveMessageId = msgId
                    approveProofPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                }
            )
            2 -> WorkingProofsTab(
                students = students,
                onUploadProof = { studentId ->
                    pendingProofStudentId = studentId
                    studentProofPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                }
            )
        }
    }
}

@Composable
private fun WorkingStudentsTab(
    staffCode: String,
    students: List<StudentEntity>,
    onAddStudent: (String, String, String, String, (Result<StudentEntity>) -> Unit) -> Unit,
    onDeleteStudent: (Long) -> Unit,
    onUpdateStudentId: (Long, String) -> Unit,
    onNotify: (String) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var codeId by remember { mutableStateOf("") }
    var editTarget by remember { mutableStateOf<StudentEntity?>(null) }
    var editIdValue by remember { mutableStateOf("") }

    if (editTarget != null) {
        AlertDialog(
            onDismissRequest = { editTarget = null },
            containerColor = LexoraWhite,
            title = { Text("Update Student ID", color = LexoraInk) },
            text = {
                OutlinedTextField(
                    value = editIdValue,
                    onValueChange = { editIdValue = it },
                    label = { Text("Student ID (blank = None)") },
                    singleLine = true,
                    colors = lexoraFieldColors(),
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    editTarget?.let { onUpdateStudentId(it.id, editIdValue) }
                    editTarget = null
                }) { Text("Save", color = LexoraPrimaryPurple) }
            },
            dismissButton = {
                TextButton(onClick = { editTarget = null }) { Text("Cancel", color = LexoraInkMuted) }
            }
        )
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            EditorialCard(containerColor = LexoraLavender.copy(alpha = 0.45f), borderColor = LexoraBorderLavender) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("ADD NEW STUDENT", style = MaterialTheme.typography.labelSmall, color = LexoraPrimaryPurple)
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("Student Name") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        colors = lexoraFieldColors(),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = password,
                        onValueChange = { password = it },
                        label = { Text("Student Password") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        colors = lexoraFieldColors(),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = codeId,
                        onValueChange = { codeId = it },
                        label = { Text("Optional ID (defaults to None)") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        colors = lexoraFieldColors(),
                        modifier = Modifier.fillMaxWidth()
                    )
                    LexoraPrimaryButton(
                        text = "Add Student",
                        onClick = {
                            onAddStudent(name, password, codeId, staffCode) { res ->
                                res.onSuccess {
                                    name = ""; password = ""; codeId = ""
                                    onNotify("Added ${it.name} successfully.")
                                }.onFailure { onNotify(it.message ?: "Could not add student.") }
                            }
                        },
                        icon = Icons.Filled.Add,
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "working_add_student_button"
                    )
                }
            }
        }

        item {
            Text("PROVISIONED STUDENTS (${students.size})", style = MaterialTheme.typography.labelSmall, color = LexoraPrimaryPurple)
        }

        items(students, key = { it.id }) { s ->
            EditorialCard {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(s.name, style = MaterialTheme.typography.titleMedium, color = LexoraInk)
                            IdBadge(
                                idText = s.studentCodeId,
                                modifier = Modifier.clickable {
                                    editTarget = s
                                    editIdValue = if (s.hasMissingId) "" else s.studentCodeId
                                }
                            )
                        }
                        IconButton(onClick = { onDeleteStudent(s.id) }) {
                            Icon(Icons.Filled.DeleteOutline, "Delete student", tint = StatusRedText)
                        }
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(LexoraSoftGrey)
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Password: ${s.password}", style = MaterialTheme.typography.labelSmall, color = LexoraInk)
                        Text("By ${s.addedByStaffCode}", style = MaterialTheme.typography.labelSmall, color = LexoraInkMuted)
                    }
                }
            }
        }
    }
}

@Composable
private fun WorkingInboxTab(
    inbox: List<DispatchMessageEntity>,
    onSet: (Long) -> Unit,
    onApproveWithProof: (Long) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (inbox.isEmpty()) {
            item {
                EditorialCard {
                    Text(
                        text = "No marketing dispatches assigned to your code yet. Full history stays retained permanently once received.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = LexoraInkMuted
                    )
                }
            }
        }
        items(inbox, key = { it.id }) { msg ->
            val st = DispatchStatus.from(msg.status)
            EditorialCard {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(LexoraLavender)
                                .border(1.dp, LexoraBorderLavender, RoundedCornerShape(8.dp))
                                .padding(horizontal = 10.dp, vertical = 5.dp)
                        ) {
                            Text("FROM: ${msg.senderCode}", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = LexoraPrimaryPurple)
                        }
                        StatusPill(st)
                    }

                    Text(
                        text = "Batch Value: ${msg.totalValue} (${msg.studentCount} Student · ${msg.marketingCount} Marketing)",
                        style = MaterialTheme.typography.bodySmall,
                        color = LexoraInkMuted
                    )
                    Text(
                        text = msg.selectedEntriesText,
                        style = MaterialTheme.typography.bodyMedium,
                        color = LexoraInk
                    )

                    if (msg.proofImageUri.isNotBlank()) {
                        AsyncImage(
                            model = msg.proofImageUri,
                            contentDescription = "Attached payment proof",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(150.dp)
                                .clip(RoundedCornerShape(12.dp))
                        )
                    }

                    Text(
                        text = "Logged ${SecurityUtils.formatDateTime(msg.createdAt)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = LexoraInkMuted
                    )

                    if (st != DispatchStatus.SUCCESS) {
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            if (st == DispatchStatus.PENDING) {
                                LexoraSecondaryButton(
                                    text = "Set",
                                    onClick = { onSet(msg.id) },
                                    icon = Icons.Filled.MarkEmailRead,
                                    modifier = Modifier.weight(1f),
                                    testTag = "inbox_set_button_${msg.id}"
                                )
                            }
                            if (st == DispatchStatus.SET || st == DispatchStatus.PENDING) {
                                LexoraPrimaryButton(
                                    text = "Proof & Approve",
                                    onClick = { onApproveWithProof(msg.id) },
                                    icon = Icons.Filled.UploadFile,
                                    modifier = Modifier.weight(1f),
                                    testTag = "inbox_approve_button_${msg.id}"
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun WorkingProofsTab(
    students: List<StudentEntity>,
    onUploadProof: (Long) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(students, key = { it.id }) { s ->
            EditorialCard {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(s.name, style = MaterialTheme.typography.titleMedium, color = LexoraInk)
                            IdBadge(s.studentCodeId)
                        }
                        if (s.proofImageUri.isNotBlank()) {
                            StatusPill(DispatchStatus.SUCCESS)
                        }
                    }

                    if (s.proofImageUri.isNotBlank()) {
                        AsyncImage(
                            model = s.proofImageUri,
                            contentDescription = "Proof for ${s.name}",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(160.dp)
                                .clip(RoundedCornerShape(12.dp))
                        )
                    }

                    LexoraSecondaryButton(
                        text = if (s.proofImageUri.isBlank()) "Upload Proof Image" else "Replace Proof Image",
                        onClick = { onUploadProof(s.id) },
                        icon = Icons.Filled.UploadFile,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}

@Composable
private fun MarketingStaffWorkspace(
    staff: StaffMemberEntity,
    candidates: List<DispatchCandidate>,
    sentMessages: List<DispatchMessageEntity>,
    onLogout: () -> Unit,
    onSendDispatch: (String, List<DispatchCandidate>, (Result<DispatchMessageEntity>) -> Unit) -> Unit,
    onAcknowledgeSuccess: (Long) -> Unit,
    onNotify: (String) -> Unit
) {
    var tabIndex by remember { mutableIntStateOf(0) }
    val selectedKeys = remember { mutableStateListOf<String>() }
    val selectedItems = candidates.filter { selectedKeys.contains(it.key) }
    val currentTotal = selectedItems.sumOf { it.value }
    val isExactFive = currentTotal == LexoraRepository.REQUIRED_DISPATCH_TOTAL

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(LexoraWhite)
            .statusBarsPadding()
    ) {
        StaffHeader(
            title = "Marketing Staff · ${staff.code}",
            subtitle = staff.name,
            onLogout = onLogout
        )
        TabRow(
            selectedTabIndex = tabIndex,
            containerColor = LexoraWhite,
            contentColor = LexoraPrimaryPurple,
            indicator = { TabRowDefaults.SecondaryIndicator(Modifier.tabIndicatorOffset(it[tabIndex]), color = LexoraPrimaryPurple, height = 3.dp) }
        ) {
            listOf("Dispatch ($currentTotal/5)", "Sent Feed (${sentMessages.size})").forEachIndexed { idx, label ->
                Tab(
                    selected = tabIndex == idx,
                    onClick = { tabIndex = idx },
                    text = { Text(label, style = MaterialTheme.typography.labelLarge, color = if (tabIndex == idx) LexoraPrimaryPurple else LexoraInkMuted) }
                )
            }
        }

        if (tabIndex == 0) {
            Column(modifier = Modifier.fillMaxSize()) {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(20.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    item {
                        Text(
                            text = "Select Registered Students (value = 1) and Marketing Staff (value = 2). Batch total must equal EXACTLY 5 to send. Automatically routed round-robin to active Working Staff.",
                            style = MaterialTheme.typography.bodySmall,
                            color = LexoraInkMuted
                        )
                        Spacer(Modifier.height(6.dp))
                    }

                    // SECURITY: Display Name and highlighted ID ONLY — NEVER expose passwords!
                    items(candidates, key = { it.key }) { item ->
                        val checked = selectedKeys.contains(item.key)
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("dispatch_candidate_${item.key}"),
                            shape = RoundedCornerShape(14.dp),
                            color = if (checked) LexoraLavender else LexoraWhite,
                            border = BorderStroke(1.dp, if (checked) LexoraPrimaryPurple else LexoraBorder)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        if (checked) selectedKeys.remove(item.key) else selectedKeys.add(item.key)
                                    }
                                    .padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Icon(
                                    imageVector = if (checked) Icons.Filled.CheckBox else Icons.Filled.CheckBoxOutlineBlank,
                                    contentDescription = null,
                                    tint = if (checked) LexoraPrimaryPurple else LexoraInkMuted
                                )
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text(item.name, style = MaterialTheme.typography.titleSmall, color = LexoraInk)
                                    IdBadge(item.codeId)
                                }
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(if (item.isMarketingStaff) LexoraLavender else LexoraSoftGrey)
                                        .padding(horizontal = 10.dp, vertical = 5.dp)
                                ) {
                                    Text(
                                        text = if (item.isMarketingStaff) "Staff · 2" else "Student · 1",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (item.isMarketingStaff) LexoraPrimaryPurple else LexoraInkMuted
                                    )
                                }
                            }
                        }
                    }
                }

                // Bottom exact-5 validator bar
                Surface(color = LexoraWhite, shadowElevation = 6.dp) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Column {
                            Text(
                                text = "Total: $currentTotal / 5",
                                style = MaterialTheme.typography.titleMedium,
                                color = if (isExactFive) StatusGreenText else if (currentTotal > 5) StatusRedText else LexoraInk
                            )
                            Text(
                                text = if (isExactFive) "Ready to route" else "Must equal 5",
                                style = MaterialTheme.typography.bodySmall,
                                color = if (isExactFive) StatusGreenText else LexoraInkMuted
                            )
                        }
                        Spacer(Modifier.weight(1f))
                        LexoraPrimaryButton(
                            text = "Send Batch",
                            onClick = {
                                onSendDispatch(staff.code, selectedItems) { res ->
                                    res.onSuccess { msg ->
                                        selectedKeys.clear()
                                        onNotify("Routed automatically to Working Staff ${msg.recipientWorkingCode}.")
                                        tabIndex = 1
                                    }.onFailure { onNotify(it.message ?: "Dispatch failed.") }
                                }
                            },
                            enabled = isExactFive,
                            icon = Icons.AutoMirrored.Rounded.Send,
                            testTag = "marketing_send_dispatch_button"
                        )
                    }
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (sentMessages.isEmpty()) {
                    item {
                        EditorialCard {
                            Text("No dispatches sent from ${staff.code} yet.", style = MaterialTheme.typography.bodyMedium, color = LexoraInkMuted)
                        }
                    }
                }
                items(sentMessages, key = { it.id }) { msg ->
                    val st = DispatchStatus.from(msg.status)
                    EditorialCard {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Routed to Code ${msg.recipientWorkingCode}",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = LexoraPrimaryPurple
                                )
                                StatusPill(st)
                            }
                            Text(msg.selectedEntriesText, style = MaterialTheme.typography.bodySmall, color = LexoraInk)
                            if (msg.workingReply.isNotBlank()) {
                                Text("Reply: ${msg.workingReply}", style = MaterialTheme.typography.labelMedium, color = LexoraInkMuted)
                            }
                            if (msg.proofImageUri.isNotBlank()) {
                                AsyncImage(
                                    model = msg.proofImageUri,
                                    contentDescription = "Approval proof",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(140.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                )
                            }
                            if (st == DispatchStatus.APPROVED || st == DispatchStatus.SET) {
                                LexoraPrimaryButton(
                                    text = "OK · Mark Success",
                                    onClick = { onAcknowledgeSuccess(msg.id) },
                                    icon = Icons.Filled.CheckCircle,
                                    modifier = Modifier.fillMaxWidth(),
                                    testTag = "marketing_ok_button_${msg.id}"
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StaffHeader(title: String, subtitle: String, onLogout: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleLarge, color = LexoraInk)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = LexoraInkMuted)
        }
        TextButton(onClick = onLogout) {
            Icon(Icons.AutoMirrored.Rounded.Logout, "Sign out", tint = LexoraInkMuted, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(4.dp))
            Text("Exit", color = LexoraInkMuted)
        }
    }
}
