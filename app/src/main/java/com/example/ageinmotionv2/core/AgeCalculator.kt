package com.example.ageinmotionv2.core

import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.ZonedDateTime
import java.time.temporal.ChronoUnit

object AgeCalculator {

    /**
     * Fractional age in years, continuously updating.
     * Example: 21.823746
     */
    fun calculateAgeInYears(
        birthDateTime: LocalDateTime,
        now: ZonedDateTime = ZonedDateTime.now()
    ): Double {

        val birth = birthDateTime.atZone(ZoneId.systemDefault())

        if (now.isBefore(birth)) {
            return 0.0
        }

        val completedYears = ChronoUnit.YEARS.between(birth, now)
        val lastBirthday = birth.plusYears(completedYears)
        val nextBirthday = birth.plusYears(completedYears + 1)

        val nanosSinceBirthday = ChronoUnit.NANOS.between(lastBirthday, now).toDouble()
        val totalNanosInYear = ChronoUnit.NANOS.between(lastBirthday, nextBirthday).toDouble()

        if (totalNanosInYear <= 0.0) {
            return completedYears.toDouble()
        }

        val fraction = nanosSinceBirthday / totalNanosInYear
        return completedYears + fraction
    }

    /**
     * Full breakdown of the elapsed time since birth, expressed as
     * progressively smaller units (calendar-aware for years/months/days,
     * fixed for hours/minutes/seconds).
     */
    fun calculateBreakdown(
        birthDateTime: LocalDateTime,
        now: ZonedDateTime = ZonedDateTime.now()
    ): AgeBreakdown {

        val birth = birthDateTime.atZone(ZoneId.systemDefault())

        if (now.isBefore(birth)) {
            return AgeBreakdown(0, 0, 0, 0, 0, 0, 0.0)
        }

        val years = ChronoUnit.YEARS.between(birth, now)
        val afterYears = birth.plusYears(years)

        val months = ChronoUnit.MONTHS.between(afterYears, now)
        val afterMonths = afterYears.plusMonths(months)

        val days = ChronoUnit.DAYS.between(afterMonths, now)
        val afterDays = afterMonths.plusDays(days)

        val hours = ChronoUnit.HOURS.between(afterDays, now)
        val afterHours = afterDays.plusHours(hours)

        val minutes = ChronoUnit.MINUTES.between(afterHours, now)
        val afterMinutes = afterHours.plusMinutes(minutes)

        val seconds = ChronoUnit.SECONDS.between(afterMinutes, now)
        val afterSeconds = afterMinutes.plusSeconds(seconds)

        val remainingNanos =
            ChronoUnit.NANOS.between(afterSeconds, now).toDouble()
        val fractionalSeconds = remainingNanos / 1_000_000_000.0

        return AgeBreakdown(
            years = years.toInt(),
            months = months.toInt(),
            days = days.toInt(),
            hours = hours.toInt(),
            minutes = minutes.toInt(),
            seconds = seconds.toInt(),
            fractionalSeconds = fractionalSeconds
        )
    }

    /**
     * Live elapsed clock: whole seconds since birth plus a fractional
     * remainder for sub-second precision (used by the ticking clock face).
     */
    fun calculateElapsed(
        birthDateTime: LocalDateTime,
        now: ZonedDateTime = ZonedDateTime.now()
    ): ElapsedAge {

        val birth = birthDateTime.atZone(ZoneId.systemDefault())

        if (now.isBefore(birth)) {
            return ElapsedAge(0, 0.0)
        }

        val totalNanos = ChronoUnit.NANOS.between(birth, now)
        val wholeSeconds = (totalNanos / 1_000_000_000L).toLong()
        val fractionalSeconds = (totalNanos % 1_000_000_000L) / 1_000_000_000.0

        return ElapsedAge(
            totalSeconds = wholeSeconds,
            fractionalSeconds = fractionalSeconds
        )
    }

    /**
     * Time remaining until the next birthday, based on the birth date/time.
     * Returns a breakdown-style countdown (days/hours/minutes/seconds) plus
     * the fractional second remainder for sub-second precision.
     */
    fun timeUntilNextBirthday(
        birthDateTime: LocalDateTime,
        now: ZonedDateTime = ZonedDateTime.now()
    ): Countdown {

        val birth = birthDateTime.atZone(ZoneId.systemDefault())
        if (now.isBefore(birth)) {
            return Countdown(0, 0, 0, 0, 0.0)
        }

        val birthDate = birthDateTime.toLocalDate()
        val yearNow = now.year

        val thisYearBirthdayDate = try {
            birthDate.withYear(yearNow)
        } catch (_: Exception) {
            birthDate.plusYears((yearNow - birthDate.year).toLong())
        }
        var nextBirthday = LocalDateTime.of(thisYearBirthdayDate, birthDateTime.toLocalTime())
            .atZone(ZoneId.systemDefault())

        if (!nextBirthday.isAfter(now)) {
            val nextYear = yearNow + 1
            val nextYearBirthdayDate = try {
                birthDate.withYear(nextYear)
            } catch (_: Exception) {
                birthDate.plusYears((nextYear - birthDate.year).toLong())
            }
            nextBirthday = LocalDateTime.of(nextYearBirthdayDate, birthDateTime.toLocalTime())
                .atZone(ZoneId.systemDefault())
        }

        val turningAge = if (nextBirthday.year > birthDate.year) {
            nextBirthday.year - birthDate.year
        } else {
            1
        }

        val totalNanos = ChronoUnit.NANOS.between(now, nextBirthday)
        if (totalNanos <= 0L) {
            return Countdown(0, 0, 0, 0, 0.0, turningAge, nextBirthday.toLocalDate())
        }

        val nanosPerDay = 24L * 60 * 60 * 1_000_000_000L
        val days = totalNanos / nanosPerDay
        var rem = totalNanos % nanosPerDay

        val nanosPerHour = 60L * 60 * 1_000_000_000L
        val hours = rem / nanosPerHour
        rem %= nanosPerHour

        val nanosPerMinute = 60L * 1_000_000_000L
        val minutes = rem / nanosPerMinute
        rem %= nanosPerMinute

        val seconds = rem / 1_000_000_000L
        val fractionalSeconds = (rem % 1_000_000_000L) / 1_000_000_000.0

        return Countdown(
            days = days.toInt(),
            hours = hours.toInt(),
            minutes = minutes.toInt(),
            seconds = seconds.toInt(),
            fractionalSeconds = fractionalSeconds,
            turningAge = turningAge,
            nextBirthdayDate = nextBirthday.toLocalDate()
        )
    }
}

data class AgeBreakdown(
    val years: Int,
    val months: Int,
    val days: Int,
    val hours: Int,
    val minutes: Int,
    val seconds: Int,
    val fractionalSeconds: Double
)

data class ElapsedAge(
    val totalSeconds: Long,
    val fractionalSeconds: Double
)

data class Countdown(
    val days: Int,
    val hours: Int,
    val minutes: Int,
    val seconds: Int,
    val fractionalSeconds: Double,
    val turningAge: Int = 0,
    val nextBirthdayDate: LocalDate = LocalDate.now()
)
