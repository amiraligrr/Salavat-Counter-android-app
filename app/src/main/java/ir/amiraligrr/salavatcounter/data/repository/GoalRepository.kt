package ir.amiraligrr.salavatcounter.data.repository

import ir.amiraligrr.salavatcounter.data.local.AppDatabase
import ir.amiraligrr.salavatcounter.data.local.entity.GoalEntity
import ir.amiraligrr.salavatcounter.data.mapper.toDomain
import ir.amiraligrr.salavatcounter.domain.model.Goal
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class GoalRepository(
    private val database: AppDatabase,
) {
    private val goalDao = database.goalDao()

    fun observeGoals(): Flow<List<Goal>> =
        goalDao.observeAll().map { goals -> goals.map(GoalEntity::toDomain) }

    suspend fun ensureDefaultGoal() {
        if (goalDao.getById(OVERALL_GOAL_ID) == null) {
            goalDao.upsert(
                GoalEntity(
                    id = OVERALL_GOAL_ID,
                    dhikrId = null,
                    target = DEFAULT_GOAL,
                    enabled = true,
                ),
            )
        }
    }

    suspend fun setOverallGoal(target: Int, enabled: Boolean) {
        goalDao.upsert(
            GoalEntity(
                id = OVERALL_GOAL_ID,
                dhikrId = null,
                target = target.coerceIn(1, 1_000_000),
                enabled = enabled,
                updatedAt = System.currentTimeMillis(),
            ),
        )
    }

    suspend fun setDhikrGoal(dhikrId: String, target: Int, enabled: Boolean) {
        goalDao.upsert(
            GoalEntity(
                id = dhikrGoalId(dhikrId),
                dhikrId = dhikrId,
                target = target.coerceIn(1, 1_000_000),
                enabled = enabled,
                updatedAt = System.currentTimeMillis(),
            ),
        )
    }

    suspend fun disableDhikrGoal(dhikrId: String) {
        val existing = goalDao.getById(dhikrGoalId(dhikrId)) ?: return
        goalDao.upsert(existing.copy(enabled = false, updatedAt = System.currentTimeMillis()))
    }

    suspend fun deleteDhikrGoal(dhikrId: String) {
        goalDao.deleteById(dhikrGoalId(dhikrId))
    }

    suspend fun getOverallGoal(): Goal? = goalDao.getById(OVERALL_GOAL_ID)?.toDomain()

    suspend fun getAllGoals(): List<Goal> = goalDao.getAll().map { it.toDomain() }

    companion object {
        const val OVERALL_GOAL_ID = "overall"
        const val DEFAULT_GOAL = 100
        fun dhikrGoalId(dhikrId: String): String = "goal-$dhikrId"
    }
}
