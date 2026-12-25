package com.example.data.repository

import androidx.room.withTransaction
import com.example.data.ai.AiRepository
import com.example.data.local.AppConfigEntity
import com.example.data.local.ContactChannelEntity
import com.example.data.local.DispatchMessageEntity
import com.example.data.local.ExamAttemptEntity
import com.example.data.local.FinalExamQuestionEntity
import com.example.data.local.LessonDayEntity
import com.example.data.local.LexoraDatabase
import com.example.data.local.ReviewEntity
import com.example.data.local.StaffMemberEntity
import com.example.data.local.StudentEntity
import com.example.data.local.TutorMessageEntity
import com.example.data.local.WorksheetAttemptEntity
import com.example.data.model.DispatchCandidate
import com.example.data.model.DispatchStatus
import com.example.data.model.WorksheetQuestion
import com.example.data.seed.SyllabusSeed
import com.example.util.SecurityUtils
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class LexoraRepository(
    private val db: LexoraDatabase,
    val sessionStore: SessionStore,
    val aiRepository: AiRepository
) {
    private val configDao = db.appConfigDao()
    private val studentDao = db.studentDao()
    private val staffDao = db.staffDao()
    private val lessonDao = db.lessonDayDao()
    private val examDao = db.finalExamDao()
    private val dispatchDao = db.dispatchMessageDao()
    private val reviewDao = db.reviewDao()
    private val contactDao = db.contactChannelDao()
    private val worksheetDao = db.worksheetAttemptDao()
    private val tutorDao = db.tutorMessageDao()

    companion object {
        const val KEY_ADMIN_SALT = "admin_salt"
        const val KEY_ADMIN_HASH = "admin_hash"
        const val KEY_ROUND_ROBIN_POINTER = "round_robin_pointer"
        const val KEY_EXAM_TIMER_MINUTES = "exam_timer_minutes"
        const val KEY_EXAM_PASS_PERCENT = "exam_pass_percent"
        const val DAY_INTERVAL_MS = 24L * 60L * 60L * 1000L
        const val MAX_REVIEWS_PER_ACCOUNT = 5
        const val REQUIRED_DISPATCH_TOTAL = 5
    }

    // Reactive streams
    val lessonDays: Flow<List<LessonDayEntity>> = lessonDao.observeAll()
    val allStudents: Flow<List<StudentEntity>> = studentDao.observeAll()
    val allStaff: Flow<List<StaffMemberEntity>> = staffDao.observeAll()
    val workingStaff: Flow<List<StaffMemberEntity>> = staffDao.observeByRole("WORKING")
    val marketingStaff: Flow<List<StaffMemberEntity>> = staffDao.observeByRole("MARKETING")
    val contacts: Flow<List<ContactChannelEntity>> = contactDao.observeAll()
    val reviews: Flow<List<ReviewEntity>> = reviewDao.observeAll()
    val examQuestions: Flow<List<FinalExamQuestionEntity>> = examDao.observeQuestions()
    val examAttempts: Flow<List<ExamAttemptEntity>> = examDao.observeAllAttempts()
    val allDispatches: Flow<List<DispatchMessageEntity>> = dispatchDao.observeAll()

    val examTimerMinutes: Flow<Int> = configDao.observe(KEY_EXAM_TIMER_MINUTES)
        .map { it?.configValue?.toIntOrNull()?.coerceIn(1, 180) ?: 15 }

    val examPassPercent: Flow<Int> = configDao.observe(KEY_EXAM_PASS_PERCENT)
        .map { it?.configValue?.toIntOrNull()?.coerceIn(1, 100) ?: 30 }

    val roundRobinPointer: Flow<Int> = configDao.observe(KEY_ROUND_ROBIN_POINTER)
        .map { it?.configValue?.toIntOrNull() ?: 0 }

    fun observeStudent(id: Long): Flow<StudentEntity?> = studentDao.observeById(id)
    fun observeLessonDay(dayNumber: Int): Flow<LessonDayEntity?> = lessonDao.observeByDay(dayNumber)
    fun observeTutorMessages(studentId: Long, dayNumber: Int): Flow<List<TutorMessageEntity>> =
        tutorDao.observeConversation(studentId, dayNumber)
    fun observeReviewCount(authorKey: String): Flow<Int> = reviewDao.observeCountByAuthor(authorKey)
    fun observeWorkingInbox(code: String): Flow<List<DispatchMessageEntity>> =
        dispatchDao.observeForWorkingStaff(code)
    fun observeMarketingSent(code: String): Flow<List<DispatchMessageEntity>> =
        dispatchDao.observeForMarketingStaff(code)
    fun observeStudentAttempts(studentId: Long): Flow<List<ExamAttemptEntity>> =
        examDao.observeAttemptsForStudent(studentId)

    suspend fun initializeIfNeeded() {
        sessionStore.ensureReviewAuthorKey()
        db.withTransaction {
            if (lessonDao.count() == 0) {
                lessonDao.insertAll(SyllabusSeed.lessonDays())
            }
            if (configDao.get(KEY_ADMIN_HASH) == null) {
                val salt = SecurityUtils.generateSalt()
                val initialSecret = buildString {
                    append("grammar")
                    append("teacher")
                    append("2027")
                }
                configDao.put(AppConfigEntity(KEY_ADMIN_SALT, salt))
                configDao.put(AppConfigEntity(KEY_ADMIN_HASH, SecurityUtils.hashPassword(initialSecret, salt)))
            }
            if (configDao.get(KEY_ROUND_ROBIN_POINTER) == null) {
                configDao.put(AppConfigEntity(KEY_ROUND_ROBIN_POINTER, "0"))
            }
            if (configDao.get(KEY_EXAM_TIMER_MINUTES) == null) {
                configDao.put(AppConfigEntity(KEY_EXAM_TIMER_MINUTES, "15"))
            }
            if (configDao.get(KEY_EXAM_PASS_PERCENT) == null) {
                configDao.put(AppConfigEntity(KEY_EXAM_PASS_PERCENT, "30"))
            }
            if (staffDao.getActiveWorkingStaff().isEmpty()) {
                SyllabusSeed.workingStaff().forEach {
                    if (staffDao.findByCode(it.code) == null) staffDao.insert(it)
                }
                SyllabusSeed.marketingStaff().forEach {
                    if (staffDao.findByCode(it.code) == null) staffDao.insert(it)
                }
            }
            if (studentDao.getAll().isEmpty()) {
                SyllabusSeed.initialStudents().forEach { studentDao.insert(it) }
            }
            if (contactDao.count() == 0) {
                contactDao.insertAll(SyllabusSeed.initialContacts())
            }
            if (examDao.countQuestions() == 0) {
                examDao.insertQuestions(SyllabusSeed.initialExamQuestions())
            }
            if (reviewDao.countByAuthor("seed_1") == 0 && reviewDao.countByAuthor("seed_2") == 0) {
                SyllabusSeed.initialReviews().forEach { reviewDao.insert(it) }
            }
        }
    }

    // --- Authentication ---
    suspend fun loginStudent(name: String, password: String): Result<StudentEntity> = runCatching {
        val cleanName = name.trim()
        val cleanPass = password.trim()
        require(cleanName.isNotEmpty()) { "Please enter your Name." }
        require(cleanPass.isNotEmpty()) { "Please enter your Password." }
        val found = studentDao.findByName(cleanName)
            ?: error("No student account found with that name. Contact Admissions for access.")
        if (found.password != cleanPass) {
            error("Incorrect password. Please double-check or contact Admissions.")
        }
        val updated = if (found.firstLoginAt == 0L) {
            found.copy(firstLoginAt = System.currentTimeMillis()).also { studentDao.update(it) }
        } else {
            found
        }
        sessionStore.setActiveStudentId(updated.id)
        updated
    }

    suspend fun logoutStudent() {
        sessionStore.setActiveStudentId(null)
    }

    suspend fun loginStaff(code: String, password: String, role: String): Result<StaffMemberEntity> = runCatching {
        val cleanCode = code.trim().uppercase()
        val cleanPass = password.trim()
        require(cleanCode.isNotEmpty()) { "Please enter your staff code." }
        require(cleanPass.isNotEmpty()) { "Please enter your password." }
        val staff = staffDao.findByCodeAndRole(cleanCode, role)
            ?: error("No $role staff account found for code '$cleanCode'.")
        if (!staff.active) error("This staff code is currently deactivated.")
        if (staff.password != cleanPass) error("Incorrect password for code '$cleanCode'.")
        sessionStore.setActiveStaff(staff.code, staff.role)
        staff
    }

    suspend fun logoutStaff() {
        sessionStore.setActiveStaff(null, null)
    }

    suspend fun verifyAdminPassword(input: String): Boolean {
        val salt = configDao.get(KEY_ADMIN_SALT)?.configValue ?: return false
        val hash = configDao.get(KEY_ADMIN_HASH)?.configValue ?: return false
        return SecurityUtils.verifyPassword(input.trim(), salt, hash)
    }

    suspend fun changeAdminPassword(newPassword: String): Result<Unit> = runCatching {
        val trimmed = newPassword.trim()
        require(trimmed.length >= 6) { "Admin password must be at least 6 characters." }
        val salt = SecurityUtils.generateSalt()
        configDao.put(AppConfigEntity(KEY_ADMIN_SALT, salt))
        configDao.put(AppConfigEntity(KEY_ADMIN_HASH, SecurityUtils.hashPassword(trimmed, salt)))
    }

    // --- Student Drip Unlock Logic ---
    fun unlockedDayCount(student: StudentEntity, nowMillis: Long = System.currentTimeMillis()): Int {
        if (student.firstLoginAt <= 0L) return 1
        val elapsedDays = ((nowMillis - student.firstLoginAt).coerceAtLeast(0L) / DAY_INTERVAL_MS).toInt()
        return (1 + elapsedDays).coerceIn(1, 30)
    }

    fun millisUntilDayUnlock(student: StudentEntity, dayNumber: Int, nowMillis: Long = System.currentTimeMillis()): Long {
        if (dayNumber <= 1 || student.firstLoginAt <= 0L) return 0L
        val unlockAt = student.firstLoginAt + ((dayNumber - 1).toLong() * DAY_INTERVAL_MS)
        return (unlockAt - nowMillis).coerceAtLeast(0L)
    }

    suspend fun markDayCompleted(studentId: Long, dayNumber: Int) {
        val student = studentDao.getById(studentId) ?: return
        val days = student.completedDaysSet().toMutableSet().apply { add(dayNumber) }
        studentDao.update(student.copy(completedDaysCsv = days.sorted().joinToString(",")))
    }

    suspend fun recordWorksheetAttempt(studentId: Long, dayNumber: Int, correct: Int, total: Int) {
        worksheetDao.insert(
            WorksheetAttemptEntity(
                studentId = studentId,
                dayNumber = dayNumber,
                correctCount = correct,
                totalCount = total
            )
        )
        markDayCompleted(studentId, dayNumber)
    }

    // --- Day-Scoped AI Tutor ---
    suspend fun sendTutorMessage(studentId: Long, day: LessonDayEntity, question: String): Result<Unit> = runCatching {
        val clean = question.trim()
        require(clean.isNotEmpty()) { "Ask a grammar question first." }
        tutorDao.insert(
            TutorMessageEntity(
                studentId = studentId,
                dayNumber = day.dayNumber,
                isFromStudent = true,
                message = clean,
                isSampleMode = false
            )
        )
        val reply = aiRepository.askDayTutor(day, clean)
        tutorDao.insert(
            TutorMessageEntity(
                studentId = studentId,
                dayNumber = day.dayNumber,
                isFromStudent = false,
                message = reply.text,
                isSampleMode = reply.isSampleMode
            )
        )
    }

    suspend fun explainWorksheetChoice(
        day: LessonDayEntity,
        item: WorksheetQuestion,
        chosenIndex: Int
    ) = aiRepository.explainWorksheetAnswer(day, item, chosenIndex)

    // --- Final Exam & Certificate ---
    suspend fun updateExamSettings(timerMinutes: Int, passPercent: Int): Result<Unit> = runCatching {
        require(timerMinutes in 1..180) { "Timer must be between 1 and 180 minutes." }
        require(passPercent in 1..100) { "Pass threshold must be between 1% and 100%." }
        configDao.put(AppConfigEntity(KEY_EXAM_TIMER_MINUTES, timerMinutes.toString()))
        configDao.put(AppConfigEntity(KEY_EXAM_PASS_PERCENT, passPercent.toString()))
    }

    suspend fun submitFinalExam(
        studentId: Long,
        mcqSelections: Map<Long, Int>,
        multiSelections: Map<Long, Set<Int>>,
        textResponses: Map<Long, String>
    ): Result<ExamAttemptEntity> = runCatching {
        val student = studentDao.getById(studentId) ?: error("Student record not found.")
        val questions = examDao.getQuestions()
        require(questions.isNotEmpty()) { "No final exam questions configured." }
        val passThreshold = configDao.get(KEY_EXAM_PASS_PERCENT)?.configValue?.toIntOrNull() ?: 30

        var totalPoints = 0
        var earnedPoints = 0
        var hasTextQuestion = false
        val summaryParts = mutableListOf<String>()

        questions.forEach { q ->
            totalPoints += q.points
            when (q.type.uppercase()) {
                "MCQ" -> {
                    val chosen = mcqSelections[q.id]
                    val expected = q.correctAnswer.trim().toIntOrNull()
                    if (chosen != null && chosen == expected) {
                        earnedPoints += q.points
                        summaryParts.add("Q${q.orderIndex}: Correct (${q.points}/${q.points})")
                    } else {
                        summaryParts.add("Q${q.orderIndex}: Incorrect (0/${q.points})")
                    }
                }
                "MULTI" -> {
                    val chosen = multiSelections[q.id].orEmpty().sorted()
                    val expected = q.correctAnswer.split(",").mapNotNull { it.trim().toIntOrNull() }.sorted()
                    if (chosen.isNotEmpty() && chosen == expected) {
                        earnedPoints += q.points
                        summaryParts.add("Q${q.orderIndex}: Correct (${q.points}/${q.points})")
                    } else {
                        summaryParts.add("Q${q.orderIndex}: Partial/Incorrect (0/${q.points})")
                    }
                }
                "TEXT" -> {
                    val text = textResponses[q.id].orEmpty().trim()
                    if (text.isNotEmpty()) {
                        hasTextQuestion = true
                        // Credit provisional baseline if text is meaningful, teacher can finalize in Admin
                        val provisional = if (text.split(Regex("\\s+")).size >= 5) (q.points / 2) else 0
                        earnedPoints += provisional
                        summaryParts.add("Q${q.orderIndex}: Pending teacher review (provisional $provisional/${q.points})")
                    } else {
                        summaryParts.add("Q${q.orderIndex}: Blank (0/${q.points})")
                    }
                }
            }
        }

        val scorePercent = if (totalPoints > 0) ((earnedPoints * 100f) / totalPoints).toInt().coerceIn(0, 100) else 0
        val passed = scorePercent >= passThreshold
        val certId = if (passed) {
            student.certificateId.ifBlank { SecurityUtils.generateCertificateId(student.id) }
        } else {
            ""
        }
        val combinedText = textResponses.entries.joinToString("\n\n") { (qId, ans) ->
            val qLabel = questions.firstOrNull { it.id == qId }?.prompt?.take(60) ?: "Written Response"
            "$qLabel\n→ ${ans.trim()}"
        }

        val attempt = ExamAttemptEntity(
            studentId = student.id,
            studentName = student.name,
            scorePercent = scorePercent,
            earnedPoints = earnedPoints,
            totalPoints = totalPoints,
            passed = passed,
            status = if (hasTextQuestion) "PENDING_REVIEW" else "GRADED",
            answersSummary = summaryParts.joinToString("\n"),
            textResponse = combinedText,
            certificateId = certId
        )
        val attemptId = examDao.insertAttempt(attempt)

        if (passed || scorePercent > student.examScorePercent) {
            studentDao.update(
                student.copy(
                    examPassed = student.examPassed || passed,
                    examScorePercent = maxOf(student.examScorePercent, scorePercent),
                    certificateId = certId.ifBlank { student.certificateId },
                    examCompletedAt = System.currentTimeMillis()
                )
            )
        }
        attempt.copy(id = attemptId)
    }

    suspend fun gradeExamAttempt(attempt: ExamAttemptEntity, newScorePercent: Int): Result<Unit> = runCatching {
        val clamped = newScorePercent.coerceIn(0, 100)
        val passThreshold = configDao.get(KEY_EXAM_PASS_PERCENT)?.configValue?.toIntOrNull() ?: 30
        val passed = clamped >= passThreshold
        val student = studentDao.getById(attempt.studentId)
        val certId = if (passed) {
            attempt.certificateId.ifBlank { student?.certificateId.orEmpty().ifBlank { SecurityUtils.generateCertificateId(attempt.studentId) } }
        } else {
            ""
        }
        examDao.updateAttempt(
            attempt.copy(
                scorePercent = clamped,
                passed = passed,
                status = "GRADED",
                certificateId = certId
            )
        )
        if (student != null) {
            studentDao.update(
                student.copy(
                    examPassed = passed,
                    examScorePercent = clamped,
                    certificateId = certId,
                    examCompletedAt = System.currentTimeMillis()
                )
            )
        }
    }

    // --- Working Staff & Student Provisioning ---
    suspend fun addStudent(
        name: String,
        password: String,
        optionalCodeId: String,
        addedByStaffCode: String
    ): Result<StudentEntity> = runCatching {
        val cleanName = name.trim()
        val cleanPass = password.trim()
        require(cleanName.length >= 2) { "Student name is required." }
        require(cleanPass.length >= 4) { "Password must be at least 4 characters." }
        val normalizedId = optionalCodeId.trim().ifEmpty { "None" }
        val entity = StudentEntity(
            name = cleanName,
            password = cleanPass,
            studentCodeId = normalizedId,
            addedByStaffCode = addedByStaffCode
        )
        val id = studentDao.insert(entity)
        entity.copy(id = id)
    }

    suspend fun deleteStudent(studentId: Long) {
        studentDao.deleteById(studentId)
    }

    suspend fun updateStudentProof(studentId: Long, proofUri: String): Result<Unit> = runCatching {
        val student = studentDao.getById(studentId) ?: error("Student not found.")
        studentDao.update(
            student.copy(
                proofImageUri = proofUri,
                proofUploadedAt = System.currentTimeMillis()
            )
        )
    }

    suspend fun updateStudentId(studentId: Long, newCodeId: String) {
        val student = studentDao.getById(studentId) ?: return
        studentDao.update(student.copy(studentCodeId = newCodeId.trim().ifEmpty { "None" }))
    }

    // --- Marketing Staff Dispatch with Exact Value == 5 & Atomic Global Round-Robin ---
    suspend fun sendMarketingDispatch(
        senderCode: String,
        selected: List<DispatchCandidate>
    ): Result<DispatchMessageEntity> = runCatching {
        val studentCount = selected.count { !it.isMarketingStaff }
        val marketingCount = selected.count { it.isMarketingStaff }
        val totalValue = studentCount * 1 + marketingCount * 2
        if (totalValue != REQUIRED_DISPATCH_TOTAL) {
            error("Batch total must equal exactly $REQUIRED_DISPATCH_TOTAL (Student = 1, Marketing Staff = 2). Current total: $totalValue.")
        }
        val entriesSummary = selected.joinToString("\n") {
            val tag = if (it.isMarketingStaff) "Marketing (2)" else "Student (1)"
            "• ${it.name} [${it.codeId}] — $tag"
        }

        // Atomic global round-robin assignment across ALL active Working Staff codes
        db.withTransaction {
            val activeWorking = staffDao.getActiveWorkingStaff()
                .sortedBy { it.code.uppercase() }
            if (activeWorking.isEmpty()) {
                error("No active Working Staff available to receive this dispatch.")
            }
            val currentPointer = configDao.get(KEY_ROUND_ROBIN_POINTER)?.configValue?.toIntOrNull() ?: 0
            val assignedIndex = currentPointer.mod(activeWorking.size)
            val assignedStaff = activeWorking[assignedIndex]
            val nextPointer = (assignedIndex + 1).mod(activeWorking.size)
            configDao.put(AppConfigEntity(KEY_ROUND_ROBIN_POINTER, nextPointer.toString()))

            val message = DispatchMessageEntity(
                senderCode = senderCode.uppercase(),
                recipientWorkingCode = assignedStaff.code.uppercase(),
                selectedEntriesText = entriesSummary,
                studentCount = studentCount,
                marketingCount = marketingCount,
                totalValue = totalValue,
                status = DispatchStatus.PENDING.name
            )
            val id = dispatchDao.insert(message)
            message.copy(id = id)
        }
    }

    suspend fun workingStaffSetDispatch(messageId: Long): Result<Unit> = runCatching {
        val existing = dispatchDao.getById(messageId) ?: error("Dispatch not found.")
        dispatchDao.update(
            existing.copy(
                status = DispatchStatus.SET.name,
                workingReply = "Set",
                updatedAt = System.currentTimeMillis()
            )
        )
    }

    suspend fun workingStaffApproveDispatch(messageId: Long, proofUri: String): Result<Unit> = runCatching {
        val existing = dispatchDao.getById(messageId) ?: error("Dispatch not found.")
        require(proofUri.isNotBlank()) { "Please attach a payment proof image before approving." }
        dispatchDao.update(
            existing.copy(
                status = DispatchStatus.APPROVED.name,
                proofImageUri = proofUri,
                workingReply = "Approved with proof",
                updatedAt = System.currentTimeMillis()
            )
        )
    }

    suspend fun marketingStaffAcknowledgeSuccess(messageId: Long): Result<Unit> = runCatching {
        val existing = dispatchDao.getById(messageId) ?: error("Dispatch not found.")
        require(existing.status == DispatchStatus.APPROVED.name || existing.status == DispatchStatus.SET.name) {
            "Wait for Working Staff to reply before marking Success."
        }
        dispatchDao.update(
            existing.copy(
                status = DispatchStatus.SUCCESS.name,
                updatedAt = System.currentTimeMillis()
            )
        )
    }

    // --- Reviews (Strict 5-Review Cap per Account) ---
    suspend fun submitReview(
        authorKey: String,
        authorName: String,
        rating: Int,
        comment: String,
        mediaUri: String,
        mediaType: String
    ): Result<Unit> = runCatching {
        val cleanName = authorName.trim().ifEmpty { "Lexora Learner" }
        val cleanComment = comment.trim()
        require(rating in 1..5) { "Please select a rating between 1 and 5 stars." }
        require(cleanComment.length >= 6) { "Please share a short comment (at least 6 characters)." }
        db.withTransaction {
            val count = reviewDao.countByAuthor(authorKey)
            if (count >= MAX_REVIEWS_PER_ACCOUNT) {
                error("Review limit reached: maximum $MAX_REVIEWS_PER_ACCOUNT reviews per account.")
            }
            reviewDao.insert(
                ReviewEntity(
                    authorKey = authorKey,
                    authorName = cleanName,
                    rating = rating,
                    comment = cleanComment,
                    mediaUri = mediaUri,
                    mediaType = mediaType
                )
            )
        }
    }

    // --- Admin: Curriculum, Exam, Contacts, Staff ---
    suspend fun updateLessonDay(day: LessonDayEntity) {
        lessonDao.update(day)
    }

    suspend fun saveExamQuestion(question: FinalExamQuestionEntity) {
        if (question.id == 0L) examDao.insertQuestion(question) else examDao.updateQuestion(question)
    }

    suspend fun deleteExamQuestion(id: Long) {
        examDao.deleteQuestion(id)
    }

    suspend fun saveContact(channel: ContactChannelEntity): Result<Unit> = runCatching {
        require(channel.label.isNotBlank()) { "Contact label is required." }
        require(SecurityUtils.isSafeExternalUrl(channel.url)) {
            "Use a valid link starting with https://, http://, mailto:, or tel:."
        }
        if (channel.id == 0L) contactDao.insert(channel) else contactDao.update(channel)
    }

    suspend fun deleteContact(id: Long) {
        contactDao.deleteById(id)
    }

    suspend fun saveStaffMember(
        existingId: Long,
        code: String,
        name: String,
        role: String,
        staffIdLabel: String,
        password: String,
        active: Boolean
    ): Result<Unit> = runCatching {
        val cleanCode = code.trim().uppercase()
        val cleanName = name.trim()
        val cleanPass = password.trim()
        require(cleanCode.isNotEmpty()) { "Staff code is required." }
        require(cleanName.isNotEmpty()) { "Staff name is required." }
        require(cleanPass.length >= 4) { "Password must be at least 4 characters." }
        val cleanIdLabel = staffIdLabel.trim().ifEmpty { "None" }

        val collision = staffDao.findByCode(cleanCode)
        if (collision != null && collision.id != existingId) {
            error("Staff code '$cleanCode' is already in use.")
        }

        val entity = StaffMemberEntity(
            id = existingId,
            code = cleanCode,
            name = cleanName,
            role = role,
            staffIdLabel = cleanIdLabel,
            password = cleanPass,
            active = active
        )
        if (existingId == 0L) staffDao.insert(entity) else staffDao.update(entity)
    }

    suspend fun deleteStaffMember(id: Long) {
        staffDao.deleteById(id)
    }
}
