package com.example.ageinmotionv2.ui.clockfaces

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ageinmotionv2.core.AgeBreakdown
import com.example.ageinmotionv2.core.Countdown
import com.example.ageinmotionv2.core.ElapsedAge
import java.time.format.DateTimeFormatter
import java.util.Locale

import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.widthIn

@Composable
fun DecimalYearsFace(
    years: Double,
    modifier: Modifier = Modifier
) {
    BoxWithConstraints(
        modifier = modifier.fillMaxWidth(),
        contentAlignment = Alignment.Center
    ) {
        val fontSize = when {
            maxWidth < 310.dp -> 26.sp
            maxWidth < 360.dp -> 30.sp
            maxWidth < 420.dp -> 36.sp
            maxWidth < 600.dp -> 42.sp
            else -> 50.sp
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = String.format(java.util.Locale.US, "%.9f", years),
                fontSize = fontSize,
                fontWeight = FontWeight.Medium,
                fontFamily = FontFamily.Monospace,
                color = MaterialTheme.colorScheme.onBackground,
                textAlign = TextAlign.Center,
                maxLines = 1,
                softWrap = false
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "YEARS",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun BreakdownFace(
    breakdown: AgeBreakdown,
    modifier: Modifier = Modifier
) {
    BoxWithConstraints(
        modifier = modifier.fillMaxWidth(),
        contentAlignment = Alignment.Center
    ) {
        val isCompact = maxWidth < 360.dp
        val numberFontSize = if (isCompact) 20.sp else 24.sp
        val labelFontSize = if (isCompact) 9.sp else 10.sp
        val cardPaddingVertical = if (isCompact) 8.dp else 12.dp

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 440.dp)
                .padding(horizontal = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "AGE BREAKDOWN",
                style = MaterialTheme.typography.labelMedium.copy(
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 1.5.sp
                ),
                color = MaterialTheme.colorScheme.primary
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Row 1: Years, Months, Days
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                BreakdownCard(
                    value = "${breakdown.years}",
                    label = "YEARS",
                    numberFontSize = numberFontSize,
                    labelFontSize = labelFontSize,
                    cardPaddingVertical = cardPaddingVertical,
                    modifier = Modifier.weight(1f)
                )
                BreakdownCard(
                    value = "${breakdown.months}",
                    label = "MONTHS",
                    numberFontSize = numberFontSize,
                    labelFontSize = labelFontSize,
                    cardPaddingVertical = cardPaddingVertical,
                    modifier = Modifier.weight(1f)
                )
                BreakdownCard(
                    value = "${breakdown.days}",
                    label = "DAYS",
                    numberFontSize = numberFontSize,
                    labelFontSize = labelFontSize,
                    cardPaddingVertical = cardPaddingVertical,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Row 2: Hours, Minutes, Seconds
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                BreakdownCard(
                    value = String.format(Locale.US, "%02d", breakdown.hours),
                    label = "HOURS",
                    numberFontSize = numberFontSize,
                    labelFontSize = labelFontSize,
                    cardPaddingVertical = cardPaddingVertical,
                    modifier = Modifier.weight(1f)
                )
                BreakdownCard(
                    value = String.format(Locale.US, "%02d", breakdown.minutes),
                    label = "MINS",
                    numberFontSize = numberFontSize,
                    labelFontSize = labelFontSize,
                    cardPaddingVertical = cardPaddingVertical,
                    modifier = Modifier.weight(1f)
                )
                BreakdownCard(
                    value = String.format(Locale.US, "%02d", breakdown.seconds),
                    label = "SECS",
                    numberFontSize = numberFontSize,
                    labelFontSize = labelFontSize,
                    cardPaddingVertical = cardPaddingVertical,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Millisecond fraction badge
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
            ) {
                Text(
                    text = String.format(Locale.US, ".%03d s", (breakdown.fractionalSeconds * 1000).toInt()),
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Medium
                    ),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                )
            }
        }
    }
}

@Composable
private fun BreakdownCard(
    value: String,
    label: String,
    numberFontSize: androidx.compose.ui.unit.TextUnit,
    labelFontSize: androidx.compose.ui.unit.TextUnit,
    cardPaddingVertical: androidx.compose.ui.unit.Dp,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
        border = BorderStroke(
            width = 1.dp,
            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)
        )
    ) {
        Column(
            modifier = Modifier.padding(vertical = cardPaddingVertical, horizontal = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = value,
                fontSize = numberFontSize,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                softWrap = false
            )
            Spacer(modifier = Modifier.height(3.dp))
            Text(
                text = label,
                fontSize = labelFontSize,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                letterSpacing = 1.sp,
                maxLines = 1,
                softWrap = false
            )
        }
    }
}

