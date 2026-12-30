package com.example.ageinmotionv2.widget

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.appwidget.AppWidgetManager
import android.content.BroadcastReceiver
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import android.util.TypedValue
import android.view.View
import android.widget.RemoteViews
import androidx.core.app.NotificationCompat
import com.example.ageinmotionv2.MainActivity
import com.example.ageinmotionv2.R
import com.example.ageinmotionv2.core.AgeCalculator
import com.example.ageinmotionv2.data.AgePreferences
import com.example.ageinmotionv2.ui.ClockFace
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

class AgeUpdateService : Service() {

    private val serviceJob = SupervisorJob()
    private val serviceScope = CoroutineScope(Dispatchers.Default + serviceJob)

    private val preferences by lazy { AgePreferences(this) }

    private var currentBirthDateTime: LocalDateTime? = null

    @Volatile
    private var isScreenOn = true

    private val screenReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            when (intent.action) {
                Intent.ACTION_SCREEN_OFF -> {
                    isScreenOn = false
                }
                Intent.ACTION_SCREEN_ON -> {
                    isScreenOn = true
                    updateWidgets()
                }
            }
        }
    }

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
        startInForeground()

        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_SCREEN_OFF)
            addAction(Intent.ACTION_SCREEN_ON)
        }
        registerReceiver(screenReceiver, filter)

        // Observe birth data reactively and cache in memory
        serviceScope.launch {
            combine(
                preferences.birthDate,
                preferences.birthTime
            ) { dateStr, timeStr ->
                Pair(dateStr, timeStr)
            }.collect { (dateStr, timeStr) ->
                currentBirthDateTime = if (dateStr != null) {
                    try {
                        val d = LocalDate.parse(dateStr, DateTimeFormatter.ISO_LOCAL_DATE)
                        val t = timeStr?.let {
                            LocalTime.parse(it, DateTimeFormatter.ISO_LOCAL_TIME)
                        } ?: LocalTime.MIDNIGHT
                        LocalDateTime.of(d, t)
                    } catch (e: Exception) {
                        null
                    }
                } else {
                    null
                }
                updateWidgets()
            }
        }

        // High frequency 50ms tick loop (~20 FPS)
        serviceScope.launch {
            while (isActive) {
                if (isScreenOn) {
                    if (hasWidgets()) {
                        updateWidgets()
                    } else {
                        stopSelf()
                        break
                    }
                }
                delay(50L)
            }
        }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        updateWidgets()
        return START_STICKY
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onDestroy() {
        super.onDestroy()
        try {
            unregisterReceiver(screenReceiver)
        } catch (_: Exception) {}
        serviceScope.cancel()
    }

    private fun hasWidgets(): Boolean {
        val appWidgetManager = AppWidgetManager.getInstance(this)
        val componentName = ComponentName(this, AgeWidgetReceiver::class.java)
        return appWidgetManager.getAppWidgetIds(componentName).isNotEmpty()
    }

    private fun updateWidgets() {
        val appWidgetManager = AppWidgetManager.getInstance(this)
        val componentName = ComponentName(this, AgeWidgetReceiver::class.java)
        val appWidgetIds = appWidgetManager.getAppWidgetIds(componentName)
        if (appWidgetIds.isEmpty()) return

        val birth = currentBirthDateTime
        val now = ZonedDateTime.now()

        val clickIntent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            this,
            0,
            clickIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        for (appWidgetId in appWidgetIds) {
            val views = RemoteViews(packageName, R.layout.widget_age)
            views.setOnClickPendingIntent(R.id.widget_root, pendingIntent)

            val theme = preferences.getWidgetTheme(appWidgetId)
            views.setInt(R.id.widget_root, "setBackgroundResource", theme.bgDrawableRes)

            val titleColor = if (theme.isLightText) android.graphics.Color.WHITE else 0xFF1C1C1E.toInt()
            val subtitleColor = if (theme.isLightText) 0xFF9E9E9E.toInt() else 0xFF636366.toInt()
            views.setTextColor(R.id.widget_title, titleColor)
            views.setTextColor(R.id.widget_subtitle, subtitleColor)

            if (birth == null) {
                views.setViewVisibility(R.id.widget_subtitle, View.GONE)
                views.setTextViewTextSize(R.id.widget_title, TypedValue.COMPLEX_UNIT_SP, 18f)
                views.setTextViewText(R.id.widget_title, "Tap to setup AgeClock")
                appWidgetManager.updateAppWidget(appWidgetId, views)
                continue
            }

            val face = preferences.getWidgetClockFace(appWidgetId)
            when (face) {
                ClockFace.DecimalYears -> {
                    val years = AgeCalculator.calculateAgeInYears(birth, now)
                    views.setViewVisibility(R.id.widget_subtitle, View.GONE)
                    views.setTextViewTextSize(R.id.widget_title, TypedValue.COMPLEX_UNIT_SP, 32f)
                    views.setTextViewText(
                        R.id.widget_title,
                        String.format(Locale.US, "%.9f", years)
                    )
                }

                ClockFace.Breakdown -> {
                    val b = AgeCalculator.calculateBreakdown(birth, now)
                    views.setViewVisibility(R.id.widget_subtitle, View.VISIBLE)
                    views.setTextViewTextSize(R.id.widget_title, TypedValue.COMPLEX_UNIT_SP, 22f)
                    views.setTextViewText(
                        R.id.widget_subtitle,
                        String.format(Locale.US, "%dY %dM %dD", b.years, b.months, b.days)
                    )
                    views.setTextViewText(
                        R.id.widget_title,
                        String.format(
                            Locale.US,
                            "%02d:%02d:%02d.%03d",
                            b.hours,
                            b.minutes,
                            b.seconds,
                            (b.fractionalSeconds * 1000).toInt()
                        )
                    )
                }

                ClockFace.BigSeconds -> {
                    val elapsed = AgeCalculator.calculateElapsed(birth, now)
                    views.setViewVisibility(R.id.widget_subtitle, View.VISIBLE)
                    views.setTextViewTextSize(R.id.widget_title, TypedValue.COMPLEX_UNIT_SP, 22f)
                    views.setTextViewText(R.id.widget_subtitle, "ELAPSED SECONDS")
                    views.setTextViewText(
                        R.id.widget_title,
                        String.format(
                            Locale.US,
                            "%d.%03d s",
                            elapsed.totalSeconds,
                            (elapsed.fractionalSeconds * 1000).toInt()
                        )
                    )
                }

                ClockFace.NextBirthday -> {
                    val countdown = AgeCalculator.timeUntilNextBirthday(birth, now)
                    views.setViewVisibility(R.id.widget_subtitle, View.VISIBLE)
                    views.setTextViewTextSize(R.id.widget_title, TypedValue.COMPLEX_UNIT_SP, 20f)
                    val subtitleText = if (countdown.turningAge > 0) {
                        "TURNING ${countdown.turningAge} IN"
                    } else {
                        "NEXT BIRTHDAY IN"
                    }
                    views.setTextViewText(R.id.widget_subtitle, subtitleText)
                    views.setTextViewText(
                        R.id.widget_title,
                        String.format(
                            Locale.US,
                            "%dd %02dh %02dm %02ds",
                            countdown.days,
                            countdown.hours,
                            countdown.minutes,
                            countdown.seconds
                        )
                    )
                }
            }

            appWidgetManager.updateAppWidget(appWidgetId, views)
        }
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "AgeClock Live Display",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Keeps widget display updated in real-time"
                setShowBadge(false)
            }
            val manager = getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(channel)
        }
    }

    private fun startInForeground() {
        val notification: Notification = NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("AgeClock")
            .setContentText("Live widget active")
            .setSmallIcon(R.mipmap.ic_launcher)
            .setOngoing(true)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setCategory(NotificationCompat.CATEGORY_SERVICE)
            .build()

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            startForeground(
                NOTIFICATION_ID,
                notification,
                ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE
            )
        } else {
            startForeground(NOTIFICATION_ID, notification)
        }
    }

    companion object {
        private const val CHANNEL_ID = "age_widget_channel"
        private const val NOTIFICATION_ID = 2001

        fun start(context: Context) {
            val appWidgetManager = AppWidgetManager.getInstance(context)
            val componentName = ComponentName(context, AgeWidgetReceiver::class.java)
            val ids = appWidgetManager.getAppWidgetIds(componentName)
            if (ids.isEmpty()) return

            val intent = Intent(context, AgeUpdateService::class.java)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                context.startForegroundService(intent)
            } else {
                context.startService(intent)
            }
        }

        fun stop(context: Context) {
            val intent = Intent(context, AgeUpdateService::class.java)
            context.stopService(intent)
        }
    }
}
