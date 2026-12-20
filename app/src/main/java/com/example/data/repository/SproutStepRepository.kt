package com.example.data.repository

import android.content.Context
import com.example.data.local.SproutStepDao
import com.example.data.local.SproutStepDatabase
import com.example.data.local.UserPreferencesDataStore
import com.example.data.model.AnalyticsSummary
import com.example.data.model.ChoreEntity
import com.example.data.model.ChoreTemplate
import com.example.data.model.ChoreWithSteps
import com.example.data.model.CompanionBreed
import com.example.data.model.CustomColorSchemeConfig
import com.example.data.model.CustomCompanionConfig
import com.example.data.model.CustomTemplateEntity
import com.example.data.model.CustomTemplateStepEntity
import com.example.data.model.CustomTemplateWithSteps
import com.example.data.model.DailyCompletionStat
import com.example.data.model.DailyProgressEntity
import com.example.data.model.DarkModePreference
import com.example.data.model.DayStatusDot
import com.example.data.model.DogBondLevel
import com.example.data.model.CompanionCareAction
import com.example.data.model.DogMoodBreakdown
import com.example.data.model.DogMoodStage
import com.example.data.model.EnergyLevel
import com.example.data.model.NextTinyStepSpotlight
import com.example.data.model.ReminderWindow
import com.example.data.model.RepeatFrequency
import com.example.data.model.StarterTemplates
import com.example.data.model.StreakSummary
import com.example.data.model.ThemePalette
import com.example.data.model.TinyStepEntity
import com.example.data.model.UnlockedRewardEntity
import com.example.data.model.UserPreferences
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

data class StepCompletionOutcome(
    val stepId: Long,
    val stepDescription: String,
    val xpGained: Int,
    val treatsGained: Int,
    val choreCompleted: Boolean,
    val dailyGoalJustMet: Boolean,
    val affirmation: String
)

