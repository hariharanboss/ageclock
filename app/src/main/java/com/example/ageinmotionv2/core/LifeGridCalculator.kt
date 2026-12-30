package com.example.ageinmotionv2.core

import androidx.compose.ui.graphics.Color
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
        LifeEra("Childhood & Wonder", 0..12, Color(0xFF06D6A0), "Formative years, play, learning the world"),
        LifeEra("Youth & Discovery", 13..19, Color(0xFF118AB2), "Adolescence, identity, self-discovery"),
        LifeEra("Early Adulthood", 20..29, Color(0xFF7209B7), "Independence, ambition, career beginnings"),
        LifeEra("Prime & Building", 30..49, Color(0xFFF72585), "Deepening relationships, building legacy"),
        LifeEra("Mastery & Harvest", 50..69, Color(0xFFFF9F1C), "Maturity, wisdom, mentoring others"),
        LifeEra("Legacy & Reflection", 70..100, Color(0xFFE63946), "Gratitude, reflection, enduring impact")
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

    /**
     * Compute approximate calendar date range for a specific week in an age year.
     */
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
