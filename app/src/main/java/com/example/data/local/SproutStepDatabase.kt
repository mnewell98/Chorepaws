package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.data.model.ChoreEntity
import com.example.data.model.CustomTemplateEntity
import com.example.data.model.CustomTemplateStepEntity
import com.example.data.model.DailyProgressEntity
import com.example.data.model.TinyStepEntity
import com.example.data.model.UnlockedRewardEntity

@Database(
    entities = [
        ChoreEntity::class,
        TinyStepEntity::class,
        DailyProgressEntity::class,
        UnlockedRewardEntity::class,
        CustomTemplateEntity::class,
        CustomTemplateStepEntity::class
    ],
    version = 3,
    exportSchema = false
)
abstract class SproutStepDatabase : RoomDatabase() {
    abstract fun sproutStepDao(): SproutStepDao

    companion object {
        @Volatile
        private var INSTANCE: SproutStepDatabase? = null

        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "ALTER TABLE chores ADD COLUMN repeatFrequency TEXT NOT NULL DEFAULT 'DAILY'"
                )
                db.execSQL(
                    "ALTER TABLE chores ADD COLUMN lastResetDateKey TEXT NOT NULL DEFAULT ''"
                )
            }
        }

        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `custom_templates` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `title` TEXT NOT NULL,
                        `category` TEXT NOT NULL,
                        `iconKey` TEXT NOT NULL,
                        `energyLevel` TEXT NOT NULL,
                        `repeatFrequency` TEXT NOT NULL DEFAULT 'DAILY',
                        `encouragingNote` TEXT NOT NULL,
                        `createdAtMillis` INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `custom_template_steps` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `templateId` INTEGER NOT NULL,
                        `description` TEXT NOT NULL,
                        `durationHint` TEXT NOT NULL,
                        `stepOrder` INTEGER NOT NULL,
                        FOREIGN KEY(`templateId`) REFERENCES `custom_templates`(`id`) ON DELETE CASCADE
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS `index_custom_template_steps_templateId` ON `custom_template_steps` (`templateId`)"
                )
            }
        }

        fun getInstance(context: Context): SproutStepDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    SproutStepDatabase::class.java,
                    "sproutstep_db"
                )
                    .addMigrations(MIGRATION_1_2, MIGRATION_2_3)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
