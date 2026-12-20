package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "ren_ai_prefs")

data class UserSettings(
    val assistantName: String = "REN AI",
    val ownerName: String = "Owner",
    val primaryLanguage: String = "Malayalam",
    val personality: String = "Helpful & Concise",
    val responseStyle: String = "Action-oriented",
    val voiceOutputEnabled: Boolean = true,
    val voiceRate: Float = 1.0f,
    val darkTheme: Boolean = true,
    val agentMode: String = "ACTION", // ASSISTANT, ACTION, AUTOMATION
    val dailyApiLimit: Int = 100,
    val apiCallsToday: Int = 0,
    val apiCallsDate: String = todayIstDate(),
    val biometricLockEnabled: Boolean = false,
    val cvFileName: String = "",
    val cvTextSummary: String = "",
    val lastBriefing: String = ""
)

fun todayIstDate(): String {
    val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
    sdf.timeZone = TimeZone.getTimeZone("Asia/Kolkata")
    return sdf.format(Date())
}

class PreferencesRepository(private val context: Context) {
    private object Keys {
        val ASSISTANT_NAME = stringPreferencesKey("assistant_name")
        val OWNER_NAME = stringPreferencesKey("owner_name")
        val PRIMARY_LANGUAGE = stringPreferencesKey("primary_language")
        val PERSONALITY = stringPreferencesKey("personality")
        val RESPONSE_STYLE = stringPreferencesKey("response_style")
        val VOICE_OUTPUT = booleanPreferencesKey("voice_output")
        val VOICE_RATE = floatPreferencesKey("voice_rate")
        val DARK_THEME = booleanPreferencesKey("dark_theme")
        val AGENT_MODE = stringPreferencesKey("agent_mode")
        val DAILY_API_LIMIT = intPreferencesKey("daily_api_limit")
        val API_CALLS_TODAY = intPreferencesKey("api_calls_today")
        val API_CALLS_DATE = stringPreferencesKey("api_calls_date")
        val BIOMETRIC_LOCK = booleanPreferencesKey("biometric_lock")
        val CV_FILE_NAME = stringPreferencesKey("cv_file_name")
        val CV_TEXT_SUMMARY = stringPreferencesKey("cv_text_summary")
        val LAST_BRIEFING = stringPreferencesKey("last_briefing")
    }

    val settings: Flow<UserSettings> = context.dataStore.data.map { prefs ->
        val today = todayIstDate()
        val storedDate = prefs[Keys.API_CALLS_DATE] ?: today
        val callsToday = if (storedDate == today) prefs[Keys.API_CALLS_TODAY] ?: 0 else 0
        UserSettings(
            assistantName = prefs[Keys.ASSISTANT_NAME] ?: "REN AI",
            ownerName = prefs[Keys.OWNER_NAME] ?: "Owner",
            primaryLanguage = prefs[Keys.PRIMARY_LANGUAGE] ?: "Malayalam",
            personality = prefs[Keys.PERSONALITY] ?: "Helpful & Concise",
            responseStyle = prefs[Keys.RESPONSE_STYLE] ?: "Action-oriented",
            voiceOutputEnabled = prefs[Keys.VOICE_OUTPUT] ?: true,
            voiceRate = prefs[Keys.VOICE_RATE] ?: 1.0f,
            darkTheme = prefs[Keys.DARK_THEME] ?: true,
            agentMode = prefs[Keys.AGENT_MODE] ?: "ACTION",
            dailyApiLimit = prefs[Keys.DAILY_API_LIMIT] ?: 100,
            apiCallsToday = callsToday,
            apiCallsDate = today,
            biometricLockEnabled = prefs[Keys.BIOMETRIC_LOCK] ?: false,
            cvFileName = prefs[Keys.CV_FILE_NAME] ?: "",
            cvTextSummary = prefs[Keys.CV_TEXT_SUMMARY] ?: "",
            lastBriefing = prefs[Keys.LAST_BRIEFING] ?: ""
        )
    }

    suspend fun updateSettings(transform: (UserSettings) -> UserSettings) {
        context.dataStore.edit { prefs ->
            val current = UserSettings(
                assistantName = prefs[Keys.ASSISTANT_NAME] ?: "REN AI",
                ownerName = prefs[Keys.OWNER_NAME] ?: "Owner",
                primaryLanguage = prefs[Keys.PRIMARY_LANGUAGE] ?: "Malayalam",
                personality = prefs[Keys.PERSONALITY] ?: "Helpful & Concise",
                responseStyle = prefs[Keys.RESPONSE_STYLE] ?: "Action-oriented",
                voiceOutputEnabled = prefs[Keys.VOICE_OUTPUT] ?: true,
                voiceRate = prefs[Keys.VOICE_RATE] ?: 1.0f,
                darkTheme = prefs[Keys.DARK_THEME] ?: true,
                agentMode = prefs[Keys.AGENT_MODE] ?: "ACTION",
                dailyApiLimit = prefs[Keys.DAILY_API_LIMIT] ?: 100,
                apiCallsToday = prefs[Keys.API_CALLS_TODAY] ?: 0,
                apiCallsDate = prefs[Keys.API_CALLS_DATE] ?: todayIstDate(),
                biometricLockEnabled = prefs[Keys.BIOMETRIC_LOCK] ?: false,
                cvFileName = prefs[Keys.CV_FILE_NAME] ?: "",
                cvTextSummary = prefs[Keys.CV_TEXT_SUMMARY] ?: "",
                lastBriefing = prefs[Keys.LAST_BRIEFING] ?: ""
            )
            val updated = transform(current)
            prefs[Keys.ASSISTANT_NAME] = updated.assistantName
            prefs[Keys.OWNER_NAME] = updated.ownerName
            prefs[Keys.PRIMARY_LANGUAGE] = updated.primaryLanguage
            prefs[Keys.PERSONALITY] = updated.personality
            prefs[Keys.RESPONSE_STYLE] = updated.responseStyle
            prefs[Keys.VOICE_OUTPUT] = updated.voiceOutputEnabled
            prefs[Keys.VOICE_RATE] = updated.voiceRate
            prefs[Keys.DARK_THEME] = updated.darkTheme
            prefs[Keys.AGENT_MODE] = updated.agentMode
            prefs[Keys.DAILY_API_LIMIT] = updated.dailyApiLimit
            prefs[Keys.API_CALLS_TODAY] = updated.apiCallsToday
            prefs[Keys.API_CALLS_DATE] = updated.apiCallsDate
            prefs[Keys.BIOMETRIC_LOCK] = updated.biometricLockEnabled
            prefs[Keys.CV_FILE_NAME] = updated.cvFileName
            prefs[Keys.CV_TEXT_SUMMARY] = updated.cvTextSummary
            prefs[Keys.LAST_BRIEFING] = updated.lastBriefing
        }
    }

    suspend fun incrementApiCallCount() {
        val today = todayIstDate()
        context.dataStore.edit { prefs ->
            val storedDate = prefs[Keys.API_CALLS_DATE] ?: today
            val currentCount = if (storedDate == today) prefs[Keys.API_CALLS_TODAY] ?: 0 else 0
            prefs[Keys.API_CALLS_DATE] = today
            prefs[Keys.API_CALLS_TODAY] = currentCount + 1
        }
    }

    suspend fun resetApiCallCount() {
        val today = todayIstDate()
        context.dataStore.edit { prefs ->
            prefs[Keys.API_CALLS_DATE] = today
            prefs[Keys.API_CALLS_TODAY] = 0
        }
    }
}
