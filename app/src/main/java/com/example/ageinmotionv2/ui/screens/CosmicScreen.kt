package com.example.ageinmotionv2.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.Brightness2
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Navigation
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.RemoveRedEye
import androidx.compose.material.icons.filled.Air
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ageinmotionv2.core.CosmicCalculator
import com.example.ageinmotionv2.core.CosmicStats
import com.example.ageinmotionv2.core.MoonPhaseInfo
import com.example.ageinmotionv2.core.PlanetAge
import kotlinx.coroutines.delay
import java.time.LocalDateTime
import java.time.ZonedDateTime
import java.util.Locale

@Composable
fun CosmicScreen(
    birthDateTime: LocalDateTime,
    modifier: Modifier = Modifier
) {
    var stats by remember {
        mutableStateOf(CosmicCalculator.calculateCosmicStats(birthDateTime))
    }

    // High frequency update for real-time live tickers
    LaunchedEffect(birthDateTime) {
        while (true) {
            stats = CosmicCalculator.calculateCosmicStats(birthDateTime, ZonedDateTime.now())
            delay(100L) // 10 ticks per second
        }
    }

    // Heartbeat pulse animation (750ms = 80 bpm)
    val infiniteTransition = rememberInfiniteTransition(label = "pulseTransition")
    val heartScale by infiniteTransition.animateFloat(
        initialValue = 1.0f,
        targetValue = 1.25f,
        animationSpec = infiniteRepeatable(
            animation = tween(400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "heartPulse"
    )

    // Breath aura animation (3750ms = 16 bpm)
    val breathScale by infiniteTransition.animateFloat(
        initialValue = 0.92f,
        targetValue = 1.15f,
        animationSpec = infiniteRepeatable(
            animation = tween(1875, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "breathCycle"
    )

    LazyColumn(
        modifier = modifier
            .fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        contentPadding = PaddingValues(top = 8.dp, bottom = 28.dp)
    ) {
        // ──────────────────────────────────────────────
        // 1. BIOLOGICAL VITALITY ENGINE
        // ──────────────────────────────────────────────
        item {
            CosmicCard(
                title = "Biological Vitality",
                subtitle = "Real-time rhythmic machinery of your body",
                accentColor = Color(0xFFEF476F)
            ) {
                // Heartbeat & Breaths Grid
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Heartbeats
                    VitalityMetricTile(
                        modifier = Modifier.weight(1f),
                        icon = Icons.Default.Favorite,
                        iconColor = Color(0xFFEF476F),
                        iconScale = heartScale,
                        title = "HEARTBEATS",
                        value = String.format(Locale.US, "%,d", stats.heartbeats),
                        unit = "beats @ 80 bpm"
                    )

                    // Breaths
                    VitalityMetricTile(
                        modifier = Modifier.weight(1f),
                        icon = Icons.Default.Air,
                        iconColor = Color(0xFF06D6A0),
                        iconScale = breathScale,
                        title = "BREATHS TAKEN",
                        value = String.format(Locale.US, "%,d", stats.breaths),
                        unit = "breaths @ 16 bpm"
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Blinks & Sleep Grid
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Eye Blinks
                    VitalityMetricTile(
                        modifier = Modifier.weight(1f),
                        icon = Icons.Default.RemoveRedEye,
                        iconColor = Color(0xFF118AB2),
                        iconScale = 1.0f,
                        title = "EYE BLINKS",
                        value = String.format(Locale.US, "%,d", stats.blinks),
                        unit = "natural blinks"
                    )

                    // Sleep Time
                    VitalityMetricTile(
                        modifier = Modifier.weight(1f),
                        icon = Icons.Default.Bedtime,
                        iconColor = Color(0xFFFFD166),
                        iconScale = 1.0f,
                        title = "REST & DREAMS",
                        value = String.format(Locale.US, "%,.0f", stats.sleepHours),
                        unit = String.format(Locale.US, "hrs (~%.1f yrs)", stats.sleepYears)
                    )
                }
            }
        }

        // ──────────────────────────────────────────────
        // 2. COSMIC SPACE ODOMETER
        // ──────────────────────────────────────────────
        item {
            CosmicCard(
                title = "Cosmic Odyssey",
                subtitle = "Your physical voyage through the universe",
                accentColor = Color(0xFF118AB2)
            ) {
                // Orbit around the Sun
                SpaceOdometerRow(
                    icon = Icons.Default.Public,
                    label = "Voyage Around the Sun",
                    distanceKm = stats.sunOrbitKm,
                    speedInfo = "Orbital velocity: 29.8 km/s (107,208 km/h)",
                    glowColor = Color(0xFFFFD166)
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Milky Way Galactic Travel
                SpaceOdometerRow(
                    icon = Icons.Default.Navigation,
                    label = "Galactic Cruise in Milky Way",
                    distanceKm = stats.galacticDistanceKm,
                    speedInfo = "Galactic velocity: 230.0 km/s (828,000 km/h)",
                    glowColor = Color(0xFF06D6A0)
                )
            }
        }

        // ──────────────────────────────────────────────
        // 3. BIRTH MOON PHASE
        // ──────────────────────────────────────────────
        item {
            BirthMoonPhaseCard(moonInfo = stats.birthMoonPhase)
        }

        // ──────────────────────────────────────────────
        // 4. INTERPLANETARY AGES
        // ──────────────────────────────────────────────
        item {
            CosmicCard(
                title = "Interplanetary Age",
                subtitle = "Your chronological age on other worlds",
                accentColor = Color(0xFF9D4EDD)
            ) {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(vertical = 4.dp)
                ) {
                    items(stats.planetaryAges) { planetAge ->
                        PlanetAgeChip(planetAge = planetAge)
                    }
                }
            }
        }
    }
}

@Composable
private fun CosmicCard(
    title: String,
    subtitle: String,
    accentColor: Color,
    content: @Composable () -> Unit
) {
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
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .clip(CircleShape)
                        .background(accentColor)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f),
                modifier = Modifier.padding(start = 18.dp, bottom = 12.dp)
            )

            content()
        }
    }
}

