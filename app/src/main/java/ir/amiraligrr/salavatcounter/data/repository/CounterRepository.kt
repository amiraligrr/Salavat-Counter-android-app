package ir.amiraligrr.salavatcounter.data.repository

import androidx.room.withTransaction
import ir.amiraligrr.salavatcounter.data.local.AppDatabase
import ir.amiraligrr.salavatcounter.data.local.entity.CounterStateEntity
import ir.amiraligrr.salavatcounter.data.local.entity.SessionEntity
import ir.amiraligrr.salavatcounter.data.mapper.toDomain
import ir.amiraligrr.salavatcounter.domain.model.CounterState
import ir.amiraligrr.salavatcounter.domain.model.IncrementResult
import ir.amiraligrr.salavatcounter.domain.model.Session
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class CounterRepository(
    private val database: AppDatabase,
) {
    private val counterDao = database.counterDao()
    private val dailyDao = database.dailyCountDao()
    private val dhikrDao = database.dhikrDao()
    private val sessionDao = database.sessionDao()

    fun observeState(dhikrId: String): Flow<CounterState?> =
        counterDao.observeState(dhikrId).map { it?.toDomain() }

    suspend fun getState(dhikrId: String): CounterState? =
        counterDao.getState(dhikrId)?.toDomain()

    /**
     * Atomically increments the active counter and the current day's total. The active counter is
     * created lazily so a widget tap works even before the app UI has opened.
     */
    suspend fun increment(dhikrId: String, now: Long, epochDay: Long): IncrementResult =
        database.withTransaction {
            val before = counterDao.getState(dhikrId) ?: run {
                val target = dhikrDao.getById(dhikrId)?.defaultTarget ?: 33
                counterDao.insertIfMissing(
                    CounterStateEntity(dhikrId = dhikrId, target = target, startedAt = now, lastUpdatedAt = now),
                )
                counterDao.getState(dhikrId)!!
            }
            counterDao.increment(dhikrId, now, epochDay)
            dailyDao.increment(dhikrId, epochDay)
            val after = counterDao.getState(dhikrId)!!
            IncrementResult(
                count = after.count,
                target = after.target,
                justReachedTarget = before.targetReachedAt == null && after.targetReachedAt != null,
            )
        }

    /**
     * Removes the most recent count. The day bucket that received that count is decremented too, so
     * statistics stay consistent with the active session.
     */
    suspend fun undo(dhikrId: String, now: Long): CounterState? = database.withTransaction {
        val state = counterDao.getState(dhikrId) ?: return@withTransaction null
        if (state.count <= 0) return@withTransaction state.toDomain()
        state.lastIncrementEpochDay?.let { day -> dailyDao.decrement(dhikrId, day) }
        counterDao.decrement(dhikrId, now)
        counterDao.getState(dhikrId)?.toDomain()
    }

    /**
     * Archives a non-empty session and resets the active counter. Daily totals are preserved, so
     * finishing a session never rewrites the user's statistics or streak.
     */
    suspend fun resetSession(dhikrId: String, now: Long): Session? = database.withTransaction {
        val state = counterDao.getState(dhikrId) ?: return@withTransaction null
        val dhikr = dhikrDao.getById(dhikrId)
        val session = if (state.count > 0 && dhikr != null) {
            val entity = SessionEntity(
                dhikrId = dhikrId,
                dhikrArabicName = dhikr.arabicName,
                dhikrPersianName = dhikr.persianName,
                dhikrEnglishName = dhikr.englishName,
                startedAt = state.startedAt,
                endedAt = now,
                count = state.count,
                target = state.target,
                completed = state.target > 0 && state.count >= state.target,
            )
            val id = sessionDao.insert(entity)
            entity.copy(id = id).toDomain()
        } else {
            null
        }
        counterDao.reset(dhikrId, now)
        session
    }

    suspend fun setTarget(dhikrId: String, target: Int, now: Long) {
        val safeTarget = target.coerceIn(1, 1_000_000)
        database.withTransaction {
            counterDao.updateTarget(dhikrId, safeTarget, now)
            dhikrDao.updateDefaultTarget(dhikrId, safeTarget)
        }
    }

    suspend fun clearAllCountingData(now: Long) {
        database.withTransaction {
            sessionDao.deleteAll()
            dailyDao.deleteAll()
            database.achievementDao().deleteAll()
            counterDao.resetAll(now)
        }
    }

    suspend fun observeTodayTotal(epochDay: Long): Flow<Int> =
        dailyDao.observeForDay(epochDay).map { entries -> entries.sumOf { it.count } }

    suspend fun observeLifetimeTotalForDhikr(dhikrId: String): Flow<Int> =
        dailyDao.observeTotalForDhikr(dhikrId)

    suspend fun totalForDay(epochDay: Long): Int = dailyDao.totalForDay(epochDay)
}
