package com.example.ageinmotionv2.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.HourglassEmpty
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ageinmotionv2.core.LifeEra
import com.example.ageinmotionv2.core.LifeGridCalculator
import com.example.ageinmotionv2.core.WeekStatus
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LifeGridScreen(
    birthDate: LocalDate,
    modifier: Modifier = Modifier
) {
    var targetYears by remember { mutableIntStateOf(LifeGridCalculator.DEFAULT_TARGET_YEARS) }
    var selectedDecadeIndex by remember { mutableIntStateOf(-1) } // -1 means all decades
    var inspectedWeek by remember { mutableStateOf<InspectedWeekInfo?>(null) }

    val summary = remember(birthDate, targetYears) {
        LifeGridCalculator.calculateLifeGrid(birthDate, targetYears)
    }

    val totalDecades = (targetYears + 9) / 10
    val decadesToRender = remember(selectedDecadeIndex, totalDecades) {
        if (selectedDecadeIndex == -1) {
            (0 until totalDecades).toList()
        } else {
            listOf(selectedDecadeIndex)
        }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        contentPadding = PaddingValues(top = 8.dp, bottom = 28.dp)
    ) {
        // ──────────────────────────────────────────────
        // 1. MEMENTO MORI HUD (LIFE SUMMARY)
        // ──────────────────────────────────────────────
        item(key = "memento_mori_hud") {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .padding(end = 8.dp)
                        ) {
                            Text(
                                text = "Life in Weeks",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Every dot is one single week of your life",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f)
                            )
                        }

                        // Target Lifespan Segmented Pill Selector (80y, 90y, 100y)
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.85f),
                            border = BorderStroke(
                                1.dp,
                                MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
                            )
                        ) {
                            Row(
                                modifier = Modifier.padding(2.dp),
                                horizontalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                listOf(80, 90, 100).forEach { yr ->
                                    val isSelected = targetYears == yr
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent)
                                            .clickable { targetYears = yr }
                                            .padding(horizontal = 9.dp, vertical = 6.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = "${yr}y",
                                            fontSize = 11.sp,
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                            color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Dual Metric Counters: Lived vs Remaining
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Surface(
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.9f),
                            border = androidx.compose.foundation.BorderStroke(
                                1.dp,
                                MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                            )
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(
                                    text = "WEEKS LIVED",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        letterSpacing = 0.8.sp
                                    ),
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = String.format(Locale.US, "%,d", summary.weeksLived),
                                    style = MaterialTheme.typography.titleLarge.copy(
                                        fontWeight = FontWeight.Black,
                                        fontFamily = FontFamily.Monospace,
                                        fontSize = 22.sp
                                    ),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = String.format(Locale.US, "%.1f%% completed", summary.percentageLived),
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                                )
                            }
                        }

                        Surface(
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.9f),
                            border = androidx.compose.foundation.BorderStroke(
                                1.dp,
                                MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                            )
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(
                                    text = "WEEKS AHEAD",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        letterSpacing = 0.8.sp
                                    ),
                                    color = MaterialTheme.colorScheme.secondary
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = String.format(Locale.US, "%,d", summary.weeksRemaining),
                                    style = MaterialTheme.typography.titleLarge.copy(
                                        fontWeight = FontWeight.Black,
                                        fontFamily = FontFamily.Monospace,
                                        fontSize = 22.sp
                                    ),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "to live & create memories",
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Progress Bar
                    LinearProgressIndicator(
                        progress = { (summary.percentageLived / 100.0).toFloat().coerceIn(0f, 1f) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(4.dp)),
                        color = MaterialTheme.colorScheme.primary,
                        trackColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f),
                        strokeCap = StrokeCap.Round
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    // Current Year Status Pill
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Currently Age ${summary.currentAgeYears} • Week ${summary.currentWeekInYear + 1} of 52",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        )

                        Text(
                            text = "Era: ${summary.currentEra.name}",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = summary.currentEra.color,
                                fontWeight = FontWeight.Bold
                            )
                        )
                    }
                }
            }
        }

        // ──────────────────────────────────────────────
        // 2. LIFE ERAS LEGEND
        // ──────────────────────────────────────────────
        item(key = "life_eras_legend") {
            LifeErasLegend()
        }

        // ──────────────────────────────────────────────
        // 3. DECADE FILTER BAR
        // ──────────────────────────────────────────────
        item(key = "decade_filter_bar") {
            val totalDecades = (targetYears + 9) / 10
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                DecadeFilterChip(
                    label = "All Decades",
                    selected = selectedDecadeIndex == -1,
                    onClick = { selectedDecadeIndex = -1 }
                )

                for (decadeIdx in 0 until totalDecades) {
                    val startAge = decadeIdx * 10
                    val endAge = (startAge + 9).coerceAtMost(targetYears - 1)
                    val isCurrentDecade = summary.currentAgeYears in startAge..endAge

                    DecadeFilterChip(
                        label = if (isCurrentDecade) "${startAge}-${endAge}s ⚡" else "${startAge}-${endAge}s",
                        selected = selectedDecadeIndex == decadeIdx,
                        isCurrent = isCurrentDecade,
                        onClick = { selectedDecadeIndex = decadeIdx }
                    )
                }
            }
        }

        // ──────────────────────────────────────────────
        // 4. LIFE IN WEEKS DECADE CARDS
        // ──────────────────────────────────────────────
        items(decadesToRender, key = { "decade_card_$it" }) { decadeIdx ->
            val startAge = decadeIdx * 10
            val endAge = (startAge + 9).coerceAtMost(targetYears - 1)
            val era = LifeGridCalculator.getEraForAge(startAge)

            DecadeWeeksCard(
                decadeIndex = decadeIdx,
                startAge = startAge,
                endAge = endAge,
                era = era,
                birthDate = birthDate,
                summary = summary,
                onWeekClick = { weekInfo ->
                    inspectedWeek = weekInfo
                }
            )
        }
    }

    // Week Inspection Modal Dialog
    inspectedWeek?.let { week ->
        WeekInspectionDialog(
            info = week,
            onDismiss = { inspectedWeek = null }
        )
    }
}

