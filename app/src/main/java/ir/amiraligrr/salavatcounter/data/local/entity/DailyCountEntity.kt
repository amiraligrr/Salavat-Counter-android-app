package ir.amiraligrr.salavatcounter.data.local.entity

import androidx.room.Entity
import androidx.room.Index

@Entity(
    tableName = "daily_counts",
    primaryKeys = ["dhikrId", "epochDay"],
    indices = [Index("epochDay")],
)
data class DailyCountEntity(
    val dhikrId: String,
    val epochDay: Long,
    val count: Int,
)
