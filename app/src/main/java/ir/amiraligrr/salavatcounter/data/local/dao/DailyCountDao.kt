package ir.amiraligrr.salavatcounter.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import ir.amiraligrr.salavatcounter.data.local.entity.DailyCountEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface DailyCountDao {
    @Query(
        """
        INSERT INTO daily_counts (dhikrId, epochDay, count)
        VALUES (:dhikrId, :epochDay, 1)
        ON CONFLICT(dhikrId, epochDay) DO UPDATE SET count = count + 1
        """,
    )
    suspend fun increment(dhikrId: String, epochDay: Long)

    @Query(
        """
        UPDATE daily_counts SET count = count - 1
        WHERE dhikrId = :dhikrId AND epochDay = :epochDay AND count > 0
        """,
    )
    suspend fun decrement(dhikrId: String, epochDay: Long)

    @Query("SELECT * FROM daily_counts ORDER BY epochDay ASC")
    fun observeAll(): Flow<List<DailyCountEntity>>

    @Query("SELECT * FROM daily_counts ORDER BY epochDay ASC")
    suspend fun getAllOnce(): List<DailyCountEntity>

    @Query("SELECT * FROM daily_counts WHERE epochDay = :epochDay")
    fun observeForDay(epochDay: Long): Flow<List<DailyCountEntity>>

    @Query("SELECT COALESCE(SUM(count), 0) FROM daily_counts WHERE epochDay = :epochDay")
    suspend fun totalForDay(epochDay: Long): Int

    @Query("SELECT COALESCE(SUM(count), 0) FROM daily_counts WHERE dhikrId = :dhikrId")
    fun observeTotalForDhikr(dhikrId: String): Flow<Int>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(entries: List<DailyCountEntity>)

    @Query("DELETE FROM daily_counts")
    suspend fun deleteAll()
}
