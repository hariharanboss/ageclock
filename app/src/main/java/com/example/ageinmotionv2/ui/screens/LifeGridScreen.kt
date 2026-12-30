package com.example.ageinmotionv2.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ageinmotionv2.core.LifeEra
import com.example.ageinmotionv2.core.LifeGridCalculator
import com.example.ageinmotionv2.core.LifeGridSummary
import com.example.ageinmotionv2.core.WeekStatus
import com.example.ageinmotionv2.ui.theme.LocalIsDarkTheme
import com.example.ageinmotionv2.ui.theme.adaptiveAccent
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LifeGridScreen(
    birthDate: LocalDate,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current
    var targetYears by remember { mutableIntStateOf(LifeGridCalculator.DEFAULT_TARGET_YEARS) }
    var selectedDecadeIndex by remember { mutableIntStateOf(-1) }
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

    val livedAccent = adaptiveAccent(Color(0xFF34D399), Color(0xFF047857))
    val aheadAccent = adaptiveAccent(Color(0xFF38BDF8), Color(0xFF0369A1))
    val currentEraAccent = summary.currentEra.palette.resolve()

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(top = 8.dp, bottom = 28.dp)
    ) {
        // 1. Life Overview HUD
        item(key = "life_overview_hud") {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp)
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
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "Each circle marks one calendar week",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        // Target Lifespan Selector (80y, 90y, 100y)
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))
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
                                            .clickable {
                                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                targetYears = yr
                                                if (selectedDecadeIndex >= (yr + 9) / 10) {
                                                    selectedDecadeIndex = -1
                                                }
                                            }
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

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Surface(
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                            border = BorderStroke(1.dp, livedAccent.copy(alpha = 0.3f))
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(
                                    text = "WEEKS LIVED",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        letterSpacing = 0.8.sp
                                    ),
                                    color = livedAccent
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = String.format(Locale.US, "%,d", summary.weeksLived),
                                    style = MaterialTheme.typography.headlineSmall.copy(
                                        fontWeight = FontWeight.Bold,
                                        fontFamily = FontFamily.Monospace
                                    ),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = String.format(Locale.US, "%.1f%% of ${targetYears}y span", summary.percentageLived),
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        Surface(
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                            border = BorderStroke(1.dp, aheadAccent.copy(alpha = 0.3f))
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(
                                    text = "WEEKS AHEAD",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        letterSpacing = 0.8.sp
                                    ),
                                    color = aheadAccent
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = String.format(Locale.US, "%,d", summary.weeksRemaining),
                                    style = MaterialTheme.typography.headlineSmall.copy(
                                        fontWeight = FontWeight.Bold,
                                        fontFamily = FontFamily.Monospace
                                    ),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "until age $targetYears",
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    LinearProgressIndicator(
                        progress = { (summary.percentageLived / 100.0).toFloat().coerceIn(0f, 1f) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(3.dp)),
                        color = currentEraAccent,
                        trackColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f),
                        strokeCap = StrokeCap.Round
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "Age ${summary.currentAgeYears} · Week ${summary.currentWeekInYear + 1} of 52",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        )

                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = currentEraAccent.copy(alpha = 0.14f)
                        ) {
                            Text(
                                text = summary.currentEra.name,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = currentEraAccent,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 10.5.sp
                                ),
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
            }
        }

        // 2. Life Chapters Legend
        item(key = "life_eras_legend") {
            LifeErasLegend()
        }

        // 3. Decade Filter Bar
        item(key = "decade_filter_bar") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                DecadeFilterChip(
                    label = "All Decades",
                    accent = MaterialTheme.colorScheme.primary,
                    selected = selectedDecadeIndex == -1,
                    isCurrent = false,
                    onClick = { selectedDecadeIndex = -1 }
                )

                for (decadeIdx in 0 until totalDecades) {
                    val startAge = decadeIdx * 10
                    val endAge = (startAge + 9).coerceAtMost(targetYears - 1)
                    val isCurrentDecade = summary.currentAgeYears in startAge..endAge
                    val decadeAccent = LifeGridCalculator.getEraForAge((startAge + endAge) / 2).palette.resolve()

                    DecadeFilterChip(
                        label = if (isCurrentDecade) "${startAge}–${endAge} · Now" else "${startAge}–${endAge}",
                        accent = decadeAccent,
                        selected = selectedDecadeIndex == decadeIdx,
                        isCurrent = isCurrentDecade,
                        onClick = { selectedDecadeIndex = decadeIdx }
                    )
                }
            }
        }

        // 4. Decade Grid Cards
        items(decadesToRender, key = { "decade_card_$it" }) { decadeIdx ->
            val startAge = decadeIdx * 10
            val endAge = (startAge + 9).coerceAtMost(targetYears - 1)
            val era = LifeGridCalculator.getEraForAge((startAge + endAge) / 2)

            DecadeWeeksCard(
                startAge = startAge,
                endAge = endAge,
                era = era,
                birthDate = birthDate,
                summary = summary,
                onWeekClick = { weekInfo -> inspectedWeek = weekInfo }
            )
        }
    }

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
    accent: Color,
    selected: Boolean,
    isCurrent: Boolean,
    onClick: () -> Unit
) {
    val haptic = LocalHapticFeedback.current
    val isDark = LocalIsDarkTheme.current
    val selectedContent = if (isDark) Color(0xFF0B0B0D) else Color.White

    Surface(
        shape = RoundedCornerShape(12.dp),
        color = when {
            selected -> accent
            isCurrent -> accent.copy(alpha = 0.14f)
            else -> MaterialTheme.colorScheme.surfaceContainer
        },
        contentColor = when {
            selected -> selectedContent
            isCurrent -> accent
            else -> MaterialTheme.colorScheme.onSurfaceVariant
        },
        border = if (selected) null else BorderStroke(
            1.dp,
            if (isCurrent) accent.copy(alpha = 0.45f)
            else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)
        ),
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable {
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onClick()
            }
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
        ) {
            if (isCurrent && !selected) {
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .clip(CircleShape)
                        .background(accent)
                )
                Spacer(modifier = Modifier.width(6.dp))
            }
            Text(
                text = label,
                fontSize = 11.5.sp,
                fontWeight = if (selected || isCurrent) FontWeight.Bold else FontWeight.Medium
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun LifeErasLegend() {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.65f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "CHAPTERS",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.8.sp
                    ),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "Tap any dot for dates",
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.75f)
                )
            }

            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                LifeGridCalculator.ERAS.forEach { era ->
                    val dotColor = era.palette.resolve()
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(dotColor)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = "${era.ageRange.first}–${era.ageRange.last}y ${era.name}",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp),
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
    startAge: Int,
    endAge: Int,
    era: LifeEra,
    birthDate: LocalDate,
    summary: LifeGridSummary,
    onWeekClick: (InspectedWeekInfo) -> Unit
) {
    val eraAccent = era.palette.resolve()
    val yearsCount = endAge - startAge + 1
    val decadeTotalWeeks = yearsCount * LifeGridCalculator.WEEKS_PER_YEAR
    val decadeLivedWeeks = remember(startAge, endAge, summary.weeksLived) {
        val startGlobal = startAge * LifeGridCalculator.WEEKS_PER_YEAR
        (summary.weeksLived - startGlobal).coerceIn(0, decadeTotalWeeks)
    }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(9.dp)
                            .clip(CircleShape)
                            .background(eraAccent)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Ages $startAge–$endAge",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = era.name,
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = eraAccent,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 11.sp
                        )
                    )
                }

                Text(
                    text = "$decadeLivedWeeks / $decadeTotalWeeks",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = FontFamily.Monospace,
                        fontSize = 10.5.sp
                    ),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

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
    summary: LifeGridSummary,
    onWeekClick: (InspectedWeekInfo) -> Unit,
    modifier: Modifier = Modifier
) {
    val isDark = LocalIsDarkTheme.current
    val yearsCount = endAge - startAge + 1
    val isCurrentDecade = summary.currentAgeYears in startAge..endAge
    val onBackground = MaterialTheme.colorScheme.onBackground
    val labelColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
    val futureColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = if (isDark) 0.38f else 0.55f)
    val haptic = LocalHapticFeedback.current

    val rowEras = remember(startAge, endAge) {
        (startAge..endAge).map { LifeGridCalculator.getEraForAge(it) }
    }
    val rowEraColors = rowEras.map { it.palette.resolve() }

    val textMeasurer = rememberTextMeasurer()
    val textLayouts = remember(startAge, endAge, summary.currentAgeYears, labelColor, onBackground) {
        (startAge..endAge).map { age ->
            val isCurrentYear = age == summary.currentAgeYears
            textMeasurer.measure(
                text = String.format(Locale.US, "%2d", age),
                style = TextStyle(
                    fontFamily = FontFamily.Monospace,
                    fontSize = 9.sp,
                    fontWeight = if (isCurrentYear) FontWeight.Bold else FontWeight.Normal,
                    color = if (isCurrentYear) onBackground else labelColor
                )
            )
        }
    }

    val rowHeightDp = 16.dp
    val totalHeightDp = rowHeightDp * yearsCount

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(totalHeightDp)
    ) {
        // Static layer: draws all 520 circles once; NEVER invalidates on animation ticks
        Canvas(
            modifier = Modifier
                .matchParentSize()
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
                                val tappedWeek = ((offset.x - dotsStartX) / stepX)
                                    .toInt()
                                    .coerceIn(0, LifeGridCalculator.WEEKS_PER_YEAR - 1)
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
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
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
            val passedRadius = minOf(2.15.dp.toPx(), stepX * 0.38f)
            val futureRadius = minOf(1.7.dp.toPx(), stepX * 0.29f)

            for (yearIdx in 0 until yearsCount) {
                val age = startAge + yearIdx
                val centerY = (yearIdx + 0.5f) * rowHeightPx
                val eraColor = rowEraColors[yearIdx]

                val textLayout = textLayouts[yearIdx]
                drawText(
                    textLayoutResult = textLayout,
                    topLeft = Offset(0f, centerY - textLayout.size.height / 2f)
                )

                for (week in 0 until totalWeeks) {
                    val cx = dotsStartX + (week + 0.5f) * stepX
                    when {
                        age < summary.currentAgeYears -> {
                            drawCircle(color = eraColor, radius = passedRadius, center = Offset(cx, centerY))
                        }
                        age == summary.currentAgeYears -> {
                            when {
                                week < summary.currentWeekInYear -> {
                                    drawCircle(color = eraColor, radius = passedRadius, center = Offset(cx, centerY))
                                }
                                week == summary.currentWeekInYear -> {
                                    // Anchor center dot drawn statically; halo pulses in overlay
                                    drawCircle(color = onBackground, radius = passedRadius * 1.15f, center = Offset(cx, centerY))
                                }
                                else -> {
                                    drawCircle(color = futureColor, radius = futureRadius, center = Offset(cx, centerY))
                                }
                            }
                        }
                        else -> {
                            drawCircle(color = futureColor, radius = futureRadius, center = Offset(cx, centerY))
                        }
                    }
                }
            }
        }

        // Animated overlay: ONLY allocated on the 1 active decade & ONLY draws 1 halo circle
        if (isCurrentDecade) {
            val yearIdx = (summary.currentAgeYears - startAge).coerceIn(0, yearsCount - 1)
            val currentEraAccent = rowEraColors[yearIdx]
            CurrentWeekPulseOverlay(
                yearIdx = yearIdx,
                yearsCount = yearsCount,
                weekIdx = summary.currentWeekInYear,
                haloColor = currentEraAccent,
                coreColor = onBackground,
                modifier = Modifier.matchParentSize()
            )
        }
    }
}

