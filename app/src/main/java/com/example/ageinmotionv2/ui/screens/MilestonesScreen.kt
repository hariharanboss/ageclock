package com.example.ageinmotionv2.ui.screens

import android.content.Intent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Share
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
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ageinmotionv2.core.LifeMilestone
import com.example.ageinmotionv2.core.MilestoneCategory
import com.example.ageinmotionv2.core.MilestoneRarity
import com.example.ageinmotionv2.core.MilestonesCalculator
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.random.Random

private enum class MilestoneFilter {
    ALL,
    UNLOCKED,
    UPCOMING,
    TIME_GIANTS,
    BIOLOGICAL,
    COSMIC_LUNAR,
    ANNIVERSARY
}

@Composable
fun MilestonesScreen(
    birthDateTime: LocalDateTime,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var selectedFilter by remember { mutableStateOf(MilestoneFilter.ALL) }
    var selectedMilestone by remember { mutableStateOf<LifeMilestone?>(null) }
    var triggerConfetti by remember { mutableStateOf(false) }

    val summary = remember(birthDateTime) {
        MilestonesCalculator.calculateMilestones(birthDateTime)
    }

    val filteredMilestones = remember(summary, selectedFilter) {
        when (selectedFilter) {
            MilestoneFilter.ALL -> summary.allMilestones
            MilestoneFilter.UNLOCKED -> summary.allMilestones.filter { it.isUnlocked }
            MilestoneFilter.UPCOMING -> summary.allMilestones.filter { !it.isUnlocked }
            MilestoneFilter.TIME_GIANTS -> summary.allMilestones.filter { it.category == MilestoneCategory.TIME_GIANTS }
            MilestoneFilter.BIOLOGICAL -> summary.allMilestones.filter { it.category == MilestoneCategory.BIOLOGICAL }
            MilestoneFilter.COSMIC_LUNAR -> summary.allMilestones.filter { it.category == MilestoneCategory.COSMIC_LUNAR }
            MilestoneFilter.ANNIVERSARY -> summary.allMilestones.filter { it.category == MilestoneCategory.ANNIVERSARY }
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            contentPadding = PaddingValues(top = 8.dp, bottom = 28.dp)
        ) {
            // ──────────────────────────────────────────────
            // 1. HERO SUMMARY HUD
            // ──────────────────────────────────────────────
            item {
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
                                    text = "Life Milestones",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "Rare markers of existence & cosmic passage",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f)
                                )
                            }

                            // Interactive Total Counter Badge
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.15f),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable { selectedFilter = MilestoneFilter.ALL }
                            ) {
                                Text(
                                    text = "🏆 ${summary.unlockedCount} / ${summary.totalCount}",
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        fontFamily = FontFamily.Monospace,
                                        fontWeight = FontWeight.Black
                                    ),
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        // Dual Interactive Metric Cards: Unlocked vs Upcoming
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            // Left Card: UNLOCKED
                            val isUnlockedActive = selectedFilter == MilestoneFilter.UNLOCKED
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable {
                                        selectedFilter = if (isUnlockedActive) MilestoneFilter.ALL else MilestoneFilter.UNLOCKED
                                    },
                                shape = RoundedCornerShape(14.dp),
                                color = if (isUnlockedActive) MaterialTheme.colorScheme.primary.copy(alpha = 0.18f) else MaterialTheme.colorScheme.surface.copy(alpha = 0.85f),
                                border = BorderStroke(
                                    1.dp,
                                    if (isUnlockedActive) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
                                )
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "UNLOCKED 🏆",
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Bold,
                                                letterSpacing = 0.8.sp
                                            ),
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                        if (isUnlockedActive) {
                                            Text(
                                                text = "ACTIVE",
                                                fontSize = 8.sp,
                                                fontWeight = FontWeight.Black,
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "${summary.unlockedCount}",
                                        style = MaterialTheme.typography.titleLarge.copy(
                                            fontWeight = FontWeight.Black,
                                            fontFamily = FontFamily.Monospace,
                                            fontSize = 22.sp
                                        ),
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = String.format(Locale.US, "%.1f%% achieved", summary.completionPercentage),
                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                                    )
                                }
                            }

                            // Right Card: UPCOMING
                            val isUpcomingActive = selectedFilter == MilestoneFilter.UPCOMING
                            val upcomingCount = summary.totalCount - summary.unlockedCount
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable {
                                        selectedFilter = if (isUpcomingActive) MilestoneFilter.ALL else MilestoneFilter.UPCOMING
                                    },
                                shape = RoundedCornerShape(14.dp),
                                color = if (isUpcomingActive) Color(0xFFFFB703).copy(alpha = 0.18f) else MaterialTheme.colorScheme.surface.copy(alpha = 0.85f),
                                border = BorderStroke(
                                    1.dp,
                                    if (isUpcomingActive) Color(0xFFFFB703) else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
                                )
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "UPCOMING ⏳",
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Bold,
                                                letterSpacing = 0.8.sp
                                            ),
                                            color = Color(0xFFFFB703)
                                        )
                                        if (isUpcomingActive) {
                                            Text(
                                                text = "ACTIVE",
                                                fontSize = 8.sp,
                                                fontWeight = FontWeight.Black,
                                                color = Color(0xFFFFB703)
                                            )
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "$upcomingCount",
                                        style = MaterialTheme.typography.titleLarge.copy(
                                            fontWeight = FontWeight.Black,
                                            fontFamily = FontFamily.Monospace,
                                            fontSize = 22.sp
                                        ),
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    val upcomingSubtext = summary.nextImminent?.let {
                                        if (it.daysRemaining == 0L) "Next is today!"
                                        else if (it.daysRemaining == 1L) "Next tomorrow!"
                                        else "Next in ${it.daysRemaining}d"
                                    } ?: "All unlocked!"
                                    Text(
                                        text = upcomingSubtext,
                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        // Progress Bar
                        LinearProgressIndicator(
                            progress = { (summary.completionPercentage / 100.0).toFloat().coerceIn(0f, 1f) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(4.dp)),
                            color = MaterialTheme.colorScheme.primary,
                            trackColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f),
                            strokeCap = StrokeCap.Round
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        // Mastery Rank & Status Row
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            val rankTitle = when {
                                summary.completionPercentage < 25.0 -> "Rank: Earth Traveler 🌱"
                                summary.completionPercentage < 50.0 -> "Rank: Cosmic Voyager 🚀"
                                summary.completionPercentage < 75.0 -> "Rank: Celestial Sage 🌟"
                                else -> "Rank: Master of Time 👑"
                            }
                            Text(
                                text = rankTitle,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            )

                            Text(
                                text = "${summary.unlockedCount} of ${summary.totalCount} unlocked",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontWeight = FontWeight.Medium
                                )
                            )
                        }
                    }
                }
            }

            // ──────────────────────────────────────────────
            // 2. NEXT IMMINENT MILESTONE CALLOUT (shown when not filtered to Unlocked)
            // ──────────────────────────────────────────────
            if (selectedFilter != MilestoneFilter.UNLOCKED) {
                summary.nextImminent?.let { next ->
                    item {
                        NextMilestoneBanner(
                            milestone = next,
                            onClick = {
                                selectedMilestone = next
                                if (next.isUnlocked) triggerConfetti = true
                            }
                        )
                    }
                }
            }

            // ──────────────────────────────────────────────
            // 3. FILTER CHIP ROW
            // ──────────────────────────────────────────────
            item {
                LazyRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(vertical = 2.dp)
                ) {
                    item {
                        FilterChipItem(
                            label = "All (${summary.totalCount})",
                            selected = selectedFilter == MilestoneFilter.ALL,
                            onClick = { selectedFilter = MilestoneFilter.ALL }
                        )
                    }
                    item {
                        FilterChipItem(
                            label = "Unlocked 🏆 (${summary.unlockedCount})",
                            selected = selectedFilter == MilestoneFilter.UNLOCKED,
                            onClick = { selectedFilter = MilestoneFilter.UNLOCKED }
                        )
                    }
                    item {
                        FilterChipItem(
                            label = "Upcoming ⏳ (${summary.totalCount - summary.unlockedCount})",
                            selected = selectedFilter == MilestoneFilter.UPCOMING,
                            onClick = { selectedFilter = MilestoneFilter.UPCOMING }
                        )
                    }
                    item {
                        FilterChipItem(
                            label = "Time Giants ⏱️",
                            selected = selectedFilter == MilestoneFilter.TIME_GIANTS,
                            onClick = { selectedFilter = MilestoneFilter.TIME_GIANTS }
                        )
                    }
                    item {
                        FilterChipItem(
                            label = "Biological ❤️",
                            selected = selectedFilter == MilestoneFilter.BIOLOGICAL,
                            onClick = { selectedFilter = MilestoneFilter.BIOLOGICAL }
                        )
                    }
                    item {
                        FilterChipItem(
                            label = "Cosmic & Lunar 🌕",
                            selected = selectedFilter == MilestoneFilter.COSMIC_LUNAR,
                            onClick = { selectedFilter = MilestoneFilter.COSMIC_LUNAR }
                        )
                    }
                    item {
                        FilterChipItem(
                            label = "Anniversaries 🎂",
                            selected = selectedFilter == MilestoneFilter.ANNIVERSARY,
                            onClick = { selectedFilter = MilestoneFilter.ANNIVERSARY }
                        )
                    }
                }
            }

            // ──────────────────────────────────────────────
            // 4. MILESTONES LIST
            // ──────────────────────────────────────────────
            items(
                items = filteredMilestones,
                key = { it.id }
            ) { milestone ->
                MilestoneItemCard(
                    milestone = milestone,
                    onClick = {
                        selectedMilestone = milestone
                        if (milestone.isUnlocked) {
                            triggerConfetti = true
                        }
                    }
                )
            }
        }

        // Confetti Particle Layer
        if (triggerConfetti) {
            CelebrationConfetti(
                onFinished = { triggerConfetti = false }
            )
        }

        // Milestone Inspection Dialog
        selectedMilestone?.let { milestone ->
            MilestoneDetailDialog(
                milestone = milestone,
                onDismiss = { selectedMilestone = null },
                onShare = {
                    shareMilestone(context, milestone)
                }
            )
        }
    }
}

