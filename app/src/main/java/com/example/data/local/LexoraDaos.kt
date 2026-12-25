package com.example.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface AppConfigDao {
    @Query("SELECT * FROM app_config WHERE configKey = :key LIMIT 1")
    suspend fun get(key: String): AppConfigEntity?

    @Query("SELECT * FROM app_config WHERE configKey = :key LIMIT 1")
    fun observe(key: String): Flow<AppConfigEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun put(entity: AppConfigEntity)
}

@Dao
interface StudentDao {
    @Query("SELECT * FROM students ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<StudentEntity>>

    @Query("SELECT * FROM students ORDER BY createdAt DESC")
    suspend fun getAll(): List<StudentEntity>

    @Query("SELECT * FROM students WHERE id = :id LIMIT 1")
    fun observeById(id: Long): Flow<StudentEntity?>

    @Query("SELECT * FROM students WHERE id = :id LIMIT 1")
    suspend fun getById(id: Long): StudentEntity?

    @Query("SELECT * FROM students WHERE LOWER(TRIM(name)) = LOWER(TRIM(:name)) LIMIT 1")
    suspend fun findByName(name: String): StudentEntity?

    @Query("SELECT * FROM students WHERE addedByStaffCode = :staffCode ORDER BY createdAt DESC")
    fun observeByStaffCode(staffCode: String): Flow<List<StudentEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(student: StudentEntity): Long

    @Update
    suspend fun update(student: StudentEntity)

    @Delete
    suspend fun delete(student: StudentEntity)

    @Query("DELETE FROM students WHERE id = :id")
    suspend fun deleteById(id: Long)
}

@Dao
interface StaffDao {
    @Query("SELECT * FROM staff_members ORDER BY role DESC, code ASC")
    fun observeAll(): Flow<List<StaffMemberEntity>>

    @Query("SELECT * FROM staff_members WHERE role = :role ORDER BY code ASC")
    fun observeByRole(role: String): Flow<List<StaffMemberEntity>>

    @Query("SELECT * FROM staff_members WHERE role = 'WORKING' AND active = 1 ORDER BY code ASC")
    suspend fun getActiveWorkingStaff(): List<StaffMemberEntity>

    @Query("SELECT * FROM staff_members WHERE UPPER(TRIM(code)) = UPPER(TRIM(:code)) AND role = :role LIMIT 1")
    suspend fun findByCodeAndRole(code: String, role: String): StaffMemberEntity?

    @Query("SELECT * FROM staff_members WHERE UPPER(TRIM(code)) = UPPER(TRIM(:code)) LIMIT 1")
    suspend fun findByCode(code: String): StaffMemberEntity?

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(staff: StaffMemberEntity): Long

    @Update
    suspend fun update(staff: StaffMemberEntity)

    @Query("DELETE FROM staff_members WHERE id = :id")
    suspend fun deleteById(id: Long)
}

@Dao
interface LessonDayDao {
    @Query("SELECT * FROM lesson_days ORDER BY dayNumber ASC")
    fun observeAll(): Flow<List<LessonDayEntity>>

    @Query("SELECT * FROM lesson_days WHERE dayNumber = :dayNumber LIMIT 1")
    fun observeByDay(dayNumber: Int): Flow<LessonDayEntity?>

    @Query("SELECT * FROM lesson_days WHERE dayNumber = :dayNumber LIMIT 1")
    suspend fun getByDay(dayNumber: Int): LessonDayEntity?

    @Query("SELECT COUNT(*) FROM lesson_days")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(days: List<LessonDayEntity>)

    @Update
    suspend fun update(day: LessonDayEntity)
}

@Dao
interface FinalExamDao {
    @Query("SELECT * FROM final_exam_questions ORDER BY orderIndex ASC, id ASC")
    fun observeQuestions(): Flow<List<FinalExamQuestionEntity>>

    @Query("SELECT * FROM final_exam_questions ORDER BY orderIndex ASC, id ASC")
    suspend fun getQuestions(): List<FinalExamQuestionEntity>

