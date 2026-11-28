package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "statistika_rme_prefs")

data class LearningProgressState(
    val completedLessons: Set<String> = emptySet(),
    val completedExplorations: Set<String> = emptySet(),
    val bestQuizScore: Int? = null,
    val lastQuizScore: Int? = null,
    val darkModeOverride: Boolean? = null
)

class ProgressPreferencesRepository(private val context: Context) {

    private object Keys {
        val COMPLETED_LESSONS = stringSetPreferencesKey("completed_lessons")
        val COMPLETED_EXPLORATIONS = stringSetPreferencesKey("completed_explorations")
        val BEST_QUIZ_SCORE = intPreferencesKey("best_quiz_score")
        val LAST_QUIZ_SCORE = intPreferencesKey("last_quiz_score")
        val HAS_QUIZ_SCORE = booleanPreferencesKey("has_quiz_score")
        val DARK_MODE = booleanPreferencesKey("dark_mode_override")
        val HAS_DARK_MODE_OVERRIDE = booleanPreferencesKey("has_dark_mode_override")
    }

    val progressFlow: Flow<LearningProgressState> = context.dataStore.data.map { prefs ->
        val hasQuiz = prefs[Keys.HAS_QUIZ_SCORE] ?: false
        val hasDarkOverride = prefs[Keys.HAS_DARK_MODE_OVERRIDE] ?: false
        LearningProgressState(
            completedLessons = prefs[Keys.COMPLETED_LESSONS] ?: emptySet(),
            completedExplorations = prefs[Keys.COMPLETED_EXPLORATIONS] ?: emptySet(),
            bestQuizScore = if (hasQuiz) prefs[Keys.BEST_QUIZ_SCORE] else null,
            lastQuizScore = if (hasQuiz) prefs[Keys.LAST_QUIZ_SCORE] else null,
            darkModeOverride = if (hasDarkOverride) prefs[Keys.DARK_MODE] else null
        )
    }

    suspend fun toggleLessonCompleted(lessonId: String, completed: Boolean) {
        context.dataStore.edit { prefs ->
            val current = prefs[Keys.COMPLETED_LESSONS]?.toMutableSet() ?: mutableSetOf()
            if (completed) current.add(lessonId) else current.remove(lessonId)
            prefs[Keys.COMPLETED_LESSONS] = current
        }
    }

    suspend fun markExplorationDone(lessonId: String) {
        context.dataStore.edit { prefs ->
            val current = prefs[Keys.COMPLETED_EXPLORATIONS]?.toMutableSet() ?: mutableSetOf()
            current.add(lessonId)
            prefs[Keys.COMPLETED_EXPLORATIONS] = current
        }
    }

    suspend fun saveQuizScore(score: Int) {
        context.dataStore.edit { prefs ->
            val previousBest = if (prefs[Keys.HAS_QUIZ_SCORE] == true) {
                prefs[Keys.BEST_QUIZ_SCORE] ?: 0
            } else {
                0
            }
            prefs[Keys.HAS_QUIZ_SCORE] = true
            prefs[Keys.LAST_QUIZ_SCORE] = score
            prefs[Keys.BEST_QUIZ_SCORE] = maxOf(previousBest, score)
        }
    }

    suspend fun setDarkMode(isDark: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[Keys.HAS_DARK_MODE_OVERRIDE] = true
            prefs[Keys.DARK_MODE] = isDark
        }
    }
}