@Composable
private fun FilterChipItem(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
        contentColor = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
        border = if (selected) null else BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)),
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium.copy(
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                fontSize = 12.sp
            ),
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
        )
    }
}

@Composable
private fun NextMilestoneBanner(
    milestone: LifeMilestone,
    onClick: () -> Unit
) {
    val dateFormatter = remember { DateTimeFormatter.ofPattern("MMM d, yyyy", Locale.US) }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.22f)
        ),
        border = BorderStroke(1.5.dp, milestone.accentColor.copy(alpha = 0.45f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            // Header Row: Tag + Rarity + Countdown
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f).padding(end = 8.dp)
                ) {
                    Text(text = "⚡", fontSize = 14.sp)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "NEXT MILESTONE",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.8.sp,
                            fontSize = 10.sp
                        ),
                        color = MaterialTheme.colorScheme.primary,
                        maxLines = 1,
                        softWrap = false
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    RarityPill(rarity = milestone.rarity)

                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = milestone.accentColor.copy(alpha = 0.15f),
                        border = BorderStroke(0.5.dp, milestone.accentColor.copy(alpha = 0.4f))
                    ) {
                        val countdownText = when {
                            milestone.daysRemaining == 0L -> "TODAY! ⚡"
                            milestone.daysRemaining == 1L -> "TOMORROW!"
                            else -> "In ${milestone.daysRemaining}d"
                        }
                        Text(
                            text = countdownText,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Black,
                                fontFamily = FontFamily.Monospace,
                                fontSize = 10.5.sp
                            ),
                            color = milestone.accentColor,
                            maxLines = 1,
                            softWrap = false,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Body Row: Avatar + Title + Subtitle + Target + Action Hint
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .clip(CircleShape)
                        .background(milestone.accentColor.copy(alpha = 0.18f))
                        .border(1.dp, milestone.accentColor.copy(alpha = 0.5f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = milestone.badgeEmoji, fontSize = 22.sp)
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = milestone.title,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = milestone.subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f)
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Target Date: ${milestone.targetDateTime.toLocalDate().format(dateFormatter)}",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = FontFamily.Monospace,
                            fontSize = 10.sp
                        ),
                        color = milestone.accentColor
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))

                Text(
                    text = "Details →",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp
                    ),
                    color = milestone.accentColor.copy(alpha = 0.9f)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Progress bar
            LinearProgressIndicator(
                progress = { milestone.progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp)),
                color = milestone.accentColor,
                trackColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f),
                strokeCap = StrokeCap.Round
            )

            Spacer(modifier = Modifier.height(6.dp))

            // Progress Stats Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = String.format(Locale.US, "%.1f%% complete", milestone.progress * 100f),
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        fontSize = 10.sp
                    ),
                    color = milestone.accentColor
                )

                Text(
                    text = if (milestone.daysRemaining == 0L) "Ready to celebrate!" else "${milestone.daysRemaining} days left",
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                )
            }
        }
    }
}

