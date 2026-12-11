package ir.amiraligrr.salavatcounter.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import ir.amiraligrr.salavatcounter.data.local.dao.AchievementDao
import ir.amiraligrr.salavatcounter.data.local.dao.CounterDao
import ir.amiraligrr.salavatcounter.data.local.dao.DailyCountDao
import ir.amiraligrr.salavatcounter.data.local.dao.DhikrDao
import ir.amiraligrr.salavatcounter.data.local.dao.GoalDao
import ir.amiraligrr.salavatcounter.data.local.dao.SessionDao
import ir.amiraligrr.salavatcounter.data.local.entity.AchievementEntity
import ir.amiraligrr.salavatcounter.data.local.entity.CounterStateEntity
import ir.amiraligrr.salavatcounter.data.local.entity.DailyCountEntity
import ir.amiraligrr.salavatcounter.data.local.entity.DhikrEntity
import ir.amiraligrr.salavatcounter.data.local.entity.GoalEntity
import ir.amiraligrr.salavatcounter.data.local.entity.SessionEntity

@Database(
    entities = [
        DhikrEntity::class,
        CounterStateEntity::class,
        DailyCountEntity::class,
        SessionEntity::class,
        GoalEntity::class,
        AchievementEntity::class,
    ],
    version = 1,
    exportSchema = true,
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun dhikrDao(): DhikrDao
    abstract fun counterDao(): CounterDao
    abstract fun dailyCountDao(): DailyCountDao
    abstract fun sessionDao(): SessionDao
    abstract fun goalDao(): GoalDao
    abstract fun achievementDao(): AchievementDao

    companion object {
        private const val DATABASE_NAME = "salavat_counter.db"

        // Keep migrations explicit. When the schema changes, add a Migration here instead of
        // falling back to destructive migration so a user's counting history is never lost.
        val ALL_MIGRATIONS: Array<Migration> = emptyArray()

        @Volatile
        private var instance: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase =
            instance ?: synchronized(this) {
                instance ?: build(context.applicationContext).also { instance = it }
            }

        fun build(context: Context): AppDatabase =
            Room.databaseBuilder(context, AppDatabase::class.java, DATABASE_NAME)
                .addMigrations(*ALL_MIGRATIONS)
                .build()
    }
}