class SproutStepRepository(
    private val dao: SproutStepDao,
    private val prefsStore: UserPreferencesDataStore,
    initialWidgetSyncRequested: suspend () -> Unit = {}
) {
    @Volatile
    private var onWidgetSyncRequested: suspend () -> Unit = initialWidgetSyncRequested

    internal fun registerWidgetSyncCallback(callback: suspend () -> Unit) {
        onWidgetSyncRequested = callback
    }

    private val _currentDateKey = MutableStateFlow(todayDateKey())
    val currentDateKeyFlow: StateFlow<String> = _currentDateKey.asStateFlow()

    val activeChoresFlow: Flow<List<ChoreWithSteps>> = dao.observeActiveChoresWithSteps()
    val customTemplatesFlow: Flow<List<CustomTemplateWithSteps>> = dao.observeCustomTemplatesWithSteps()
    val preferencesFlow: Flow<UserPreferences> = prefsStore.preferencesFlow
    val unlockedRewardsFlow: Flow<List<UnlockedRewardEntity>> = dao.observeUnlockedRewards()
    val dailyProgressHistoryFlow: Flow<List<DailyProgressEntity>> = dao.observeAllDailyProgress()

    val todayProgressFlow: Flow<DailyProgressEntity> =
        dao.observeAllDailyProgress().combine(_currentDateKey) { history, today ->
            history.firstOrNull { it.dateKey == today } ?: DailyProgressEntity(dateKey = today)
        }

    suspend fun ensureSeeded() {
        val prefs = prefsStore.getPreferencesOnce()
        prefsStore.initializeOnboarding(prefs.hasSeededInitialData)
        val todayKey = todayDateKey()
        if (!prefs.hasSeededInitialData && dao.getTotalChoreCount() == 0) {
            val starterIds = listOf("tpl_water_hydrate", "tpl_kitchen_sink", "tpl_bedroom_rescue")
            StarterTemplates.allTemplates
                .filter { it.id in starterIds }
                .forEachIndexed { index, template ->
                    val chore = ChoreEntity(
                        title = template.title,
                        category = template.category,
                        iconKey = template.iconKey,
                        energyLevel = template.energyLevel.name,
                        sortOrder = index,
                        repeatFrequency = RepeatFrequency.DAILY.name,
                        lastResetDateKey = todayKey
                    )
                    val steps = template.steps.mapIndexed { stepIdx, step ->
                        TinyStepEntity(
                            choreId = 0,
                            description = step.description,
                            durationHint = step.durationHint,
                            stepOrder = stepIdx
                        )
                    }
                    dao.insertChoreWithSteps(chore, steps)
                }
            prefsStore.markInitialSeeded()
            onWidgetSyncRequested()
        }
    }

    suspend fun completeTinyStep(stepId: Long): StepCompletionOutcome? {
        val step = dao.getStepById(stepId) ?: return null
        if (step.isCompleted) return null

        val now = System.currentTimeMillis()
        dao.updateStepCompletion(stepId, isCompleted = true, completedAtMillis = now)

        val siblingSteps = dao.getStepsForChore(step.choreId)
        val choreCompleted = siblingSteps.isNotEmpty() && siblingSteps.all { it.isCompleted }

        val chore = dao.getChoreById(step.choreId)
        val energy = chore?.parsedEnergy() ?: EnergyLevel.LOW
        val prefs = prefsStore.getPreferencesOnce()
        val xpGained = 15 + if (choreCompleted) 25 else 0
        val treatsGained = computeTreatsForStep(energy, choreCompleted)
        prefsStore.addRewards(xpDelta = xpGained, treatsDelta = treatsGained)
        if (prefs.skippedStepId == stepId) {
            prefsStore.setSkippedStepId(null)
        }

        val todayKey = todayDateKey()
        val existingToday = dao.getDailyProgressOnce(todayKey) ?: DailyProgressEntity(dateKey = todayKey)
        val newCount = existingToday.stepsCompleted + 1
        val dailyGoalJustMet =
            existingToday.stepsCompleted < prefs.dailyStepGoal && newCount >= prefs.dailyStepGoal

        dao.upsertDailyProgress(
            existingToday.copy(
                stepsCompleted = newCount,
                xpEarned = existingToday.xpEarned + xpGained,
                isGraceDay = false
            )
        )

        onWidgetSyncRequested()

        val affirmations = StarterTemplates.positiveAffirmations
        val affirmation = affirmations[(newCount + stepId.toInt()) % affirmations.size]

        return StepCompletionOutcome(
            stepId = stepId,
            stepDescription = step.description,
            xpGained = xpGained,
            treatsGained = treatsGained,
            choreCompleted = choreCompleted,
            dailyGoalJustMet = dailyGoalJustMet,
            affirmation = affirmation
        )
    }

    suspend fun undoStepCompletion(stepId: Long): Boolean {
        val step = dao.getStepById(stepId) ?: return false
        if (!step.isCompleted) return false

        val siblingSteps = dao.getStepsForChore(step.choreId)
        val wasChoreCompleted = siblingSteps.isNotEmpty() && siblingSteps.all { it.isCompleted }

        dao.updateStepCompletion(stepId, isCompleted = false, completedAtMillis = null)

        val chore = dao.getChoreById(step.choreId)
        val energy = chore?.parsedEnergy() ?: EnergyLevel.LOW
        val xpToDeduct = 15 + if (wasChoreCompleted) 25 else 0
        val treatsToDeduct = computeTreatsForStep(energy, wasChoreCompleted)
        prefsStore.addRewards(xpDelta = -xpToDeduct, treatsDelta = -treatsToDeduct)

        val completedAt = step.completedAtMillis
        val todayKey = todayDateKey()
        if (completedAt != null) {
            val completedCal = Calendar.getInstance().apply { timeInMillis = completedAt }
            if (formatDateKey(completedCal) == todayKey) {
                val existingToday = dao.getDailyProgressOnce(todayKey)
                if (existingToday != null) {
                    dao.upsertDailyProgress(
                        existingToday.copy(
                            stepsCompleted = (existingToday.stepsCompleted - 1).coerceAtLeast(0),
                            xpEarned = (existingToday.xpEarned - xpToDeduct).coerceAtLeast(0)
                        )
                    )
                }
            }
        }

        onWidgetSyncRequested()
        return true
    }

    suspend fun toggleTinyStep(stepId: Long): StepCompletionOutcome? {
        val step = dao.getStepById(stepId) ?: return null
        return if (!step.isCompleted) {
            completeTinyStep(stepId)
        } else {
            undoStepCompletion(stepId)
            null
        }
    }

    suspend fun performCareAction(action: CompanionCareAction): Boolean {
        val todayKey = todayDateKey()
        val ok = prefsStore.recordCareAction(
            costTreats = action.costTreats,
            moodBoost = action.moodBoost,
            todayKey = todayKey
        )
        if (ok) {
            onWidgetSyncRequested()
        }
        return ok
    }

    suspend fun resetChoreSteps(choreId: Long) {
        dao.resetChoreForNewCycle(choreId, todayDateKey())
        onWidgetSyncRequested()
    }

    suspend fun updateChoreRepeatFrequency(choreId: Long, frequency: RepeatFrequency) {
        val chore = dao.getChoreById(choreId) ?: return
        dao.updateChoreRepeatFrequency(choreId, frequency.name)
        if (chore.lastResetDateKey.isBlank()) {
            dao.updateChoreLastResetDate(choreId, todayDateKey())
        }
        onWidgetSyncRequested()
    }

    suspend fun syncDailyResetIfNeeded(now: Calendar = Calendar.getInstance()): Boolean {
        val todayKey = formatDateKey(now)
        val dateChanged = _currentDateKey.value != todayKey
        if (dateChanged) {
            _currentDateKey.value = todayKey
        }

        val prefs = prefsStore.getPreferencesOnce()
        val chores = dao.getActiveChoresWithStepsOnce()
        var anyChoreReset = false

        chores.forEach { choreWithSteps ->
            val chore = choreWithSteps.chore
            val anchorKey = chore.lastResetDateKey.ifBlank {
                val createdCal = Calendar.getInstance().apply { timeInMillis = chore.createdAtMillis }
                formatDateKey(createdCal)
            }
            if (isChoreDueForReset(anchorKey, chore.parsedRepeatFrequency(), now)) {
                dao.resetChoreForNewCycle(chore.id, todayKey)
                anyChoreReset = true
                val skippedId = prefs.skippedStepId
                if (skippedId != null && choreWithSteps.steps.any { it.id == skippedId }) {
                    prefsStore.setSkippedStepId(null)
                }
            } else if (chore.lastResetDateKey.isBlank()) {
                dao.updateChoreLastResetDate(chore.id, anchorKey)
            }
        }

        if (dateChanged || anyChoreReset) {
            onWidgetSyncRequested()
        }
        return dateChanged || anyChoreReset
    }

    suspend fun deleteChore(choreId: Long) {
        dao.deleteChoreById(choreId)
        onWidgetSyncRequested()
    }

    suspend fun addChoreFromTemplate(
        template: ChoreTemplate,
        repeatFrequency: RepeatFrequency = RepeatFrequency.DAILY
    ): Long {
        val chore = ChoreEntity(
            title = template.title,
            category = template.category,
            iconKey = template.iconKey,
            energyLevel = template.energyLevel.name,
            sortOrder = dao.getTotalChoreCount(),
            repeatFrequency = repeatFrequency.name,
            lastResetDateKey = todayDateKey()
        )
        val steps = template.steps.mapIndexed { idx, step ->
            TinyStepEntity(
                choreId = 0,
                description = step.description,
                durationHint = step.durationHint,
                stepOrder = idx
            )
        }
        val id = dao.insertChoreWithSteps(chore, steps)
        onWidgetSyncRequested()
        return id
    }

    suspend fun addCustomChore(
        title: String,
        category: String,
        iconKey: String,
        energyLevel: EnergyLevel,
        stepDescriptions: List<Pair<String, String>>,
        repeatFrequency: RepeatFrequency = RepeatFrequency.DAILY
    ): Long {
        val cleanTitle = title.trim()
        val cleanSteps = stepDescriptions.filter { it.first.isNotBlank() }
        val chore = ChoreEntity(
            title = cleanTitle,
            category = category.ifBlank { "Home" },
            iconKey = iconKey,
            energyLevel = energyLevel.name,
            sortOrder = dao.getTotalChoreCount(),
            repeatFrequency = repeatFrequency.name,
            lastResetDateKey = todayDateKey()
        )
        val steps = cleanSteps.mapIndexed { idx, (desc, duration) ->
            TinyStepEntity(
                choreId = 0,
                description = desc.trim(),
                durationHint = duration.ifBlank { "1 min" },
                stepOrder = idx
            )
        }
        val id = dao.insertChoreWithSteps(chore, steps)
        onWidgetSyncRequested()
        return id
    }

    suspend fun updateChore(
        choreId: Long,
        title: String,
        category: String,
        iconKey: String,
        energyLevel: EnergyLevel,
        repeatFrequency: RepeatFrequency,
        editedSteps: List<Triple<Long, String, String>>
    ) {
        val existingChore = dao.getChoreById(choreId) ?: return
        val existingSteps = dao.getStepsForChore(choreId).associateBy { it.id }
        val cleanSteps = editedSteps.filter { it.second.isNotBlank() }
        if (title.isBlank() || cleanSteps.isEmpty()) return

        val keptIds = cleanSteps.mapNotNull { (stepId, _, _) -> stepId.takeIf { it > 0L } }.toSet()
        val removedIds = existingSteps.keys.filter { it !in keptIds }

        val updatedChore = existingChore.copy(
            title = title.trim(),
            category = category.ifBlank { "Home" },
            iconKey = iconKey,
            energyLevel = energyLevel.name,
            repeatFrequency = repeatFrequency.name,
            lastResetDateKey = existingChore.lastResetDateKey.ifBlank { todayDateKey() }
        )

        val stepsToPersist = cleanSteps.mapIndexed { idx, (stepId, desc, duration) ->
            val prior = existingSteps[stepId]
            TinyStepEntity(
                id = if (prior != null) prior.id else 0L,
                choreId = choreId,
                description = desc.trim(),
                durationHint = duration.ifBlank { "1 min" },
                stepOrder = idx,
                isCompleted = prior?.isCompleted ?: false,
                completedAtMillis = prior?.completedAtMillis
            )
        }

        dao.updateChoreWithSteps(
            chore = updatedChore,
            steps = stepsToPersist,
            removedStepIds = removedIds
        )
        onWidgetSyncRequested()
    }

    suspend fun saveCustomTemplate(
        title: String,
        category: String,
        iconKey: String,
        energyLevel: EnergyLevel,
        repeatFrequency: RepeatFrequency,
        stepDescriptions: List<Pair<String, String>>
    ): Long {
        val cleanSteps = stepDescriptions.filter { it.first.isNotBlank() }
        val template = CustomTemplateEntity(
            title = title.trim(),
            category = category.ifBlank { "Home" },
            iconKey = iconKey,
            energyLevel = energyLevel.name,
            repeatFrequency = repeatFrequency.name
        )
        val steps = cleanSteps.mapIndexed { idx, (desc, duration) ->
            CustomTemplateStepEntity(
                templateId = 0,
                description = desc.trim(),
                durationHint = duration.ifBlank { "1 min" },
                stepOrder = idx
            )
        }
        return dao.insertCustomTemplateWithSteps(template, steps)
    }

    suspend fun saveChoreAsTemplate(choreId: Long): Boolean {
        val chore = dao.getChoreById(choreId) ?: return false
        val steps = dao.getStepsForChore(choreId).sortedBy { it.stepOrder }
        if (steps.isEmpty()) return false
        saveCustomTemplate(
            title = chore.title,
            category = chore.category,
            iconKey = chore.iconKey,
            energyLevel = chore.parsedEnergy(),
            repeatFrequency = chore.parsedRepeatFrequency(),
            stepDescriptions = steps.map { it.description to it.durationHint }
        )
        return true
    }

    suspend fun deleteCustomTemplate(templateId: Long) {
        dao.deleteCustomTemplateById(templateId)
    }

    suspend fun addChoreFromCustomTemplate(customTemplate: CustomTemplateWithSteps): Long {
        val template = customTemplate.toChoreTemplate()
        return addChoreFromTemplate(template, customTemplate.template.parsedRepeatFrequency())
    }

    suspend fun claimDailyChest(): UnlockedRewardEntity? {
        val todayKey = todayDateKey()
        val prefs = prefsStore.getPreferencesOnce()
        val today = dao.getDailyProgressOnce(todayKey) ?: DailyProgressEntity(dateKey = todayKey)
        if (today.stepsCompleted < prefs.dailyStepGoal || today.chestClaimed) return null

        val existingRewards = dao.getUnlockedRewardsOnce()
        val unlockedTitles = existingRewards.map { it.title }.toSet()
        val blueprint = StarterTemplates.firstUnclaimedReward(unlockedTitles)
            ?: StarterTemplates.rewardPool[existingRewards.size % StarterTemplates.rewardPool.size]

        val reward = UnlockedRewardEntity(
            title = blueprint.title,
            description = blueprint.description,
            badgeKey = blueprint.badgeKey,
            xpBonus = blueprint.xpBonus,
            unlockedDateKey = todayKey
        )
        dao.insertReward(reward)
        prefsStore.addRewards(xpDelta = blueprint.xpBonus, treatsDelta = 35)
        dao.upsertDailyProgress(
            today.copy(
                chestClaimed = true,
                xpEarned = today.xpEarned + blueprint.xpBonus
            )
        )
        onWidgetSyncRequested()
        return reward
    }

    suspend fun setThemePalette(palette: ThemePalette) {
        prefsStore.setThemePalette(palette)
        onWidgetSyncRequested()
    }

    suspend fun setDarkMode(mode: DarkModePreference) {
        prefsStore.setDarkMode(mode)
        onWidgetSyncRequested()
    }

    suspend fun updateCustomColors(config: CustomColorSchemeConfig) {
        prefsStore.updateCustomColors(config)
        onWidgetSyncRequested()
    }

    suspend fun setDailyStepGoal(goal: Int) {
        prefsStore.setDailyStepGoal(goal)
        onWidgetSyncRequested()
    }

    suspend fun setGentleMotion(enabled: Boolean) = prefsStore.setGentleMotion(enabled)
    suspend fun setHapticsEnabled(enabled: Boolean) = prefsStore.setHapticsEnabled(enabled)

    suspend fun setDogName(name: String) {
        prefsStore.setDogName(name)
        onWidgetSyncRequested()
    }

    suspend fun setCompanionBreed(breed: CompanionBreed) {
        prefsStore.setCompanionBreed(breed)
        onWidgetSyncRequested()
    }

    suspend fun setCustomCompanion(config: CustomCompanionConfig) {
        prefsStore.setCustomCompanion(config)
        onWidgetSyncRequested()
    }

    suspend fun markOnboardingSeen() = prefsStore.markOnboardingSeen()

    suspend fun setRemindersEnabled(enabled: Boolean) = prefsStore.setRemindersEnabled(enabled)
    suspend fun setReminderWindow(window: ReminderWindow) = prefsStore.setReminderWindow(window)
    suspend fun setEnergyFilter(filter: EnergyLevel?) {
        prefsStore.setEnergyFilter(filter)
        onWidgetSyncRequested()
    }

    suspend fun skipSpotlightStep(currentStepId: Long) {
        prefsStore.setSkippedStepId(currentStepId)
        onWidgetSyncRequested()
    }

    suspend fun deleteTemplate(templateId: String) = prefsStore.hideTemplate(templateId)

    suspend fun restoreAllTemplates() = prefsStore.restoreHiddenTemplates()

    suspend fun getSpotlightForWidget(): Pair<NextTinyStepSpotlight?, Pair<Int, Int>> {
        ensureSeeded()
        syncDailyResetIfNeeded()
        val prefs = prefsStore.getPreferencesOnce()
        val chores = dao.getActiveChoresWithStepsOnce()
        val spotlight = pickNextSpotlight(chores, prefs.energyFilter, prefs.skippedStepId)
        val today = dao.getDailyProgressOnce(todayDateKey())
        val todayCount = today?.stepsCompleted ?: 0
        return spotlight to (todayCount to prefs.dailyStepGoal)
    }

    fun pickNextSpotlight(
        chores: List<ChoreWithSteps>,
        energyFilter: EnergyLevel?,
        skippedStepId: Long?
    ): NextTinyStepSpotlight? {
        val candidates = chores.mapNotNull { choreWithSteps ->
            val ordered = choreWithSteps.orderedSteps
            val next = ordered.firstOrNull { !it.isCompleted } ?: return@mapNotNull null
            val stepNum = ordered.indexOf(next) + 1
            NextTinyStepSpotlight(
                chore = choreWithSteps.chore,
                step = next,
                stepNumber = stepNum,
                totalStepsInChore = ordered.size
            )
        }
        if (candidates.isEmpty()) return null

        val prioritized = if (energyFilter != null) {
            candidates.filter { it.chore.parsedEnergy() == energyFilter }.ifEmpty { candidates }
        } else {
            candidates
        }

        return prioritized.firstOrNull { it.step.id != skippedStepId } ?: prioritized.firstOrNull()
    }

    fun computeDogMoodBreakdown(
        history: List<DailyProgressEntity>,
        prefs: UserPreferences,
        now: Calendar = Calendar.getInstance()
    ): DogMoodBreakdown {
        val todayKey = formatDateKey(now)
        val map = history.associateBy { it.dateKey }
        val stepsToday = map[todayKey]?.stepsCompleted ?: 0
        val careBoostToday = if (prefs.lastCareDateKey == todayKey) prefs.todayCareBoost else 0
        val goal = prefs.dailyStepGoal.coerceAtLeast(1)

        val baseScore = 30
        val taskRatio = (stepsToday.toFloat() / goal.toFloat()).coerceIn(0f, 1.2f)
        val taskBonus = when {
            stepsToday == 0 && careBoostToday == 0 -> 0
            stepsToday == 0 && careBoostToday > 0 -> 15
            taskRatio >= 1f -> 58
            taskRatio >= 0.55f -> 38
            else -> 18
        }

        val totalScore = (baseScore + taskBonus + careBoostToday).coerceIn(0, 100)
        val stage = when {
            totalScore < 20 -> DogMoodStage.CRYING
            totalScore < 40 -> DogMoodStage.SAD
            totalScore < 62 -> DogMoodStage.NEUTRAL
            totalScore < 85 -> DogMoodStage.HAPPY
            else -> DogMoodStage.ECSTATIC
        }
        return DogMoodBreakdown(
            baseScore = baseScore,
            taskBonus = taskBonus,
            careBonus = careBoostToday,
            totalScore = totalScore,
            stage = stage
        )
    }

    fun computeDogMood(
        history: List<DailyProgressEntity>,
        prefs: UserPreferences,
        now: Calendar = Calendar.getInstance()
    ): Pair<DogMoodStage, Int> {
        val breakdown = computeDogMoodBreakdown(history, prefs, now)
        return breakdown.stage to breakdown.totalScore
    }

    fun dogBondForCarePoints(carePoints: Int): DogBondLevel {
        return DogBondLevel.entries.lastOrNull { carePoints >= it.minCarePoints } ?: DogBondLevel.NEW_PALS
    }

    fun computeStreakSummary(
        history: List<DailyProgressEntity>,
        dailyGoal: Int
    ): StreakSummary {
        val map = history.associateBy { it.dateKey }
        val cal = Calendar.getInstance()
        val todayKey = formatDateKey(cal)

        val sevenDays = mutableListOf<DayStatusDot>()
        for (offset in 6 downTo 0) {
            val dayCal = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, -offset) }
            val key = formatDateKey(dayCal)
            val entry = map[key]
            val steps = entry?.stepsCompleted ?: 0
            val met = steps >= dailyGoal
            sevenDays += DayStatusDot(
                dateKey = key,
                shortLabel = shortDayLabel(dayCal),
                stepsCompleted = steps,
                metGoal = met,
                isGraceDay = !met && (entry?.isGraceDay == true),
                isToday = key == todayKey
            )
        }

        var streak = 0
        var graceUsed = 0
        val scanCal = Calendar.getInstance()
        val todaySteps = map[todayKey]?.stepsCompleted ?: 0
        if (todaySteps > 0) {
            streak = 1
        }
        scanCal.add(Calendar.DAY_OF_YEAR, -1)

        var safety = 0
        while (safety < 180) {
            val key = formatDateKey(scanCal)
            val steps = map[key]?.stepsCompleted ?: 0
            if (steps > 0) {
                streak++
            } else if (graceUsed == 0 && streak > 0) {
                graceUsed++
            } else {
                break
            }
            scanCal.add(Calendar.DAY_OF_YEAR, -1)
            safety++
        }

        var best = streak
        var running = 0
        val sortedKeys = map.keys.sorted()
        sortedKeys.forEach { key ->
            if ((map[key]?.stepsCompleted ?: 0) > 0) {
                running++
                if (running > best) best = running
            } else {
                running = 0
            }
        }

        return StreakSummary(
            currentStreakDays = streak,
            longestStreakDays = best,
            graceDaysUsedRecently = graceUsed,
            recentSevenDays = sevenDays
        )
    }

    fun computeAnalyticsSummary(history: List<DailyProgressEntity>): AnalyticsSummary {
        val totalSteps = history.sumOf { it.stepsCompleted }
        val totalXp = history.sumOf { it.xpEarned }
        val daysCount = history.size.coerceAtLeast(1)
        val avgCompletion = totalSteps.toFloat() / daysCount

        val weekly = history.take(7).reversed().map { entry ->
            val cal = parseDateKey(entry.dateKey) ?: Calendar.getInstance()
            DailyCompletionStat(
                dateKey = entry.dateKey,
                dayLabel = shortDayLabel(cal),
                stepsCompleted = entry.stepsCompleted,
                choresCompleted = entry.stepsCompleted
            )
        }

        return AnalyticsSummary(
            totalStepsCompletedAllTime = totalSteps,
            totalChoresCompletedAllTime = totalXp,
            averageCompletionRate = avgCompletion,
            energyDistribution = mapOf(
                EnergyLevel.LOW to totalSteps / 3,
                EnergyLevel.STEADY to totalSteps / 2,
                EnergyLevel.BRIGHT to totalSteps / 6
            ),
            weeklyCompletions = weekly
        )
    }

    companion object {
        @Volatile
        private var INSTANCE: SproutStepRepository? = null

        fun getInstance(
            context: Context,
            onWidgetSyncRequested: (suspend () -> Unit)? = null
        ): SproutStepRepository {
            val repository = INSTANCE ?: synchronized(this) {
                INSTANCE ?: SproutStepRepository(
                    dao = SproutStepDatabase.getInstance(context).sproutStepDao(),
                    prefsStore = UserPreferencesDataStore(context.applicationContext),
                    initialWidgetSyncRequested = onWidgetSyncRequested ?: {}
                ).also { INSTANCE = it }
            }
            if (onWidgetSyncRequested != null) {
                repository.registerWidgetSyncCallback(onWidgetSyncRequested)
            }
            return repository
        }

        fun todayDateKey(): String = formatDateKey(Calendar.getInstance())

        fun formatDateKey(cal: Calendar): String {
            val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
            return sdf.format(cal.time)
        }

        fun shortDayLabel(cal: Calendar): String {
            val sdf = SimpleDateFormat("EEE", Locale.US)
            return sdf.format(cal.time).take(2)
        }

        fun computeTreatsForStep(energy: EnergyLevel, choreCompleted: Boolean): Int {
            return energy.treatsPerStep + if (choreCompleted) energy.choreBonusTreats else 0
        }

        fun parseDateKey(dateKey: String): Calendar? {
            if (dateKey.isBlank()) return null
            return runCatching {
                val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply { isLenient = false }
                val date = sdf.parse(dateKey) ?: return@runCatching null
                Calendar.getInstance().apply {
                    time = date
                    set(Calendar.HOUR_OF_DAY, 0)
                    set(Calendar.MINUTE, 0)
                    set(Calendar.SECOND, 0)
                    set(Calendar.MILLISECOND, 0)
                }
            }.getOrNull()
        }

        fun isChoreDueForReset(
            lastResetDateKey: String,
            frequency: RepeatFrequency,
            todayCal: Calendar = Calendar.getInstance()
        ): Boolean {
            val lastCal = parseDateKey(lastResetDateKey) ?: return false
            val todayStart = (todayCal.clone() as Calendar).apply {
                set(Calendar.HOUR_OF_DAY, 0)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }
            val nextResetCal = (lastCal.clone() as Calendar).apply {
                when (frequency) {
                    RepeatFrequency.DAILY -> add(Calendar.DAY_OF_YEAR, 1)
                    RepeatFrequency.WEEKLY -> add(Calendar.DAY_OF_YEAR, 7)
                    RepeatFrequency.FORTNIGHTLY -> add(Calendar.DAY_OF_YEAR, 14)
                    RepeatFrequency.MONTHLY -> add(Calendar.MONTH, 1)
                }
            }
            return !todayStart.before(nextResetCal)
        }
    }
}
