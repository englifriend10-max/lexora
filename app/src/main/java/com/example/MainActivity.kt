package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.Crossfade
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.model.AppOverlay
import com.example.data.model.BottomTab
import com.example.ui.LexoraViewModel
import com.example.ui.components.LexoraBottomBar
import com.example.ui.screens.AdminGateScreen
import com.example.ui.screens.AdminPortalScreen
import com.example.ui.screens.CertificateScreen
import com.example.ui.screens.ContactsScreen
import com.example.ui.screens.DayLessonScreen
import com.example.ui.screens.FinalExamScreen
import com.example.ui.screens.HomeLandingScreen
import com.example.ui.screens.ReviewsScreen
import com.example.ui.screens.SplashScreen
import com.example.ui.screens.StaffPortalScreen
import com.example.ui.screens.StudentPortalScreen
import com.example.ui.theme.LexoraTheme
import com.example.ui.theme.LexoraWhite

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            LexoraTheme {
                LexoraAppRoot()
            }
        }
    }
}

@Composable
private fun LexoraAppRoot(viewModel: LexoraViewModel = viewModel()) {
    val showSplash by viewModel.showSplash.collectAsStateWithLifecycle()
    val currentTab by viewModel.currentTab.collectAsStateWithLifecycle()
    val overlay by viewModel.overlay.collectAsStateWithLifecycle()
    val nowMillis by viewModel.nowMillis.collectAsStateWithLifecycle()

    val lessonDays by viewModel.lessonDays.collectAsStateWithLifecycle()
    val activeStudent by viewModel.activeStudent.collectAsStateWithLifecycle()
    val activeStaff by viewModel.activeStaff.collectAsStateWithLifecycle()
    val allStudents by viewModel.allStudents.collectAsStateWithLifecycle()
    val allStaff by viewModel.allStaff.collectAsStateWithLifecycle()
    val marketingStaff by viewModel.marketingStaff.collectAsStateWithLifecycle()
    val contacts by viewModel.contacts.collectAsStateWithLifecycle()
    val reviews by viewModel.reviews.collectAsStateWithLifecycle()
    val userReviewCount by viewModel.userReviewCount.collectAsStateWithLifecycle()
    val dispatchCandidates by viewModel.dispatchCandidates.collectAsStateWithLifecycle()
    val workingInbox by viewModel.workingInbox.collectAsStateWithLifecycle()
    val marketingSent by viewModel.marketingSent.collectAsStateWithLifecycle()
    val tutorMessages by viewModel.currentDayMessages.collectAsStateWithLifecycle()
    val isTutorThinking by viewModel.isTutorThinking.collectAsStateWithLifecycle()
    val examQuestions by viewModel.examQuestions.collectAsStateWithLifecycle()
    val examAttempts by viewModel.examAttempts.collectAsStateWithLifecycle()
    val examTimerMinutes by viewModel.examTimerMinutes.collectAsStateWithLifecycle()
    val examPassPercent by viewModel.examPassPercent.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(Unit) {
        viewModel.toastMessage.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    Crossfade(targetState = showSplash, label = "splash_crossfade") { splashing ->
        if (splashing) {
            SplashScreen()
        } else {
            Scaffold(
                containerColor = LexoraWhite,
                snackbarHost = { SnackbarHost(snackbarHostState) },
                bottomBar = {
                    if (overlay == AppOverlay.None) {
                        LexoraBottomBar(
                            currentTab = currentTab,
                            onSelect = viewModel::selectTab
                        )
                    }
                }
            ) { innerPadding ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(bottom = innerPadding.calculateBottomPadding())
                ) {
                    AnimatedContent(
                        targetState = overlay,
                        transitionSpec = {
                            (fadeIn() + slideInHorizontally { it / 16 }) togetherWith
                                (fadeOut() + slideOutHorizontally { -it / 16 })
                        },
                        label = "overlay_transition"
                    ) { currentOverlay ->
                        when (currentOverlay) {
                            AppOverlay.None -> {
                                Crossfade(targetState = currentTab, label = "tab_crossfade") { tab ->
                                    when (tab) {
                                        BottomTab.HOME -> HomeLandingScreen(
                                            lessonDays = lessonDays,
                                            onStartClick = { viewModel.selectTab(BottomTab.STUDENT) },
                                            onGetPasswordClick = viewModel::openContacts,
                                            onAdminFooterClick = viewModel::openAdminTrigger
                                        )
                                        BottomTab.STUDENT -> StudentPortalScreen(
                                            activeStudent = activeStudent,
                                            lessonDays = lessonDays,
                                            nowMillis = nowMillis,
                                            unlockedCountProvider = viewModel.repository::unlockedDayCount,
                                            millisUntilUnlockProvider = viewModel.repository::millisUntilDayUnlock,
                                            onLogin = viewModel::loginStudent,
                                            onLogout = viewModel::logoutStudent,
                                            onGetPasswordClick = viewModel::openContacts,
                                            onOpenDay = viewModel::openDayLesson,
                                            onOpenFinalExam = viewModel::openFinalExam,
                                            onOpenCertificate = viewModel::openCertificate
                                        )
                                        BottomTab.STAFF -> StaffPortalScreen(
                                            activeStaff = activeStaff,
                                            allStudents = allStudents,
                                            dispatchCandidates = dispatchCandidates,
                                            workingInbox = workingInbox,
                                            marketingSent = marketingSent,
                                            onLogin = viewModel::loginStaff,
                                            onLogout = viewModel::logoutStaff,
                                            onAddStudent = viewModel::addStudent,
                                            onDeleteStudent = viewModel::deleteStudent,
                                            onUpdateStudentId = viewModel::updateStudentId,
                                            onAttachStudentProof = viewModel::attachStudentProof,
                                            onWorkingSet = viewModel::workingSetDispatch,
                                            onWorkingApprove = viewModel::workingApproveDispatch,
                                            onSendDispatch = viewModel::sendMarketingDispatch,
                                            onAcknowledgeSuccess = viewModel::acknowledgeSuccess,
                                            onNotify = viewModel::notify
                                        )
                                        BottomTab.REVIEWS -> ReviewsScreen(
                                            reviews = reviews,
                                            userReviewCount = userReviewCount,
                                            defaultAuthorName = activeStudent?.name.orEmpty(),
                                            onSubmitReview = viewModel::submitReview,
                                            onNotify = viewModel::notify
                                        )
                                    }
                                }
                            }
                            AppOverlay.Contacts -> ContactsScreen(
                                contacts = contacts,
                                onBack = viewModel::closeOverlay,
                                onNotify = viewModel::notify
                            )
                            AppOverlay.AdminGate -> AdminGateScreen(
                                onUnlock = viewModel::unlockAdmin,
                                onBack = viewModel::closeOverlay
                            )
                            AppOverlay.AdminPortal -> AdminPortalScreen(
                                lessonDays = lessonDays,
                                examQuestions = examQuestions,
                                examAttempts = examAttempts,
                                examTimerMinutes = examTimerMinutes,
                                examPassPercent = examPassPercent,
                                contacts = contacts,
                                allStaff = allStaff,
                                marketingStaff = marketingStaff,
                                allStudents = allStudents,
                                onSaveLessonDay = viewModel::saveLessonDay,
                                onSaveExamSettings = viewModel::saveExamSettings,
                                onSaveExamQuestion = viewModel::saveExamQuestion,
                                onDeleteExamQuestion = viewModel::deleteExamQuestion,
                                onGradeAttempt = viewModel::gradeAttempt,
                                onSaveContact = viewModel::saveContact,
                                onDeleteContact = viewModel::deleteContact,
                                onChangeAdminPassword = viewModel::changeAdminPassword,
                                onSaveStaff = viewModel::saveStaffMember,
                                onDeleteStaff = viewModel::deleteStaffMember,
                                onNotify = viewModel::notify,
                                onLockAndExit = viewModel::lockAdmin
                            )
                            is AppOverlay.DayLesson -> {
                                val day = lessonDays.firstOrNull { it.dayNumber == currentOverlay.dayNumber }
                                val student = activeStudent
                                if (day != null && student != null) {
                                    DayLessonScreen(
                                        day = day,
                                        student = student,
                                        tutorMessages = tutorMessages,
                                        isTutorThinking = isTutorThinking,
                                        onAskTutor = { q -> viewModel.sendTutorQuestion(student.id, day, q) },
                                        onExplainWorksheet = { item, chosen -> viewModel.explainWorksheet(day, item, chosen) },
                                        onCompleteWorksheet = { c, t -> viewModel.recordWorksheetCompletion(student.id, day.dayNumber, c, t) },
                                        onMarkComplete = { viewModel.markDayComplete(student.id, day.dayNumber) },
                                        onNotify = viewModel::notify,
                                        onBack = viewModel::closeOverlay
                                    )
                                } else {
                                    LaunchedEffect(Unit) { viewModel.closeOverlay() }
                                }
                            }
                            AppOverlay.FinalExam -> {
                                val student = activeStudent
                                if (student != null) {
                                    FinalExamScreen(
                                        student = student,
                                        questions = examQuestions,
                                        timerMinutes = examTimerMinutes,
                                        passPercent = examPassPercent,
                                        onSubmit = { mcq, multi, txt, cb -> viewModel.submitFinalExam(student.id, mcq, multi, txt, cb) },
                                        onOpenCertificate = viewModel::openCertificate,
                                        onExit = viewModel::closeOverlay
                                    )
                                } else {
                                    LaunchedEffect(Unit) { viewModel.closeOverlay() }
                                }
                            }
                            AppOverlay.Certificate -> {
                                val student = activeStudent
                                if (student != null) {
                                    CertificateScreen(
                                        student = student,
                                        onBack = viewModel::closeOverlay,
                                        onNotify = viewModel::notify
                                    )
                                } else {
                                    LaunchedEffect(Unit) { viewModel.closeOverlay() }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
