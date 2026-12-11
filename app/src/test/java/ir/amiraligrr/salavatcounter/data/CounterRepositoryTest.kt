package ir.amiraligrr.salavatcounter.data

import android.app.Application
import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import ir.amiraligrr.salavatcounter.data.local.AppDatabase
import ir.amiraligrr.salavatcounter.data.local.entity.DhikrEntity
import ir.amiraligrr.salavatcounter.data.local.entity.SessionEntity
import ir.amiraligrr.salavatcounter.data.local.seed.DefaultDhikrs
import ir.amiraligrr.salavatcounter.data.repository.CounterRepository
import ir.amiraligrr.salavatcounter.data.repository.GoalRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], application = Application::class)
class CounterRepositoryTest {
    private lateinit var database: AppDatabase
    private lateinit var repository: CounterRepository
    private val salawat = DefaultDhikrs.all.first()
    private val day = 20_000L

    @Before
    fun setUp() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        database = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        repository = CounterRepository(database)
        database.dhikrDao().upsert(salawat)
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun `increment is persisted atomically to the counter and daily total`() = runBlocking {
        val first = repository.increment(salawat.id, now = 1_000, epochDay = day)
        val second = repository.increment(salawat.id, now = 1_001, epochDay = day)
        assertEquals(1, first.count)
        assertEquals(2, second.count)
        assertEquals(2, repository.getState(salawat.id)?.count)
        assertEquals(2, database.dailyCountDao().totalForDay(day))
        assertFalse(first.justReachedTarget)
    }

    @Test
    fun `target completion fires only on the crossing increment`() = runBlocking {
        repository.setTarget(salawat.id, 3, now = 1_000)
        val results = (1..4).map { index ->
            repository.increment(salawat.id, now = index.toLong(), epochDay = day)
        }
        assertFalse(results[0].justReachedTarget)
        assertFalse(results[1].justReachedTarget)
        assertTrue(results[2].justReachedTarget)
        assertFalse(results[3].justReachedTarget)
        assertTrue(repository.getState(salawat.id)!!.isTargetReached)
    }

    @Test
    fun `undo decrements the same day bucket and never goes below zero`() = runBlocking {
        repeat(3) { repository.increment(salawat.id, now = 1_000L + it, epochDay = day) }
        repository.undo(salawat.id, now = 2_000)
        assertEquals(2, repository.getState(salawat.id)?.count)
        assertEquals(2, database.dailyCountDao().totalForDay(day))
        repeat(5) { repository.undo(salawat.id, now = 3_000L + it) }
        assertEquals(0, repository.getState(salawat.id)?.count)
        assertEquals(0, database.dailyCountDao().totalForDay(day))
    }

    @Test
    fun `undo uses the day of the most recent increment`() = runBlocking {
        repository.increment(salawat.id, now = 1_000, epochDay = day - 1)
        repository.increment(salawat.id, now = 2_000, epochDay = day)
        repository.undo(salawat.id, now = 3_000)
        assertEquals(1, database.dailyCountDao().totalForDay(day - 1))
        assertEquals(0, database.dailyCountDao().totalForDay(day))
    }

    @Test
    fun `reset archives a session and preserves daily statistics`() = runBlocking {
        repository.setTarget(salawat.id, 3, now = 1_000)
        repeat(3) { repository.increment(salawat.id, now = 1_000L + it, epochDay = day) }
        val session = repository.resetSession(salawat.id, now = 5_000)
        assertNotNull(session)
        assertEquals(3, session?.count)
        assertTrue(session?.completed == true)
        assertEquals(0, repository.getState(salawat.id)?.count)
        assertEquals(3, database.dailyCountDao().totalForDay(day))
        assertEquals(1, database.sessionDao().getAll().size)
        assertNull(repository.resetSession(salawat.id, now = 6_000))
    }

