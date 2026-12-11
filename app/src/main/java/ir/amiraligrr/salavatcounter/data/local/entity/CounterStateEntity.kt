package ir.amiraligrr.salavatcounter.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "counter_states")
data class CounterStateEntity(
    @PrimaryKey val dhikrId: String,
    val count: Int = 0,
    val target: Int = 33,
    val startedAt: Long = System.currentTimeMillis(),
    val lastUpdatedAt: Long = System.currentTimeMillis(),
    val lastIncrementEpochDay: Long? = null,
    val targetReachedAt: Long? = null,
)