@Composable
private fun DecadeFilterChip(
    label: String,
    selected: Boolean,
    isCurrent: Boolean = false,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = if (selected) {
            MaterialTheme.colorScheme.primary
        } else if (isCurrent) {
            MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)
        } else {
            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
        },
        contentColor = if (selected) {
            MaterialTheme.colorScheme.onPrimary
        } else if (isCurrent) {
            MaterialTheme.colorScheme.primary
        } else {
            MaterialTheme.colorScheme.onSurfaceVariant
        },
        border = if (selected) null else BorderStroke(
            1.dp,
            if (isCurrent) MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)
            else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)
        ),
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
    ) {
        Text(
            text = label,
            fontSize = 11.sp,
            fontWeight = if (selected || isCurrent) FontWeight.Bold else FontWeight.Medium,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
        )
    }
}

@Composable
private fun LifeErasLegend() {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                text = "LIFE ERAS",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.8.sp
                ),
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                modifier = Modifier.padding(bottom = 6.dp)
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                LifeGridCalculator.ERAS.take(3).forEach { era ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(end = 4.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(era.color)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "${era.ageRange.first}-${era.ageRange.last}y",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                LifeGridCalculator.ERAS.drop(3).forEach { era ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(end = 4.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(era.color)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "${era.ageRange.first}-${era.ageRange.last}y",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DecadeWeeksCard(
    decadeIndex: Int,
    startAge: Int,
    endAge: Int,
    era: LifeEra,
    birthDate: LocalDate,
    summary: com.example.ageinmotionv2.core.LifeGridSummary,
    onWeekClick: (InspectedWeekInfo) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp)
        ) {
            // Decade Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(era.color)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Ages ${startAge} – ${endAge}",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                Text(
                    text = era.name,
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = era.color,
                        fontWeight = FontWeight.SemiBold
                    )
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Single unified high-performance Canvas for the entire decade
            DecadeGridCanvas(
                startAge = startAge,
                endAge = endAge,
                birthDate = birthDate,
                summary = summary,
                onWeekClick = onWeekClick
            )
        }
    }
}

