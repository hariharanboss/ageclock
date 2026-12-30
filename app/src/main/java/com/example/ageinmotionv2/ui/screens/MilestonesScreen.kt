package com.example.ageinmotionv2.ui.screens

import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ageinmotionv2.core.LifeMilestone
import com.example.ageinmotionv2.core.MilestoneCategory
import com.example.ageinmotionv2.core.MilestonesCalculator
import com.example.ageinmotionv2.ui.theme.LocalIsDarkTheme
import com.example.ageinmotionv2.ui.theme.adaptiveAccent
import com.example.ageinmotionv2.update.GitHubUpdater
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

private enum class MilestoneFilter {
    ALL,
    REACHED,
    UPCOMING,
    TIME,
    BODY,
    SPACE,
    BIRTHDAYS
}

@Composable
fun MilestonesScreen(
    birthDateTime: LocalDateTime,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    var selectedFilter by remember { mutableStateOf(MilestoneFilter.ALL) }
    var selectedMilestone by remember { mutableStateOf<LifeMilestone?>(null) }

    val reachedAccent = adaptiveAccent(Color(0xFF34D399), Color(0xFF047857))
    val upcomingAccent = adaptiveAccent(Color(0xFFFBBF24), Color(0xFFB45309))

    val summary = remember(birthDateTime) {
        MilestonesCalculator.calculateMilestones(birthDateTime)
    }

    val filteredMilestones = remember(summary, selectedFilter) {
        when (selectedFilter) {
            MilestoneFilter.ALL -> summary.allMilestones
            MilestoneFilter.REACHED -> summary.allMilestones.filter { it.isUnlocked }
            MilestoneFilter.UPCOMING -> summary.allMilestones.filter { !it.isUnlocked }
            MilestoneFilter.TIME -> summary.allMilestones.filter { it.category == MilestoneCategory.TIME_GIANTS }
            MilestoneFilter.BODY -> summary.allMilestones.filter { it.category == MilestoneCategory.BIOLOGICAL }
            MilestoneFilter.SPACE -> summary.allMilestones.filter { it.category == MilestoneCategory.COSMIC_LUNAR }
            MilestoneFilter.BIRTHDAYS -> summary.allMilestones.filter { it.category == MilestoneCategory.ANNIVERSARY }
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(top = 8.dp, bottom = 28.dp)
        ) {
            // 1. Overview Card
            item(key = "milestones_overview") {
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
                                    .padding(end = 10.dp)
                            ) {
                                Text(
                                    text = "Milestones",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "Time, body, and orbital markers",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = reachedAccent.copy(alpha = 0.14f),
                                border = BorderStroke(1.dp, reachedAccent.copy(alpha = 0.35f)),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        selectedFilter = MilestoneFilter.ALL
                                    }
                            ) {
                                Text(
                                    text = "${summary.unlockedCount} / ${summary.totalCount}",
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        fontFamily = FontFamily.Monospace,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = reachedAccent,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        val upcomingCount = summary.totalCount - summary.unlockedCount
                        val isReachedSelected = selectedFilter == MilestoneFilter.REACHED
                        val isUpcomingSelected = selectedFilter == MilestoneFilter.UPCOMING
                        val nextDaysText = summary.nextImminent?.let { next ->
                            when (next.daysRemaining) {
                                0L -> "Next today"
                                1L -> "Next tomorrow"
                                else -> "Next in ${next.daysRemaining}d"
                            }
                        } ?: "All reached"

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            SummaryStatTile(
                                label = "REACHED",
                                value = "${summary.unlockedCount}",
                                caption = String.format(Locale.US, "%.1f%% complete", summary.completionPercentage),
                                accent = reachedAccent,
                                selected = isReachedSelected,
                                onClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    selectedFilter = if (isReachedSelected) MilestoneFilter.ALL else MilestoneFilter.REACHED
                                },
                                modifier = Modifier.weight(1f)
                            )

                            SummaryStatTile(
                                label = "UPCOMING",
                                value = "$upcomingCount",
                                caption = nextDaysText,
                                accent = upcomingAccent,
                                selected = isUpcomingSelected,
                                onClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    selectedFilter = if (isUpcomingSelected) MilestoneFilter.ALL else MilestoneFilter.UPCOMING
                                },
                                modifier = Modifier.weight(1f)
                            )
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        LinearProgressIndicator(
                            progress = { (summary.completionPercentage / 100.0).toFloat().coerceIn(0f, 1f) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(3.dp)),
                            color = reachedAccent,
                            trackColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f),
                            strokeCap = StrokeCap.Round
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${summary.unlockedCount} of ${summary.totalCount} reached",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = String.format(Locale.US, "%.1f%%", summary.completionPercentage),
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = reachedAccent
                            )
                        }
                    }
                }
            }

            // 2. Up Next Card
            if (selectedFilter != MilestoneFilter.REACHED) {
                summary.nextImminent?.let { next ->
                    item(key = "milestones_up_next") {
                        NextMilestoneSpotlight(
                            milestone = next,
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                selectedMilestone = next
                            }
                        )
                    }
                }
            }

            // 3. Filter Chips
            item(key = "milestones_filters") {
                val upcomingCount = summary.totalCount - summary.unlockedCount
                LazyRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(vertical = 2.dp)
                ) {
                    item(key = "filter_all") {
                        FilterPill(
                            label = "All (${summary.totalCount})",
                            dotColor = null,
                            accent = MaterialTheme.colorScheme.primary,
                            selected = selectedFilter == MilestoneFilter.ALL,
                            onClick = { selectedFilter = MilestoneFilter.ALL }
                        )
                    }
                    item(key = "filter_reached") {
                        FilterPill(
                            label = "Reached (${summary.unlockedCount})",
                            dotColor = reachedAccent,
                            accent = reachedAccent,
                            selected = selectedFilter == MilestoneFilter.REACHED,
                            onClick = { selectedFilter = MilestoneFilter.REACHED }
                        )
                    }
                    item(key = "filter_upcoming") {
                        FilterPill(
                            label = "Upcoming ($upcomingCount)",
                            dotColor = upcomingAccent,
                            accent = upcomingAccent,
                            selected = selectedFilter == MilestoneFilter.UPCOMING,
                            onClick = { selectedFilter = MilestoneFilter.UPCOMING }
                        )
                    }
                    item(key = "filter_time") {
                        val c = MilestoneCategory.TIME_GIANTS.palette.resolve()
                        FilterPill(
                            label = "Time",
                            dotColor = c,
                            accent = c,
                            selected = selectedFilter == MilestoneFilter.TIME,
                            onClick = { selectedFilter = MilestoneFilter.TIME }
                        )
                    }
                    item(key = "filter_body") {
                        val c = MilestoneCategory.BIOLOGICAL.palette.resolve()
                        FilterPill(
                            label = "Body",
                            dotColor = c,
                            accent = c,
                            selected = selectedFilter == MilestoneFilter.BODY,
                            onClick = { selectedFilter = MilestoneFilter.BODY }
                        )
                    }
                    item(key = "filter_space") {
                        val c = MilestoneCategory.COSMIC_LUNAR.palette.resolve()
                        FilterPill(
                            label = "Space",
                            dotColor = c,
                            accent = c,
                            selected = selectedFilter == MilestoneFilter.SPACE,
                            onClick = { selectedFilter = MilestoneFilter.SPACE }
                        )
                    }
                    item(key = "filter_birthdays") {
                        val c = MilestoneCategory.ANNIVERSARY.palette.resolve()
                        FilterPill(
                            label = "Birthdays",
                            dotColor = c,
                            accent = c,
                            selected = selectedFilter == MilestoneFilter.BIRTHDAYS,
                            onClick = { selectedFilter = MilestoneFilter.BIRTHDAYS }
                        )
                    }
                }
            }

            // 4. Milestones List
            items(
                items = filteredMilestones,
                key = { it.id }
            ) { milestone ->
                MilestoneRowCard(
                    milestone = milestone,
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        selectedMilestone = milestone
                    }
                )
            }
        }

        selectedMilestone?.let { milestone ->
            MilestoneDetailDialog(
                milestone = milestone,
                onDismiss = { selectedMilestone = null },
                onShare = { shareMilestone(context, milestone) }
            )
        }
    }
}

