package com.example.ageinmotionv2

import com.example.ageinmotionv2.core.CosmicCalculator
import com.example.ageinmotionv2.core.LifeGridCalculator
import com.example.ageinmotionv2.core.MilestoneCategory
import com.example.ageinmotionv2.core.MilestonesCalculator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.ZonedDateTime

class CalculatorsTest {

    @Test
    fun cosmicCalculator_computesConsistentMotionAndMoonPhase() {
        val birth = LocalDateTime.of(2000, 1, 1, 0, 0)
        val now = ZonedDateTime.of(2020, 1, 1, 0, 0, 0, 0, ZoneId.systemDefault())
        val stats = CosmicCalculator.calculateCosmicStats(birth, now)

        assertTrue(stats.heartbeats > 0)
        assertTrue(stats.breaths > 0)
        assertTrue(stats.earthRotationKm > 0.0)
        assertTrue(stats.sunOrbitKm > stats.earthRotationKm)
        assertTrue(stats.galacticDistanceKm > stats.sunOrbitKm)
        assertEquals(8, stats.planetaryAges.size)

        val moon = CosmicCalculator.calculateMoonPhase(LocalDate.of(2000, 1, 6))
        assertTrue(moon.illuminationPercent in 0..100)
        assertEquals("New Moon", moon.phaseName)
    }

    @Test
    fun lifeGridCalculator_boundsWeeksAndResolvesAllEras() {
        val birth = LocalDate.of(2000, 5, 10)
        val today = LocalDate.of(2025, 5, 10)
        val summary = LifeGridCalculator.calculateLifeGrid(birth, targetYears = 90, today = today)

        assertEquals(25, summary.currentAgeYears)
        assertEquals(90 * 52, summary.totalWeeks)
        assertEquals(25 * 52, summary.weeksLived)
        assertEquals("Early Adulthood", summary.currentEra.name)

        val (start, end) = LifeGridCalculator.getWeekDateRange(birth, 25, 0)
        assertEquals(LocalDate.of(2025, 5, 10), start)
        assertEquals(LocalDate.of(2025, 5, 16), end)
    }

    @Test
    fun milestonesCalculator_includesAllCategoriesAndNonEmptyEmojis() {
        val birth = LocalDateTime.of(2004, 10, 2, 0, 0)
        val now = LocalDateTime.of(2026, 12, 30, 12, 0)
        val summary = MilestonesCalculator.calculateMilestones(birth, now)

        assertTrue(summary.totalCount >= 35)
        assertTrue(summary.unlockedCount in 1 until summary.totalCount)
        assertTrue(summary.allMilestones.all { it.badgeEmoji.isNotBlank() })
        assertTrue(summary.allMilestones.any { it.category == MilestoneCategory.TIME_GIANTS })
        assertTrue(summary.allMilestones.any { it.category == MilestoneCategory.BIOLOGICAL })
        assertTrue(summary.allMilestones.any { it.category == MilestoneCategory.COSMIC_LUNAR })
        assertTrue(summary.allMilestones.any { it.category == MilestoneCategory.ANNIVERSARY })
        assertFalse(summary.allMilestones.any { it.philosophyQuote.isBlank() })
    }
}
