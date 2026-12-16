package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.example.data.model.ChoreEntity
import com.example.data.model.ChoreWithSteps
import com.example.data.model.CustomTemplateEntity
import com.example.data.model.CustomTemplateStepEntity
import com.example.data.model.CustomTemplateWithSteps
import com.example.data.model.DailyProgressEntity
import com.example.data.model.TinyStepEntity
import com.example.data.model.UnlockedRewardEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface SproutStepDao {
    @Transaction
    @Query("SELECT * FROM chores WHERE isArchived = 0 ORDER BY sortOrder ASC, createdAtMillis ASC")
    fun observeActiveChoresWithSteps(): Flow<List<ChoreWithSteps>>

    @Transaction
    @Query("SELECT * FROM chores WHERE isArchived = 0 ORDER BY sortOrder ASC, createdAtMillis ASC")
    suspend fun getActiveChoresWithStepsOnce(): List<ChoreWithSteps>

    @Query("SELECT COUNT(*) FROM chores")
    suspend fun getTotalChoreCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertChore(chore: ChoreEntity): Long

    @Update
    suspend fun updateChore(chore: ChoreEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSteps(steps: List<TinyStepEntity>)

    @Update
    suspend fun updateStep(step: TinyStepEntity)

    @Query("DELETE FROM tiny_steps WHERE id IN (:stepIds)")
    suspend fun deleteStepsByIds(stepIds: List<Long>)

    @Transaction
    suspend fun insertChoreWithSteps(chore: ChoreEntity, steps: List<TinyStepEntity>): Long {
        val choreId = insertChore(chore)
        if (steps.isNotEmpty()) {
            insertSteps(steps.mapIndexed { index, step ->
                step.copy(choreId = choreId, stepOrder = index)
            })
        }
        return choreId
    }

    @Transaction
    suspend fun updateChoreWithSteps(
        chore: ChoreEntity,
        steps: List<TinyStepEntity>,
        removedStepIds: List<Long>
    ) {
        updateChore(chore)
        if (removedStepIds.isNotEmpty()) {
            deleteStepsByIds(removedStepIds)
        }
        val toUpdate = steps.filter { it.id > 0L }
        val toInsert = steps.filter { it.id == 0L }
        toUpdate.forEach { updateStep(it) }
        if (toInsert.isNotEmpty()) {
            insertSteps(toInsert)
        }
    }

    @Query("SELECT * FROM chores WHERE id = :choreId LIMIT 1")
    suspend fun getChoreById(choreId: Long): ChoreEntity?

    @Query("SELECT * FROM tiny_steps WHERE id = :stepId LIMIT 1")
    suspend fun getStepById(stepId: Long): TinyStepEntity?

    @Query("SELECT * FROM tiny_steps WHERE choreId = :choreId")
    suspend fun getStepsForChore(choreId: Long): List<TinyStepEntity>

    @Query("UPDATE tiny_steps SET isCompleted = :isCompleted, completedAtMillis = :completedAtMillis WHERE id = :stepId")
    suspend fun updateStepCompletion(stepId: Long, isCompleted: Boolean, completedAtMillis: Long?)

    @Query("UPDATE tiny_steps SET isCompleted = 0, completedAtMillis = NULL WHERE choreId = :choreId")
    suspend fun resetStepsForChore(choreId: Long)

    @Query("UPDATE chores SET repeatFrequency = :repeatFrequency WHERE id = :choreId")
    suspend fun updateChoreRepeatFrequency(choreId: Long, repeatFrequency: String)

    @Query("UPDATE chores SET lastResetDateKey = :lastResetDateKey WHERE id = :choreId")
    suspend fun updateChoreLastResetDate(choreId: Long, lastResetDateKey: String)

    @Transaction
    suspend fun resetChoreForNewCycle(choreId: Long, resetDateKey: String) {
        resetStepsForChore(choreId)
        updateChoreLastResetDate(choreId, resetDateKey)
    }

    @Query("DELETE FROM chores WHERE id = :choreId")
    suspend fun deleteChoreById(choreId: Long)

    @Transaction
    @Query("SELECT * FROM custom_templates ORDER BY createdAtMillis DESC")
    fun observeCustomTemplatesWithSteps(): Flow<List<CustomTemplateWithSteps>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCustomTemplate(template: CustomTemplateEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCustomTemplateSteps(steps: List<CustomTemplateStepEntity>)

    @Transaction
    suspend fun insertCustomTemplateWithSteps(
        template: CustomTemplateEntity,
        steps: List<CustomTemplateStepEntity>
    ): Long {
        val templateId = insertCustomTemplate(template)
        if (steps.isNotEmpty()) {
            insertCustomTemplateSteps(steps.mapIndexed { index, step ->
                step.copy(templateId = templateId, stepOrder = index)
            })
        }
        return templateId
    }

    @Query("DELETE FROM custom_templates WHERE id = :templateId")
    suspend fun deleteCustomTemplateById(templateId: Long)

    @Query("SELECT * FROM daily_progress ORDER BY dateKey DESC")
    fun observeAllDailyProgress(): Flow<List<DailyProgressEntity>>

    @Query("SELECT * FROM daily_progress ORDER BY dateKey DESC")
    suspend fun getAllDailyProgressOnce(): List<DailyProgressEntity>

    @Query("SELECT * FROM daily_progress WHERE dateKey = :dateKey LIMIT 1")
    fun observeDailyProgress(dateKey: String): Flow<DailyProgressEntity?>

    @Query("SELECT * FROM daily_progress WHERE dateKey = :dateKey LIMIT 1")
    suspend fun getDailyProgressOnce(dateKey: String): DailyProgressEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertDailyProgress(progress: DailyProgressEntity)

    @Query("SELECT * FROM unlocked_rewards ORDER BY unlockedAtMillis DESC")
    fun observeUnlockedRewards(): Flow<List<UnlockedRewardEntity>>

    @Query("SELECT * FROM unlocked_rewards ORDER BY unlockedAtMillis DESC")
    suspend fun getUnlockedRewardsOnce(): List<UnlockedRewardEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReward(reward: UnlockedRewardEntity): Long
}
