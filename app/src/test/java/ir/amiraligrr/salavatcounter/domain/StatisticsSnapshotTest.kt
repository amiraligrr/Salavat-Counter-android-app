package ir.amiraligrr.salavatcounter.domain

import ir.amiraligrr.salavatcounter.domain.model.DailyTotal
import ir.amiraligrr.salavatcounter.domain.model.DhikrTotal
import ir.amiraligrr.salavatcounter.domain.model.StatisticsSnapshot
import ir.amiraligrr.salavatcounter.domain.model.currentStreak
import ir.amiraligrr.salavatcounter.domain.model.longestStreak
import ir.amiraligrr.salavatcounter.domain.model.startOfWeekEpochDay
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class StatisticsSnapshotTest {
    private fun snapshot(
        today: Long = 100,
        vararg days: Pair<Long, Int>,
        sessions: Int = 0,
    ): StatisticsSnapshot = StatisticsSnapshot(
        todayEpochDay = today,
        dailyTotals = days.map { DailyTotal(it.first, it.second) },
        perDhikrTotals = listOf(
            DhikrTotal("salawat", "صلوات", "صلوات", "Salawat", days.sumOf { it.second }),
        ),
        sessionsCount = sessions,
    )

    @Test
    fun `totals and active days are calculated from real daily rows`() {
        val stats = snapshot(
            days = arrayOf(98L to 5, 99L to 10, 100L to 7),
            sessions = 2,
        )
        assertEquals(22, stats.lifetimeTotal)
        assertEquals(7, stats.todayTotal)
        assertEquals(3, stats.activeDays)
        assertEquals(3, stats.currentStreak)
        assertEquals(3, stats.longestStreak)
        assertEquals(10, stats.bestDay?.count)
        assertEquals(2, stats.sessionsCount)
        assertEquals(22, stats.totalInLastDays(7))
        assertEquals(22, stats.last30DaysTotal)
        assertFalse(stats.isEmpty)
    }

    @Test
    fun `streak remains alive when today has no counts but yesterday does`() {
        val stats = snapshot(days = arrayOf(96L to 3, 97L to 4, 99L to 2))
        assertEquals(0, stats.todayTotal)
        assertEquals(1, stats.currentStreak) // yesterday's streak continues
        assertEquals(2, stats.longestStreak)
    }

    @Test
    fun `longest streak finds gaps correctly`() {
        val days = setOf(1L, 2L, 3L, 7L, 8L)
        assertEquals(3, longestStreak(days))
        assertEquals(0, currentStreak(days, today = 100))
        assertEquals(2, currentStreak(days, today = 8))
    }

    @Test
    fun `daily range fills missing days with zero`() {
        val stats = snapshot(today = 5, days = arrayOf(3L to 4, 5L to 2))
        val seven = stats.dailyRange(7)
        assertEquals(7, seven.size)
        assertEquals(0, seven.first().count) // day -1, before first recorded data
        assertEquals(2, seven.last().count)
    }

    @Test
    fun `calendar range starts on requested week boundary`() {
        val stats = snapshot(today = 100)
        val calendar = stats.calendarRange(weeks = 12, weekStartsOnSaturday = false)
        assertEquals(startOfWeekEpochDay(100, false) - 77, calendar.first().epochDay)
        assertEquals(100, calendar.last().epochDay)
        assertTrue(calendar.size in 77..84)
    }

    @Test
    fun `empty snapshot is not reported as having statistics`() {
        val stats = snapshot(today = 100)
        assertTrue(stats.isEmpty)
        assertEquals(0, stats.currentStreak)
        assertEquals(0, stats.longestStreak)
        assertEquals(null, stats.bestDay)
    }
}