@Composable
private fun DecadeGridCanvas(
    startAge: Int,
    endAge: Int,
    birthDate: LocalDate,
    summary: com.example.ageinmotionv2.core.LifeGridSummary,
    onWeekClick: (InspectedWeekInfo) -> Unit,
    modifier: Modifier = Modifier
) {
    val yearsCount = endAge - startAge + 1
    val isCurrentDecade = summary.currentAgeYears in startAge..endAge
    val primaryColor = MaterialTheme.colorScheme.primary
    val labelColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f)
    val futureColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
    val haptic = LocalHapticFeedback.current

    // Infinite pulse transition ONLY allocated if this decade contains the current year
    val pulseScale = if (isCurrentDecade) {
        val infiniteTransition = rememberInfiniteTransition(label = "decadePulse")
        val scale by infiniteTransition.animateFloat(
            initialValue = 1.0f,
            targetValue = 1.35f,
            animationSpec = infiniteRepeatable(
                animation = tween(700, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "pulseScale"
        )
        scale
    } else {
        1.0f
    }

    val rowEras = remember(startAge, endAge) {
        (startAge..endAge).map { LifeGridCalculator.getEraForAge(it) }
    }
    val rowEraColors = remember(rowEras) {
        rowEras.map { it.color }
    }

    val textMeasurer = rememberTextMeasurer()
    val textLayouts = remember(startAge, endAge, summary.currentAgeYears, labelColor, primaryColor) {
        (startAge..endAge).map { age ->
            val isCurrentYear = age == summary.currentAgeYears
            textMeasurer.measure(
                text = String.format(Locale.US, "%2d", age),
                style = TextStyle(
                    fontFamily = FontFamily.Monospace,
                    fontSize = 9.sp,
                    fontWeight = if (isCurrentYear) FontWeight.Black else FontWeight.Normal,
                    color = if (isCurrentYear) primaryColor else labelColor
                )
            )
        }
    }

    val rowHeightDp = 16.dp
    val totalHeightDp = rowHeightDp * yearsCount

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(totalHeightDp)
            .pointerInput(startAge, endAge, summary.currentAgeYears, summary.currentWeekInYear) {
                detectTapGestures { offset ->
                    val rowHeightPx = size.height / yearsCount.toFloat()
                    if (rowHeightPx > 0f) {
                        val yearIdx = (offset.y / rowHeightPx).toInt().coerceIn(0, yearsCount - 1)
                        val age = startAge + yearIdx
                        val labelWidthPx = 20.dp.toPx()
                        val dotsStartX = labelWidthPx + 6.dp.toPx()
                        val dotsWidth = size.width - dotsStartX
                        if (dotsWidth > 0f && offset.x >= dotsStartX) {
                            val stepX = dotsWidth / LifeGridCalculator.WEEKS_PER_YEAR.toFloat()
                            val tappedWeek = ((offset.x - dotsStartX) / stepX).toInt().coerceIn(0, LifeGridCalculator.WEEKS_PER_YEAR - 1)
                            val globalWeek = age * LifeGridCalculator.WEEKS_PER_YEAR + tappedWeek
                            val rowEra = rowEras[yearIdx]
                            val status = when {
                                age < summary.currentAgeYears -> WeekStatus.PASSED
                                age == summary.currentAgeYears -> when {
                                    tappedWeek < summary.currentWeekInYear -> WeekStatus.PASSED
                                    tappedWeek == summary.currentWeekInYear -> WeekStatus.CURRENT
                                    else -> WeekStatus.FUTURE
                                }
                                else -> WeekStatus.FUTURE
                            }
                            val (startDate, endDate) = LifeGridCalculator.getWeekDateRange(birthDate, age, tappedWeek)
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            onWeekClick(
                                InspectedWeekInfo(
                                    age = age,
                                    weekIndex = tappedWeek,
                                    globalWeek = globalWeek,
                                    status = status,
                                    era = rowEra,
                                    startDate = startDate,
                                    endDate = endDate
                                )
                            )
                        }
                    }
                }
            }
    ) {
        val rowHeightPx = size.height / yearsCount.toFloat()
        val labelWidthPx = 20.dp.toPx()
        val dotsStartX = labelWidthPx + 6.dp.toPx()
        val dotsWidth = size.width - dotsStartX
        val totalWeeks = LifeGridCalculator.WEEKS_PER_YEAR
        val stepX = dotsWidth / totalWeeks.toFloat()
        val passedRadius = 2.15.dp.toPx()
        val futureRadius = 1.75.dp.toPx()

        for (yearIdx in 0 until yearsCount) {
            val age = startAge + yearIdx
            val centerY = (yearIdx + 0.5f) * rowHeightPx
            val eraColor = rowEraColors[yearIdx]

            // 1. Draw pre-measured Age Label directly on Canvas
            val textLayout = textLayouts[yearIdx]
            drawText(
                textLayoutResult = textLayout,
                topLeft = Offset(0f, centerY - textLayout.size.height / 2f)
            )

            // 2. Draw all 52 Week dots for this year row
            for (week in 0 until totalWeeks) {
                val cx = dotsStartX + (week + 0.5f) * stepX
                when {
                    age < summary.currentAgeYears -> {
                        drawCircle(
                            color = eraColor,
                            radius = passedRadius,
                            center = Offset(cx, centerY)
                        )
                    }
                    age == summary.currentAgeYears -> {
                        when {
                            week < summary.currentWeekInYear -> {
                                drawCircle(
                                    color = eraColor,
                                    radius = passedRadius,
                                    center = Offset(cx, centerY)
                                )
                            }
                            week == summary.currentWeekInYear -> {
                                // Pulsing current week dot with white contrast ring
                                drawCircle(
                                    color = Color.White.copy(alpha = 0.95f),
                                    radius = 3.8.dp.toPx() * pulseScale,
                                    center = Offset(cx, centerY)
                                )
                                drawCircle(
                                    color = primaryColor,
                                    radius = 2.8.dp.toPx() * pulseScale,
                                    center = Offset(cx, centerY)
                                )
                            }
                            else -> {
                                drawCircle(
                                    color = futureColor,
                                    radius = futureRadius,
                                    center = Offset(cx, centerY)
                                )
                            }
                        }
                    }
                    else -> {
                        drawCircle(
                            color = futureColor,
                            radius = futureRadius,
                            center = Offset(cx, centerY)
                        )
                    }
                }
            }
        }
    }
}

