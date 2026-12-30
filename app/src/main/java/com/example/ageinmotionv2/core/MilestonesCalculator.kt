package com.example.ageinmotionv2.core

import androidx.compose.ui.graphics.Color
import java.time.Duration
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.temporal.ChronoUnit
import kotlin.math.max

enum class MilestoneCategory(val displayName: String, val emoji: String) {
    ALL("All", "✨"),
    TIME_GIANTS("Time Giants", "⏱️"),
    COSMIC_LUNAR("Cosmic & Lunar", "🌕"),
    BIOLOGICAL("Biological", "❤️"),
    ANNIVERSARY("Milestone Years", "🎂")
}

enum class MilestoneRarity(val label: String, val color: Color) {
    COMMON("Common", Color(0xFF64748B)),
    RARE("Rare", Color(0xFF06D6A0)),
    EPIC("Epic", Color(0xFF7209B7)),
    LEGENDARY("Legendary", Color(0xFFFF9F1C)),
    MYTHIC("Mythic", Color(0xFFF72585))
}

data class LifeMilestone(
    val id: String,
    val title: String,
    val subtitle: String,
    val formattedValue: String,
    val category: MilestoneCategory,
    val rarity: MilestoneRarity,
    val targetDateTime: LocalDateTime,
    val isUnlocked: Boolean,
    val progress: Float, // 0.0f to 1.0f
    val daysRemaining: Long, // negative if passed, positive if upcoming
    val philosophyQuote: String,
    val badgeEmoji: String,
    val accentColor: Color
)

data class MilestonesSummary(
    val unlockedCount: Int,
    val totalCount: Int,
    val completionPercentage: Double,
    val nextImminent: LifeMilestone?,
    val allMilestones: List<LifeMilestone>
)

object MilestonesCalculator {

    private const val SYNODIC_MONTH_DAYS = 29.530588853
    private const val EARTH_ORBIT_KM_PER_SEC = 29.78
    private const val MILKY_WAY_KM_PER_SEC = 230.0
    private const val BREATHS_PER_MINUTE = 16.0
    private const val HEARTBEATS_PER_MINUTE = 80.0