@Composable
private fun MilestoneItemCard(
    milestone: LifeMilestone,
    onClick: () -> Unit
) {
    val dateFormatter = remember { DateTimeFormatter.ofPattern("MMM d, yyyy", Locale.US) }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (milestone.isUnlocked) {
                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
            } else {
                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.2f)
            }
        ),
        border = if (milestone.isUnlocked) {
            BorderStroke(1.dp, milestone.accentColor.copy(alpha = 0.35f))
        } else {
            BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.2f))
        }
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Badge Icon
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(CircleShape)
                    .background(
                        if (milestone.isUnlocked) {
                            milestone.accentColor.copy(alpha = 0.2f)
                        } else {
                            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                        }
                    )
                    .border(
                        1.dp,
                        if (milestone.isUnlocked) milestone.accentColor.copy(alpha = 0.5f) else Color.Transparent,
                        CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = milestone.badgeEmoji,
                    fontSize = 22.sp
                )
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = milestone.title,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.weight(1f).padding(end = 8.dp)
                    )

                    // Rarity Badge
                    RarityPill(rarity = milestone.rarity)
                }

                Spacer(modifier = Modifier.height(2.dp))

                Text(
                    text = milestone.subtitle,
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.5.sp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.75f)
                )

                Spacer(modifier = Modifier.height(8.dp))

                if (milestone.isUnlocked) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = milestone.accentColor.copy(alpha = 0.15f)
                        ) {
                            Text(
                                text = "✓ UNLOCKED",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 10.sp,
                                    letterSpacing = 0.5.sp
                                ),
                                color = milestone.accentColor,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }

                        Text(
                            text = milestone.targetDateTime.toLocalDate().format(dateFormatter),
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = FontFamily.Monospace,
                                fontSize = 10.sp
                            ),
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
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
                                    fontSize = 10.sp
                                ),
                                color = milestone.accentColor
                            )
                            Text(
                                text = if (milestone.daysRemaining == 0L) "Today" else "In ${milestone.daysRemaining} days",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 10.sp
                                ),
                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                            )
                        }

                        Spacer(modifier = Modifier.height(4.dp))

                        LinearProgressIndicator(
                            progress = { milestone.progress },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(4.dp)
                                .clip(RoundedCornerShape(2.dp)),
                            color = milestone.accentColor,
                            trackColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.25f),
                            strokeCap = StrokeCap.Round
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun RarityPill(rarity: MilestoneRarity) {
    Surface(
        shape = RoundedCornerShape(6.dp),
        color = rarity.color.copy(alpha = 0.15f),
        border = BorderStroke(0.5.dp, rarity.color.copy(alpha = 0.4f))
    ) {
        Text(
            text = rarity.label.uppercase(Locale.US),
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = FontWeight.Bold,
                fontSize = 9.sp,
                letterSpacing = 0.5.sp
            ),
            color = rarity.color,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
        )
    }
}

