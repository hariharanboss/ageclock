package com.example.ageinmotionv2.core

import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.ZonedDateTime
import java.time.temporal.ChronoUnit
import kotlin.math.PI
import kotlin.math.cos

/**
 * Calculations for biological vitality and cosmic metrics.
 */
object CosmicCalculator {

    // Speeds in km/s
    private const val EARTH_ORBITAL_SPEED_KMS = 29.78
    private const val SOLAR_SYSTEM_GALACTIC_SPEED_KMS = 230.0
    private const val EARTH_ROTATION_SPEED_KMS = 0.4651 // Equator ~1674 km/h

    // Biological averages
    private const val AVG_HEART_RATE_BPM = 80.0
    private const val AVG_RESPIRATION_RATE_BPM = 16.0
    private const val AVG_BLINKS_PER_MINUTE = 17.5
    private const val SLEEP_RATIO = 1.0 / 3.0 // 8 hours per 24 hours

    // Planetary orbital periods in Earth years
    val PLANETS = listOf(
        PlanetInfo("Mercury", "☿", 0.2408467, "88 Earth days", "Closest to the Sun, scorching and fast"),
        PlanetInfo("Venus", "♀", 0.61519726, "225 Earth days", "Hottest planet, thick glowing atmosphere"),
        PlanetInfo("Earth", "♁", 1.0, "365.25 days", "Your home world in the Goldilocks zone"),
        PlanetInfo("Mars", "♂", 1.8808476, "687 Earth days", "The Red Planet, next frontier"),
        PlanetInfo("Jupiter", "♃", 11.862615, "11.9 Earth years", "King of planets, giant gas sphere"),
        PlanetInfo("Saturn", "♄", 29.447498, "29.5 Earth years", "The jewel of the solar system with iconic rings"),
        PlanetInfo("Uranus", "⛢", 84.016846, "84 Earth years", "The tilted icy giant"),
        PlanetInfo("Neptune", "♆", 164.79132, "165 Earth years", "Deep azure winds and distant voyager")
    )

    /**
     * Compute real-time cosmic and biological data.
     */
    fun calculateCosmicStats(
        birthDateTime: LocalDateTime,
        now: ZonedDateTime = ZonedDateTime.now()
    ): CosmicStats {
        val birth = birthDateTime.atZone(ZoneId.systemDefault())
        if (now.isBefore(birth)) {
            return CosmicStats.EMPTY
        }

        val totalNanos = ChronoUnit.NANOS.between(birth, now)
        val elapsedSeconds = totalNanos / 1_000_000_000.0
        val earthYears = AgeCalculator.calculateAgeInYears(birthDateTime, now)

        val heartbeats = (elapsedSeconds * (AVG_HEART_RATE_BPM / 60.0)).toLong()
        val breaths = (elapsedSeconds * (AVG_RESPIRATION_RATE_BPM / 60.0)).toLong()
        val blinks = (elapsedSeconds * (AVG_BLINKS_PER_MINUTE / 60.0)).toLong()

        val sleepHours = (elapsedSeconds / 3600.0) * SLEEP_RATIO
        val sleepYears = sleepHours / (24.0 * 365.25)

        val sunOrbitKm = elapsedSeconds * EARTH_ORBITAL_SPEED_KMS
        val galacticDistanceKm = elapsedSeconds * SOLAR_SYSTEM_GALACTIC_SPEED_KMS
        val earthRotationKm = elapsedSeconds * EARTH_ROTATION_SPEED_KMS

        val planetaryAges = PLANETS.map { planet ->
            PlanetAge(
                planet = planet,
                age = earthYears / planet.orbitalPeriodYears
            )
        }

        val moonPhase = calculateMoonPhase(birthDateTime.toLocalDate())

        return CosmicStats(
            elapsedSeconds = elapsedSeconds,
            earthYears = earthYears,
            heartbeats = heartbeats,
            breaths = breaths,
            blinks = blinks,
            sleepHours = sleepHours,
            sleepYears = sleepYears,
            sunOrbitKm = sunOrbitKm,
            galacticDistanceKm = galacticDistanceKm,
            earthRotationKm = earthRotationKm,
            planetaryAges = planetaryAges,
            birthMoonPhase = moonPhase
        )
    }

