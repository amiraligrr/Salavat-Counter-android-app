package ir.amiraligrr.salavatcounter.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import ir.amiraligrr.salavatcounter.data.local.entity.CounterStateEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface CounterDao {
    @Query("SELECT * FROM counter_states WHERE dhikrId = :dhikrId LIMIT 1")
    fun observeState(dhikrId: String): Flow<CounterStateEntity?>

    @Query("SELECT * FROM counter_states WHERE dhikrId = :dhikrId LIMIT 1")
    suspend fun getState(dhikrId: String): CounterStateEntity?

    @Query("SELECT * FROM counter_states")
    suspend fun getAllStates(): List<CounterStateEntity>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertIfMissing(state: CounterStateEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(states: List<CounterStateEntity>)

    @Query("DELETE FROM counter_states")
    suspend fun deleteAll()

    @Query(
        """
        UPDATE counter_states
        SET count = count + 1,
            lastUpdatedAt = :now,
            lastIncrementEpochDay = :epochDay,
            targetReachedAt = CASE
                WHEN targetReachedAt IS NULL AND (count + 1) >= target THEN :now
                ELSE targetReachedAt
            END
        WHERE dhikrId = :dhikrId
        """,
    )
    suspend fun increment(dhikrId: String, now: Long, epochDay: Long)

    @Query(
        """
        UPDATE counter_states
        SET count = count - 1,
            lastUpdatedAt = :now,
            targetReachedAt = CASE
                WHEN count - 1 < target THEN NULL
                ELSE targetReachedAt
            END
        WHERE dhikrId = :dhikrId AND count > 0
        """,
    )
    suspend fun decrement(dhikrId: String, now: Long)

    @Query(
        """
        UPDATE counter_states
        SET count = 0,
            startedAt = :now,
            lastUpdatedAt = :now,
            lastIncrementEpochDay = NULL,
            targetReachedAt = NULL
        WHERE dhikrId = :dhikrId
        """,
    )
    suspend fun reset(dhikrId: String, now: Long)

    @Query("UPDATE counter_states SET target = :target, lastUpdatedAt = :now WHERE dhikrId = :dhikrId")
    suspend fun updateTarget(dhikrId: String, target: Int, now: Long)

    @Query(
        """
        UPDATE counter_states
        SET count = 0,
            startedAt = :now,
            lastUpdatedAt = :now,
            lastIncrementEpochDay = NULL,
            targetReachedAt = NULL
        """,
    )
    suspend fun resetAll(now: Long)
}