@Composable
private fun MilestoneDetailDialog(
    milestone: LifeMilestone,
    onDismiss: () -> Unit,
    onShare: () -> Unit
) {
    val dateFormatter = remember { DateTimeFormatter.ofPattern("MMMM d, yyyy", Locale.US) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                RarityPill(rarity = milestone.rarity)
                IconButton(onClick = onDismiss, modifier = Modifier.size(24.dp)) {
                    Icon(imageVector = Icons.Default.Close, contentDescription = "Close")
                }
            }
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Giant Emoji Badge
                Box(
                    modifier = Modifier
                        .size(72.dp)
                        .clip(CircleShape)
                        .background(milestone.accentColor.copy(alpha = 0.18f))
                        .border(1.5.dp, milestone.accentColor.copy(alpha = 0.6f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = milestone.badgeEmoji, fontSize = 36.sp)
                }

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = milestone.title,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )

                Text(
                    text = milestone.subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.75f)
                )

                Spacer(modifier = Modifier.height(14.dp))

                // Status Banner
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (milestone.isUnlocked) {
                        milestone.accentColor.copy(alpha = 0.15f)
                    } else {
                        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                    },
                    border = BorderStroke(
                        1.dp,
                        if (milestone.isUnlocked) milestone.accentColor.copy(alpha = 0.4f) else Color.Transparent
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = if (milestone.isUnlocked) "✓ ACHIEVED ON" else "⏳ ESTIMATED ON",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.8.sp,
                                fontSize = 10.sp
                            ),
                            color = if (milestone.isUnlocked) milestone.accentColor else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = milestone.targetDateTime.toLocalDate().format(dateFormatter),
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        if (!milestone.isUnlocked) {
                            Text(
                                text = if (milestone.daysRemaining == 0L) "Today!" else "in ${milestone.daysRemaining} days (${String.format(Locale.US, "%.1f%% complete", milestone.progress * 100f)})",
                                style = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace),
                                color = milestone.accentColor
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Philosophical Quote
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "\"${milestone.philosophyQuote}\"",
                        style = MaterialTheme.typography.bodySmall.copy(fontStyle = androidx.compose.ui.text.font.FontStyle.Italic),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(12.dp)
                    )
                }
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
                    colors = ButtonDefaults.buttonColors(containerColor = milestone.accentColor),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1.3f)
                        .height(44.dp)
                ) {
                    Icon(imageVector = Icons.Default.Share, contentDescription = "Share", modifier = Modifier.size(16.dp))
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
        "Achieved on ${milestone.targetDateTime.toLocalDate().format(dateFormatter)}"
    } else {
        "Expected on ${milestone.targetDateTime.toLocalDate().format(dateFormatter)} (in ${milestone.daysRemaining} days)"
    }

    val shareText = """
        ${milestone.badgeEmoji} LIFE MILESTONE: ${milestone.title}
        ${milestone.subtitle}
        
        Status: $statusText
        Rarity: ${milestone.rarity.label}
        
        "${milestone.philosophyQuote}"
        
        Tracked with AgeClock: Live Life in Motion
        ${com.example.ageinmotionv2.update.GitHubUpdater.WEBSITE_URL}
    """.trimIndent()

    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_SUBJECT, "Life Milestone: ${milestone.title}")
        putExtra(Intent.EXTRA_TEXT, shareText)
    }
    context.startActivity(Intent.createChooser(intent, "Share Milestone"))
}

