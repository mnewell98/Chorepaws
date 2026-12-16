package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.SproutStepDatabase
import com.example.data.local.UserPreferencesDataStore
import com.example.data.model.CompanionBreed
import com.example.data.repository.SproutStepRepository
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.util.concurrent.atomic.AtomicInteger

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class SproutStepRepositoryWidgetSyncTest {

    @Test
    fun registeringWidgetSyncAfterRepositoryCreationKeepsCompanionUpdatesInSync() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val database = Room.inMemoryDatabaseBuilder(context, SproutStepDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        try {
            val repository = SproutStepRepository(
                dao = database.sproutStepDao(),
                prefsStore = UserPreferencesDataStore(context)
            )
            val syncCount = AtomicInteger()

            repository.registerWidgetSyncCallback {
                syncCount.incrementAndGet()
            }
            repository.setCompanionBreed(CompanionBreed.NALA)

            assertEquals(1, syncCount.get())
        } finally {
            database.close()
        }
    }
}
