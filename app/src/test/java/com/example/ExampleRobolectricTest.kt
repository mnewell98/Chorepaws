package com.example

import android.content.Context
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
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.util.Calendar

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @Test
    fun `read string from context`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("Pawgress", appName)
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
}
