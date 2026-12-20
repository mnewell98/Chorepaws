package com.example

import android.content.Context
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.SproutStepDatabase
import com.example.data.local.UserPreferencesDataStore
import com.example.data.model.ChoreEntity
import com.example.data.model.DailyProgressEntity
import com.example.data.model.DogMoodStage
import com.example.data.model.EnergyLevel
import com.example.data.model.RepeatFrequency
import com.example.data.model.TinyStepEntity
import com.example.data.model.UserPreferences
import com.example.data.repository.SproutStepRepository
import com.example.notifications.MidnightResetScheduler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File
import java.util.Calendar
import java.util.TimeZone
import java.util.UUID

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @Test
    fun `read string from context`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("ChorePaws", appName)
    }

    @Test
    fun `dog mood restarts to sad at midnight even after inactive yesterday`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = Room.inMemoryDatabaseBuilder(context, SproutStepDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        try {
            val repo = SproutStepRepository(
                dao = db.sproutStepDao(),
                prefsStore = UserPreferencesDataStore(context)
            )
            val today = Calendar.getInstance().apply {
                set(2026, Calendar.DECEMBER, 13, 0, 0, 0)
            }
            val history = listOf(
                DailyProgressEntity(dateKey = "2026-12-11", stepsCompleted = 3),
                DailyProgressEntity(dateKey = "2026-12-12", stepsCompleted = 0)
            )
            val (stage, score) = repo.computeDogMood(history, UserPreferences(), now = today)
            assertEquals(DogMoodStage.SAD, stage)
            assertEquals(30, score)
        } finally {
            db.close()
        }
    }

    @Test
    fun `syncDailyResetIfNeeded resets chores based on repeat schedule`() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = Room.inMemoryDatabaseBuilder(context, SproutStepDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        try {
            val dao = db.sproutStepDao()
            val repo = SproutStepRepository(
                dao = dao,
                prefsStore = UserPreferencesDataStore(context)
            )

            val dailyId = dao.insertChoreWithSteps(
                ChoreEntity(
                    title = "Daily Chore",
                    category = "Home",
                    iconKey = "home",
                    energyLevel = EnergyLevel.LOW.name,
                    repeatFrequency = RepeatFrequency.DAILY.name,
                    lastResetDateKey = "2026-12-12"
                ),
                listOf(TinyStepEntity(choreId = 0, description = "Step", isCompleted = true))
            )

            val weeklyId = dao.insertChoreWithSteps(
                ChoreEntity(
                    title = "Weekly Chore",
                    category = "Home",
                    iconKey = "home",
                    energyLevel = EnergyLevel.LOW.name,
                    repeatFrequency = RepeatFrequency.WEEKLY.name,
                    lastResetDateKey = "2026-12-12"
                ),
                listOf(TinyStepEntity(choreId = 0, description = "Step", isCompleted = true))
            )

            val dec13 = Calendar.getInstance().apply {
                set(2026, Calendar.DECEMBER, 13, 0, 0, 5)
            }
            repo.syncDailyResetIfNeeded(now = dec13)

            assertFalse(dao.getStepsForChore(dailyId).first().isCompleted)
            assertEquals("2026-12-13", dao.getChoreById(dailyId)?.lastResetDateKey)
            assertTrue(dao.getStepsForChore(weeklyId).first().isCompleted)

            val dec19 = Calendar.getInstance().apply {
                set(2026, Calendar.DECEMBER, 19, 0, 0, 5)
            }
            repo.syncDailyResetIfNeeded(now = dec19)
            assertFalse(dao.getStepsForChore(weeklyId).first().isCompleted)
            assertEquals("2026-12-19", dao.getChoreById(weeklyId)?.lastResetDateKey)
        } finally {
            db.close()
        }
    }

    @Test
    fun `onboarding migration welcomes fresh installs and preserves completed upgrades`() = runBlocking {
        val freshStore = isolatedStore()
        assertFalse(freshStore.getPreferencesOnce().hasSeenOnboarding)
        freshStore.initializeOnboarding(hasSeededInitialData = false)
        assertFalse(freshStore.getPreferencesOnce().hasSeenOnboarding)

        val upgradedStore = isolatedStore()
        upgradedStore.markInitialSeeded()
        upgradedStore.initializeOnboarding(hasSeededInitialData = true)
        assertTrue(upgradedStore.getPreferencesOnce().hasSeenOnboarding)

        freshStore.markInitialSeeded()
        freshStore.initializeOnboarding(hasSeededInitialData = true)
        assertFalse(freshStore.getPreferencesOnce().hasSeenOnboarding)
    }

    @Test
    fun `midnight reset delay respects daylight saving transition`() {
        val newYork = TimeZone.getTimeZone("America/New_York")
        val beforeSpringForward = Calendar.getInstance(newYork).apply {
            set(2026, Calendar.MARCH, 8, 0, 30, 0)
            set(Calendar.MILLISECOND, 0)
        }

        assertEquals(81_002_000L, MidnightResetScheduler.millisUntilNextMidnight(beforeSpringForward))
    }

    private fun isolatedStore(): UserPreferencesDataStore {
        val base = ApplicationProvider.getApplicationContext<Context>()
        val file = File(base.cacheDir, "preferences-test-${UUID.randomUUID()}.preferences_pb")
        file.parentFile?.mkdirs()
        val store = PreferenceDataStoreFactory.create(
            scope = CoroutineScope(SupervisorJob() + Dispatchers.IO),
            produceFile = { file }
        )
        return UserPreferencesDataStore(store)
    }
}
