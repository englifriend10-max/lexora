package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        AppConfigEntity::class,
        StudentEntity::class,
        StaffMemberEntity::class,
        LessonDayEntity::class,
        FinalExamQuestionEntity::class,
        ExamAttemptEntity::class,
        DispatchMessageEntity::class,
        ReviewEntity::class,
        ContactChannelEntity::class,
        WorksheetAttemptEntity::class,
        TutorMessageEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class LexoraDatabase : RoomDatabase() {
    abstract fun appConfigDao(): AppConfigDao
    abstract fun studentDao(): StudentDao
    abstract fun staffDao(): StaffDao
    abstract fun lessonDayDao(): LessonDayDao
    abstract fun finalExamDao(): FinalExamDao
    abstract fun dispatchMessageDao(): DispatchMessageDao
    abstract fun reviewDao(): ReviewDao
    abstract fun contactChannelDao(): ContactChannelDao
    abstract fun worksheetAttemptDao(): WorksheetAttemptDao
    abstract fun tutorMessageDao(): TutorMessageDao

    companion object {
        @Volatile
        private var INSTANCE: LexoraDatabase? = null

        fun getInstance(context: Context): LexoraDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    LexoraDatabase::class.java,
                    "lexora_grammar_db"
                ).fallbackToDestructiveMigration().build().also { INSTANCE = it }
            }
        }
    }
}
