package com.example.data.repository

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.SessionPreferences
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.UUID

private val Context.lexoraDataStore: DataStore<Preferences> by preferencesDataStore(name = "lexora_session")

class SessionStore(private val context: Context) {
    private val KEY_STUDENT_ID = longPreferencesKey("active_student_id")
    private val KEY_STAFF_CODE = stringPreferencesKey("active_staff_code")
    private val KEY_STAFF_ROLE = stringPreferencesKey("active_staff_role")
    private val KEY_REVIEW_AUTHOR = stringPreferencesKey("review_author_key")
    private val KEY_SPLASH_SHOWN = booleanPreferencesKey("splash_shown")

    val sessionFlow: Flow<SessionPreferences> = context.lexoraDataStore.data.map { prefs ->
        val rawStudent = prefs[KEY_STUDENT_ID]
        val author = prefs[KEY_REVIEW_AUTHOR] ?: "device_guest"
        SessionPreferences(
            activeStudentId = rawStudent?.takeIf { it > 0L },
            activeStaffCode = prefs[KEY_STAFF_CODE]?.takeIf { it.isNotBlank() },
            activeStaffRole = prefs[KEY_STAFF_ROLE]?.takeIf { it.isNotBlank() },
            reviewAuthorKey = author,
            splashShown = prefs[KEY_SPLASH_SHOWN] ?: false
        )
    }

    suspend fun ensureReviewAuthorKey() {
        context.lexoraDataStore.edit { prefs ->
            if (prefs[KEY_REVIEW_AUTHOR].isNullOrBlank()) {
                prefs[KEY_REVIEW_AUTHOR] = "usr_${UUID.randomUUID().toString().take(12)}"
            }
        }
    }

    suspend fun setActiveStudentId(studentId: Long?) {
        context.lexoraDataStore.edit { prefs ->
            if (studentId == null) prefs.remove(KEY_STUDENT_ID)
            else prefs[KEY_STUDENT_ID] = studentId
        }
    }

    suspend fun setActiveStaff(code: String?, role: String?) {
        context.lexoraDataStore.edit { prefs ->
            if (code.isNullOrBlank() || role.isNullOrBlank()) {
                prefs.remove(KEY_STAFF_CODE)
                prefs.remove(KEY_STAFF_ROLE)
            } else {
                prefs[KEY_STAFF_CODE] = code
                prefs[KEY_STAFF_ROLE] = role
            }
        }
    }
}