@Composable
private fun SummaryStatTile(
    label: String,
    value: String,
    caption: String,
    accent: Color,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        color = if (selected) {
            accent.copy(alpha = 0.14f)
        } else {
            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
        },
        border = BorderStroke(
            width = if (selected) 1.5.dp else 1.dp,
            color = if (selected) accent else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
        )
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.8.sp
                ),
                color = accent
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.headlineSmall.copy(
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold
                ),
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = caption,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                color = if (selected) accent else MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun FilterPill(
    label: String,
    dotColor: Color?,
    accent: Color,
    selected: Boolean,
    onClick: () -> Unit
) {
    val haptic = LocalHapticFeedback.current
    val isDark = LocalIsDarkTheme.current
    val selectedContent = if (isDark) Color(0xFF0B0B0D) else Color.White

    Surface(
        shape = RoundedCornerShape(12.dp),
        color = if (selected) accent else MaterialTheme.colorScheme.surfaceContainer,
        contentColor = if (selected) selectedContent else MaterialTheme.colorScheme.onSurfaceVariant,
        border = if (selected) null else BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)),
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable {
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onClick()
            }
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 13.dp, vertical = 8.dp)
        ) {
            if (dotColor != null && !selected) {
                Box(
                    modifier = Modifier
                        .size(7.dp)
                        .clip(CircleShape)
                        .background(dotColor)
                )
                Spacer(modifier = Modifier.width(6.dp))
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                    fontSize = 12.sp
                )
            )
        }
    }
}

