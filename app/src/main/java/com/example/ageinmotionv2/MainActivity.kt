package com.example.ageinmotionv2

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import com.example.ageinmotionv2.widget.AgeUpdateService
import com.example.ageinmotionv2.widget.AgeWidgetReceiver
import com.example.ageinmotionv2.ui.WidgetTheme
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import kotlinx.coroutines.launch
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ageinmotionv2.core.AgeCalculator
import com.example.ageinmotionv2.data.AgePreferences
import com.example.ageinmotionv2.ui.ClockFace
import com.example.ageinmotionv2.ui.clockfaces.BigSecondsFace
import com.example.ageinmotionv2.ui.clockfaces.BreakdownFace
import com.example.ageinmotionv2.ui.clockfaces.CountdownFace
import com.example.ageinmotionv2.ui.clockfaces.DecimalYearsFace
import com.example.ageinmotionv2.ui.screens.SetupScreen
import com.example.ageinmotionv2.ui.screens.CosmicScreen
import com.example.ageinmotionv2.ui.screens.LifeGridScreen
import com.example.ageinmotionv2.ui.screens.MilestonesScreen
import androidx.compose.material3.Scaffold
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Icon
import com.example.ageinmotionv2.ui.navigation.AppBottomBar
import com.example.ageinmotionv2.ui.navigation.AppTab
import com.example.ageinmotionv2.ui.navigation.TabComingSoonScreen
import com.example.ageinmotionv2.ui.share.ShareCardData
import com.example.ageinmotionv2.ui.share.ShareCardDialog
import java.util.Locale
import com.example.ageinmotionv2.ui.theme.AgeInMotionV2Theme
import kotlinx.coroutines.delay
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.format.DateTimeFormatter

class MainActivity : ComponentActivity() {

    private val preferences by lazy { AgePreferences(this) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                requestPermissions(arrayOf(android.Manifest.permission.POST_NOTIFICATIONS), 101)
            }
        }

        AgeUpdateService.start(this)

        setContent {
            AgeInMotionApp(preferences)
        }
    }
}

@Composable
fun AgeInMotionApp(
    preferences: AgePreferences
) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current

    val birthDateFlow by preferences.birthDate.collectAsStateWithLifecycle(initialValue = null)
    val birthTimeFlow by preferences.birthTime.collectAsStateWithLifecycle(initialValue = null)
    val clockFaceFlow by preferences.clockFace.collectAsStateWithLifecycle(
        initialValue = ClockFace.Default
    )
    val widgetThemeFlow by preferences.widgetTheme.collectAsStateWithLifecycle(
        initialValue = WidgetTheme.Default
    )

    val darkThemePref by preferences.darkTheme.collectAsStateWithLifecycle(initialValue = null)
    val isSystemDark = isSystemInDarkTheme()
    val isDarkTheme = darkThemePref ?: isSystemDark

    val scope = rememberCoroutineScope()
    var isEditing by remember { mutableStateOf(false) }

    val onThemeToggle: () -> Unit = {
        scope.launch {
            preferences.saveDarkTheme(!isDarkTheme)
        }
    }

    AgeInMotionV2Theme(darkTheme = isDarkTheme) {

        val hasBirthData = birthDateFlow != null

        if (!hasBirthData || isEditing) {
            val initialDate = birthDateFlow?.let {
                try { LocalDate.parse(it, ISO_DATE) } catch (_: Exception) { null }
            }
            val initialTime = birthTimeFlow?.let {
                try { LocalTime.parse(it, ISO_TIME) } catch (_: Exception) { null }
            }

            SetupScreen(
                isDarkTheme = isDarkTheme,
                initialDate = initialDate,
                initialTime = initialTime,
                onThemeToggle = onThemeToggle,
                canCancel = hasBirthData,
                onCancel = { isEditing = false },
                onContinue = { date, time ->
                    scope.launch {
                        preferences.saveBirthDate(date.format(ISO_DATE))
                        if (time != null) {
                            preferences.saveBirthTime(time.format(ISO_TIME))
                        } else {
                            preferences.clearBirthTime()
                        }
                        isEditing = false
                        AgeUpdateService.start(context)
                    }
                }
            )
        } else {
            val birthDate = LocalDate.parse(birthDateFlow, ISO_DATE)
            val birthTime = birthTimeFlow
                ?.let { LocalTime.parse(it, ISO_TIME) }
                ?: LocalTime.MIDNIGHT

            AgeDisplayScreen(
                birthDate = birthDate,
                birthTime = birthTime,
                clockFace = clockFaceFlow,
                widgetTheme = widgetThemeFlow,
                isDarkTheme = isDarkTheme,
                onThemeToggle = onThemeToggle,
                onClockFaceChange = {
                    scope.launch { preferences.saveClockFace(it) }
                },
                onWidgetThemeChange = {
                    scope.launch { preferences.saveWidgetTheme(it) }
                },
                onEdit = {
                    isEditing = true
                }
            )
        }
    }
}