    fun calculateMilestones(
        birthDateTime: LocalDateTime,
        now: LocalDateTime = LocalDateTime.now()
    ): MilestonesSummary {
        val birthDate = birthDateTime.toLocalDate()
        val nowDate = now.toLocalDate()
        val totalDaysAlive = ChronoUnit.DAYS.between(birthDateTime, now).toDouble()
        val totalSecondsAlive = Duration.between(birthDateTime, now).seconds.toDouble().coerceAtLeast(0.0)

        val milestones = mutableListOf<LifeMilestone>()

        fun addDayMilestone(
            id: String,
            days: Long,
            title: String,
            subtitle: String,
            rarity: MilestoneRarity,
            quote: String,
            badge: String,
            color: Color
        ) {
            val targetDateTime = birthDateTime.plusDays(days)
            val isUnlocked = now >= targetDateTime
            val progress = (totalDaysAlive / days.toDouble()).coerceIn(0.0, 1.0).toFloat()
            val daysRem = ChronoUnit.DAYS.between(nowDate, targetDateTime.toLocalDate())

            milestones.add(
                LifeMilestone(
                    id = id,
                    title = title,
                    subtitle = subtitle,
                    formattedValue = String.format("%,d Days", days),
                    category = MilestoneCategory.TIME_GIANTS,
                    rarity = rarity,
                    targetDateTime = targetDateTime,
                    isUnlocked = isUnlocked,
                    progress = progress,
                    daysRemaining = daysRem,
                    philosophyQuote = quote,
                    badgeEmoji = badge,
                    accentColor = color
                )
            )
        }

        fun addHourMilestone(
            id: String,
            hours: Long,
            title: String,
            subtitle: String,
            rarity: MilestoneRarity,
            quote: String,
            badge: String,
            color: Color
        ) {
            val targetDateTime = birthDateTime.plusHours(hours)
            val isUnlocked = now >= targetDateTime
            val totalHoursAlive = totalSecondsAlive / 3600.0
            val progress = (totalHoursAlive / hours.toDouble()).coerceIn(0.0, 1.0).toFloat()
            val daysRem = ChronoUnit.DAYS.between(nowDate, targetDateTime.toLocalDate())

            milestones.add(
                LifeMilestone(
                    id = id,
                    title = title,
                    subtitle = subtitle,
                    formattedValue = String.format("%,d Hours", hours),
                    category = MilestoneCategory.TIME_GIANTS,
                    rarity = rarity,
                    targetDateTime = targetDateTime,
                    isUnlocked = isUnlocked,
                    progress = progress,
                    daysRemaining = daysRem,
                    philosophyQuote = quote,
                    badgeEmoji = badge,
                    accentColor = color
                )
            )
        }

        fun addSecondMilestone(
            id: String,
            seconds: Long,
            title: String,
            subtitle: String,
            rarity: MilestoneRarity,
            quote: String,
            badge: String,
            color: Color
        ) {
            val targetDateTime = birthDateTime.plusSeconds(seconds)
            val isUnlocked = now >= targetDateTime
            val progress = (totalSecondsAlive / seconds.toDouble()).coerceIn(0.0, 1.0).toFloat()
            val daysRem = ChronoUnit.DAYS.between(nowDate, targetDateTime.toLocalDate())

            milestones.add(
                LifeMilestone(
                    id = id,
                    title = title,
                    subtitle = subtitle,
                    formattedValue = String.format("%,d Seconds", seconds),
                    category = MilestoneCategory.TIME_GIANTS,
                    rarity = rarity,
                    targetDateTime = targetDateTime,
                    isUnlocked = isUnlocked,
                    progress = progress,
                    daysRemaining = daysRem,
                    philosophyQuote = quote,
                    badgeEmoji = badge,
                    accentColor = color
                )
            )
        }

        fun addBiologicalMilestone(
            id: String,
            targetCount: Long,
            ratePerMinute: Double,
            title: String,
            subtitle: String,
            formattedValue: String,
            rarity: MilestoneRarity,
            quote: String,
            badge: String,
            color: Color
        ) {
            val requiredMinutes = (targetCount / ratePerMinute).toLong()
            val targetDateTime = birthDateTime.plusMinutes(requiredMinutes)
            val isUnlocked = now >= targetDateTime
            val currentCount = (totalSecondsAlive / 60.0) * ratePerMinute
            val progress = (currentCount / targetCount.toDouble()).coerceIn(0.0, 1.0).toFloat()
            val daysRem = ChronoUnit.DAYS.between(nowDate, targetDateTime.toLocalDate())

            milestones.add(
                LifeMilestone(
                    id = id,
                    title = title,
                    subtitle = subtitle,
                    formattedValue = formattedValue,
                    category = MilestoneCategory.BIOLOGICAL,
                    rarity = rarity,
                    targetDateTime = targetDateTime,
                    isUnlocked = isUnlocked,
                    progress = progress,
                    daysRemaining = daysRem,
                    philosophyQuote = quote,
                    badgeEmoji = badge,
                    accentColor = color
                )
            )
        }

        fun addSleepMilestone(
            id: String,
            sleepHours: Long,
            title: String,
            subtitle: String,
            rarity: MilestoneRarity,
            quote: String,
            badge: String,
            color: Color
        ) {
            // Assume 8 hours of sleep per 24 hours (1/3 of life)
            val totalLivingHoursRequired = sleepHours * 3L
            val targetDateTime = birthDateTime.plusHours(totalLivingHoursRequired)
            val isUnlocked = now >= targetDateTime
            val currentSleepHours = (totalSecondsAlive / 3600.0) / 3.0
            val progress = (currentSleepHours / sleepHours.toDouble()).coerceIn(0.0, 1.0).toFloat()
            val daysRem = ChronoUnit.DAYS.between(nowDate, targetDateTime.toLocalDate())

            milestones.add(
                LifeMilestone(
                    id = id,
                    title = title,
                    subtitle = subtitle,
                    formattedValue = String.format("%,d Hours of Sleep", sleepHours),
                    category = MilestoneCategory.BIOLOGICAL,
                    rarity = rarity,
                    targetDateTime = targetDateTime,
                    isUnlocked = isUnlocked,
                    progress = progress,
                    daysRemaining = daysRem,
                    philosophyQuote = quote,
                    badgeEmoji = badge,
                    accentColor = color
                )
            )
        }

        fun addMoonMilestone(
            id: String,
            moonCount: Int,
            rarity: MilestoneRarity,
            quote: String,
            color: Color
        ) {
            val daysRequired = (moonCount * SYNODIC_MONTH_DAYS).toLong()
            val targetDateTime = birthDateTime.plusDays(daysRequired)
            val isUnlocked = now >= targetDateTime
            val progress = (totalDaysAlive / daysRequired.toDouble()).coerceIn(0.0, 1.0).toFloat()
            val daysRem = ChronoUnit.DAYS.between(nowDate, targetDateTime.toLocalDate())

            milestones.add(
                LifeMilestone(
                    id = id,
                    title = "$moonCount Full Moons Witnessed",
                    subtitle = "Lived through $moonCount complete lunar cycles since birth",
                    formattedValue = "$moonCount Full Moons",
                    category = MilestoneCategory.COSMIC_LUNAR,
                    rarity = rarity,
                    targetDateTime = targetDateTime,
                    isUnlocked = isUnlocked,
                    progress = progress,
                    daysRemaining = daysRem,
                    philosophyQuote = quote,
                    badgeEmoji = "🌕",
                    accentColor = color
                )
            )
        }

        fun addCosmicDistanceMilestone(
            id: String,
            kmBillions: Long,
            speedKmS: Double,
            title: String,
            subtitle: String,
            rarity: MilestoneRarity,
            quote: String,
            badge: String,
            color: Color
        ) {
            val totalKm = kmBillions * 1_000_000_000.0
            val requiredSeconds = (totalKm / speedKmS).toLong()
            val targetDateTime = birthDateTime.plusSeconds(requiredSeconds)
            val isUnlocked = now >= targetDateTime
            val currentKm = totalSecondsAlive * speedKmS
            val progress = (currentKm / totalKm).coerceIn(0.0, 1.0).toFloat()
            val daysRem = ChronoUnit.DAYS.between(nowDate, targetDateTime.toLocalDate())

            milestones.add(
                LifeMilestone(
                    id = id,
                    title = title,
                    subtitle = subtitle,
                    formattedValue = "$kmBillions Billion km",
                    category = MilestoneCategory.COSMIC_LUNAR,
                    rarity = rarity,
                    targetDateTime = targetDateTime,
                    isUnlocked = isUnlocked,
                    progress = progress,
                    daysRemaining = daysRem,
                    philosophyQuote = quote,
                    badgeEmoji = badge,
                    accentColor = color
                )
            )
        }

        fun addAnniversaryMilestone(
            id: String,
            years: Int,
            title: String,
            subtitle: String,
            rarity: MilestoneRarity,
            quote: String,
            badge: String,
            color: Color
        ) {
            val targetDateTime = birthDateTime.plusYears(years.toLong())
            val isUnlocked = now >= targetDateTime
            val totalYears = ChronoUnit.DAYS.between(birthDate, nowDate).toDouble() / 365.2425
            val progress = (totalYears / years.toDouble()).coerceIn(0.0, 1.0).toFloat()
            val daysRem = ChronoUnit.DAYS.between(nowDate, targetDateTime.toLocalDate())

            milestones.add(
                LifeMilestone(
                    id = id,
                    title = title,
                    subtitle = subtitle,
                    formattedValue = "$years Solar Orbits",
                    category = MilestoneCategory.ANNIVERSARY,
                    rarity = rarity,
                    targetDateTime = targetDateTime,
                    isUnlocked = isUnlocked,
                    progress = progress,
                    daysRemaining = daysRem,
                    philosophyQuote = quote,
                    badgeEmoji = badge,
                    accentColor = color
                )
            )
        }

        // ═══════════════════════════════════════════════════════════
        // 1. TIME GIANTS (DECIMAL DAYS, HOURS, SECONDS)
        // ═══════════════════════════════════════════════════════════
        addDayMilestone(
            "days_1000", 1000L, "1,000 Days on Earth",
            "Your first thousand sunrises (~2.7 years)", MilestoneRarity.COMMON,
            "Childhood wonder begins to take conscious shape.", "🌱", Color(0xFF06D6A0)
        )
        addDayMilestone(
            "days_5000", 5000L, "5,000 Days on Earth",
            "Five thousand rotations of the globe (~13.7 years)", MilestoneRarity.RARE,
            "The threshold from childhood into youth and self-discovery.", "🌟", Color(0xFF118AB2)
        )
        addDayMilestone(
            "days_7777", 7777L, "7,777 Days on Earth",
            "The mystical lucky number of life (~21.3 years)", MilestoneRarity.EPIC,
            "Entering early adulthood with infinite horizons ahead.", "🍀", Color(0xFF7209B7)
        )
        addDayMilestone(
            "days_10000", 10000L, "10,000 Days on Earth",
            "A monumental 10,000-day milestone (~27.4 years)", MilestoneRarity.LEGENDARY,
            "A ten-thousand-day odyssey of thoughts, relationships, and growth.", "👑", Color(0xFFFF9F1C)
        )
        addDayMilestone(
            "days_15000", 15000L, "15,000 Days on Earth",
            "Fifteen thousand mornings awakened (~41.1 years)", MilestoneRarity.EPIC,
            "Deep in your prime, shaping your life's greatest architecture.", "⚡", Color(0xFFF72585)
        )
        addDayMilestone(
            "days_20000", 20000L, "20,000 Days on Earth",
            "Twenty thousand solar passages (~54.8 years)", MilestoneRarity.LEGENDARY,
            "Mastery, seasoned perspective, and a wealth of life lessons.", "🏆", Color(0xFFFF9F1C)
        )
        addDayMilestone(
            "days_25000", 25000L, "25,000 Days on Earth",
            "A quarter-century of thousand-day cycles (~68.5 years)", MilestoneRarity.MYTHIC,
            "A lifetime of memories etched into the fabric of time.", "💎", Color(0xFFE63946)
        )
        addDayMilestone(
            "days_30000", 30000L, "30,000 Days on Earth",
            "Thirty thousand days of breathing this atmosphere (~82.1 years)", MilestoneRarity.MYTHIC,
            "The crowning summit of enduring wisdom and human journey.", "🌌", Color(0xFF4CC9F0)
        )

        // Hours Alive
        addHourMilestone(
            "hours_100k", 100000L, "100,000 Hours of Existence",
            "One hundred thousand consecutive hours (~11.4 years)", MilestoneRarity.COMMON,
            "Ten times the famous '10,000-hour mastery' rule just living.", "⏳", Color(0xFF06D6A0)
        )
        addHourMilestone(
            "hours_200k", 200000L, "200,000 Hours of Existence",
            "Two hundred thousand hours conscious (~22.8 years)", MilestoneRarity.RARE,
            "Two full decades of experience in the physical universe.", "⌛", Color(0xFF118AB2)
        )
        addHourMilestone(
            "hours_500k", 500000L, "Half-Million Hours Alive",
            "500,000 hours of continuous existence (~57.1 years)", MilestoneRarity.LEGENDARY,
            "Half a million moments ticking forward into history.", "🏛️", Color(0xFFFF9F1C)
        )

        // Seconds Alive
        addSecondMilestone(
            "seconds_100m", 100_000_000L, "100 Million Seconds",
            "Your first hundred million heart ticks (~3.17 years)", MilestoneRarity.COMMON,
            "The dawn of memory and personal awareness.", "⏱️", Color(0xFF06D6A0)
        )
        addSecondMilestone(
            "seconds_500m", 500_000_000L, "Half-Billion Seconds",
            "500 Million seconds of heartbeat & thought (~15.85 years)", MilestoneRarity.RARE,
            "Half a billion moments experienced on planet Earth.", "⚡", Color(0xFF7209B7)
        )
        addSecondMilestone(
            "seconds_1b", 1_000_000_000L, "ONE BILLION SECONDS",
            "The legendary ten-figure milestone (~31.7 years)", MilestoneRarity.LEGENDARY,
            "Only a select fraction of moments reach ten digits. Celebrate this epoch.", "🎆", Color(0xFFFF9F1C)
        )
        addSecondMilestone(
            "seconds_2b", 2_000_000_000L, "TWO BILLION SECONDS",
            "Two billion seconds of continuous consciousness (~63.4 years)", MilestoneRarity.MYTHIC,
            "An extraordinary monumental voyage across sixty-plus years.", "🪐", Color(0xFFF72585)
        )

        // ═══════════════════════════════════════════════════════════
        // 2. BIOLOGICAL VITALITY MILESTONES
        // ═══════════════════════════════════════════════════════════
        addBiologicalMilestone(
            "breaths_100m", 100_000_000L, BREATHS_PER_MINUTE,
            "100 Million Breaths", "Inhaling Earth's atmosphere 100M times (~11.9y)",
            "100M Breaths", MilestoneRarity.COMMON,
            "100 million exchanges of air with the living biosphere.", "💨", Color(0xFF4CC9F0)
        )
        addBiologicalMilestone(
            "breaths_250m", 250_000_000L, BREATHS_PER_MINUTE,
            "250 Million Breaths", "A quarter-billion tides of oxygen (~29.7y)",
            "250M Breaths", MilestoneRarity.RARE,
            "The steady rhythm that has carried you through every triumph.", "🫁", Color(0xFF06D6A0)
        )
        addBiologicalMilestone(
            "beats_500m", 500_000_000L, HEARTBEATS_PER_MINUTE,
            "500 Million Heartbeats", "Half a billion relentless muscle contractions (~11.9y)",
            "500M Heartbeats", MilestoneRarity.RARE,
            "Never once stopping to rest, your engine keeps pace.", "💓", Color(0xFFF72585)
        )
        addBiologicalMilestone(
            "beats_1b", 1_000_000_000L, HEARTBEATS_PER_MINUTE,
            "ONE BILLION HEARTBEATS",
            "The iconic biological billion mark (~23.8 years)",
            "1 Billion Heartbeats", MilestoneRarity.LEGENDARY,
            "A full billion beats of life without a single pause.", "❤️‍🔥", Color(0xFFE63946)
        )
        addBiologicalMilestone(
            "beats_2b", 2_000_000_000L, HEARTBEATS_PER_MINUTE,
            "Two Billion Heartbeats",
            "Two billion pulses pumping life through your veins (~47.6y)",
            "2 Billion Heartbeats", MilestoneRarity.MYTHIC,
            "A miraculous biological testament to resilience.", "🔥", Color(0xFFFF9F1C)
        )
        addSleepMilestone(
            "sleep_50k", 50000L, "50,000 Hours in Dreamland",
            "Over 5.7 years spent inside your subconscious world", MilestoneRarity.RARE,
            "Where memories consolidate and dreams unfold beneath the stars.", "🌙", Color(0xFF7209B7)
        )
        addSleepMilestone(
            "sleep_100k", 100000L, "100,000 Hours in Dreamland",
            "Over 11.4 cumulative years of restorative dream voyages", MilestoneRarity.EPIC,
            "A decade of restful restoration and dreaming.", "🛌", Color(0xFF3F37C9)
        )

        // ═══════════════════════════════════════════════════════════
        // 3. COSMIC & LUNAR MILESTONES
        // ═══════════════════════════════════════════════════════════
        addMoonMilestone(
            "moon_100", 100, MilestoneRarity.COMMON,
            "One hundred times the silver light has waxed and waned above you.", Color(0xFF64748B)
        )
        addMoonMilestone(
            "moon_250", 250, MilestoneRarity.RARE,
            "Two hundred and fifty full lunar cycles illuminated in the night sky.", Color(0xFF06D6A0)
        )
        addMoonMilestone(
            "moon_500", 500, MilestoneRarity.EPIC,
            "Half a thousand moons watched over your journey on Earth.", Color(0xFF7209B7)
        )
        addMoonMilestone(
            "moon_1000", 1000, MilestoneRarity.LEGENDARY,
            "One thousand full moons—a truly legendary lifetime under the cosmos.", Color(0xFFFF9F1C)
        )

        // Orbital & Galactic
        addCosmicDistanceMilestone(
            "solar_10b", 10L, EARTH_ORBIT_KM_PER_SEC,
            "10 Billion km Solar Voyage",
            "Flown 10 billion kilometers in Earth's orbit around the Sun (~10.6y)",
            MilestoneRarity.RARE, "A grand planetary journey through the solar system.", "☀️", Color(0xFFFFB703)
        )
        addCosmicDistanceMilestone(
            "solar_20b", 20L, EARTH_ORBIT_KM_PER_SEC,
            "20 Billion km Solar Voyage",
            "Twenty billion km traveled on spaceship Earth (~21.3y)",
            MilestoneRarity.EPIC, "More than 130 times the distance from Earth to the Sun.", "🌍", Color(0xFF06D6A0)
        )
        addCosmicDistanceMilestone(
            "milkyway_100b", 100L, MILKY_WAY_KM_PER_SEC,
            "100 Billion km Milky Way Drift",
            "Cruised 100 billion km around the galactic core at 230 km/s (~13.8y)",
            MilestoneRarity.EPIC, "Carried through interstellar space across the galaxy.", "🌌", Color(0xFF7209B7)
        )
        addCosmicDistanceMilestone(
            "milkyway_200b", 200L, MILKY_WAY_KM_PER_SEC,
            "200 Billion km Milky Way Drift",
            "Two hundred billion kilometers swept through galactic arms (~27.6y)",
            MilestoneRarity.LEGENDARY, "A cosmic nomad flying alongside 200 billion stars.", "🚀", Color(0xFFF72585)
        )

        // ═══════════════════════════════════════════════════════════
        // 4. ANNIVERSARIES & GOLDEN DECADES
        // ═══════════════════════════════════════════════════════════
        // Silver Birthday: age matches the day of birth (e.g. 15 on 15th)
        val birthDayOfMonth = birthDate.dayOfMonth
        if (birthDayOfMonth in 1..31) {
            val silverTarget = birthDateTime.plusYears(birthDayOfMonth.toLong())
            val silverUnlocked = now >= silverTarget
            val silverProgress = (totalDaysAlive / (birthDayOfMonth * 365.2425)).coerceIn(0.0, 1.0).toFloat()
            val silverDaysRem = ChronoUnit.DAYS.between(nowDate, silverTarget.toLocalDate())

            fun getOrdinal(n: Int): String {
                if (n in 11..13) return "${n}th"
                return when (n % 10) {
                    1 -> "${n}st"
                    2 -> "${n}nd"
                    3 -> "${n}rd"
                    else -> "${n}th"
                }
            }

            milestones.add(
                LifeMilestone(
                    id = "silver_birthday",
                    title = "Silver Birthday (Age $birthDayOfMonth)",
                    subtitle = "Turning age $birthDayOfMonth on the ${getOrdinal(birthDayOfMonth)} of the month",
                    formattedValue = "Age $birthDayOfMonth on Day $birthDayOfMonth",
                    category = MilestoneCategory.ANNIVERSARY,
                    rarity = MilestoneRarity.EPIC,
                    targetDateTime = silverTarget,
                    isUnlocked = silverUnlocked,
                    progress = silverProgress,
                    daysRemaining = silverDaysRem,
                    philosophyQuote = "A serendipitous alignment of your age and your birth day.",
                    badgeEmoji = "🥈",
                    accentColor = Color(0xFF94A3B8)
                )
            )
        }

        addAnniversaryMilestone(
            "decade_1", 10, "First Decade (Age 10)",
            "A full decade of growth, laughter, and discovery",
            MilestoneRarity.COMMON, "The foundation stones of your personhood.", "🎂", Color(0xFF06D6A0)
        )
        addAnniversaryMilestone(
            "decade_2", 20, "Second Decade (Age 20)",
            "Two complete decades lived – the start of true independence",
            MilestoneRarity.RARE, "Entering the roaring twenties with passion and courage.", "🥂", Color(0xFF118AB2)
        )
        addAnniversaryMilestone(
            "decade_3", 30, "Third Decade (Age 30)",
            "Entering the thirties with clarity, purpose, and strength",
            MilestoneRarity.EPIC, "The sweet spot of youthful energy and mature wisdom.", "🍾", Color(0xFF7209B7)
        )
        addAnniversaryMilestone(
            "decade_4", 40, "Fourth Decade (Age 40)",
            "Four decades of life mastery, depth, and character",
            MilestoneRarity.EPIC, "Life truly begins at forty—rich with memories.", "🏆", Color(0xFFF72585)
        )
        addAnniversaryMilestone(
            "decade_5", 50, "Half Century (Age 50)",
            "Fifty full trips around the Sun – Golden Jubilee",
            MilestoneRarity.LEGENDARY, "A glorious golden milestone celebrated across generations.", "👑", Color(0xFFFF9F1C)
        )
        addAnniversaryMilestone(
            "decade_6", 60, "Diamond Decade (Age 60)",
            "Six decades of enduring grace, wisdom, and leadership",
            MilestoneRarity.MYTHIC, "A diamond polished by six decades of experience.", "💎", Color(0xFFE63946)
        )

        // Sort all milestones chronologically by targetDateTime
        val sorted = milestones.sortedBy { it.targetDateTime }
        val unlockedCount = sorted.count { it.isUnlocked }
        val totalCount = sorted.size
        val completionPercentage = if (totalCount > 0) (unlockedCount.toDouble() / totalCount * 100.0) else 0.0

        // Find the very next milestone to unlock
        val nextImminent = sorted.firstOrNull { !it.isUnlocked }

        return MilestonesSummary(
            unlockedCount = unlockedCount,
            totalCount = totalCount,
            completionPercentage = completionPercentage,
            nextImminent = nextImminent,
            allMilestones = sorted
        )
    }
}
