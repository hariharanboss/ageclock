package com.example.ageinmotionv2.core

import androidx.compose.ui.graphics.Color
import com.example.ageinmotionv2.ui.theme.DualColor
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.ZonedDateTime
import java.time.temporal.ChronoUnit
import kotlin.math.PI
import kotlin.math.cos

/**
 * Calculations for biological vitality, planetary ages, lunar cycle, and cosmic travel metrics.
 */
object CosmicCalculator {

    // Astrophysical velocities in km/s (NASA planetary & galactic fact sheets)
    private const val EARTH_ORBITAL_SPEED_KMS = 29.78
    private const val SOLAR_SYSTEM_GALACTIC_SPEED_KMS = 230.0
    private const val EARTH_ROTATION_SPEED_KMS = 0.4651 // Equatorial surface ~1,674 km/h
    const val AU_IN_KM = 149_597_870.7
    const val LIGHT_HOUR_KM = 1_079_252_848.8

    // Biological physiological averages
    private const val AVG_HEART_RATE_BPM = 80.0
    private const val AVG_RESPIRATION_RATE_BPM = 16.0
    private const val AVG_BLINKS_PER_MINUTE = 17.5
    private const val SLEEP_RATIO = 1.0 / 3.0 // ~8 hours per 24 hours

    val PLANETS = listOf(
        PlanetInfo("Mercury", "☿", 0.2408467, "88d orbit", "Shortest solar year", DualColor(Color(0xFFA1A1AA), Color(0xFF52525B)), false),
        PlanetInfo("Venus", "♀", 0.61519726, "225d orbit", "Thick cloud canopy", DualColor(Color(0xFFFDE68A), Color(0xFFB45309)), false),
        PlanetInfo("Earth", "♁", 1.0, "365.25d", "Solar baseline", DualColor(Color(0xFF38BDF8), Color(0xFF0284C7)), false),
        PlanetInfo("Mars", "♂", 1.8808476, "687d orbit", "Red iron oxide crust", DualColor(Color(0xFFFB7185), Color(0xFFBE123C)), false),
        PlanetInfo("Jupiter", "♃", 11.862615, "11.9y orbit", "Largest gas giant", DualColor(Color(0xFFFBBF24), Color(0xFFD97706)), false),
        PlanetInfo("Saturn", "♄", 29.447498, "29.5y orbit", "Ringed gas giant", DualColor(Color(0xFFFCD34D), Color(0xFFB45309)), true),
        PlanetInfo("Uranus", "⛢", 84.016846, "84y orbit", "98-degree axial tilt", DualColor(Color(0xFF67E8F9), Color(0xFF0E7490)), false),
        PlanetInfo("Neptune", "♆", 164.79132, "165y orbit", "Outermost major planet", DualColor(Color(0xFF818CF8), Color(0xFF4338CA)), false)
    )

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
     * Astronomical synodic lunar cycle (29.53058867 days) anchored at New Moon Jan 6, 2000 18:14 UTC.
     */
    fun calculateMoonPhase(date: LocalDate): MoonPhaseInfo {
        val year = date.year
        val month = date.monthValue
        val day = date.dayOfMonth

        val a = (14 - month) / 12
        val y = year + 4800 - a
        val m = month + 12 * a - 3

        val jdn = day + (153 * m + 2) / 5 + 365 * y + y / 4 - y / 100 + y / 400 - 32045

        val daysSinceNewMoon = (jdn - 2451549.5)
        val synodicMonth = 29.53058867
        val phaseNormalized = ((daysSinceNewMoon % synodicMonth) + synodicMonth) % synodicMonth

        val phaseAngle = (phaseNormalized / synodicMonth) * 2 * PI
        val illuminationFraction = (1.0 - cos(phaseAngle)) / 2.0
        val illuminationPercent = (illuminationFraction * 100).toInt().coerceIn(0, 100)

        val (phaseName, emoji, description) = when (phaseNormalized) {
            in 0.0..1.84 -> Triple(
                "New Moon",
                "🌑",
                "Aligned between Earth and the Sun; the Earth-facing side sat in shadow."
            )
            in 1.84..5.53 -> Triple(
                "Waxing Crescent",
                "🌒",
                "A narrow sunlit crescent on the right limb, brightening each evening."
            )
            in 5.53..9.22 -> Triple(
                "First Quarter",
                "🌓",
                "Right half illuminated, reaching quadrature at 90° east of the Sun."
            )
            in 9.22..12.92 -> Triple(
                "Waxing Gibbous",
                "🌔",
                "Over half lit on the right side, approaching full opposition."
            )
            in 12.92..16.61 -> Triple(
                "Full Moon",
                "🌕",
                "Directly opposite the Sun with the lunar disc fully illuminated."
            )
            in 16.61..20.30 -> Triple(
                "Waning Gibbous",
                "🌖",
                "Left side mostly lit as the Moon recedes from full opposition."
            )
            in 20.30..23.99 -> Triple(
                "Third Quarter",
                "🌗",
                "Left half illuminated at 90° west of the Sun before morning."
            )
            in 23.99..27.68 -> Triple(
                "Waning Crescent",
                "🌘",
                "A thin crescent lit on the left limb ahead of the next new moon."
            )
            else -> Triple(
                "New Moon",
                "🌑",
                "Aligned between Earth and the Sun; the Earth-facing side sat in shadow."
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
    val tagLine: String,
    val palette: DualColor,
    val hasRing: Boolean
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