// ──────────────────────────────────────────────
// CONFETTI PARTICLE SYSTEM
// ──────────────────────────────────────────────
private data class ConfettiParticle(
    var x: Float,
    var y: Float,
    var vx: Float,
    var vy: Float,
    var size: Float,
    var color: Color,
    var rotation: Float,
    var vRot: Float,
    var shapeType: Int // 0: rect, 1: circle
)

@Composable
private fun CelebrationConfetti(
    onFinished: () -> Unit
) {
    val particles = remember {
        val colors = listOf(
            Color(0xFFFF9F1C),
            Color(0xFFF72585),
            Color(0xFF7209B7),
            Color(0xFF4CC9F0),
            Color(0xFF06D6A0),
            Color(0xFFFFD166),
            Color(0xFFE63946)
        )
        List(80) {
            ConfettiParticle(
                x = 0.5f,
                y = 0.4f,
                vx = (Random.nextFloat() - 0.5f) * 1.6f,
                vy = -Random.nextFloat() * 1.5f - 0.4f,
                size = Random.nextFloat() * 14f + 8f,
                color = colors.random(),
                rotation = Random.nextFloat() * 360f,
                vRot = (Random.nextFloat() - 0.5f) * 18f,
                shapeType = Random.nextInt(2)
            )
        }
    }

    val progress = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        progress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 2400, easing = LinearEasing)
        )
        onFinished()
    }

    Canvas(modifier = Modifier.fillMaxSize()) {
        val canvasWidth = size.width
        val canvasHeight = size.height
        val t = progress.value
        val alpha = (1f - t * t).coerceIn(0f, 1f)

        particles.forEach { p ->
            val curX = (p.x + p.vx * t) * canvasWidth
            val curY = (p.y + p.vy * t + 0.5f * 1.8f * t * t) * canvasHeight
            val curRot = p.rotation + p.vRot * t * 100f

            rotate(degrees = curRot, pivot = Offset(curX, curY)) {
                if (p.shapeType == 0) {
                    drawRect(
                        color = p.color.copy(alpha = alpha),
                        topLeft = Offset(curX - p.size / 2, curY - p.size / 2),
                        size = Size(p.size, p.size * 0.6f)
                    )
                } else {
                    drawCircle(
                        color = p.color.copy(alpha = alpha),
                        radius = p.size / 2,
                        center = Offset(curX, curY)
                    )
                }
            }
        }
    }
}
