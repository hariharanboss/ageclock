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
import androidx.compose.material.icons.automirrored.rounded.RotateRight
import androidx.compose.material.icons.rounded.Air
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.RemoveRedEye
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ageinmotionv2.core.CosmicCalculator
import com.example.ageinmotionv2.core.MoonPhaseInfo
import com.example.ageinmotionv2.core.PlanetAge
import com.example.ageinmotionv2.ui.theme.adaptiveAccent
import kotlinx.coroutines.delay
import java.time.LocalDateTime
import java.time.ZonedDateTime
import java.util.Locale
import kotlin.math.abs

@Composable
fun CosmicScreen(
    birthDateTime: LocalDateTime,
    modifier: Modifier = Modifier
) {
    // Static birth-date astronomy data doesn't change per frame -> computed once cleanly
    val birthDate = remember(birthDateTime) { birthDateTime.toLocalDate() }
    val birthMoonPhase = remember(birthDate) { CosmicCalculator.calculateMoonPhase(birthDate) }
    val initialPlanets = remember(birthDateTime) {
        CosmicCalculator.calculateCosmicStats(birthDateTime).planetaryAges
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(top = 8.dp, bottom = 28.dp)
    ) {
        // 1 & 2 share one scoped 200ms ticker so static sections never recompose
        item(key = "live_vitals_and_space") {
            LiveVitalsAndSpaceSection(birthDateTime = birthDateTime)
        }

        // 3. Birth Moon Phase (Vector Canvas Disc)
        item(key = "birth_moon") {
            BirthMoonPhaseCard(moonInfo = birthMoonPhase)
        }

        // 4. Age on Other Worlds
        item(key = "planets") {
            InterplanetaryAgeSection(planetaryAges = initialPlanets)
        }
    }
}

