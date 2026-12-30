package com.example.ageinmotionv2.data

import android.content.Context
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.ageinmotionv2.ui.ClockFace
import com.example.ageinmotionv2.ui.WidgetTheme
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.ageDataStore by preferencesDataStore(
    name = "age_in_motion_preferences"
)

class AgePreferences(
    private val context: Context
) {

    private object Keys {
        val BIRTH_DATE = stringPreferencesKey("birth_date")
        val BIRTH_TIME = stringPreferencesKey("birth_time")
        val CLOCK_FACE = intPreferencesKey("clock_face")
        val DARK_THEME = booleanPreferencesKey("dark_theme")
        val WIDGET_THEME = intPreferencesKey("widget_theme")
        val LAST_UPDATE_CHECK_MS = longPreferencesKey("last_update_check_ms")
        val DISMISSED_UPDATE_TAG = stringPreferencesKey("dismissed_update_tag")
    }

    val darkTheme: Flow<Boolean?> =
        context.ageDataStore.data.map { preferences ->
            preferences[Keys.DARK_THEME]
        }

    val birthDate: Flow<String?> =
        context.ageDataStore.data.map { preferences ->
            preferences[Keys.BIRTH_DATE]
        }

    val birthTime: Flow<String?> =
        context.ageDataStore.data.map { preferences ->
            preferences[Keys.BIRTH_TIME]
        }

    val clockFace: Flow<ClockFace> =
        context.ageDataStore.data.map { preferences ->
            val ordinal = preferences[Keys.CLOCK_FACE] ?: ClockFace.DecimalYears.ordinal
            ClockFace.entries.getOrElse(ordinal) { ClockFace.DecimalYears }
        }

    val widgetTheme: Flow<WidgetTheme> =
        context.ageDataStore.data.map { preferences ->
            val ordinal = preferences[Keys.WIDGET_THEME] ?: WidgetTheme.Default.ordinal
            WidgetTheme.entries.getOrElse(ordinal) { WidgetTheme.Default }
        }

    val lastUpdateCheckMs: Flow<Long> =
        context.ageDataStore.data.map { preferences ->
            preferences[Keys.LAST_UPDATE_CHECK_MS] ?: 0L
        }

    val dismissedUpdateTag: Flow<String?> =
        context.ageDataStore.data.map { preferences ->
            preferences[Keys.DISMISSED_UPDATE_TAG]
        }

    suspend fun saveLastUpdateCheckMs(timestampMs: Long) {
        context.ageDataStore.edit { preferences ->
            preferences[Keys.LAST_UPDATE_CHECK_MS] = timestampMs
        }
    }

    suspend fun saveDismissedUpdateTag(tag: String) {
        context.ageDataStore.edit { preferences ->
            preferences[Keys.DISMISSED_UPDATE_TAG] = tag
        }
    }

    suspend fun saveWidgetTheme(
        theme: WidgetTheme
    ) {
        context.ageDataStore.edit { preferences ->
            preferences[Keys.WIDGET_THEME] = theme.ordinal
        }
        saveGlobalWidgetTheme(theme)
    }

    suspend fun saveBirthDate(
        date: String
    ) {
        context.ageDataStore.edit { preferences ->
            preferences[Keys.BIRTH_DATE] = date
        }
    }

    suspend fun saveBirthTime(
        time: String
    ) {
        context.ageDataStore.edit { preferences ->
            preferences[Keys.BIRTH_TIME] = time
        }
    }

    suspend fun saveClockFace(
        clockFace: ClockFace
    ) {
        context.ageDataStore.edit { preferences ->
            preferences[Keys.CLOCK_FACE] = clockFace.ordinal
        }
    }

    suspend fun saveDarkTheme(
        isDark: Boolean
    ) {
        context.ageDataStore.edit { preferences ->
            preferences[Keys.DARK_THEME] = isDark
        }
    }

    suspend fun clearBirthTime() {
        context.ageDataStore.edit { preferences ->
            preferences.remove(Keys.BIRTH_TIME)
        }
    }

    suspend fun clearBirthData() {
        context.ageDataStore.edit { preferences ->
            preferences.remove(Keys.BIRTH_DATE)
            preferences.remove(Keys.BIRTH_TIME)
        }
    }

    private val widgetPrefs = context.getSharedPreferences("age_clock_widgets", Context.MODE_PRIVATE)

    fun getWidgetClockFace(appWidgetId: Int): ClockFace {
        val ordinal = widgetPrefs.getInt("widget_${appWidgetId}_face", -1)
        if (ordinal != -1) {
            return ClockFace.entries.getOrElse(ordinal) { ClockFace.Default }
        }
        try {
            val appWidgetManager = android.appwidget.AppWidgetManager.getInstance(context)
            val options = appWidgetManager.getAppWidgetOptions(appWidgetId)
            val optOrdinal = options?.getInt("extra_clock_face_ordinal", -1) ?: -1
            if (optOrdinal != -1) {
                val face = ClockFace.entries.getOrElse(optOrdinal) { ClockFace.Default }
                saveWidgetClockFace(appWidgetId, face)
                return face
            }
        } catch (_: Exception) {}

        val pendingOrdinal = widgetPrefs.getInt("pending_pin_face", -1)
        if (pendingOrdinal != -1) {
            val face = ClockFace.entries.getOrElse(pendingOrdinal) { ClockFace.Default }
            saveWidgetClockFace(appWidgetId, face)
            widgetPrefs.edit().remove("pending_pin_face").apply()
            return face
        }
        saveWidgetClockFace(appWidgetId, ClockFace.Default)
        return ClockFace.Default
    }

    fun saveWidgetClockFace(appWidgetId: Int, face: ClockFace) {
        widgetPrefs.edit().putInt("widget_${appWidgetId}_face", face.ordinal).apply()
    }

    fun setPendingPinClockFace(face: ClockFace) {
        widgetPrefs.edit().putInt("pending_pin_face", face.ordinal).apply()
    }

    fun getWidgetTheme(appWidgetId: Int): WidgetTheme {
        val ordinal = widgetPrefs.getInt("widget_${appWidgetId}_theme", -1)
        if (ordinal != -1) {
            return WidgetTheme.entries.getOrElse(ordinal) { WidgetTheme.Default }
        }
        try {
            val appWidgetManager = android.appwidget.AppWidgetManager.getInstance(context)
            val options = appWidgetManager.getAppWidgetOptions(appWidgetId)
            val optOrdinal = options?.getInt("extra_widget_theme_ordinal", -1) ?: -1
            if (optOrdinal != -1) {
                val theme = WidgetTheme.entries.getOrElse(optOrdinal) { WidgetTheme.Default }
                saveWidgetTheme(appWidgetId, theme)
                return theme
            }
        } catch (_: Exception) {}

        val pendingOrdinal = widgetPrefs.getInt("pending_pin_theme", -1)
        if (pendingOrdinal != -1) {
            val theme = WidgetTheme.entries.getOrElse(pendingOrdinal) { WidgetTheme.Default }
            saveWidgetTheme(appWidgetId, theme)
            widgetPrefs.edit().remove("pending_pin_theme").apply()
            return theme
        }
        val globalOrdinal = widgetPrefs.getInt("global_widget_theme", WidgetTheme.Default.ordinal)
        val defaultTheme = WidgetTheme.entries.getOrElse(globalOrdinal) { WidgetTheme.Default }
        saveWidgetTheme(appWidgetId, defaultTheme)
        return defaultTheme
    }

    fun saveWidgetTheme(appWidgetId: Int, theme: WidgetTheme) {
        widgetPrefs.edit().putInt("widget_${appWidgetId}_theme", theme.ordinal).apply()
    }

    fun setPendingPinWidgetTheme(theme: WidgetTheme) {
        widgetPrefs.edit().putInt("pending_pin_theme", theme.ordinal).apply()
    }

    fun saveGlobalWidgetTheme(theme: WidgetTheme) {
        widgetPrefs.edit().putInt("global_widget_theme", theme.ordinal).apply()
    }

    fun removeWidgetClockFace(appWidgetId: Int) {
        widgetPrefs.edit()
            .remove("widget_${appWidgetId}_face")
            .remove("widget_${appWidgetId}_theme")
            .apply()
    }
}
