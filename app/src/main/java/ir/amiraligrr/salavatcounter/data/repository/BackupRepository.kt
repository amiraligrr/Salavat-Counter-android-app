package ir.amiraligrr.salavatcounter.data.repository

import ir.amiraligrr.salavatcounter.core.AppSettings
import ir.amiraligrr.salavatcounter.data.local.AppDatabase
import ir.amiraligrr.salavatcounter.data.local.entity.AchievementEntity
import androidx.room.withTransaction
import ir.amiraligrr.salavatcounter.data.local.entity.CounterStateEntity
import ir.amiraligrr.salavatcounter.data.local.entity.DailyCountEntity
import ir.amiraligrr.salavatcounter.data.local.entity.DhikrEntity
import ir.amiraligrr.salavatcounter.data.local.entity.GoalEntity
import ir.amiraligrr.salavatcounter.data.local.entity.SessionEntity
import ir.amiraligrr.salavatcounter.data.local.seed.DefaultDhikrs
import ir.amiraligrr.salavatcounter.data.preferences.UserPreferences
import java.time.Instant
import java.time.ZoneId
import kotlinx.coroutines.flow.first
import org.json.JSONArray
import org.json.JSONObject

class BackupRepository(
    private val database: AppDatabase,
    private val preferences: UserPreferences,
) {
    suspend fun createBackupJson(): String {
        val settings = preferences.settings.first()
        val root = JSONObject()
        root.put("format", BACKUP_FORMAT)
        root.put("version", BACKUP_VERSION)
        root.put("createdAt", System.currentTimeMillis())

        root.put("dhikrs", JSONArray().apply {
            database.dhikrDao().allOnce().forEach { dhikr -> put(dhikr.toJson()) }
        })
        root.put("counters", JSONArray().apply {
            database.counterDao().getAllStates().forEach { state -> put(state.toJson()) }
        })
        root.put("dailyCounts", JSONArray().apply {
            database.dailyCountDao().getAllOnce().forEach { entry -> put(entry.toJson()) }
        })
        root.put("sessions", JSONArray().apply {
            database.sessionDao().getAll().forEach { session -> put(session.toJson()) }
        })
        root.put("goals", JSONArray().apply {
            database.goalDao().getAll().forEach { goal -> put(goal.toJson()) }
        })
        root.put("achievements", JSONArray().apply {
            database.achievementDao().getAll().forEach { achievement -> put(achievement.toJson()) }
        })
        root.put("settings", settings.toSafeJson())
        return root.toString(2)
    }

    /**
     * Restores data transactionally. Premium entitlement is intentionally never restored from a
     * file: it can only be granted by a verified store purchase.
     */
    suspend fun restoreBackup(json: String): Result<Unit> = runCatching {
        val root = JSONObject(json)
        require(root.optString("format") == BACKUP_FORMAT)
        require(root.optInt("version", -1) == BACKUP_VERSION)
        val dhikrs = root.getJSONArray("dhikrs").mapObjects(::dhikrFromJson)
        require(dhikrs.isNotEmpty())
        val counters = root.optJSONArray("counters")?.mapObjects(::counterFromJson).orEmpty()
        val daily = root.optJSONArray("dailyCounts")?.mapObjects(::dailyFromJson).orEmpty()
        val sessions = root.optJSONArray("sessions")?.mapObjects(::sessionFromJson).orEmpty()
        val goals = root.optJSONArray("goals")?.mapObjects(::goalFromJson).orEmpty()
        val achievements = root.optJSONArray("achievements")?.mapObjects(::achievementFromJson).orEmpty()
        val restoredSettings = root.optJSONObject("settings")?.toSettings()

        database.withTransaction {
            database.dhikrDao().deleteAll()
            database.counterDao().deleteAll()
            database.dailyCountDao().deleteAll()
            database.sessionDao().deleteAll()
            database.goalDao().deleteAll()
            database.achievementDao().deleteAll()

            database.dhikrDao().insertAll(dhikrs)
            if (counters.isNotEmpty()) database.counterDao().insertAll(counters)
            if (daily.isNotEmpty()) database.dailyCountDao().insertAll(daily)
            if (sessions.isNotEmpty()) database.sessionDao().insertAll(sessions)
            if (goals.isNotEmpty()) database.goalDao().upsertAll(goals)
            if (achievements.isNotEmpty()) database.achievementDao().upsertAll(achievements)
        }

        // Ensure a restored install still has every built-in dhikr and counter.
        DefaultDhikrs.all.forEach { builtIn ->
            if (dhikrs.none { it.id == builtIn.id }) {
                database.dhikrDao().upsert(builtIn)
            }
            database.counterDao().insertIfMissing(
                CounterStateEntity(dhikrId = builtIn.id, target = builtIn.defaultTarget),
            )
        }
        restoredSettings?.let { preferences.restoreSettings(it) }
        preferences.setSelectedDhikr(
            restoredSettings?.selectedDhikrId?.takeIf { id -> dhikrs.any { it.id == id } }
                ?: DefaultDhikrs.SALAWAT_ID,
        )
    }

    suspend fun exportSessionsCsv(persian: Boolean): String {
        val sessions = database.sessionDao().getAll()
        val header = "dhikr,count,target,completed,started_at,ended_at,duration_minutes\n"
        val body = sessions.joinToString(separator = "\n") { session ->
            val name = if (persian) session.dhikrPersianName else session.dhikrEnglishName
            val duration = ((session.endedAt - session.startedAt).coerceAtLeast(0) / 60_000)
            listOf(
                name,
                session.count.toString(),
                session.target.toString(),
                session.completed.toString(),
                Instant.ofEpochMilli(session.startedAt).atZone(ZoneId.systemDefault()).toString(),
                Instant.ofEpochMilli(session.endedAt).atZone(ZoneId.systemDefault()).toString(),
                duration.toString(),
            ).joinToString(",") { escapeCsv(it) }
        }
        return header + body
    }

    private fun escapeCsv(value: String): String = "\"${value.replace("\"", "\"\"")}\""

    private fun <T> JSONArray.mapObjects(mapper: (JSONObject) -> T): List<T> =
        (0 until length()).map { index -> mapper(getJSONObject(index)) }

    private fun DhikrEntity.toJson() = JSONObject().apply {
        put("id", id)
        put("arabicName", arabicName)
        put("persianName", persianName)
        put("englishName", englishName)
        put("descriptionFa", descriptionFa)
        put("descriptionEn", descriptionEn)
        put("defaultTarget", defaultTarget)
        put("isCustom", isCustom)
        put("sortOrder", sortOrder)
        put("createdAt", createdAt)
        put("isArchived", isArchived)
    }

    private fun CounterStateEntity.toJson() = JSONObject().apply {
        put("dhikrId", dhikrId)
        put("count", count)
        put("target", target)
        put("startedAt", startedAt)
        put("lastUpdatedAt", lastUpdatedAt)
        lastIncrementEpochDay?.let { put("lastIncrementEpochDay", it) }
        targetReachedAt?.let { put("targetReachedAt", it) }
    }

    private fun DailyCountEntity.toJson() = JSONObject().apply {
        put("dhikrId", dhikrId)
        put("epochDay", epochDay)
        put("count", count)
    }

    private fun SessionEntity.toJson() = JSONObject().apply {
        put("dhikrId", dhikrId)
        put("dhikrArabicName", dhikrArabicName)
        put("dhikrPersianName", dhikrPersianName)
        put("dhikrEnglishName", dhikrEnglishName)
        put("startedAt", startedAt)
        put("endedAt", endedAt)
        put("count", count)
        put("target", target)
        put("completed", completed)
    }

    private fun GoalEntity.toJson() = JSONObject().apply {
        put("id", id)
        dhikrId?.let { put("dhikrId", it) }
        put("target", target)
        put("enabled", enabled)
        put("updatedAt", updatedAt)
    }

    private fun AchievementEntity.toJson() = JSONObject().apply {
        put("id", id)
        put("unlockedAt", unlockedAt)
    }

    private fun AppSettings.toSafeJson() = JSONObject().apply {
        put("theme", themeMode.name)
        put("themeStyle", themeStyle.name)
        put("language", language.name)
        put("sound", soundEnabled)
        put("haptics", hapticsEnabled)
        put("animations", animationsEnabled)
        put("counterStyle", counterStyle.name)
        put("counterNotification", counterNotificationEnabled)
        put("reminderEnabled", reminderEnabled)
        put("reminderMinutes", reminderMinutes)
        put("defaultTarget", defaultTarget)
        selectedDhikrId?.let { put("selectedDhikrId", it) }
    }

    private fun JSONObject.toSettings(): AppSettings = AppSettings(
        themeMode = runCatching { ir.amiraligrr.salavatcounter.core.ThemeMode.valueOf(optString("theme")) }
            .getOrDefault(ir.amiraligrr.salavatcounter.core.ThemeMode.DARK),
        language = runCatching { ir.amiraligrr.salavatcounter.core.LanguageOption.valueOf(optString("language")) }
            .getOrDefault(ir.amiraligrr.salavatcounter.core.LanguageOption.SYSTEM),
        themeStyle = runCatching {
            ir.amiraligrr.salavatcounter.core.ThemeStyle.valueOf(optString("themeStyle"))
        }.getOrDefault(ir.amiraligrr.salavatcounter.core.ThemeStyle.LUCKY_GLASS),
        soundEnabled = optBoolean("sound", false),
        hapticsEnabled = optBoolean("haptics", true),
        animationsEnabled = optBoolean("animations", true),
        counterStyle = runCatching {
            ir.amiraligrr.salavatcounter.core.CounterStyle.valueOf(optString("counterStyle"))
        }.getOrDefault(ir.amiraligrr.salavatcounter.core.CounterStyle.CIRCLE),
        counterNotificationEnabled = optBoolean("counterNotification", false),
        reminderEnabled = optBoolean("reminderEnabled", false),
        reminderMinutes = optInt("reminderMinutes", 20 * 60),
        defaultTarget = optInt("defaultTarget", 33),
        selectedDhikrId = optString("selectedDhikrId").takeIf { it.isNotBlank() },
    )

    private fun dhikrFromJson(json: JSONObject) = DhikrEntity(
        id = json.getString("id"),
        arabicName = json.optString("arabicName"),
        persianName = json.optString("persianName"),
        englishName = json.optString("englishName"),
        descriptionFa = json.optString("descriptionFa"),
        descriptionEn = json.optString("descriptionEn"),
        defaultTarget = json.optInt("defaultTarget", 33),
        isCustom = json.optBoolean("isCustom", false),
        sortOrder = json.optInt("sortOrder", 0),
        createdAt = json.optLong("createdAt", System.currentTimeMillis()),
        isArchived = json.optBoolean("isArchived", false),
    )

    private fun counterFromJson(json: JSONObject) = CounterStateEntity(
        dhikrId = json.getString("dhikrId"),
        count = json.optInt("count", 0).coerceAtLeast(0),
        target = json.optInt("target", 33).coerceIn(1, 1_000_000),
        startedAt = json.optLong("startedAt", System.currentTimeMillis()),
        lastUpdatedAt = json.optLong("lastUpdatedAt", System.currentTimeMillis()),
        lastIncrementEpochDay = json.optLong("lastIncrementEpochDay").takeIf { json.has("lastIncrementEpochDay") },
        targetReachedAt = json.optLong("targetReachedAt").takeIf { json.has("targetReachedAt") },
    )

    private fun dailyFromJson(json: JSONObject) = DailyCountEntity(
        dhikrId = json.getString("dhikrId"),
        epochDay = json.getLong("epochDay"),
        count = json.optInt("count", 0).coerceAtLeast(0),
    )

    private fun sessionFromJson(json: JSONObject) = SessionEntity(
        id = 0,
        dhikrId = json.optString("dhikrId"),
        dhikrArabicName = json.optString("dhikrArabicName"),
        dhikrPersianName = json.optString("dhikrPersianName"),
        dhikrEnglishName = json.optString("dhikrEnglishName"),
        startedAt = json.optLong("startedAt"),
        endedAt = json.optLong("endedAt"),
        count = json.optInt("count", 0).coerceAtLeast(0),
        target = json.optInt("target", 0).coerceAtLeast(0),
        completed = json.optBoolean("completed", false),
    )

    private fun goalFromJson(json: JSONObject) = GoalEntity(
        id = json.getString("id"),
        dhikrId = json.optString("dhikrId").takeIf { it.isNotBlank() },
        target = json.optInt("target", 33).coerceIn(1, 1_000_000),
        enabled = json.optBoolean("enabled", true),
        updatedAt = json.optLong("updatedAt", System.currentTimeMillis()),
    )

    private fun achievementFromJson(json: JSONObject) = AchievementEntity(
        id = json.getString("id"),
        unlockedAt = json.optLong("unlockedAt", System.currentTimeMillis()),
    )

    companion object {
        private const val BACKUP_FORMAT = "salavat-counter-backup"
        private const val BACKUP_VERSION = 1
    }
}