@Composable
private fun NextMilestoneSpotlight(
    milestone: LifeMilestone,
    onClick: () -> Unit
) {
    val accent = milestone.category.palette.resolve()
    val dateFormatter = remember { DateTimeFormatter.ofPattern("MMM d, yyyy", Locale.US) }
    val countdownLabel = when (milestone.daysRemaining) {
        0L -> "Today"
        1L -> "Tomorrow"
        else -> "In ${milestone.daysRemaining} days"
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(1.5.dp, accent.copy(alpha = 0.55f))
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(accent.copy(alpha = 0.06f))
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
                    Text(
                        text = "UP NEXT · ${milestone.category.displayName.uppercase(Locale.US)}",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.8.sp,
                            fontSize = 10.sp
                        ),
                        color = accent
                    )

                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = accent.copy(alpha = 0.16f),
                        border = BorderStroke(0.5.dp, accent.copy(alpha = 0.35f))
                    ) {
                        Text(
                            text = countdownLabel,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp
                            ),
                            color = accent,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(accent.copy(alpha = 0.16f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = milestone.badgeEmoji,
                            fontSize = 21.sp
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = milestone.title,
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = milestone.subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = milestone.targetDateTime.toLocalDate().format(dateFormatter),
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 11.sp
                            ),
                            color = accent
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                LinearProgressIndicator(
                    progress = { milestone.progress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(5.dp)
                        .clip(RoundedCornerShape(3.dp)),
                    color = accent,
                    trackColor = accent.copy(alpha = 0.18f),
                    strokeCap = StrokeCap.Round
                )

                Spacer(modifier = Modifier.height(6.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = String.format(Locale.US, "%.1f%% elapsed", milestone.progress * 100f),
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 10.5.sp
                        ),
                        color = accent
                    )
                    Text(
                        text = "Tap for details",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp),
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.75f)
                    )
                }
            }
        }
    }
}

