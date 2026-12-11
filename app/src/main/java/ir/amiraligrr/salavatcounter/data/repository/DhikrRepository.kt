package ir.amiraligrr.salavatcounter.data.repository

import androidx.room.withTransaction
import ir.amiraligrr.salavatcounter.data.local.AppDatabase
import ir.amiraligrr.salavatcounter.data.local.entity.CounterStateEntity
import ir.amiraligrr.salavatcounter.data.local.entity.DhikrEntity
import ir.amiraligrr.salavatcounter.data.local.seed.DefaultDhikrs
import ir.amiraligrr.salavatcounter.data.mapper.toDomain
import ir.amiraligrr.salavatcounter.data.preferences.UserPreferences
import ir.amiraligrr.salavatcounter.domain.model.Dhikr
import java.util.UUID
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

class DhikrRepository(
    private val database: AppDatabase,
    private val preferences: UserPreferences,
) {
    private val dhikrDao = database.dhikrDao()
    private val counterDao = database.counterDao()

    fun observeActiveDhikrs(): Flow<List<Dhikr>> =
        dhikrDao.observeActive().map { list -> list.map(DhikrEntity::toDomain) }

    fun observeAllDhikrs(): Flow<List<Dhikr>> =
        dhikrDao.observeAll().map { list -> list.map(DhikrEntity::toDomain) }

    fun observeDhikr(id: String): Flow<Dhikr?> =
        dhikrDao.observeById(id).map { it?.toDomain() }

    suspend fun getDhikr(id: String): Dhikr? = dhikrDao.getById(id)?.toDomain()

    /**
     * Seeds the built-in library and gives every dhikr an active counter. Safe to call more than
     * once; existing counts and user edits are never overwritten.
     */
    suspend fun ensureSeedData() {
        database.withTransaction {
            DefaultDhikrs.all.forEach { dhikr ->
                if (dhikrDao.getById(dhikr.id) == null) {
                    dhikrDao.upsert(dhikr)
                }
            }
            dhikrDao.getActiveOnce().forEach { dhikr ->
                if (counterDao.getState(dhikr.id) == null) {
                    counterDao.insertIfMissing(
                        CounterStateEntity(
                            dhikrId = dhikr.id,
                            target = dhikr.defaultTarget,
                        ),
                    )
                }
            }
        }
    }

    /**
     * Ensures there is a valid selected dhikr. Falls back to Salawat after a custom dhikr has been
     * deleted or if the stored preference no longer points to an active dhikr.
     */
    suspend fun ensureValidSelection() {
        val selected = preferences.settings.first().selectedDhikrId
        val valid = selected != null && dhikrDao.getById(selected)?.isArchived == false
        if (!valid) {
            preferences.setSelectedDhikr(DefaultDhikrs.SALAWAT_ID)
        }
    }

    suspend fun ensureCounter(dhikrId: String) {
        val dhikr = dhikrDao.getById(dhikrId) ?: return
        counterDao.insertIfMissing(
            CounterStateEntity(
                dhikrId = dhikrId,
                target = dhikr.defaultTarget,
            ),
        )
    }

    suspend fun selectDhikr(id: String) {
        preferences.setSelectedDhikr(id)
    }

    suspend fun addCustom(
        arabicName: String,
        persianName: String,
        englishName: String,
        descriptionFa: String,
        descriptionEn: String,
        target: Int,
    ): String = database.withTransaction {
        val id = "custom-${UUID.randomUUID()}"
        dhikrDao.upsert(
            DhikrEntity(
                id = id,
                arabicName = arabicName.trim(),
                persianName = persianName.trim(),
                englishName = englishName.trim().ifBlank { persianName.trim() },
                descriptionFa = descriptionFa.trim(),
                descriptionEn = descriptionEn.trim(),
                defaultTarget = target.coerceIn(1, 1_000_000),
                isCustom = true,
                sortOrder = 1_000,
                createdAt = System.currentTimeMillis(),
            ),
        )
        counterDao.insertIfMissing(
            CounterStateEntity(
                dhikrId = id,
                target = target.coerceIn(1, 1_000_000),
            ),
        )
        id
    }

    suspend fun updateCustom(
        id: String,
        arabicName: String,
        persianName: String,
        englishName: String,
        descriptionFa: String,
        descriptionEn: String,
        target: Int,
    ): Boolean = database.withTransaction {
        val existing = dhikrDao.getById(id) ?: return@withTransaction false
        if (!existing.isCustom) return@withTransaction false
        val safeTarget = target.coerceIn(1, 1_000_000)
        dhikrDao.upsert(
            existing.copy(
                arabicName = arabicName.trim(),
                persianName = persianName.trim(),
                englishName = englishName.trim().ifBlank { persianName.trim() },
                descriptionFa = descriptionFa.trim(),
                descriptionEn = descriptionEn.trim(),
                defaultTarget = safeTarget,
            ),
        )
        counterDao.updateTarget(id, safeTarget, System.currentTimeMillis())
        true
    }

    suspend fun archiveCustom(id: String): Boolean = database.withTransaction {
        val existing = dhikrDao.getById(id) ?: return@withTransaction false
        if (!existing.isCustom) return@withTransaction false
        dhikrDao.archiveCustom(id)
        if (preferences.settings.first().selectedDhikrId == id) {
            preferences.setSelectedDhikr(DefaultDhikrs.SALAWAT_ID)
        }
        true
    }

    suspend fun setDefaultTarget(id: String, target: Int) {
        dhikrDao.updateDefaultTarget(id, target.coerceIn(1, 1_000_000))
    }
}