@Composable
private fun LiveVitalsAndSpaceSection(birthDateTime: LocalDateTime) {
    var stats by remember(birthDateTime) {
        mutableStateOf(CosmicCalculator.calculateCosmicStats(birthDateTime))
    }

    LaunchedEffect(birthDateTime) {
        while (true) {
            stats = CosmicCalculator.calculateCosmicStats(birthDateTime, ZonedDateTime.now())
            delay(200L) // Smooth 5 ticks/sec with minimal battery/CPU overhead
        }
    }

    val heartColor = adaptiveAccent(Color(0xFFFB7185), Color(0xFFBE123C))
    val breathColor = adaptiveAccent(Color(0xFF34D399), Color(0xFF047857))
    val blinkColor = adaptiveAccent(Color(0xFF38BDF8), Color(0xFF0369A1))
    val sleepColor = adaptiveAccent(Color(0xFFA78BFA), Color(0xFF6D28D9))

    val spinColor = adaptiveAccent(Color(0xFF38BDF8), Color(0xFF0369A1))
    val orbitColor = adaptiveAccent(Color(0xFFFBBF24), Color(0xFFB45309))
    val galaxyColor = adaptiveAccent(Color(0xFF34D399), Color(0xFF047857))

    val infiniteTransition = rememberInfiniteTransition(label = "vitalsPulse")
    val heartScale by infiniteTransition.animateFloat(
        initialValue = 1.0f,
        targetValue = 1.18f,
        animationSpec = infiniteRepeatable(
            animation = tween(420, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "heartScale"
    )
    val breathScale by infiniteTransition.animateFloat(
        initialValue = 0.94f,
        targetValue = 1.12f,
        animationSpec = infiniteRepeatable(
            animation = tween(1875, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "breathScale"
    )

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // 1. Biological Totals
        CosmicCard(
            title = "Body Telemetry",
            subtitle = "Cumulative lifetime estimates from average rates",
            accentColor = heartColor
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                VitalityMetricTile(
                    modifier = Modifier.weight(1f),
                    icon = Icons.Rounded.Favorite,
                    iconColor = heartColor,
                    iconScaleProvider = { heartScale },
                    title = "HEARTBEATS",
                    value = String.format(Locale.US, "%,d", stats.heartbeats),
                    unit = "~80 bpm average"
                )

                VitalityMetricTile(
                    modifier = Modifier.weight(1f),
                    icon = Icons.Rounded.Air,
                    iconColor = breathColor,
                    iconScaleProvider = { breathScale },
                    title = "BREATHS",
                    value = String.format(Locale.US, "%,d", stats.breaths),
                    unit = "~16 breaths/min"
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                VitalityMetricTile(
                    modifier = Modifier.weight(1f),
                    icon = Icons.Rounded.RemoveRedEye,
                    iconColor = blinkColor,
                    iconScaleProvider = { 1f },
                    title = "EYE BLINKS",
                    value = String.format(Locale.US, "%,d", stats.blinks),
                    unit = "~17.5 blinks/min"
                )

                VitalityMetricTile(
                    modifier = Modifier.weight(1f),
                    icon = Icons.Rounded.Bedtime,
                    iconColor = sleepColor,
                    iconScaleProvider = { 1f },
                    title = "TIME ASLEEP",
                    value = String.format(Locale.US, "%,.0f", stats.sleepHours),
                    unit = String.format(Locale.US, "hrs (~%.1f yrs)", stats.sleepYears)
                )
            }
        }

        // 2. Motion Through Space
        CosmicCard(
            title = "Motion Through Space",
            subtitle = "Three stacked velocities carrying you right now",
            accentColor = orbitColor
        ) {
            SpaceOdometerRow(
                icon = Icons.AutoMirrored.Rounded.RotateRight,
                label = "Earth Spin",
                distanceKm = stats.earthRotationKm,
                subMetric = String.format(
                    Locale.US,
                    "%,.0f× around",
                    stats.earthRotationKm / 40_075.0
                ),
                speedInfo = "0.47 km/s · 1,674 km/h",
                relativeFraction = 0.14f,
                accentColor = spinColor
            )

            Spacer(modifier = Modifier.height(10.dp))

            SpaceOdometerRow(
                icon = Icons.Rounded.Public,
                label = "Solar Orbit",
                distanceKm = stats.sunOrbitKm,
                subMetric = String.format(
                    Locale.US,
                    "%.2f AU",
                    stats.sunOrbitKm / CosmicCalculator.AU_IN_KM
                ),
                speedInfo = "29.78 km/s · 107,208 km/h",
                relativeFraction = 0.45f,
                accentColor = orbitColor
            )

            Spacer(modifier = Modifier.height(10.dp))

            SpaceOdometerRow(
                icon = Icons.Rounded.Explore,
                label = "Milky Way Drift",
                distanceKm = stats.galacticDistanceKm,
                subMetric = String.format(
                    Locale.US,
                    "%,.1f light-hrs",
                    stats.galacticDistanceKm / CosmicCalculator.LIGHT_HOUR_KM
                ),
                speedInfo = "230.0 km/s · 828,000 km/h",
                relativeFraction = 0.92f,
                accentColor = galaxyColor
            )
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
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(9.dp)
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

            Spacer(modifier = Modifier.height(2.dp))

            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(start = 17.dp, bottom = 12.dp)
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
    iconScaleProvider: () -> Float,
    title: String,
    value: String,
    unit: String
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))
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
                        fontWeight = FontWeight.Bold,
                        fontSize = 10.sp
                    ),
                    color = iconColor,
                    maxLines = 1,
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = 4.dp)
                )

                Box(
                    modifier = Modifier
                        .size(26.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(iconColor.copy(alpha = 0.14f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = title,
                        tint = iconColor,
                        modifier = Modifier
                            .size(15.dp)
                            .graphicsLayer {
                                val s = iconScaleProvider()
                                scaleX = s
                                scaleY = s
                            }
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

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
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace,
                        fontSize = adaptiveFontSize
                    ),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    softWrap = false
                )
            }

            Spacer(modifier = Modifier.height(2.dp))

            Text(
                text = unit,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp),
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun SpaceOdometerRow(
    icon: ImageVector,
    label: String,
    distanceKm: Double,
    subMetric: String,
    speedInfo: String,
    relativeFraction: Float,
    accentColor: Color
) {
    val distanceMiles = distanceKm * 0.621371

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.28f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(accentColor.copy(alpha = 0.15f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = label,
                            tint = accentColor,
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
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(7.dp),
                    color = accentColor.copy(alpha = 0.14f)
                ) {
                    Text(
                        text = subMetric,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 10.sp
                        ),
                        color = accentColor,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            val kmText = String.format(Locale.US, "%,.0f km", distanceKm)
            BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                val kmFontSize = when {
                    maxWidth < 260.dp && kmText.length >= 16 -> 15.5.sp
                    kmText.length >= 16 -> 18.sp
                    else -> 20.sp
                }
                Text(
                    text = kmText,
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace,
                        fontSize = kmFontSize
                    ),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    softWrap = false
                )
            }

            Text(
                text = String.format(Locale.US, "≈ %,.0f miles", distanceMiles),
                style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(8.dp))

            LinearProgressIndicator(
                progress = { relativeFraction },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(3.5.dp)
                    .clip(RoundedCornerShape(2.dp)),
                color = accentColor,
                trackColor = accentColor.copy(alpha = 0.15f),
                strokeCap = StrokeCap.Round
            )
        }
    }
}