@Composable
fun BigSecondsFace(
    elapsed: ElapsedAge,
    modifier: Modifier = Modifier
) {
    BoxWithConstraints(
        modifier = modifier.fillMaxWidth(),
        contentAlignment = Alignment.Center
    ) {
        val digitsCount = elapsed.totalSeconds.toString().length
        val fontSize = when {
            maxWidth < 320.dp || (maxWidth < 380.dp && digitsCount >= 10) -> 30.sp
            maxWidth < 360.dp -> 34.sp
            maxWidth < 420.dp -> 40.sp
            maxWidth < 600.dp -> 48.sp
            else -> 58.sp
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "${elapsed.totalSeconds}",
                fontSize = fontSize,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace,
                color = MaterialTheme.colorScheme.onBackground,
                textAlign = TextAlign.Center,
                maxLines = 1,
                softWrap = false
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = String.format(Locale.US, ".%03d s", (elapsed.fractionalSeconds * 1000).toInt()),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}


@Composable
fun CountdownFace(
    countdown: Countdown,
    modifier: Modifier = Modifier
) {
    val dateFormatter = remember { DateTimeFormatter.ofPattern("MMMM d, yyyy", Locale.US) }

    BoxWithConstraints(
        modifier = modifier.fillMaxWidth(),
        contentAlignment = Alignment.Center
    ) {
        val isCompact = maxWidth < 360.dp
        val valueFontSize = if (isCompact) 18.sp else 22.sp
        val unitFontSize = if (isCompact) 9.sp else 10.sp
        val cardPadV = if (isCompact) 10.dp else 12.dp

        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = if (countdown.turningAge > 0) "TURNING ${countdown.turningAge}" else "NEXT BIRTHDAY",
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 2.sp
                ),
                color = MaterialTheme.colorScheme.primary
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = "on ${countdown.nextBirthdayDate.format(dateFormatter)}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(18.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                CountdownUnitCard(
                    value = "${countdown.days}",
                    unit = "DAYS",
                    valueFontSize = valueFontSize,
                    unitFontSize = unitFontSize,
                    cardPadV = cardPadV,
                    modifier = Modifier.weight(1f)
                )
                CountdownUnitCard(
                    value = String.format(Locale.US, "%02d", countdown.hours),
                    unit = "HOURS",
                    valueFontSize = valueFontSize,
                    unitFontSize = unitFontSize,
                    cardPadV = cardPadV,
                    modifier = Modifier.weight(1f)
                )
                CountdownUnitCard(
                    value = String.format(Locale.US, "%02d", countdown.minutes),
                    unit = "MINS",
                    valueFontSize = valueFontSize,
                    unitFontSize = unitFontSize,
                    cardPadV = cardPadV,
                    modifier = Modifier.weight(1f)
                )
                CountdownUnitCard(
                    value = String.format(Locale.US, "%02d", countdown.seconds),
                    unit = "SECS",
                    valueFontSize = valueFontSize,
                    unitFontSize = unitFontSize,
                    cardPadV = cardPadV,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = String.format(Locale.US, ".%03d s", (countdown.fractionalSeconds * 1000).toInt()),
                style = MaterialTheme.typography.bodyMedium.copy(fontFamily = FontFamily.Monospace),
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
            )
        }
    }
}

@Composable
private fun CountdownUnitCard(
    value: String,
    unit: String,
    valueFontSize: androidx.compose.ui.unit.TextUnit,
    unitFontSize: androidx.compose.ui.unit.TextUnit,
    cardPadV: androidx.compose.ui.unit.Dp,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
    ) {
        Column(
            modifier = Modifier.padding(vertical = cardPadV, horizontal = 2.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = value,
                fontSize = valueFontSize,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                maxLines = 1,
                softWrap = false
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = unit,
                fontSize = unitFontSize,
                letterSpacing = 0.5.sp,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.primary,
                textAlign = TextAlign.Center,
                maxLines = 1,
                softWrap = false
            )
        }
    }
}