data class InspectedWeekInfo(
    val age: Int,
    val weekIndex: Int,
    val globalWeek: Int,
    val status: WeekStatus,
    val era: LifeEra,
    val startDate: LocalDate,
    val endDate: LocalDate
)

@Composable
private fun WeekInspectionDialog(
    info: InspectedWeekInfo,
    onDismiss: () -> Unit
) {
    val dateFormatter = remember { DateTimeFormatter.ofPattern("MMM d, yyyy", Locale.US) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(12.dp)
                            .clip(CircleShape)
                            .background(info.era.color)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Age ${info.age} • Week ${info.weekIndex + 1}",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )
                }

                IconButton(onClick = onDismiss, modifier = Modifier.size(24.dp)) {
                    Icon(imageVector = Icons.Default.Close, contentDescription = "Close")
                }
            }
        },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                // Status Badge
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = when (info.status) {
                        WeekStatus.PASSED -> info.era.color.copy(alpha = 0.15f)
                        WeekStatus.CURRENT -> MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)
                        WeekStatus.FUTURE -> MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.2f)
                    }
                ) {
                    Text(
                        text = when (info.status) {
                            WeekStatus.PASSED -> "✓ COMPLETED MEMORY"
                            WeekStatus.CURRENT -> "⚡ CURRENT MOMENT (NOW)"
                            WeekStatus.FUTURE -> "⏳ UNWRITTEN FUTURE"
                        },
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.5.sp
                        ),
                        color = when (info.status) {
                            WeekStatus.PASSED -> info.era.color
                            WeekStatus.CURRENT -> MaterialTheme.colorScheme.primary
                            WeekStatus.FUTURE -> MaterialTheme.colorScheme.onSurfaceVariant
                        },
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Date Range
                Text(
                    text = "Calendar Dates",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                )
                Text(
                    text = "${info.startDate.format(dateFormatter)} – ${info.endDate.format(dateFormatter)}",
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurface
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Life Era
                Text(
                    text = "Life Era",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                )
                Text(
                    text = "${info.era.name} (${info.era.description})",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface
                )

                Spacer(modifier = Modifier.height(10.dp))

                // Global Week Count
                Text(
                    text = "Week #${info.globalWeek + 1} of your life journey",
                    style = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace),
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f)
                )

                if (info.status == WeekStatus.CURRENT) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f)
                    ) {
                        Text(
                            text = "💡 \"You are living this week right now. Fill it with intention, connection, and joy.\"",
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(8.dp)
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onDismiss,
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(42.dp)
            ) {
                Text("Got It", fontWeight = FontWeight.Bold, fontSize = 14.sp)
            }
        }
    )
}
