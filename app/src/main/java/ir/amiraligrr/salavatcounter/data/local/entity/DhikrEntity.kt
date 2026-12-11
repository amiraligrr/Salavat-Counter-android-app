package ir.amiraligrr.salavatcounter.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "dhikrs",
    indices = [Index("sortOrder"), Index("isArchived")],
)
data class DhikrEntity(
    @PrimaryKey val id: String,
    val arabicName: String,
    val persianName: String,
    val englishName: String,
    val descriptionFa: String,
    val descriptionEn: String,
    val defaultTarget: Int,
    val isCustom: Boolean = false,
    val sortOrder: Int = 0,
    val createdAt: Long = System.currentTimeMillis(),
    val isArchived: Boolean = false,
)
