package ir.amiraligrr.salavatcounter.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import ir.amiraligrr.salavatcounter.data.local.entity.SessionEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface SessionDao {
    @Insert
    suspend fun insert(session: SessionEntity): Long

    @Insert
    suspend fun insertAll(sessions: List<SessionEntity>)

    @Query("SELECT * FROM sessions ORDER BY endedAt DESC")
    fun observeAll(): Flow<List<SessionEntity>>

    @Query("SELECT * FROM sessions ORDER BY endedAt DESC")
    suspend fun getAll(): List<SessionEntity>

    @Query("SELECT COUNT(*) FROM sessions")
    fun observeCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM sessions")
    suspend fun count(): Int

    @Query("DELETE FROM sessions WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM sessions")
    suspend fun deleteAll()
}