@Composable
fun AgeDisplayScreen(
    birthDate: LocalDate,
    birthTime: LocalTime,
    clockFace: ClockFace,
    widgetTheme: WidgetTheme,
    isDarkTheme: Boolean,
    onThemeToggle: () -> Unit,
    onClockFaceChange: (ClockFace) -> Unit,
    onWidgetThemeChange: (WidgetTheme) -> Unit,
    onEdit: () -> Unit
) {

    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current

    val birthDateTime = remember(birthDate, birthTime) {
        LocalDateTime.of(birthDate, birthTime)
    }

    var years by remember { mutableStateOf(0.0) }
    var breakdown by remember {
        mutableStateOf(
            AgeCalculator.calculateBreakdown(birthDateTime)
        )
    }
    var elapsed by remember {
        mutableStateOf(
            AgeCalculator.calculateElapsed(birthDateTime)
        )
    }
    var countdown by remember {
        mutableStateOf(
            AgeCalculator.timeUntilNextBirthday(birthDateTime)
        )
    }

    var currentTab by remember { mutableStateOf(AppTab.CLOCK) }
    var showShareDialog by remember { mutableStateOf(false) }

    LaunchedEffect(birthDateTime, currentTab) {
        if (currentTab == AppTab.CLOCK) {
            while (true) {
                val now = java.time.ZonedDateTime.now()
                years = AgeCalculator.calculateAgeInYears(birthDateTime, now)
                breakdown = AgeCalculator.calculateBreakdown(birthDateTime, now)
                elapsed = AgeCalculator.calculateElapsed(birthDateTime, now)
                countdown = AgeCalculator.timeUntilNextBirthday(birthDateTime, now)
                delay(50L)
            }
        } else {
            // Fresh calculation once on tab switch without continuous 50ms polling loop
            val now = java.time.ZonedDateTime.now()
            years = AgeCalculator.calculateAgeInYears(birthDateTime, now)
            breakdown = AgeCalculator.calculateBreakdown(birthDateTime, now)
            elapsed = AgeCalculator.calculateElapsed(birthDateTime, now)
            countdown = AgeCalculator.timeUntilNextBirthday(birthDateTime, now)
        }
    }

    Scaffold(
        bottomBar = {
            AppBottomBar(
                currentTab = currentTab,
                onTabSelected = { currentTab = it }
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 520.dp)
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // ─────────────────────────────
                // TOP BAR: Title + Share + Theme
                // ─────────────────────────────
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 4.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "AgeClock",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onBackground
                    )

                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        FilledTonalButton(
                            onClick = { showShareDialog = true },
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                            modifier = Modifier.height(34.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Share,
                                contentDescription = "Share",
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Share", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        }

                        Spacer(modifier = Modifier.width(8.dp))

                        Switch(
                            checked = isDarkTheme,
                            onCheckedChange = { onThemeToggle() }
                        )
                    }
                }

                // ─────────────────────────────
                // TAB CONTENT
                // ─────────────────────────────
                AnimatedContent(
                    targetState = currentTab,
                    transitionSpec = {
                        fadeIn(tween(180)) togetherWith fadeOut(tween(120))
                    },
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    label = "tabTransition"
                ) { activeTab ->
                    when (activeTab) {
                        AppTab.CLOCK -> {
                            BoxWithConstraints(
                                modifier = Modifier.fillMaxSize()
                            ) {
                                val minHeight = maxHeight
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = minHeight)
                                        .verticalScroll(rememberScrollState()),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Spacer(modifier = Modifier.height(4.dp))

                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 16.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        AnimatedContent(
                                            targetState = clockFace,
                                            transitionSpec = {
                                                fadeIn(tween(180)) togetherWith fadeOut(tween(120))
                                            },
                                            label = "clockFaceTransition"
                                        ) { activeFace ->
                                            when (activeFace) {
                                                ClockFace.DecimalYears -> DecimalYearsFace(years)
                                                ClockFace.Breakdown -> BreakdownFace(breakdown)
                                                ClockFace.BigSeconds -> BigSecondsFace(elapsed)
                                                ClockFace.NextBirthday -> CountdownFace(countdown)
                                            }
                                        }
                                    }

                                    Column(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        // ─────────────────────────────
                                        // SUMMARY & ADD TO HOME SCREEN
                                        // ─────────────────────────────
                                        Surface(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(vertical = 4.dp),
                                            shape = RoundedCornerShape(16.dp),
                                            color = MaterialTheme.colorScheme.surfaceVariant
                                        ) {
                                            Column(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                                horizontalAlignment = Alignment.CenterHorizontally
                                            ) {
                                                Text(
                                                    text = clockFace.summary,
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                    textAlign = TextAlign.Center
                                                )

                                                Spacer(modifier = Modifier.height(10.dp))

                                                Text(
                                                    text = "Widget Appearance",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.75f)
                                                )

                                                Spacer(modifier = Modifier.height(6.dp))

                                                BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                                                    val isWide = maxWidth >= 460.dp
                                                    if (isWide) {
                                                        Row(
                                                            modifier = Modifier.fillMaxWidth(),
                                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                                        ) {
                                                            WidgetTheme.entries.forEach { theme ->
                                                                WidgetThemeChip(
                                                                    theme = theme,
                                                                    isSelected = theme == widgetTheme,
                                                                    onClick = {
                                                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                                        onWidgetThemeChange(theme)
                                                                    },
                                                                    modifier = Modifier.weight(1f)
                                                                )
                                                            }
                                                        }
                                                    } else {
                                                        Column(
                                                            modifier = Modifier.fillMaxWidth(),
                                                            verticalArrangement = Arrangement.spacedBy(6.dp)
                                                        ) {
                                                            Row(
                                                                modifier = Modifier.fillMaxWidth(),
                                                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                                                            ) {
                                                                WidgetThemeChip(
                                                                    theme = WidgetTheme.OledBlack,
                                                                    isSelected = widgetTheme == WidgetTheme.OledBlack,
                                                                    onClick = {
                                                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                                        onWidgetThemeChange(WidgetTheme.OledBlack)
                                                                    },
                                                                    modifier = Modifier.weight(1f)
                                                                )
                                                                WidgetThemeChip(
                                                                    theme = WidgetTheme.FrostedDark,
                                                                    isSelected = widgetTheme == WidgetTheme.FrostedDark,
                                                                    onClick = {
                                                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                                        onWidgetThemeChange(WidgetTheme.FrostedDark)
                                                                    },
                                                                    modifier = Modifier.weight(1f)
                                                                )
                                                            }
                                                            Row(
                                                                modifier = Modifier.fillMaxWidth(),
                                                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                                                            ) {
                                                                WidgetThemeChip(
                                                                    theme = WidgetTheme.FrostedLight,
                                                                    isSelected = widgetTheme == WidgetTheme.FrostedLight,
                                                                    onClick = {
                                                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                                        onWidgetThemeChange(WidgetTheme.FrostedLight)
                                                                    },
                                                                    modifier = Modifier.weight(1f)
                                                                )
                                                                WidgetThemeChip(
                                                                    theme = WidgetTheme.Transparent,
                                                                    isSelected = widgetTheme == WidgetTheme.Transparent,
                                                                    onClick = {
                                                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                                        onWidgetThemeChange(WidgetTheme.Transparent)
                                                                    },
                                                                    modifier = Modifier.weight(1f)
                                                                )
                                                            }
                                                        }
                                                    }
                                                }

                                                Spacer(modifier = Modifier.height(12.dp))

                                                Button(
                                                    onClick = {
                                                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                                        pinWidgetToHomeScreen(context, clockFace, widgetTheme)
                                                    },
                                                    modifier = Modifier.fillMaxWidth(0.92f),
                                                    shape = RoundedCornerShape(20.dp)
                                                ) {
                                                    Text(
                                                        text = "+ Add to Home Screen",
                                                        style = MaterialTheme.typography.labelLarge
                                                    )
                                                }
                                            }
                                        }

                                        Spacer(modifier = Modifier.height(6.dp))

                                        // ─────────────────────────────
                                        // CLOCK FACE SELECTOR (Adaptive 2x2 or 1x4)
                                        // ─────────────────────────────
                                        BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                                            val isWide = maxWidth >= 460.dp
                                            if (isWide) {
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                                ) {
                                                    ClockFace.entries.forEach { face ->
                                                        ClockFaceChip(
                                                            face = face,
                                                            isSelected = face == clockFace,
                                                            onClick = {
                                                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                                onClockFaceChange(face)
                                                            },
                                                            modifier = Modifier.weight(1f)
                                                        )
                                                    }
                                                }
                                            } else {
                                                Column(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                                ) {
                                                    Row(
                                                        modifier = Modifier.fillMaxWidth(),
                                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                                    ) {
                                                        ClockFaceChip(
                                                            face = ClockFace.DecimalYears,
                                                            isSelected = clockFace == ClockFace.DecimalYears,
                                                            onClick = {
                                                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                                onClockFaceChange(ClockFace.DecimalYears)
                                                            },
                                                            modifier = Modifier.weight(1f)
                                                        )
                                                        ClockFaceChip(
                                                            face = ClockFace.Breakdown,
                                                            isSelected = clockFace == ClockFace.Breakdown,
                                                            onClick = {
                                                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                                onClockFaceChange(ClockFace.Breakdown)
                                                            },
                                                            modifier = Modifier.weight(1f)
                                                        )
                                                    }
                                                    Row(
                                                        modifier = Modifier.fillMaxWidth(),
                                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                                    ) {
                                                        ClockFaceChip(
                                                            face = ClockFace.BigSeconds,
                                                            isSelected = clockFace == ClockFace.BigSeconds,
                                                            onClick = {
                                                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                                onClockFaceChange(ClockFace.BigSeconds)
                                                            },
                                                            modifier = Modifier.weight(1f)
                                                        )
                                                        ClockFaceChip(
                                                            face = ClockFace.NextBirthday,
                                                            isSelected = clockFace == ClockFace.NextBirthday,
                                                            onClick = {
                                                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                                onClockFaceChange(ClockFace.NextBirthday)
                                                            },
                                                            modifier = Modifier.weight(1f)
                                                        )
                                                    }
                                                }
                                            }
                                        }

                                        // ─────────────────────────────
                                        // EDIT BIRTH DATA
                                        // ─────────────────────────────
                                        TextButton(
                                            onClick = onEdit,
                                            modifier = Modifier.padding(top = 2.dp)
                                        ) {
                                            Text(
                                                text = "Edit birth data",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }

                                        Text(
                                            text = "v${BuildConfig.VERSION_NAME} (Build ${BuildConfig.VERSION_CODE})",
                                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f),
                                            modifier = Modifier.padding(bottom = 6.dp)
                                        )
                                    }
                                }
                            }
                        }

                        AppTab.COSMIC -> {
                            CosmicScreen(
                                birthDateTime = birthDateTime,
                                modifier = Modifier.fillMaxSize()
                            )
                        }

                        AppTab.LIFE_GRID -> {
                            LifeGridScreen(
                                birthDate = birthDate,
                                modifier = Modifier.fillMaxSize()
                            )
                        }

                        AppTab.MILESTONES -> {
                            MilestonesScreen(
                                birthDateTime = birthDateTime,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                    }
                }
            }
        }
    }

    if (showShareDialog) {
        val birthZone = remember(birthDateTime) { birthDateTime.atZone(java.time.ZoneId.systemDefault()) }
        val now = java.time.ZonedDateTime.now()
        val totalDays = java.time.temporal.ChronoUnit.DAYS.between(birthZone, now)
        val totalHours = java.time.temporal.ChronoUnit.HOURS.between(birthZone, now)
        val lifePercent = ((years / 80.0) * 100.0).coerceIn(0.0, 100.0)

        val cardData = ShareCardData(
            ageYears = years,
            totalDays = totalDays,
            totalHours = totalHours,
            totalSeconds = elapsed.totalSeconds,
            birthDateFormatted = birthDate.format(DateTimeFormatter.ofPattern("MMMM d, yyyy", Locale.US)),
            lifePercentage = lifePercent
        )

        ShareCardDialog(
            data = cardData,
            onDismiss = { showShareDialog = false }
        )
    }
}

