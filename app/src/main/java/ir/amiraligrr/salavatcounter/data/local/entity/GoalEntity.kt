package ir.amiraligrr.salavatcounter.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "goals",
    indices = [Index("dhikrId")],
)
data class GoalEntity(
    @PrimaryKey val id: String,
    val dhikrId: String? = null,
    val target: Int,
    val enabled: Boolean = true,
    val updatedAt: Long = System.currentTimeMillis(),
)