@Composable
private fun VitalityMetricTile(
    modifier: Modifier = Modifier,
    icon: ImageVector,
    iconColor: Color,
    iconScale: Float = 1.0f,
    title: String,
    value: String,
    unit: String
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.9f),
        border = androidx.compose.foundation.BorderStroke(
            1.dp,
            MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelSmall.copy(
                        letterSpacing = 0.6.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                    maxLines = 1,
                    modifier = Modifier.weight(1f).padding(end = 4.dp)
                )

                Box(
                    modifier = Modifier.size(22.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = title,
                        tint = iconColor,
                        modifier = Modifier
                            .size(17.dp)
                            .scale(iconScale)
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                val len = value.length
                val adaptiveFontSize = when {
                    maxWidth < 130.dp && len >= 12 -> 13.5.sp
                    len >= 13 -> 14.5.sp
                    len >= 11 -> 16.sp
                    maxWidth < 130.dp -> 16.5.sp
                    else -> 18.sp
                }

                Text(
                    text = value,
                    style = MaterialTheme.typography.headlineSmall.copy(
                        fontWeight = FontWeight.Black,
                        fontFamily = FontFamily.Monospace,
                        fontSize = adaptiveFontSize
                    ),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    softWrap = false
                )
            }

            Text(
                text = unit,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
            )
        }
    }
}

@Composable
private fun SpaceOdometerRow(
    icon: ImageVector,
    label: String,
    distanceKm: Double,
    speedInfo: String,
    glowColor: Color
) {
    val distanceMiles = distanceKm * 0.621371

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.9f),
        border = androidx.compose.foundation.BorderStroke(
            1.dp,
            MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(glowColor.copy(alpha = 0.15f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = label,
                        tint = glowColor,
                        modifier = Modifier.size(18.dp)
                    )
                }

                Spacer(modifier = Modifier.width(10.dp))

                Column {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = speedInfo,
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Large km counter (adaptive for narrow widths)
            val kmText = String.format(Locale.US, "%,.0f km", distanceKm)
            BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                val kmFontSize = when {
                    maxWidth < 260.dp && kmText.length >= 16 -> 16.sp
                    kmText.length >= 16 -> 18.5.sp
                    else -> 21.sp
                }
                Text(
                    text = kmText,
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.Black,
                        fontFamily = FontFamily.Monospace,
                        fontSize = kmFontSize,
                        letterSpacing = 0.3.sp
                    ),
                    color = MaterialTheme.colorScheme.primary,
                    maxLines = 1,
                    softWrap = false
                )
            }

            // Miles conversion
            Text(
                text = String.format(Locale.US, "≈ %,.0f miles traveled through deep space", distanceMiles),
                style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
            )
        }
    }
}

@Composable
private fun BirthMoonPhaseCard(moonInfo: MoonPhaseInfo) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFFFD166))
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Birth Moon Phase",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.9f),
                border = androidx.compose.foundation.BorderStroke(
                    1.dp,
                    MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = moonInfo.emoji,
                            fontSize = 44.sp,
                            modifier = Modifier.padding(end = 12.dp)
                        )

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = moonInfo.phaseName,
                                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "${moonInfo.illuminationPercent}% Illumination",
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                                color = Color(0xFFFFD166)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    LinearProgressIndicator(
                        progress = { (moonInfo.illuminationPercent / 100f).coerceIn(0f, 1f) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(3.dp)),
                        color = Color(0xFFFFD166),
                        trackColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f),
                        strokeCap = StrokeCap.Round
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = moonInfo.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun PlanetAgeChip(planetAge: PlanetAge) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.9f),
        border = androidx.compose.foundation.BorderStroke(
            1.dp,
            MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
        ),
        modifier = Modifier.width(135.dp)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.Start
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = planetAge.planet.name,
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = planetAge.planet.symbol,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = String.format(Locale.US, "%.2f", planetAge.age),
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.Black,
                    fontFamily = FontFamily.Monospace,
                    fontSize = 20.sp
                ),
                color = MaterialTheme.colorScheme.primary
            )

            Text(
                text = "years old",
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = "Orbit: ${planetAge.planet.orbitalPeriodDescription}",
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                maxLines = 1
            )
        }
    }
}