@Composable
private fun WidgetThemeChip(
    theme: WidgetTheme,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(
            width = if (isSelected) 1.5.dp else 1.dp,
            color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
        ),
        color = if (isSelected) {
            MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)
        } else {
            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
        },
        modifier = modifier.clickable { onClick() }
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 7.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = theme.label,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal
                ),
                color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                softWrap = false,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun ClockFaceChip(
    face: ClockFace,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    OutlinedButton(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        border = if (isSelected) {
            BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary)
        } else {
            BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
        },
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = if (isSelected) {
                MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)
            } else {
                Color.Transparent
            }
        ),
        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
        shape = RoundedCornerShape(12.dp)
    ) {
        Text(
            text = face.label,
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal
            ),
            color = if (isSelected) {
                MaterialTheme.colorScheme.primary
            } else {
                MaterialTheme.colorScheme.onSurfaceVariant
            },
            maxLines = 1,
            softWrap = false,
            textAlign = TextAlign.Center
        )
    }
}

private fun pinWidgetToHomeScreen(
    context: Context,
    clockFace: ClockFace,
    widgetTheme: WidgetTheme
) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        val appWidgetManager = AppWidgetManager.getInstance(context)
        val myProvider = ComponentName(context, AgeWidgetReceiver::class.java)
        if (appWidgetManager != null && appWidgetManager.isRequestPinAppWidgetSupported) {
            val prefs = AgePreferences(context)
            prefs.setPendingPinClockFace(clockFace)
            prefs.setPendingPinWidgetTheme(widgetTheme)

            val successIntent = Intent(context, AgeWidgetReceiver::class.java).apply {
                action = AgeWidgetReceiver.ACTION_WIDGET_PINNED
                putExtra(AgeWidgetReceiver.EXTRA_CLOCK_FACE_ORDINAL, clockFace.ordinal)
                putExtra(AgeWidgetReceiver.EXTRA_WIDGET_THEME_ORDINAL, widgetTheme.ordinal)
            }
            val flags = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_MUTABLE
            } else {
                PendingIntent.FLAG_UPDATE_CURRENT
            }
            val successCallback = PendingIntent.getBroadcast(
                context,
                clockFace.ordinal * 100 + widgetTheme.ordinal,
                successIntent,
                flags
            )

            val extras = Bundle().apply {
                putInt(AgeWidgetReceiver.EXTRA_CLOCK_FACE_ORDINAL, clockFace.ordinal)
                putInt(AgeWidgetReceiver.EXTRA_WIDGET_THEME_ORDINAL, widgetTheme.ordinal)
            }

            appWidgetManager.requestPinAppWidget(myProvider, extras, successCallback)
        } else {
            Toast.makeText(
                context,
                "Pinning is not supported by your launcher. You can add it from your home screen widget menu.",
                Toast.LENGTH_LONG
            ).show()
        }
    } else {
        Toast.makeText(
            context,
            "Long-press your home screen to add the AgeClock widget.",
            Toast.LENGTH_LONG
        ).show()
    }
}

private val ISO_DATE = DateTimeFormatter.ISO_LOCAL_DATE
private val ISO_TIME = DateTimeFormatter.ISO_LOCAL_TIME
