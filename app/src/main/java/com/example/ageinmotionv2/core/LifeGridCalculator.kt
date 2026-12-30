package com.example.ageinmotionv2.core

import androidx.compose.ui.graphics.Color
import com.example.ageinmotionv2.ui.theme.DualColor
import java.time.LocalDate
import java.time.temporal.ChronoUnit
import kotlin.math.max

/**
 * Calculations and data models for the 90-Year "Life in Weeks" Matrix.
 */
object LifeGridCalculator {

    const val WEEKS_PER_YEAR = 52
    val DEFAULT_TARGET_YEARS = 90

    val ERAS = listOf(
        LifeEra(
            name = "Childhood",
            ageRange = 0..12,
            color = Color(0xFF34D399),
            palette = DualColor(dark = Color(0xFF34D399), light = Color(0xFF059669)),
            description = "Formative years, play, learning the world"
        ),
        LifeEra(
            name = "Adolescence",
            ageRange = 13..19,
            color = Color(0xFF38BDF8),
            palette = DualColor(dark = Color(0xFF38BDF8), light = Color(0xFF0284C7)),
            description = "Teen years, identity, and self-discovery"
        ),
        LifeEra(
            name = "Early Adulthood",
            ageRange = 20..29,
            color = Color(0xFF818CF8),
            palette = DualColor(dark = Color(0xFF818CF8), light = Color(0xFF4F46E5)),
            description = "Independence, early career, new foundations"
        ),
        LifeEra(
            name = "Prime Years",
            ageRange = 30..49,
            color = Color(0xFFFB7185),
            palette = DualColor(dark = Color(0xFFFB7185), light = Color(0xFFE11D48)),
            description = "Deepening commitments, family, and craft"
        ),
        LifeEra(
            name = "Mastery",
            ageRange = 50..69,
            color = Color(0xFFFBBF24),
            palette = DualColor(dark = Color(0xFFFBBF24), light = Color(0xFFD97706)),
            description = "Perspective, mentorship, and peak craft"
        ),
        LifeEra(
            name = "Legacy",
            ageRange = 70..100,
            color = Color(0xFF2DD4BF),
            palette = DualColor(dark = Color(0xFF2DD4BF), light = Color(0xFF0D9488)),
            description = "Stewardship, reflection, and passing wisdom on"
        )
    )

    fun getEraForAge(age: Int): LifeEra {
        return ERAS.find { age in it.ageRange } ?: ERAS.last()
    }

    fun calculateLifeGrid(
        birthDate: LocalDate,
        targetYears: Int = DEFAULT_TARGET_YEARS,
        today: LocalDate = LocalDate.now()
    ): LifeGridSummary {
        val totalWeeks = targetYears * WEEKS_PER_YEAR
        val currentAgeYears = ChronoUnit.YEARS.between(birthDate, today).toInt()
        val birthdayThisYear = birthDate.plusYears(currentAgeYears.toLong())
        val currentWeekInYear = ChronoUnit.WEEKS.between(birthdayThisYear, today).toInt().coerceIn(0, 51)
        val weeksLived = (currentAgeYears * WEEKS_PER_YEAR + currentWeekInYear).coerceAtMost(totalWeeks)
        val weeksRemaining = max(0, totalWeeks - weeksLived)
        val percentageLived = if (totalWeeks > 0) (weeksLived.toDouble() / totalWeeks * 100.0) else 0.0

        val currentEra = getEraForAge(currentAgeYears)

        return LifeGridSummary(
            birthDate = birthDate,
            targetYears = targetYears,
            totalWeeks = totalWeeks,
            weeksLived = weeksLived,
            weeksRemaining = weeksRemaining,
            percentageLived = percentageLived,
            currentAgeYears = currentAgeYears,
            currentWeekInYear = currentWeekInYear,
            currentEra = currentEra
        )
    }

    fun getWeekDateRange(birthDate: LocalDate, age: Int, weekIndex: Int): Pair<LocalDate, LocalDate> {
        val birthdayForAge = birthDate.plusYears(age.toLong())
        val weekStart = birthdayForAge.plusDays(weekIndex * 7L)
        val weekEnd = weekStart.plusDays(6L)
        return Pair(weekStart, weekEnd)
    }
}

data class LifeEra(
    val name: String,
    val ageRange: IntRange,
    val color: Color,
    val palette: DualColor,
    val description: String
)

data class LifeGridSummary(
    val birthDate: LocalDate,
    val targetYears: Int,
    val totalWeeks: Int,
    val weeksLived: Int,
    val weeksRemaining: Int,
    val percentageLived: Double,
    val currentAgeYears: Int,
    val currentWeekInYear: Int,
    val currentEra: LifeEra
)

enum class WeekStatus {
    PASSED,
    CURRENT,
    FUTURE
}