@Composable
private fun BirthMoonPhaseCard(moonInfo: MoonPhaseInfo) {
    val lunarAccent = adaptiveAccent(Color(0xFFFBBF24), Color(0xFFB45309))

    CosmicCard(
        title = "Moon on Your Birth Date",
        subtitle = String.format(Locale.US, "Day %.1f of 29.5d synodic lunar cycle", moonInfo.daysIntoCycle),
        accentColor = lunarAccent
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
            border = BorderStroke(1.dp, lunarAccent.copy(alpha = 0.3f))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    MoonPhaseDisc(
                        daysIntoCycle = moonInfo.daysIntoCycle,
                        litColor = lunarAccent,
                        shadowColor = MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier.size(56.dp)
                    )

                    Spacer(modifier = Modifier.width(14.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = moonInfo.phaseName,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "${moonInfo.illuminationPercent}% illuminated",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.SemiBold
                            ),
                            color = lunarAccent
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                LinearProgressIndicator(
                    progress = { (moonInfo.illuminationPercent / 100f).coerceIn(0f, 1f) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(5.dp)
                        .clip(RoundedCornerShape(3.dp)),
                    color = lunarAccent,
                    trackColor = lunarAccent.copy(alpha = 0.18f),
                    strokeCap = StrokeCap.Round
                )

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = moonInfo.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun MoonPhaseDisc(
    daysIntoCycle: Double,
    litColor: Color,
    shadowColor: Color,
    modifier: Modifier = Modifier
) {
    val borderColor = litColor.copy(alpha = 0.45f)
    Canvas(modifier = modifier) {
        val r = size.minDimension / 2f - 2.dp.toPx()
        val cx = size.width / 2f
        val cy = size.height / 2f
        val synodic = 29.53058867
        val phase = ((daysIntoCycle % synodic) + synodic) % synodic
        val isWaxing = phase <= synodic / 2.0
        val illum = (1.0 - kotlin.math.cos((phase / synodic) * 2.0 * Math.PI)) / 2.0

        // Shadow base circle
        drawCircle(color = shadowColor, radius = r, center = Offset(cx, cy))

        // Lit semicircle + terminator ellipse forming exact astronomical crescent/quarter/gibbous silhouette
        val ovalWidthRadius = r * abs(1.0 - 2.0 * illum).toFloat()
        val path = Path().apply {
            val top = cy - r
            val bottom = cy + r
            val outerRect = Rect(cx - r, top, cx + r, bottom)
            if (isWaxing) {
                arcTo(outerRect, -90f, 180f, true)
                val innerRect = Rect(cx - ovalWidthRadius, top, cx + ovalWidthRadius, bottom)
                val sweep = if (illum < 0.5) -180f else 180f
                arcTo(innerRect, 90f, sweep, false)
            } else {
                arcTo(outerRect, 90f, 180f, true)
                val innerRect = Rect(cx - ovalWidthRadius, top, cx + ovalWidthRadius, bottom)
                val sweep = if (illum < 0.5) -180f else 180f
                arcTo(innerRect, -90f, sweep, false)
            }
            close()
        }
        drawPath(path = path, color = litColor)

        // Subtle crater highlights + crisp lunar rim
        drawCircle(
            color = borderColor,
            radius = r,
            center = Offset(cx, cy),
            style = Stroke(width = 1.2.dp.toPx())
        )
    }
}

@Composable
private fun InterplanetaryAgeSection(planetaryAges: List<PlanetAge>) {
    val planetHeaderColor = adaptiveAccent(Color(0xFFA78BFA), Color(0xFF6D28D9))

    CosmicCard(
        title = "Solar System Ages",
        subtitle = "Orbits completed around the Sun by each planet",
        accentColor = planetHeaderColor
    ) {
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            contentPadding = PaddingValues(vertical = 4.dp)
        ) {
            items(
                items = planetaryAges,
                key = { it.planet.name }
            ) { planetAge ->
                PlanetAgeChip(planetAge = planetAge)
            }
        }
    }
}

@Composable
private fun PlanetAgeChip(planetAge: PlanetAge) {
    val accent = planetAge.planet.palette.resolve()

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.35f)),
        modifier = Modifier.width(136.dp)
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

                PlanetSphere(
                    color = accent,
                    hasRing = planetAge.planet.hasRing,
                    modifier = Modifier.size(20.dp)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = String.format(Locale.US, "%.2f", planetAge.age),
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace,
                    fontSize = 20.sp
                ),
                color = accent
            )

            Text(
                text = "planetary yrs",
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = planetAge.planet.orbitalPeriodDescription,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.75f),
                maxLines = 1
            )
        }
    }
}

@Composable
private fun PlanetSphere(
    color: Color,
    hasRing: Boolean,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val cx = size.width / 2f
        val cy = size.height / 2f
        val radius = if (hasRing) size.minDimension * 0.28f else size.minDimension * 0.36f
        drawCircle(
            color = color,
            radius = radius,
            center = Offset(cx, cy)
        )
        drawCircle(
            color = Color.White.copy(alpha = 0.25f),
            radius = radius * 0.42f,
            center = Offset(cx - radius * 0.28f, cy - radius * 0.28f)
        )
        if (hasRing) {
            rotate(degrees = -22f, pivot = Offset(cx, cy)) {
                drawOval(
                    color = color.copy(alpha = 0.85f),
                    topLeft = Offset(cx - radius * 1.65f, cy - radius * 0.42f),
                    size = Size(radius * 3.3f, radius * 0.84f),
                    style = Stroke(width = 1.5.dp.toPx())
                )
            }
        }
    }
}
