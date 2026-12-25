package com.example.ui

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ai.PlaceholderAiRepository
import com.example.data.ai.WorksheetFeedback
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
import com.example.data.model.AppOverlay
import com.example.data.model.BottomTab
import com.example.data.model.DispatchCandidate
import com.example.data.model.SessionPreferences
import com.example.data.model.WorksheetQuestion
import com.example.data.repository.LexoraRepository
import com.example.data.repository.SessionStore
import com.example.util.SecurityUtils
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class LexoraViewModel @JvmOverloads constructor(
    application: Application
) : AndroidViewModel(application) {

    val repository: LexoraRepository = LexoraRepository(
        db = LexoraDatabase.getInstance(application),
        sessionStore = SessionStore(application),
        aiRepository = PlaceholderAiRepository()
    )

    private val _showSplash = MutableStateFlow(true)
    val showSplash: StateFlow<Boolean> = _showSplash.asStateFlow()

    private val _currentTab = MutableStateFlow(BottomTab.HOME)
    val currentTab: StateFlow<BottomTab> = _currentTab.asStateFlow()

    private val _overlay = MutableStateFlow<AppOverlay>(AppOverlay.None)
    val overlay: StateFlow<AppOverlay> = _overlay.asStateFlow()

    private val _adminAuthenticated = MutableStateFlow(false)
    val adminAuthenticated: StateFlow<Boolean> = _adminAuthenticated.asStateFlow()

    private val _toastMessage = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val toastMessage = _toastMessage.asSharedFlow()

    // Reactive clock tick (updates every 30s for live 24h drip-unlock countdown display)
    private val _nowMillis = MutableStateFlow(System.currentTimeMillis())
    val nowMillis: StateFlow<Long> = _nowMillis.asStateFlow()

    val session: StateFlow<SessionPreferences> = repository.sessionStore.sessionFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), SessionPreferences())

    val lessonDays: StateFlow<List<LessonDayEntity>> = repository.lessonDays
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allStudents: StateFlow<List<StudentEntity>> = repository.allStudents
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allStaff: StateFlow<List<StaffMemberEntity>> = repository.allStaff
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val workingStaff: StateFlow<List<StaffMemberEntity>> = repository.workingStaff
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val marketingStaff: StateFlow<List<StaffMemberEntity>> = repository.marketingStaff
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val contacts: StateFlow<List<ContactChannelEntity>> = repository.contacts
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val reviews: StateFlow<List<ReviewEntity>> = repository.reviews
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val examQuestions: StateFlow<List<FinalExamQuestionEntity>> = repository.examQuestions
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val examAttempts: StateFlow<List<ExamAttemptEntity>> = repository.examAttempts
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val examTimerMinutes: StateFlow<Int> = repository.examTimerMinutes
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 15)

    val examPassPercent: StateFlow<Int> = repository.examPassPercent
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 30)

    val activeStudent: StateFlow<StudentEntity?> = session
        .flatMapLatest { s ->
            if (s.activeStudentId == null) flowOf(null)
            else repository.observeStudent(s.activeStudentId)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val activeStaff: StateFlow<StaffMemberEntity?> = session
        .flatMapLatest { s ->
            if (s.activeStaffCode.isNullOrBlank() || s.activeStaffRole.isNullOrBlank()) {
                flowOf(null)
            } else {
                repository.allStaff.map { list ->
                    list.firstOrNull {
                        it.code.equals(s.activeStaffCode, ignoreCase = true) &&
                            it.role.equals(s.activeStaffRole, ignoreCase = true) &&
                            it.active
                    }
                }
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val workingInbox: StateFlow<List<DispatchMessageEntity>> = activeStaff
        .flatMapLatest { staff ->
            if (staff != null && staff.role == "WORKING") repository.observeWorkingInbox(staff.code)
            else flowOf(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val marketingSent: StateFlow<List<DispatchMessageEntity>> = activeStaff
        .flatMapLatest { staff ->
            if (staff != null && staff.role == "MARKETING") repository.observeMarketingSent(staff.code)
            else flowOf(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val userReviewCount: StateFlow<Int> = session
        .flatMapLatest { s -> repository.observeReviewCount(s.reviewAuthorKey) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    private val _selectedLessonDay = MutableStateFlow(1)

    val currentDayMessages: StateFlow<List<TutorMessageEntity>> = activeStudent
        .flatMapLatest { student ->
            if (student == null) flowOf(emptyList())
            else _selectedLessonDay.flatMapLatest { dayNum ->
                repository.observeTutorMessages(student.id, dayNum)
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _isTutorThinking = MutableStateFlow(false)
    val isTutorThinking: StateFlow<Boolean> = _isTutorThinking.asStateFlow()

    val dispatchCandidates: StateFlow<List<DispatchCandidate>> = allStudents
        .flatMapLatest { students ->
            marketingStaff.map { mkt ->
                val studentItems = students.map {
                    DispatchCandidate(
                        key = "S:${it.id}",
                        name = it.name,
                        codeId = it.studentCodeId.ifBlank { "None" },
                        hasMissingId = it.hasMissingId,
                        isMarketingStaff = false,
                        value = 1
                    )
                }
                val staffItems = mkt.map {
                    DispatchCandidate(
                        key = "M:${it.id}",
                        name = it.name,
                        codeId = it.staffIdLabel.ifBlank { "None" },
                        hasMissingId = it.hasMissingId,
                        isMarketingStaff = true,
                        value = 2
                    )
                }
                studentItems + staffItems
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    init {
        viewModelScope.launch {
            repository.initializeIfNeeded()
        }
        viewModelScope.launch {
            delay(1650L)
            _showSplash.value = false
        }
        viewModelScope.launch {
            while (true) {
                delay(30_000L)
                _nowMillis.value = System.currentTimeMillis()
            }
        }
    }

    fun selectTab(tab: BottomTab) {
        _overlay.value = AppOverlay.None
        _currentTab.value = tab
    }

    fun openContacts() {
        _overlay.value = AppOverlay.Contacts
    }

    fun openAdminTrigger() {
        _overlay.value = if (_adminAuthenticated.value) AppOverlay.AdminPortal else AppOverlay.AdminGate
    }

    fun closeOverlay() {
        _overlay.value = AppOverlay.None
    }

    fun openDayLesson(dayNumber: Int) {
        _selectedLessonDay.value = dayNumber
        _overlay.value = AppOverlay.DayLesson(dayNumber)
    }

    fun openFinalExam() {
        _overlay.value = AppOverlay.FinalExam
    }

    fun openCertificate() {
        _overlay.value = AppOverlay.Certificate
    }

    fun notify(message: String) {
        _toastMessage.tryEmit(message)
    }

    // Student Auth
    fun loginStudent(name: String, password: String, onError: (String) -> Unit) {
        viewModelScope.launch {
            repository.loginStudent(name, password)
                .onSuccess {
                    _toastMessage.tryEmit("Welcome back, ${it.name}.")
                    _currentTab.value = BottomTab.STUDENT
                }
                .onFailure { onError(it.message ?: "Unable to sign in.") }
        }
    }

    fun logoutStudent() {
        viewModelScope.launch {
            repository.logoutStudent()
            _overlay.value = AppOverlay.None
        }
    }

    // Staff Auth
    fun loginStaff(code: String, password: String, role: String, onError: (String) -> Unit) {
        viewModelScope.launch {
            repository.loginStaff(code, password, role)
                .onSuccess { _toastMessage.tryEmit("Signed in as ${it.name} (${it.code}).") }
                .onFailure { onError(it.message ?: "Unable to sign in.") }
        }
    }

    fun logoutStaff() {
        viewModelScope.launch {
            repository.logoutStaff()
        }
    }

    // Admin Auth
    fun unlockAdmin(password: String, onError: (String) -> Unit) {
        viewModelScope.launch {
            if (repository.verifyAdminPassword(password)) {
                _adminAuthenticated.value = true
                _overlay.value = AppOverlay.AdminPortal
            } else {
                onError("Incorrect Admin password.")
            }
        }
    }

    fun lockAdmin() {
        _adminAuthenticated.value = false
        _overlay.value = AppOverlay.None
    }

    fun changeAdminPassword(newPass: String, onResult: (Result<Unit>) -> Unit) {
        viewModelScope.launch {
            val res = repository.changeAdminPassword(newPass)
            onResult(res)
        }
    }

    // AI Tutor & Worksheet
    fun sendTutorQuestion(studentId: Long, day: LessonDayEntity, question: String) {
        if (_isTutorThinking.value) return
        viewModelScope.launch {
            _isTutorThinking.value = true
            repository.sendTutorMessage(studentId, day, question)
                .onFailure { _toastMessage.tryEmit(it.message ?: "Could not reach tutor.") }
            _isTutorThinking.value = false
        }
    }

    suspend fun explainWorksheet(day: LessonDayEntity, item: WorksheetQuestion, chosenIndex: Int): WorksheetFeedback =
        repository.explainWorksheetChoice(day, item, chosenIndex)

    fun recordWorksheetCompletion(studentId: Long, dayNumber: Int, correct: Int, total: Int) {
        viewModelScope.launch {
            repository.recordWorksheetAttempt(studentId, dayNumber, correct, total)
            _toastMessage.tryEmit("Day $dayNumber worksheet saved ($correct/$total).")
        }
    }

    fun markDayComplete(studentId: Long, dayNumber: Int) {
        viewModelScope.launch {
            repository.markDayCompleted(studentId, dayNumber)
        }
    }

    // Final Exam
    fun submitFinalExam(
        studentId: Long,
        mcq: Map<Long, Int>,
        multi: Map<Long, Set<Int>>,
        text: Map<Long, String>,
        onResult: (Result<ExamAttemptEntity>) -> Unit
    ) {
        viewModelScope.launch {
            val res = repository.submitFinalExam(studentId, mcq, multi, text)
            onResult(res)
        }
    }

    fun gradeAttempt(attempt: ExamAttemptEntity, score: Int) {
        viewModelScope.launch {
            repository.gradeExamAttempt(attempt, score)
                .onSuccess { _toastMessage.tryEmit("Attempt graded: $score%.") }
                .onFailure { _toastMessage.tryEmit(it.message ?: "Grading failed.") }
        }
    }

    // Working Staff
    fun addStudent(name: String, password: String, codeId: String, staffCode: String, onResult: (Result<StudentEntity>) -> Unit) {
        viewModelScope.launch {
            onResult(repository.addStudent(name, password, codeId, staffCode))
        }
    }

    fun deleteStudent(id: Long) {
        viewModelScope.launch {
            repository.deleteStudent(id)
            _toastMessage.tryEmit("Student removed.")
        }
    }

    fun attachStudentProof(studentId: Long, uri: Uri) {
        viewModelScope.launch {
            SecurityUtils.copyMediaToAppStorage(getApplication(), uri, "proof_student_$studentId")
                .onSuccess { stored ->
                    repository.updateStudentProof(studentId, stored)
                    _toastMessage.tryEmit("Proof uploaded and synced to Admin Portal.")
                }
                .onFailure { _toastMessage.tryEmit(it.message ?: "Proof upload failed.") }
        }
    }

    fun updateStudentId(studentId: Long, newId: String) {
        viewModelScope.launch {
            repository.updateStudentId(studentId, newId)
            _toastMessage.tryEmit("Student ID updated.")
        }
    }

    fun workingSetDispatch(messageId: Long) {
        viewModelScope.launch {
            repository.workingStaffSetDispatch(messageId)
                .onSuccess { _toastMessage.tryEmit("Replied 'Set' to Marketing Staff.") }
                .onFailure { _toastMessage.tryEmit(it.message ?: "Update failed.") }
        }
    }

    fun workingApproveDispatch(messageId: Long, proofUri: Uri) {
        viewModelScope.launch {
            SecurityUtils.copyMediaToAppStorage(getApplication(), proofUri, "proof_msg_$messageId")
                .onSuccess { stored ->
                    repository.workingStaffApproveDispatch(messageId, stored)
                        .onSuccess { _toastMessage.tryEmit("Approved with proof sent to Marketing Staff.") }
                        .onFailure { _toastMessage.tryEmit(it.message ?: "Approval failed.") }
                }
                .onFailure { _toastMessage.tryEmit(it.message ?: "Could not attach proof.") }
        }
    }

    // Marketing Staff
    fun sendMarketingDispatch(senderCode: String, selected: List<DispatchCandidate>, onResult: (Result<DispatchMessageEntity>) -> Unit) {
        viewModelScope.launch {
            onResult(repository.sendMarketingDispatch(senderCode, selected))
        }
    }

    fun acknowledgeSuccess(messageId: Long) {
        viewModelScope.launch {
            repository.marketingStaffAcknowledgeSuccess(messageId)
                .onSuccess { _toastMessage.tryEmit("Marked Success.") }
                .onFailure { _toastMessage.tryEmit(it.message ?: "Action failed.") }
        }
    }

    // Reviews
    fun submitReview(
        authorName: String,
        rating: Int,
        comment: String,
        mediaUri: Uri?,
        mediaType: String,
        onResult: (Result<Unit>) -> Unit
    ) {
        viewModelScope.launch {
            val storedMedia = if (mediaUri != null && mediaType != "NONE") {
                val maxSize = if (mediaType == "VIDEO") 50L * 1024L * 1024L else 12L * 1024L * 1024L
                val copied = SecurityUtils.copyMediaToAppStorage(getApplication(), mediaUri, "review_${mediaType.lowercase()}", maxSize)
                if (copied.isFailure) {
                    onResult(Result.failure(copied.exceptionOrNull() ?: IllegalStateException("Upload failed.")))
                    return@launch
                }
                copied.getOrDefault("")
            } else ""

            val res = repository.submitReview(
                authorKey = session.value.reviewAuthorKey,
                authorName = authorName,
                rating = rating,
                comment = comment,
                mediaUri = storedMedia,
                mediaType = if (storedMedia.isBlank()) "NONE" else mediaType
            )
            onResult(res)
        }
    }

    // Admin Management
    fun saveLessonDay(day: LessonDayEntity) {
        viewModelScope.launch {
            repository.updateLessonDay(day)
            _toastMessage.tryEmit("Day ${day.dayNumber} updated.")
        }
    }

    fun saveExamSettings(timerMinutes: Int, passPercent: Int, onResult: (Result<Unit>) -> Unit) {
        viewModelScope.launch {
            onResult(repository.updateExamSettings(timerMinutes, passPercent))
        }
    }

    fun saveExamQuestion(question: FinalExamQuestionEntity) {
        viewModelScope.launch {
            repository.saveExamQuestion(question)
            _toastMessage.tryEmit("Exam question saved.")
        }
    }

    fun deleteExamQuestion(id: Long) {
        viewModelScope.launch {
            repository.deleteExamQuestion(id)
            _toastMessage.tryEmit("Exam question deleted.")
        }
    }

    fun saveContact(channel: ContactChannelEntity, onResult: (Result<Unit>) -> Unit) {
        viewModelScope.launch {
            onResult(repository.saveContact(channel))
        }
    }

    fun deleteContact(id: Long) {
        viewModelScope.launch {
            repository.deleteContact(id)
            _toastMessage.tryEmit("Contact deleted.")
        }
    }

    fun saveStaffMember(
        existingId: Long,
        code: String,
        name: String,
        role: String,
        staffIdLabel: String,
        password: String,
        active: Boolean,
        onResult: (Result<Unit>) -> Unit
    ) {
        viewModelScope.launch {
            onResult(repository.saveStaffMember(existingId, code, name, role, staffIdLabel, password, active))
        }
    }

    fun deleteStaffMember(id: Long) {
        viewModelScope.launch {
            repository.deleteStaffMember(id)
            _toastMessage.tryEmit("Staff member removed.")
        }
    }
}