    /**
     * Calculates the Moon Phase and Illumination for a given calendar date.
     * Uses the astronomical synodic lunar cycle of 29.53058867 days
     * anchored at known Reference New Moon (Jan 6, 2000, 18:14 UTC).
     */
    fun calculateMoonPhase(date: LocalDate): MoonPhaseInfo {
        // Julian Day Number approximation
        val year = date.year
        val month = date.monthValue
        val day = date.dayOfMonth

        val a = (14 - month) / 12
        val y = year + 4800 - a
        val m = month + 12 * a - 3

        val jdn = day + (153 * m + 2) / 5 + 365 * y + y / 4 - y / 100 + y / 400 - 32045

        // Days since reference new moon (Jan 6 2000 = JDN 2451549.5)
        val daysSinceNewMoon = (jdn - 2451549.5)
        val synodicMonth = 29.53058867
        val phaseNormalized = ((daysSinceNewMoon % synodicMonth) + synodicMonth) % synodicMonth

        // Illumination percentage from phase angle (0.0 to 1.0)
        val phaseAngle = (phaseNormalized / synodicMonth) * 2 * PI
        val illuminationFraction = (1.0 - cos(phaseAngle)) / 2.0
        val illuminationPercent = (illuminationFraction * 100).toInt().coerceIn(0, 100)

        val (phaseName, emoji, description) = when (phaseNormalized) {
            in 0.0..1.84 -> Triple(
                "New Moon",
                "🌑",
                "A clean slate and quiet beginnings under the dark sky."
            )
            in 1.84..5.53 -> Triple(
                "Waxing Crescent",
                "🌒",
                "A delicate sliver of light growing in optimism and intention."
            )
            in 5.53..9.22 -> Triple(
                "First Quarter",
                "🌓",
                "Half in shadow, half in radiance — poise, balance, and momentum."
            )
            in 9.22..12.92 -> Triple(
                "Waxing Gibbous",
                "🌔",
                "Almost full, radiating power, growth, and anticipation."
            )
            in 12.92..16.61 -> Triple(
                "Full Moon",
                "🌕",
                "Maximum brilliance and illumination at peak cosmic radiance."
            )
            in 16.61..20.30 -> Triple(
                "Waning Gibbous",
                "🌖",
                "Harvesting wisdom, sharing gifts, and gentle gratitude."
            )
            in 20.30..23.99 -> Triple(
                "Third Quarter",
                "🌗",
                "Reflection, letting go, and steady inner clarity."
            )
            in 23.99..27.68 -> Triple(
                "Waning Crescent",
                "🌘",
                "A quiet twilight sliver preparing for rebirth and peace."
            )
            else -> Triple(
                "New Moon",
                "🌑",
                "A clean slate and quiet beginnings under the dark sky."
            )
        }

        return MoonPhaseInfo(
            phaseName = phaseName,
            emoji = emoji,
            illuminationPercent = illuminationPercent,
            daysIntoCycle = phaseNormalized,
            description = description
        )
    }
}

data class PlanetInfo(
    val name: String,
    val symbol: String,
    val orbitalPeriodYears: Double,
    val orbitalPeriodDescription: String,
    val tagLine: String
)

data class PlanetAge(
    val planet: PlanetInfo,
    val age: Double
)

data class MoonPhaseInfo(
    val phaseName: String,
    val emoji: String,
    val illuminationPercent: Int,
    val daysIntoCycle: Double,
    val description: String
)

data class CosmicStats(
    val elapsedSeconds: Double,
    val earthYears: Double,
    val heartbeats: Long,
    val breaths: Long,
    val blinks: Long,
    val sleepHours: Double,
    val sleepYears: Double,
    val sunOrbitKm: Double,
    val galacticDistanceKm: Double,
    val earthRotationKm: Double,
    val planetaryAges: List<PlanetAge>,
    val birthMoonPhase: MoonPhaseInfo
) {
    companion object {
        val EMPTY = CosmicStats(
            elapsedSeconds = 0.0,
            earthYears = 0.0,
            heartbeats = 0L,
            breaths = 0L,
            blinks = 0L,
            sleepHours = 0.0,
            sleepYears = 0.0,
            sunOrbitKm = 0.0,
            galacticDistanceKm = 0.0,
            earthRotationKm = 0.0,
            planetaryAges = emptyList(),
            birthMoonPhase = MoonPhaseInfo("Unknown", "🌙", 0, 0.0, "")
        )
    }
}
