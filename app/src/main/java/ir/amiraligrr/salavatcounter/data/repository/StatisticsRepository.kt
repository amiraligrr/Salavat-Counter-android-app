package ir.amiraligrr.salavatcounter.data.repository

import ir.amiraligrr.salavatcounter.data.local.AppDatabase
import ir.amiraligrr.salavatcounter.data.mapper.toDomain
import ir.amiraligrr.salavatcounter.domain.model.DailyTotal
import ir.amiraligrr.salavatcounter.domain.model.DhikrTotal
import ir.amiraligrr.salavatcounter.domain.model.Session
import ir.amiraligrr.salavatcounter.domain.model.StatisticsSnapshot
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map

class StatisticsRepository(
    private val database: AppDatabase,
) {
    private val dailyDao = database.dailyCountDao()
    private val dhikrDao = database.dhikrDao()
    private val sessionDao = database.sessionDao()

    fun observeStatistics(todayFlow: Flow<Long>): Flow<StatisticsSnapshot> = combine(
        dailyDao.observeAll(),
        dhikrDao.observeAll(),
        sessionDao.observeCount(),
        todayFlow,
    ) { dailyEntries, dhikrs, sessionsCount, today ->
        val dailyTotals = dailyEntries
            .groupBy { it.epochDay }
            .map { (day, entries) -> DailyTotal(day, entries.sumOf { it.count }) }
            .sortedBy { it.epochDay }

        val countsByDhikr = dailyEntries
            .groupBy { it.dhikrId }
            .mapValues { (_, entries) -> entries.sumOf { it.count } }

        val perDhikr = dhikrs
            .map { dhikr ->
                DhikrTotal(
                    dhikrId = dhikr.id,
                    arabicName = dhikr.arabicName,
                    persianName = dhikr.persianName,
                    englishName = dhikr.englishName,
                    count = countsByDhikr[dhikr.id] ?: 0,
                )
            }
            .sortedWith(compareByDescending<DhikrTotal> { it.count }.thenBy { it.arabicName })

        StatisticsSnapshot(
            todayEpochDay = today,
            dailyTotals = dailyTotals,
            perDhikrTotals = perDhikr,
            sessionsCount = sessionsCount,
            todayPerDhikr = dailyEntries
                .filter { it.epochDay == today }
                .associate { it.dhikrId to it.count },
        )
    }

    fun observeSessions(): Flow<List<Session>> =
        sessionDao.observeAll().map { list -> list.map { it.toDomain() } }

    suspend fun deleteSession(id: Long) {
        sessionDao.deleteById(id)
    }

    suspend fun getAllSessions(): List<Session> =
        sessionDao.getAll().map { it.toDomain() }
}
