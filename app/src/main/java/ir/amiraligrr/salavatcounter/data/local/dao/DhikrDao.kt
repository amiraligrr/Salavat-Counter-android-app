package ir.amiraligrr.salavatcounter.data.local.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import ir.amiraligrr.salavatcounter.data.local.entity.DhikrEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface DhikrDao {
    @Query("SELECT * FROM dhikrs WHERE isArchived = 0 ORDER BY isCustom ASC, sortOrder ASC, createdAt ASC")
    fun observeActive(): Flow<List<DhikrEntity>>

    @Query("SELECT * FROM dhikrs WHERE isArchived = 0 ORDER BY isCustom ASC, sortOrder ASC, createdAt ASC")
    suspend fun getActiveOnce(): List<DhikrEntity>

    @Query("SELECT * FROM dhikrs WHERE id = :id LIMIT 1")
    fun observeById(id: String): Flow<DhikrEntity?>

    @Query("SELECT * FROM dhikrs WHERE id = :id LIMIT 1")
    suspend fun getById(id: String): DhikrEntity?

    @Query("SELECT * FROM dhikrs ORDER BY isCustom ASC, sortOrder ASC, createdAt ASC")
    fun observeAll(): Flow<List<DhikrEntity>>

    @Query("SELECT * FROM dhikrs ORDER BY isCustom ASC, sortOrder ASC, createdAt ASC")
    suspend fun allOnce(): List<DhikrEntity>

    @Upsert
    suspend fun upsert(dhikr: DhikrEntity)

    @Upsert
    suspend fun upsertAll(dhikrs: List<DhikrEntity>)

    @Upsert
    suspend fun insertAll(dhikrs: List<DhikrEntity>)

    @Query("DELETE FROM dhikrs")
    suspend fun deleteAll()

    @Query("UPDATE dhikrs SET isArchived = 1 WHERE id = :id AND isCustom = 1")
    suspend fun archiveCustom(id: String)

    @Query("UPDATE dhikrs SET defaultTarget = :target WHERE id = :id")
    suspend fun updateDefaultTarget(id: String, target: Int)

    @Query("SELECT COUNT(*) FROM dhikrs")
    suspend fun count(): Int
}
