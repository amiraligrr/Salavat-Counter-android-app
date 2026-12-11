package ir.amiraligrr.salavatcounter.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "sessions",
    indices = [Index("endedAt"), Index("dhikrId")],
)
data class SessionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val dhikrId: String,
    val dhikrArabicName: String,
    val dhikrPersianName: String,
    val dhikrEnglishName: String,
    val startedAt: Long,
    val endedAt: Long,
    val count: Int,
    val target: Int,
    val completed: Boolean,
)