@Composable
private fun CurrentWeekPulseOverlay(
    yearIdx: Int,
    yearsCount: Int,
    weekIdx: Int,
    haloColor: Color,
    coreColor: Color,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "weekPulse")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 1.0f,
        targetValue = 1.45f,
        animationSpec = infiniteRepeatable(
            animation = tween(850, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "weekPulseScale"
    )

    Canvas(modifier = modifier) {
        val rowHeightPx = size.height / yearsCount.toFloat()
        val labelWidthPx = 20.dp.toPx()
        val dotsStartX = labelWidthPx + 6.dp.toPx()
        val dotsWidth = size.width - dotsStartX
        val stepX = dotsWidth / LifeGridCalculator.WEEKS_PER_YEAR.toFloat()
        val cx = dotsStartX + (weekIdx + 0.5f) * stepX
        val cy = (yearIdx + 0.5f) * rowHeightPx

        drawCircle(
            color = haloColor.copy(alpha = 0.28f),
            radius = 4.0.dp.toPx() * pulseScale,
            center = Offset(cx, cy)
        )
        drawCircle(
            color = coreColor,
            radius = 2.6.dp.toPx(),
            center = Offset(cx, cy)
        )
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
    val eraAccent = info.era.palette.resolve()
    val currentAccent = adaptiveAccent(Color(0xFF38BDF8), Color(0xFF0369A1))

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
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(eraAccent)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Age ${info.age} · Week ${info.weekIndex + 1}",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )
                }

                IconButton(onClick = onDismiss, modifier = Modifier.size(28.dp)) {
                    Icon(imageVector = Icons.Rounded.Close, contentDescription = "Close")
                }
            }
        },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                val badgeColor = when (info.status) {
                    WeekStatus.PASSED -> eraAccent
                    WeekStatus.CURRENT -> currentAccent
                    WeekStatus.FUTURE -> MaterialTheme.colorScheme.onSurfaceVariant
                }
                val badgeText = when (info.status) {
                    WeekStatus.PASSED -> "COMPLETED"
                    WeekStatus.CURRENT -> "CURRENT WEEK"
                    WeekStatus.FUTURE -> "UPCOMING"
                }

                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = badgeColor.copy(alpha = 0.14f),
                    border = BorderStroke(0.5.dp, badgeColor.copy(alpha = 0.35f))
                ) {
                    Text(
                        text = badgeText,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.6.sp,
                            fontSize = 10.sp
                        ),
                        color = badgeColor,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = "DATE RANGE",
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, letterSpacing = 0.6.sp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "${info.startDate.format(dateFormatter)} – ${info.endDate.format(dateFormatter)}",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontWeight = FontWeight.SemiBold,
                        fontFamily = FontFamily.Monospace
                    ),
                    color = MaterialTheme.colorScheme.onSurface
                )

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "CHAPTER",
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, letterSpacing = 0.6.sp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "${info.era.name} · ${info.era.description}",
                    style = MaterialTheme.typography.bodySmall,
                    color = eraAccent
                )

                Spacer(modifier = Modifier.height(12.dp))
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = "Week #${String.format(Locale.US, "%,d", info.globalWeek + 1)} of your timeline",
                    style = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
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
                Text("Done", fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
            }
        }
    )
}
