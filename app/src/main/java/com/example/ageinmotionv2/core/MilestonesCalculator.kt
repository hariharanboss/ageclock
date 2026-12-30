package com.example.ageinmotionv2.core

import androidx.compose.ui.graphics.Color
import com.example.ageinmotionv2.ui.theme.DualColor
import java.time.Duration
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.temporal.ChronoUnit
import java.util.Locale

enum class MilestoneCategory(
    val displayName: String,
    val palette: DualColor
) {
    ALL(
        displayName = "All",
        palette = DualColor(dark = Color(0xFFE5E5E5), light = Color(0xFF18181B))
    ),
    TIME_GIANTS(
        displayName = "Time",
        palette = DualColor(dark = Color(0xFFFBBF24), light = Color(0xFFB45309))
    ),
    COSMIC_LUNAR(
        displayName = "Space",
        palette = DualColor(dark = Color(0xFF38BDF8), light = Color(0xFF0369A1))
    ),
    BIOLOGICAL(
        displayName = "Body",
        palette = DualColor(dark = Color(0xFFFB7185), light = Color(0xFFBE123C))
    ),
    ANNIVERSARY(
        displayName = "Birthdays",
        palette = DualColor(dark = Color(0xFF34D399), light = Color(0xFF047857))
    )
}

enum class MilestoneRarity(val label: String, val color: Color) {
    COMMON("Standard", Color(0xFF64748B)),
    RARE("Notable", Color(0xFF0EA5E9)),
    EPIC("Major", Color(0xFF6366F1)),
    LEGENDARY("Landmark", Color(0xFFD97706)),
    MYTHIC("Centennial", Color(0xFF0D9488))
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
    val progress: Float,
    val daysRemaining: Long,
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
            emoji: String,
            rarity: MilestoneRarity,
            note: String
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
                    formattedValue = String.format(Locale.US, "%,d days", days),
                    category = MilestoneCategory.TIME_GIANTS,
                    rarity = rarity,
                    targetDateTime = targetDateTime,
                    isUnlocked = isUnlocked,
                    progress = progress,
                    daysRemaining = daysRem,
                    philosophyQuote = note,
                    badgeEmoji = emoji,
                    accentColor = MilestoneCategory.TIME_GIANTS.palette.dark
                )
            )
        }

        fun addHourMilestone(
            id: String,
            hours: Long,
            title: String,
            subtitle: String,
            emoji: String,
            rarity: MilestoneRarity,
            note: String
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
                    formattedValue = String.format(Locale.US, "%,d hours", hours),
                    category = MilestoneCategory.TIME_GIANTS,
                    rarity = rarity,
                    targetDateTime = targetDateTime,
                    isUnlocked = isUnlocked,
                    progress = progress,
                    daysRemaining = daysRem,
                    philosophyQuote = note,
                    badgeEmoji = emoji,
                    accentColor = MilestoneCategory.TIME_GIANTS.palette.dark
                )
            )
        }

        fun addSecondMilestone(
            id: String,
            seconds: Long,
            title: String,
            subtitle: String,
            emoji: String,
            rarity: MilestoneRarity,
            note: String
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
                    formattedValue = String.format(Locale.US, "%,d seconds", seconds),
                    category = MilestoneCategory.TIME_GIANTS,
                    rarity = rarity,
                    targetDateTime = targetDateTime,
                    isUnlocked = isUnlocked,
                    progress = progress,
                    daysRemaining = daysRem,
                    philosophyQuote = note,
                    badgeEmoji = emoji,
                    accentColor = MilestoneCategory.TIME_GIANTS.palette.dark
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
            emoji: String,
            rarity: MilestoneRarity,
            note: String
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
                    philosophyQuote = note,
                    badgeEmoji = emoji,
                    accentColor = MilestoneCategory.BIOLOGICAL.palette.dark
                )
            )
        }

        fun addSleepMilestone(
            id: String,
            sleepHours: Long,
            title: String,
            subtitle: String,
            emoji: String,
            rarity: MilestoneRarity,
            note: String
        ) {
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
                    formattedValue = String.format(Locale.US, "%,d hours asleep", sleepHours),
                    category = MilestoneCategory.BIOLOGICAL,
                    rarity = rarity,
                    targetDateTime = targetDateTime,
                    isUnlocked = isUnlocked,
                    progress = progress,
                    daysRemaining = daysRem,
                    philosophyQuote = note,
                    badgeEmoji = emoji,
                    accentColor = MilestoneCategory.BIOLOGICAL.palette.dark
                )
            )
        }

        fun addMoonMilestone(
            id: String,
            moonCount: Int,
            rarity: MilestoneRarity,
            note: String
        ) {
            val daysRequired = (moonCount * SYNODIC_MONTH_DAYS).toLong()
            val approxYears = (moonCount * SYNODIC_MONTH_DAYS) / 365.2425
            val targetDateTime = birthDateTime.plusDays(daysRequired)
            val isUnlocked = now >= targetDateTime
            val progress = (totalDaysAlive / daysRequired.toDouble()).coerceIn(0.0, 1.0).toFloat()
            val daysRem = ChronoUnit.DAYS.between(nowDate, targetDateTime.toLocalDate())

            milestones.add(
                LifeMilestone(
                    id = id,
                    title = String.format(Locale.US, "%,d Full Moons", moonCount),
                    subtitle = String.format(Locale.US, "~%.1f years of lunar cycles", approxYears),
                    formattedValue = "$moonCount lunar cycles",
                    category = MilestoneCategory.COSMIC_LUNAR,
                    rarity = rarity,
                    targetDateTime = targetDateTime,
                    isUnlocked = isUnlocked,
                    progress = progress,
                    daysRemaining = daysRem,
                    philosophyQuote = note,
                    badgeEmoji = "🌕",
                    accentColor = MilestoneCategory.COSMIC_LUNAR.palette.dark
                )
            )
        }

        fun addCosmicDistanceMilestone(
            id: String,
            kmBillions: Long,
            speedKmS: Double,
            title: String,
            subtitle: String,
            emoji: String,
            rarity: MilestoneRarity,
            note: String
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
                    formattedValue = "$kmBillions billion km",
                    category = MilestoneCategory.COSMIC_LUNAR,
                    rarity = rarity,
                    targetDateTime = targetDateTime,
                    isUnlocked = isUnlocked,
                    progress = progress,
                    daysRemaining = daysRem,
                    philosophyQuote = note,
                    badgeEmoji = emoji,
                    accentColor = MilestoneCategory.COSMIC_LUNAR.palette.dark
                )
            )
        }

        fun addAnniversaryMilestone(
            id: String,
            years: Int,
            title: String,
            subtitle: String,
            emoji: String,
            rarity: MilestoneRarity,
            note: String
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
                    formattedValue = "$years years",
                    category = MilestoneCategory.ANNIVERSARY,
                    rarity = rarity,
                    targetDateTime = targetDateTime,
                    isUnlocked = isUnlocked,
                    progress = progress,
                    daysRemaining = daysRem,
                    philosophyQuote = note,
                    badgeEmoji = emoji,
                    accentColor = MilestoneCategory.ANNIVERSARY.palette.dark
                )
            )
        }

        // 1. TIME
        addDayMilestone(
            "days_1000", 1000L, "1,000 Days",
            "~2.7 years since birth", "🌱", MilestoneRarity.COMMON,
            "One thousand full rotations of Earth since the day you were born."
        )
        addDayMilestone(
            "days_5000", 5000L, "5,000 Days",
            "~13.7 years since birth", "☀️", MilestoneRarity.RARE,
            "Five thousand days across childhood and early teens."
        )
        addDayMilestone(
            "days_7777", 7777L, "7,777 Days",
            "~21.3 years since birth", "🍀", MilestoneRarity.EPIC,
            "A repeating calendar marker just past age 21."
        )
        addDayMilestone(
            "days_10000", 10000L, "10,000 Days",
            "~27.4 years since birth", "🎯", MilestoneRarity.LEGENDARY,
            "Ten thousand individual mornings and nights since birth."
        )
        addDayMilestone(
            "days_15000", 15000L, "15,000 Days",
            "~41.1 years since birth", "🧭", MilestoneRarity.EPIC,
            "Fifteen thousand days into your timeline."
        )
        addDayMilestone(
            "days_20000", 20000L, "20,000 Days",
            "~54.8 years since birth", "🏅", MilestoneRarity.LEGENDARY,
            "Twenty thousand days of lived experience."
        )
        addDayMilestone(
            "days_25000", 25000L, "25,000 Days",
            "~68.5 years since birth", "💎", MilestoneRarity.MYTHIC,
            "Twenty-five thousand days on Earth."
        )
        addDayMilestone(
            "days_30000", 30000L, "30,000 Days",
            "~82.1 years since birth", "🕰️", MilestoneRarity.MYTHIC,
            "Thirty thousand solar days completed."
        )

        addHourMilestone(
            "hours_100k", 100000L, "100,000 Hours",
            "~11.4 years of life", "⏳", MilestoneRarity.COMMON,
            "Ten times the 10,000-hour mark measured simply in living."
        )
        addHourMilestone(
            "hours_200k", 200000L, "200,000 Hours",
            "~22.8 years of life", "⌛", MilestoneRarity.RARE,
            "Two hundred thousand consecutive hours since birth."
        )
        addHourMilestone(
            "hours_500k", 500000L, "500,000 Hours",
            "~57.1 years of life", "⏱️", MilestoneRarity.LEGENDARY,
            "Half a million hours recorded on your timeline."
        )

        addSecondMilestone(
            "seconds_100m", 100_000_000L, "100M Seconds",
            "~3.17 years since birth", "⏲️", MilestoneRarity.COMMON,
            "Your first hundred million seconds alive."
        )
        addSecondMilestone(
            "seconds_500m", 500_000_000L, "500M Seconds",
            "~15.85 years since birth", "🕒", MilestoneRarity.RARE,
            "Half a billion seconds elapsed."
        )
        addSecondMilestone(
            "seconds_1b", 1_000_000_000L, "1 Billion Seconds",
            "~31.7 years since birth", "🌟", MilestoneRarity.LEGENDARY,
            "Crossing the ten-digit mark: 1,000,000,000 seconds."
        )
        addSecondMilestone(
            "seconds_2b", 2_000_000_000L, "2 Billion Seconds",
            "~63.4 years since birth", "✨", MilestoneRarity.MYTHIC,
            "Two billion seconds elapsed since birth."
        )

        // 2. BODY
        addBiologicalMilestone(
            "breaths_100m", 100_000_000L, BREATHS_PER_MINUTE,
            "100M Breaths", "At ~16 breaths per minute (~11.9y)",
            "100M breaths", "💨", MilestoneRarity.COMMON,
            "Estimated from an average resting rate of 16 breaths per minute."
        )
        addBiologicalMilestone(
            "breaths_250m", 250_000_000L, BREATHS_PER_MINUTE,
            "250M Breaths", "At ~16 breaths per minute (~29.7y)",
            "250M breaths", "🫁", MilestoneRarity.RARE,
            "Quarter-billion breathing cycles estimated at 16 per minute."
        )
        addBiologicalMilestone(
            "beats_500m", 500_000_000L, HEARTBEATS_PER_MINUTE,
            "500M Heartbeats", "At ~80 beats per minute (~11.9y)",
            "500M beats", "💗", MilestoneRarity.RARE,
            "Half a billion heartbeats estimated at 80 bpm."
        )
        addBiologicalMilestone(
            "beats_1b", 1_000_000_000L, HEARTBEATS_PER_MINUTE,
            "1 Billion Heartbeats", "At ~80 beats per minute (~23.8y)",
            "1 billion beats", "💓", MilestoneRarity.LEGENDARY,
            "One billion heartbeats without pausing."
        )
        addBiologicalMilestone(
            "beats_2b", 2_000_000_000L, HEARTBEATS_PER_MINUTE,
            "2 Billion Heartbeats", "At ~80 beats per minute (~47.6y)",
            "2 billion beats", "❤️", MilestoneRarity.MYTHIC,
            "Two billion estimated cardiac cycles."
        )
        addSleepMilestone(
            "sleep_50k", 50000L, "50,000 Hours Asleep",
            "~5.7 years of rest (est. 8h/day)", "🌙", MilestoneRarity.RARE,
            "Based on an average of 8 hours of sleep every 24 hours."
        )
        addSleepMilestone(
            "sleep_100k", 100000L, "100,000 Hours Asleep",
            "~11.4 years of rest (est. 8h/day)", "🛏️", MilestoneRarity.EPIC,
            "Over a cumulative decade spent resting and dreaming."
        )

        // 3. SPACE
        addMoonMilestone(
            "moon_100", 100, MilestoneRarity.COMMON,
            "100 full synodic lunar months (29.53 days each)."
        )
        addMoonMilestone(
            "moon_250", 250, MilestoneRarity.RARE,
            "250 full lunar cycles since your birth date."
        )
        addMoonMilestone(
            "moon_500", 500, MilestoneRarity.EPIC,
            "500 full moons elapsed (~40.4 years)."
        )
        addMoonMilestone(
            "moon_1000", 1000, MilestoneRarity.LEGENDARY,
            "1,000 full moons (~80.8 years)."
        )

        addCosmicDistanceMilestone(
            "solar_10b", 10L, EARTH_ORBIT_KM_PER_SEC,
            "10B km Around the Sun",
            "Earth orbital travel (~10.6y)", "☀️", MilestoneRarity.RARE,
            "Distance covered with Earth orbiting the Sun at 29.78 km/s."
        )
        addCosmicDistanceMilestone(
            "solar_20b", 20L, EARTH_ORBIT_KM_PER_SEC,
            "20B km Around the Sun",
            "Earth orbital travel (~21.3y)", "🌍", MilestoneRarity.EPIC,
            "More than 130 times the average distance from Earth to the Sun."
        )
        addCosmicDistanceMilestone(
            "milkyway_100b", 100L, MILKY_WAY_KM_PER_SEC,
            "100B km Galactic Drift",
            "Milky Way motion (~13.8y)", "🌌", MilestoneRarity.EPIC,
            "Distance traveled with the Solar System orbiting the galactic center at 230 km/s."
        )
        addCosmicDistanceMilestone(
            "milkyway_200b", 200L, MILKY_WAY_KM_PER_SEC,
            "200B km Galactic Drift",
            "Milky Way motion (~27.6y)", "🪐", MilestoneRarity.LEGENDARY,
            "Two hundred billion kilometers along the Sun's galactic path."
        )

        // 4. BIRTHDAYS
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
                    title = "Silver Birthday · Age $birthDayOfMonth",
                    subtitle = "Turning $birthDayOfMonth on the ${getOrdinal(birthDayOfMonth)} day of the month",
                    formattedValue = "Age $birthDayOfMonth on day $birthDayOfMonth",
                    category = MilestoneCategory.ANNIVERSARY,
                    rarity = MilestoneRarity.EPIC,
                    targetDateTime = silverTarget,
                    isUnlocked = silverUnlocked,
                    progress = silverProgress,
                    daysRemaining = silverDaysRem,
                    philosophyQuote = "The single birthday where your age matches the calendar day you were born.",
                    badgeEmoji = "🥈",
                    accentColor = MilestoneCategory.ANNIVERSARY.palette.dark
                )
            )
        }

        addAnniversaryMilestone(
            "decade_1", 10, "Age 10",
            "First decade completed", "🎂", MilestoneRarity.COMMON,
            "Ten complete orbits around the Sun."
        )
        addAnniversaryMilestone(
            "decade_2", 20, "Age 20",
            "Two decades completed", "🎈", MilestoneRarity.RARE,
            "Twenty complete orbits around the Sun."
        )
        addAnniversaryMilestone(
            "decade_3", 30, "Age 30",
            "Three decades completed", "🥂", MilestoneRarity.EPIC,
            "Thirty complete orbits around the Sun."
        )
        addAnniversaryMilestone(
            "decade_4", 40, "Age 40",
            "Four decades completed", "🎖️", MilestoneRarity.EPIC,
            "Forty complete orbits around the Sun."
        )
        addAnniversaryMilestone(
            "decade_5", 50, "Age 50",
            "Half a century completed", "🏆", MilestoneRarity.LEGENDARY,
            "Fifty complete orbits around the Sun."
        )
        addAnniversaryMilestone(
            "decade_6", 60, "Age 60",
            "Six decades completed", "💠", MilestoneRarity.MYTHIC,
            "Sixty complete orbits around the Sun."
        )

        val sorted = milestones.sortedBy { it.targetDateTime }
        val unlockedCount = sorted.count { it.isUnlocked }
        val totalCount = sorted.size
        val completionPercentage = if (totalCount > 0) (unlockedCount.toDouble() / totalCount * 100.0) else 0.0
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