@Composable
private fun MilestoneRowCard(
    milestone: LifeMilestone,
    onClick: () -> Unit
) {
    val accent = milestone.category.palette.resolve()
    val reachedAccent = adaptiveAccent(Color(0xFF34D399), Color(0xFF047857))
    val dateFormatter = remember { DateTimeFormatter.ofPattern("MMM d, yyyy", Locale.US) }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        color = if (milestone.isUnlocked) {
            MaterialTheme.colorScheme.surfaceContainer
        } else {
            MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.6f)
        },
        border = BorderStroke(
            1.dp,
            if (milestone.isUnlocked) {
                accent.copy(alpha = 0.3f)
            } else {
                MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
            }
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(accent.copy(alpha = if (milestone.isUnlocked) 0.16f else 0.10f)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = milestone.badgeEmoji,
                    fontSize = 21.sp
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = milestone.title,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier
                            .weight(1f)
                            .padding(end = 8.dp)
                    )

                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = accent.copy(alpha = 0.12f)
                    ) {
                        Text(
                            text = milestone.category.displayName,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 10.sp,
                                fontWeight = FontWeight.SemiBold
                            ),
                            color = accent,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(2.dp))

                Text(
                    text = milestone.subtitle,
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(8.dp))

                if (milestone.isUnlocked) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = "Reached",
                                tint = reachedAccent,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = "Reached",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 11.sp
                                ),
                                color = reachedAccent
                            )
                        }

                        Text(
                            text = milestone.targetDateTime.toLocalDate().format(dateFormatter),
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = FontFamily.Monospace,
                                fontSize = 11.sp
                            ),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                } else {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = String.format(Locale.US, "%.1f%%", milestone.progress * 100f),
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 10.5.sp
                                ),
                                color = accent
                            )
                            Text(
                                text = when (milestone.daysRemaining) {
                                    0L -> "Today"
                                    1L -> "Tomorrow"
                                    else -> "In ${milestone.daysRemaining}d · ${milestone.targetDateTime.toLocalDate().format(dateFormatter)}"
                                },
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 10.5.sp
                                ),
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        Spacer(modifier = Modifier.height(5.dp))

                        LinearProgressIndicator(
                            progress = { milestone.progress },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(4.dp)
                                .clip(RoundedCornerShape(2.dp)),
                            color = accent,
                            trackColor = accent.copy(alpha = 0.16f),
                            strokeCap = StrokeCap.Round
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MilestoneDetailDialog(
    milestone: LifeMilestone,
    onDismiss: () -> Unit,
    onShare: () -> Unit
) {
    val accent = milestone.category.palette.resolve()
    val reachedAccent = adaptiveAccent(Color(0xFF34D399), Color(0xFF047857))
    val isDark = LocalIsDarkTheme.current
    val buttonContentColor = if (isDark) Color(0xFF0B0B0D) else Color.White
    val dateFormatter = remember { DateTimeFormatter.ofPattern("MMMM d, yyyy", Locale.US) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = accent.copy(alpha = 0.14f),
                    border = BorderStroke(0.5.dp, accent.copy(alpha = 0.35f))
                ) {
                    Text(
                        text = milestone.category.displayName.uppercase(Locale.US),
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.8.sp,
                            fontSize = 10.sp
                        ),
                        color = accent,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }

                IconButton(onClick = onDismiss, modifier = Modifier.size(28.dp)) {
                    Icon(imageVector = Icons.Rounded.Close, contentDescription = "Close")
                }
            }
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.Start
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(13.dp))
                            .background(accent.copy(alpha = 0.16f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(text = milestone.badgeEmoji, fontSize = 24.sp)
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column {
                        Text(
                            text = milestone.title,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = milestone.subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                val statusAccent = if (milestone.isUnlocked) reachedAccent else accent
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = statusAccent.copy(alpha = 0.10f),
                    border = BorderStroke(1.dp, statusAccent.copy(alpha = 0.3f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            text = if (milestone.isUnlocked) "DATE REACHED" else "ESTIMATED DATE",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.8.sp,
                                fontSize = 10.sp
                            ),
                            color = statusAccent
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = milestone.targetDateTime.toLocalDate().format(dateFormatter),
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace
                            ),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        if (!milestone.isUnlocked) {
                            Spacer(modifier = Modifier.height(4.dp))
                            val eta = when (milestone.daysRemaining) {
                                0L -> "Today"
                                1L -> "Tomorrow"
                                else -> "In ${milestone.daysRemaining} days"
                            }
                            Text(
                                text = "$eta · ${String.format(Locale.US, "%.1f%% elapsed", milestone.progress * 100f)}",
                                style = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace),
                                color = statusAccent
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = milestone.philosophyQuote,
                    style = MaterialTheme.typography.bodySmall.copy(lineHeight = 19.sp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        confirmButton = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onDismiss,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(44.dp)
                ) {
                    Text(text = "Close", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                }

                Button(
                    onClick = onShare,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = accent,
                        contentColor = buttonContentColor
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1.3f)
                        .height(44.dp)
                ) {
                    Icon(imageVector = Icons.Rounded.Share, contentDescription = "Share", modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(text = "Share", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                }
            }
        },
        dismissButton = null
    )
}

private fun shareMilestone(context: android.content.Context, milestone: LifeMilestone) {
    val dateFormatter = DateTimeFormatter.ofPattern("MMMM d, yyyy", Locale.US)
    val statusText = if (milestone.isUnlocked) {
        "Reached on ${milestone.targetDateTime.toLocalDate().format(dateFormatter)}"
    } else {
        "Estimated ${milestone.targetDateTime.toLocalDate().format(dateFormatter)} (in ${milestone.daysRemaining} days)"
    }

    val shareText = """
        ${milestone.badgeEmoji} ${milestone.title} (${milestone.subtitle})
        $statusText
        
        Tracked with AgeClock
        ${GitHubUpdater.WEBSITE_URL}
    """.trimIndent()

    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_SUBJECT, "AgeClock Milestone: ${milestone.title}")
        putExtra(Intent.EXTRA_TEXT, shareText)
    }
    context.startActivity(Intent.createChooser(intent, "Share Milestone"))
}
