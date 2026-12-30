package com.example.ageinmotionv2.widget

import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import com.example.ageinmotionv2.data.AgePreferences
import com.example.ageinmotionv2.ui.ClockFace

import com.example.ageinmotionv2.ui.WidgetTheme

class AgeWidgetReceiver : AppWidgetProvider() {

    companion object {
        const val ACTION_WIDGET_PINNED = "com.example.ageinmotionv2.WIDGET_PINNED"
        const val EXTRA_CLOCK_FACE_ORDINAL = "extra_clock_face_ordinal"
        const val EXTRA_WIDGET_THEME_ORDINAL = "extra_widget_theme_ordinal"
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        if (intent.action == ACTION_WIDGET_PINNED) {
            val appWidgetId = intent.getIntExtra(
                AppWidgetManager.EXTRA_APPWIDGET_ID,
                AppWidgetManager.INVALID_APPWIDGET_ID
            )
            val faceOrdinal = intent.getIntExtra(EXTRA_CLOCK_FACE_ORDINAL, -1)
            val themeOrdinal = intent.getIntExtra(EXTRA_WIDGET_THEME_ORDINAL, -1)
            if (appWidgetId != AppWidgetManager.INVALID_APPWIDGET_ID) {
                val prefs = AgePreferences(context)
                if (faceOrdinal != -1) {
                    val face = ClockFace.entries.getOrElse(faceOrdinal) { ClockFace.Default }
                    prefs.saveWidgetClockFace(appWidgetId, face)
                }
                if (themeOrdinal != -1) {
                    val theme = WidgetTheme.entries.getOrElse(themeOrdinal) { WidgetTheme.Default }
                    prefs.saveWidgetTheme(appWidgetId, theme)
                }
                AgeUpdateService.start(context)
            }
        }
    }

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        super.onUpdate(context, appWidgetManager, appWidgetIds)
        AgeUpdateService.start(context)
    }

    override fun onDeleted(context: Context, appWidgetIds: IntArray) {
        super.onDeleted(context, appWidgetIds)
        val prefs = AgePreferences(context)
        for (id in appWidgetIds) {
            prefs.removeWidgetClockFace(id)
        }
    }

    override fun onEnabled(context: Context) {
        super.onEnabled(context)
        AgeUpdateService.start(context)
    }

    override fun onDisabled(context: Context) {
        super.onDisabled(context)
        AgeUpdateService.stop(context)
    }
}