    @Query("SELECT COUNT(*) FROM final_exam_questions")
    suspend fun countQuestions(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQuestion(question: FinalExamQuestionEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQuestions(questions: List<FinalExamQuestionEntity>)

    @Update
    suspend fun updateQuestion(question: FinalExamQuestionEntity)

    @Query("DELETE FROM final_exam_questions WHERE id = :id")
    suspend fun deleteQuestion(id: Long)

    @Query("SELECT * FROM exam_attempts ORDER BY submittedAt DESC")
    fun observeAllAttempts(): Flow<List<ExamAttemptEntity>>

    @Query("SELECT * FROM exam_attempts WHERE studentId = :studentId ORDER BY submittedAt DESC")
    fun observeAttemptsForStudent(studentId: Long): Flow<List<ExamAttemptEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAttempt(attempt: ExamAttemptEntity): Long

    @Update
    suspend fun updateAttempt(attempt: ExamAttemptEntity)
}

@Dao
interface DispatchMessageDao {
    @Query("SELECT * FROM dispatch_messages ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<DispatchMessageEntity>>

    @Query("SELECT * FROM dispatch_messages WHERE UPPER(recipientWorkingCode) = UPPER(:workingCode) ORDER BY createdAt DESC")
    fun observeForWorkingStaff(workingCode: String): Flow<List<DispatchMessageEntity>>

    @Query("SELECT * FROM dispatch_messages WHERE UPPER(senderCode) = UPPER(:senderCode) ORDER BY createdAt DESC")
    fun observeForMarketingStaff(senderCode: String): Flow<List<DispatchMessageEntity>>

    @Query("SELECT * FROM dispatch_messages WHERE id = :id LIMIT 1")
    suspend fun getById(id: Long): DispatchMessageEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(message: DispatchMessageEntity): Long

    @Update
    suspend fun update(message: DispatchMessageEntity)
}

@Dao
interface ReviewDao {
    @Query("SELECT * FROM reviews ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<ReviewEntity>>

    @Query("SELECT COUNT(*) FROM reviews WHERE authorKey = :authorKey")
    fun observeCountByAuthor(authorKey: String): Flow<Int>

    @Query("SELECT COUNT(*) FROM reviews WHERE authorKey = :authorKey")
    suspend fun countByAuthor(authorKey: String): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(review: ReviewEntity): Long

    @Query("DELETE FROM reviews WHERE id = :id")
    suspend fun deleteById(id: Long)
}

@Dao
interface ContactChannelDao {
    @Query("SELECT * FROM contact_channels ORDER BY orderIndex ASC, id ASC")
    fun observeAll(): Flow<List<ContactChannelEntity>>

    @Query("SELECT COUNT(*) FROM contact_channels")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(channel: ContactChannelEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(channels: List<ContactChannelEntity>)

    @Update
    suspend fun update(channel: ContactChannelEntity)

    @Query("DELETE FROM contact_channels WHERE id = :id")
    suspend fun deleteById(id: Long)
}

@Dao
interface WorksheetAttemptDao {
    @Query("SELECT * FROM worksheet_attempts WHERE studentId = :studentId AND dayNumber = :dayNumber ORDER BY attemptedAt DESC LIMIT 1")
    fun observeLatest(studentId: Long, dayNumber: Int): Flow<WorksheetAttemptEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(attempt: WorksheetAttemptEntity): Long
}

@Dao
interface TutorMessageDao {
    @Query("SELECT * FROM tutor_messages WHERE studentId = :studentId AND dayNumber = :dayNumber ORDER BY createdAt ASC")
    fun observeConversation(studentId: Long, dayNumber: Int): Flow<List<TutorMessageEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(message: TutorMessageEntity): Long

    @Query("DELETE FROM tutor_messages WHERE studentId = :studentId AND dayNumber = :dayNumber")
    suspend fun clearConversation(studentId: Long, dayNumber: Int)
}
