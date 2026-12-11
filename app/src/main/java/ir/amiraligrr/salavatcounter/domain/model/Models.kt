package ir.amiraligrr.salavatcounter.domain.model

data class Dhikr(
    val id: String,
    val arabicName: String,
    val persianName: String,
    val englishName: String,
    val descriptionFa: String,
    val descriptionEn: String,
    val defaultTarget: Int,
    val isCustom: Boolean,
    val sortOrder: Int,
    val createdAt: Long,
) {
    fun localizedName(persian: Boolean): String = if (persian) persianName else englishName
    fun description(persian: Boolean): String = if (persian) descriptionFa else descriptionEn

    /** The secondary, non-Arabic name shown under the Arabic calligraphy. */
    fun translation(persian: Boolean): String = if (persian) englishName else persianName
}

data class CounterState(
    val dhikrId: String,
    val count: Int,
    val target: Int,
    val startedAt: Long,
    val lastUpdatedAt: Long,
    val lastIncrementEpochDay: Long?,
    val targetReachedAt: Long?,
) {
    val hasCount: Boolean get() = count > 0
    val isTargetReached: Boolean get() = target > 0 && count >= target
    val progress: Float
        get() = if (target <= 0) 0f else (count.toFloat() / target).coerceIn(0f, 1f)
    val remaining: Int get() = (target - count).coerceAtLeast(0)
}

data class IncrementResult(
    val count: Int,
    val target: Int,
    val justReachedTarget: Boolean,
)

data class Session(
    val id: Long,
    val dhikrId: String,
    val dhikrArabicName: String,
    val dhikrPersianName: String,
    val dhikrEnglishName: String,
    val startedAt: Long,
    val endedAt: Long,
    val count: Int,
    val target: Int,
    val completed: Boolean,
) {
    val durationMinutes: Int
        get() = ((endedAt - startedAt).coerceAtLeast(0L) / 60_000L).toInt()

    fun name(persian: Boolean): String =
        if (persian) dhikrPersianName.ifBlank { dhikrEnglishName } else dhikrEnglishName.ifBlank { dhikrPersianName }
}

data class Goal(
    val id: String,
    val dhikrId: String?,
    val target: Int,
    val enabled: Boolean,
) {
    val isOverall: Boolean get() = dhikrId == null
}

data class GoalProgress(
    val goal: Goal,
    val todayCount: Int,
    val dhikrName: String? = null,
) {
    val progress: Float
        get() = if (goal.target <= 0) 0f else (todayCount.toFloat() / goal.target).coerceIn(0f, 1f)
    val isComplete: Boolean get() = goal.enabled && goal.target > 0 && todayCount >= goal.target
    val remaining: Int get() = (goal.target - todayCount).coerceAtLeast(0)
}

data class DailyTotal(
    val epochDay: Long,
    val count: Int,
)

data class DhikrTotal(
    val dhikrId: String,
    val arabicName: String,
    val persianName: String,
    val englishName: String,
    val count: Int,
) {
    fun name(persian: Boolean): String = if (persian) persianName else englishName
}

data class StatisticsSnapshot(
    val todayEpochDay: Long,
    val dailyTotals: List<DailyTotal>,
    val perDhikrTotals: List<DhikrTotal>,
    val sessionsCount: Int,
    val todayPerDhikr: Map<String, Int> = emptyMap(),
) {
    private val byDay: Map<Long, Int> = dailyTotals.associate { it.epochDay to it.count }

    val todayTotal: Int get() = byDay[todayEpochDay] ?: 0
    val lifetimeTotal: Int get() = dailyTotals.sumOf { it.count }
    val activeDays: Int get() = dailyTotals.count { it.count > 0 }
    val currentStreak: Int get() = currentStreak(byDay.filterValues { it > 0 }.keys, todayEpochDay)
    val longestStreak: Int get() = longestStreak(byDay.filterValues { it > 0 }.keys)
    val bestDay: DailyTotal? get() = dailyTotals.maxByOrNull { it.count }?.takeIf { it.count > 0 }

    fun totalInLastDays(days: Int): Int {
        val from = todayEpochDay - (days - 1)
        return byDay.filterKeys { it in from..todayEpochDay }.values.sum()
    }

    fun dailyRange(days: Int): List<DailyTotal> {
        val from = todayEpochDay - (days - 1)
        return (from..todayEpochDay).map { day -> DailyTotal(day, byDay[day] ?: 0) }
    }

    fun calendarRange(weeks: Int, weekStartsOnSaturday: Boolean): List<DailyTotal> {
        val start = startOfWeekEpochDay(todayEpochDay, weekStartsOnSaturday) - (weeks - 1) * 7
        return (start..todayEpochDay).map { day -> DailyTotal(day, byDay[day] ?: 0) }
    }

    val last30DaysTotal: Int get() = totalInLastDays(30)
    val isEmpty: Boolean get() = lifetimeTotal == 0
}

fun currentStreak(activeEpochDays: Set<Long>, today: Long): Int {
    var cursor = if (today in activeEpochDays) today else today - 1
    var streak = 0
    while (cursor in activeEpochDays) {
        streak += 1
        cursor -= 1
    }
    return streak
}

fun longestStreak(activeEpochDays: Set<Long>): Int {
    if (activeEpochDays.isEmpty()) return 0
    val sorted = activeEpochDays.sorted()
    var best = 1
    var run = 1
    for (index in 1 until sorted.size) {
        run = if (sorted[index] == sorted[index - 1] + 1) run + 1 else 1
        if (run > best) best = run
    }
    return best
}

fun startOfWeekEpochDay(epochDay: Long, weekStartsOnSaturday: Boolean): Long {
    val date = java.time.LocalDate.ofEpochDay(epochDay)
    val firstDay = if (weekStartsOnSaturday) java.time.DayOfWeek.SATURDAY else java.time.DayOfWeek.MONDAY
    val diff = (date.dayOfWeek.value - firstDay.value + 7) % 7
    return epochDay - diff
}