    @Test
    fun `rapid concurrent increments are not lost`() = runBlocking {
        coroutineScope {
            repeat(50) { index ->
                launch(Dispatchers.IO) {
                    repository.increment(salawat.id, now = index.toLong(), epochDay = day)
                }
            }
        }
        assertEquals(50, repository.getState(salawat.id)?.count)
        assertEquals(50, database.dailyCountDao().totalForDay(day))
    }

    @Test
    fun `counter survives database close and reopen`() = runBlocking {
        database.close()
        val context = ApplicationProvider.getApplicationContext<Context>()
        val name = "counter-persistence-${System.nanoTime()}.db"
        context.deleteDatabase(name)
        val fileDb = Room.databaseBuilder(context, AppDatabase::class.java, name)
            .allowMainThreadQueries()
            .build()
        try {
            fileDb.dhikrDao().upsert(salawat)
            val fileRepository = CounterRepository(fileDb)
            repeat(7) { fileRepository.increment(salawat.id, now = it.toLong(), epochDay = day) }
            fileDb.close()

            val reopened = Room.databaseBuilder(context, AppDatabase::class.java, name)
                .allowMainThreadQueries()
                .build()
            try {
                val restored = CounterRepository(reopened).getState(salawat.id)
                assertEquals(7, restored?.count)
                assertEquals(day, restored?.lastIncrementEpochDay)
                assertEquals(7, reopened.dailyCountDao().totalForDay(day))
            } finally {
                reopened.close()
            }
        } finally {
            context.deleteDatabase(name)
        }
    }
}

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], application = Application::class)
class DatabaseCrudTest {
    private lateinit var database: AppDatabase

    @Before
    fun setUp() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        database = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun `dhikr insert update archive and query work together`() = runBlocking {
        val custom = DhikrEntity(
            id = "custom-test",
            arabicName = "ذكر",
            persianName = "ذکر",
            englishName = "Dhikr",
            descriptionFa = "",
            descriptionEn = "",
            defaultTarget = 33,
            isCustom = true,
        )
        database.dhikrDao().upsert(DefaultDhikrs.all.first())
        database.dhikrDao().upsert(custom)
        assertEquals(2, database.dhikrDao().getActiveOnce().size)
        database.dhikrDao().upsert(custom.copy(persianName = "ذکر ویرایش‌شده", defaultTarget = 100))
        assertEquals("ذکر ویرایش‌شده", database.dhikrDao().getById("custom-test")?.persianName)
        database.dhikrDao().archiveCustom("custom-test")
        assertEquals(1, database.dhikrDao().getActiveOnce().size)
        assertEquals(true, database.dhikrDao().getById("custom-test")?.isArchived)
    }

    @Test
    fun `session insert query and delete work`() = runBlocking {
        val entity = SessionEntity(
            dhikrId = "salawat",
            dhikrArabicName = "صلوات",
            dhikrPersianName = "صلوات",
            dhikrEnglishName = "Salawat",
            startedAt = 1_000,
            endedAt = 61_000,
            count = 33,
            target = 33,
            completed = true,
        )
        val id = database.sessionDao().insert(entity)
        assertEquals(1, database.sessionDao().getAll().size)
        assertEquals(33, database.sessionDao().getAll().first().count)
        database.sessionDao().deleteById(id)
        assertEquals(0, database.sessionDao().getAll().size)
    }

    @Test
    fun `goals upsert and disable`() = runBlocking {
        val goals = GoalRepository(database)
        goals.ensureDefaultGoal()
        val initial = goals.getOverallGoal()
        assertEquals(GoalRepository.DEFAULT_GOAL, initial?.target)
        assertTrue(initial?.enabled == true)
        goals.setOverallGoal(250, enabled = false)
        val updated = goals.getOverallGoal()
        assertEquals(250, updated?.target)
        assertFalse(updated?.enabled == true)
        goals.setDhikrGoal("salawat", 33, enabled = true)
        assertEquals(2, goals.getAllGoals().size)
    }
}
