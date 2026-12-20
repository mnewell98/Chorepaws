package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.AnalyticsSummary
import com.example.data.model.ChoreTemplate
import com.example.data.model.ChoreWithSteps
import com.example.data.model.CompanionBreed
import com.example.data.model.CustomColorSchemeConfig
import com.example.data.model.CustomCompanionConfig
import com.example.data.model.CustomTemplateWithSteps
import com.example.data.model.DailyProgressEntity
import com.example.data.model.DarkModePreference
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
import com.example.data.model.UnlockedRewardEntity
import com.example.data.model.UserPreferences
import com.example.data.model.activeCompanionName
import com.example.data.model.activeTreatLabel
import com.example.data.model.reactionFor
import com.example.data.model.titleFor
import com.example.data.repository.SproutStepRepository
import com.example.notifications.MidnightResetScheduler
import com.example.notifications.ReminderScheduler
import com.example.widget.SproutWidgetUpdater
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

data class CelebrationBanner(
    val id: Long = System.currentTimeMillis(),
    val headline: String,
    val subtext: String,
    val burstIntensity: Int = 1,
    val undoStepId: Long? = null
)

data class StepTimerState(
    val stepId: Long = 0L,
    val totalSeconds: Int = 0,
    val remainingSeconds: Int = 0,
    val isRunning: Boolean = false
) {
    val isFinished: Boolean get() = totalSeconds > 0 && remainingSeconds <= 0
    val progressFraction: Float
        get() = if (totalSeconds <= 0) 0f else ((totalSeconds - remainingSeconds).toFloat() / totalSeconds.toFloat()).coerceIn(0f, 1f)
}

data class SproutUiState(
    val isLoading: Boolean = true,
    val chores: List<ChoreWithSteps> = emptyList(),
    val filteredChores: List<ChoreWithSteps> = emptyList(),
    val customTemplates: List<CustomTemplateWithSteps> = emptyList(),
    val spotlight: NextTinyStepSpotlight? = null,
    val todayProgress: DailyProgressEntity = DailyProgressEntity(
        dateKey = SproutStepRepository.todayDateKey()
    ),
    val streakSummary: StreakSummary = StreakSummary(
        currentStreakDays = 0,
        longestStreakDays = 0,
        graceDaysUsedRecently = 0,
        recentSevenDays = emptyList()
    ),
    val dogMood: DogMoodStage = DogMoodStage.SAD,
    val dogMoodScore: Int = 30,
    val moodBreakdown: DogMoodBreakdown = DogMoodBreakdown(30, 0, 0, 30, DogMoodStage.SAD),
    val dogBondLevel: DogBondLevel = DogBondLevel.NEW_PALS,
    val nextDogBondLevel: DogBondLevel? = DogBondLevel.TREAT_BUDDIES,
    val unlockedRewards: List<UnlockedRewardEntity> = emptyList(),
    val preferences: UserPreferences = UserPreferences(),
    val expandedChoreIds: Set<Long> = emptySet(),
    val timerState: StepTimerState? = null,
    val analyticsSummary: AnalyticsSummary = AnalyticsSummary(0, 0, 0f, emptyMap(), emptyList())
)

class SproutStepViewModel(application: Application) : AndroidViewModel(application) {

    private val appContext = application.applicationContext
    private val repository = SproutStepRepository.getInstance(appContext) {
        SproutWidgetUpdater.refreshAll(appContext)
    }

    private val expandedIds = MutableStateFlow<Set<Long>>(emptySet())
    private val timerState = MutableStateFlow<StepTimerState?>(null)
    private var timerJob: Job? = null

    private val _celebrations = MutableSharedFlow<CelebrationBanner>(extraBufferCapacity = 4)
    val celebrations: SharedFlow<CelebrationBanner> = _celebrations.asSharedFlow()

    val uiState: StateFlow<SproutUiState> = combine(
        repository.activeChoresFlow,
        repository.todayProgressFlow,
        repository.dailyProgressHistoryFlow,
        repository.unlockedRewardsFlow,
        repository.preferencesFlow,
        expandedIds,
        repository.currentDateKeyFlow,
        repository.customTemplatesFlow,
        timerState
    ) { values ->
        @Suppress("UNCHECKED_CAST")
        val chores = values[0] as List<ChoreWithSteps>
        val today = values[1] as DailyProgressEntity
        val history = values[2] as List<DailyProgressEntity>
        @Suppress("UNCHECKED_CAST")
        val rewards = values[3] as List<UnlockedRewardEntity>
        val prefs = values[4] as UserPreferences
        @Suppress("UNCHECKED_CAST")
        val expanded = values[5] as Set<Long>
        @Suppress("UNCHECKED_CAST")
        val customTemplates = values[7] as List<CustomTemplateWithSteps>
        val timer = values[8] as StepTimerState?

        val filtered = if (prefs.energyFilter == null) {
            chores
        } else {
            chores.filter { it.chore.parsedEnergy() == prefs.energyFilter }
        }

        val spotlight = repository.pickNextSpotlight(
            chores = chores,
            energyFilter = prefs.energyFilter,
            skippedStepId = prefs.skippedStepId
        )

        val activeTimer = if (timer != null && timer.stepId == spotlight?.step?.id) timer else null

        val streak = repository.computeStreakSummary(history, prefs.dailyStepGoal)
        val breakdown = repository.computeDogMoodBreakdown(history, prefs)
        val bondLevel = repository.dogBondForCarePoints(prefs.totalCarePoints)
        val nextBond = DogBondLevel.entries.firstOrNull { it.minCarePoints > bondLevel.minCarePoints }
        val analytics = repository.computeAnalyticsSummary(history)

        SproutUiState(
            isLoading = false,
            chores = chores,
            filteredChores = filtered,
            customTemplates = customTemplates,
            spotlight = spotlight,
            todayProgress = today,
            streakSummary = streak,
            dogMood = breakdown.stage,
            dogMoodScore = breakdown.totalScore,
            moodBreakdown = breakdown,
            dogBondLevel = bondLevel,
            nextDogBondLevel = nextBond,
            unlockedRewards = rewards,
            preferences = prefs,
            expandedChoreIds = expanded,
            timerState = activeTimer,
            analyticsSummary = analytics
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = SproutUiState()
    )

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
            repository.syncDailyResetIfNeeded()
            MidnightResetScheduler.scheduleNextMidnight(appContext)
            SproutWidgetUpdater.refreshAll(appContext)
        }
        viewModelScope.launch {
            while (isActive) {
                delay(MidnightResetScheduler.millisUntilNextMidnight())
                repository.syncDailyResetIfNeeded()
                MidnightResetScheduler.scheduleNextMidnight(appContext, replaceExisting = true)
            }
        }
    }

    fun refreshForCurrentDay() {
        viewModelScope.launch {
            repository.syncDailyResetIfNeeded()
            MidnightResetScheduler.scheduleNextMidnight(appContext)
            SproutWidgetUpdater.refreshAll(appContext)
        }
    }

    fun startOrToggleStepTimer(stepId: Long, durationSeconds: Int) {
        val current = timerState.value
        if (current == null || current.stepId != stepId || current.isFinished) {
            timerState.value = StepTimerState(
                stepId = stepId,
                totalSeconds = durationSeconds,
                remainingSeconds = durationSeconds,
                isRunning = true
            )
            launchTimerTicker()
        } else if (current.isRunning) {
            timerJob?.cancel()
            timerState.value = current.copy(isRunning = false)
        } else {
            timerState.value = current.copy(isRunning = true)
            launchTimerTicker()
        }
    }

    fun resetStepTimer() {
        timerJob?.cancel()
        timerState.value = null
    }

    private fun launchTimerTicker() {
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            while (isActive) {
                delay(1000L)
                val current = timerState.value ?: break
                if (!current.isRunning) break
                val nextRemaining = (current.remainingSeconds - 1).coerceAtLeast(0)
                if (nextRemaining == 0) {
                    timerState.value = current.copy(remainingSeconds = 0, isRunning = false)
                    val companionName = uiState.value.preferences.activeCompanionName
                    _celebrations.tryEmit(
                        CelebrationBanner(
                            headline = "Timer finished!",
                            subtext = "You gave that step real focus—$companionName is proud of you!",
                            burstIntensity = 1
                        )
                    )
                    break
                } else {
                    timerState.value = current.copy(remainingSeconds = nextRemaining)
                }
            }
        }
    }

    fun toggleChoreExpanded(choreId: Long) {
        val current = expandedIds.value
        expandedIds.value = if (choreId in current) current - choreId else current + choreId
    }

    fun completeSpotlightStep(stepId: Long) {
        viewModelScope.launch {
            resetStepTimer()
            val outcome = repository.completeTinyStep(stepId) ?: return@launch
            val companionName = uiState.value.preferences.activeCompanionName
            val treatLabel = uiState.value.preferences.activeTreatLabel
            val headline = when {
                outcome.dailyGoalJustMet -> "Daily Goal Met! Treat Box Ready!"
                outcome.choreCompleted -> "Chore Complete! +${outcome.treatsGained} $treatLabel"
                else -> "+${outcome.treatsGained} $treatLabel for $companionName"
            }
            val subtext = outcome.affirmation.replace("Ace", companionName)
            _celebrations.tryEmit(
                CelebrationBanner(
                    headline = headline,
                    subtext = subtext,
                    burstIntensity = if (outcome.choreCompleted || outcome.dailyGoalJustMet) 2 else 1,
                    undoStepId = outcome.stepId
                )
            )
        }
    }

    fun undoStepCompletion(stepId: Long) {
        viewModelScope.launch {
            val undone = repository.undoStepCompletion(stepId)
            if (undone) {
                val treatLabel = uiState.value.preferences.activeTreatLabel
                _celebrations.tryEmit(
                    CelebrationBanner(
                        headline = "Step undone",
                        subtext = "No worries—$treatLabel and today's progress were adjusted.",
                        burstIntensity = 0
                    )
                )
            }
        }
    }

    fun toggleTinyStep(stepId: Long) {
        viewModelScope.launch {
            if (timerState.value?.stepId == stepId) {
                resetStepTimer()
            }
            val outcome = repository.toggleTinyStep(stepId)
            if (outcome != null) {
                val companionName = uiState.value.preferences.activeCompanionName
                val treatLabel = uiState.value.preferences.activeTreatLabel
                val headline = if (outcome.dailyGoalJustMet) {
                    "Daily Goal Met! Treat Box Ready!"
                } else if (outcome.choreCompleted) {
                    "Whole Chore Done! +${outcome.treatsGained} $treatLabel"
                } else {
                    "+${outcome.treatsGained} $treatLabel for $companionName"
                }
                val subtext = outcome.affirmation.replace("Ace", companionName)
                _celebrations.tryEmit(
                    CelebrationBanner(
                        headline = headline,
                        subtext = subtext,
                        burstIntensity = if (outcome.choreCompleted || outcome.dailyGoalJustMet) 2 else 1,
                        undoStepId = outcome.stepId
                    )
                )
            }
        }
    }

    fun performCareAction(action: CompanionCareAction) {
        viewModelScope.launch {
            val companionName = uiState.value.preferences.activeCompanionName
            val treatLabel = uiState.value.preferences.activeTreatLabel
            val ok = repository.performCareAction(action)
            if (ok) {
                _celebrations.tryEmit(
                    CelebrationBanner(
                        headline = "${action.title}!",
                        subtext = action.reactionFor(companionName),
                        burstIntensity = 2
                    )
                )
            } else {
                _celebrations.tryEmit(
                    CelebrationBanner(
                        headline = "Need ${action.costTreats} $treatLabel",
                        subtext = "Complete tiny steps (+10 to +25 $treatLabel) to spoil $companionName!",
                        burstIntensity = 0
                    )
                )
            }
        }
    }

    fun skipSpotlightStep(stepId: Long) {
        viewModelScope.launch {
            resetStepTimer()
            repository.skipSpotlightStep(stepId)
        }
    }

    fun resetChoreSteps(choreId: Long) {
        viewModelScope.launch {
            repository.resetChoreSteps(choreId)
        }
    }

    fun updateChoreRepeatFrequency(choreId: Long, frequency: RepeatFrequency) {
        viewModelScope.launch {
            repository.updateChoreRepeatFrequency(choreId, frequency)
        }
    }

    fun updateChore(
        choreId: Long,
        title: String,
        category: String,
        iconKey: String,
        energyLevel: EnergyLevel,
        repeatFrequency: RepeatFrequency,
        steps: List<Triple<Long, String, String>>
    ) {
        viewModelScope.launch {
            repository.updateChore(
                choreId = choreId,
                title = title,
                category = category,
                iconKey = iconKey,
                energyLevel = energyLevel,
                repeatFrequency = repeatFrequency,
                editedSteps = steps
            )
            _celebrations.tryEmit(
                CelebrationBanner(
                    headline = "Updated \"$title\"",
                    subtext = "Saved your changes • Repeat: ${repeatFrequency.label}.",
                    burstIntensity = 0
                )
            )
        }
    }

    fun deleteChore(choreId: Long) {
        viewModelScope.launch {
            repository.deleteChore(choreId)
        }
    }

    fun saveChoreAsTemplate(choreId: Long, title: String) {
        viewModelScope.launch {
            val ok = repository.saveChoreAsTemplate(choreId)
            if (ok) {
                _celebrations.tryEmit(
                    CelebrationBanner(
                        headline = "Saved \"$title\" as template",
                        subtext = "Find it under My Saved Templates in the Templates tab.",
                        burstIntensity = 1
                    )
                )
            }
        }
    }

    fun addChoreFromTemplate(
        template: ChoreTemplate,
        repeatFrequency: RepeatFrequency = RepeatFrequency.DAILY
    ) {
        viewModelScope.launch {
            val newId = repository.addChoreFromTemplate(template, repeatFrequency)
            expandedIds.value = expandedIds.value + newId
            _celebrations.tryEmit(
                CelebrationBanner(
                    headline = "Added \"${template.title}\"",
                    subtext = "Broken into ${template.steps.size} gentle tiny steps • Repeat: ${repeatFrequency.label}.",
                    burstIntensity = 1
                )
            )
        }
    }

    fun addChoreFromCustomTemplate(customTemplate: CustomTemplateWithSteps) {
        viewModelScope.launch {
            val newId = repository.addChoreFromCustomTemplate(customTemplate)
            expandedIds.value = expandedIds.value + newId
            _celebrations.tryEmit(
                CelebrationBanner(
                    headline = "Added \"${customTemplate.template.title}\"",
                    subtext = "Loaded from your saved templates.",
                    burstIntensity = 1
                )
            )
        }
    }

    fun deleteCustomTemplate(templateId: Long) {
        viewModelScope.launch {
            repository.deleteCustomTemplate(templateId)
        }
    }

    fun deleteTemplate(template: ChoreTemplate) {
        viewModelScope.launch {
            repository.deleteTemplate(template.id)
            _celebrations.tryEmit(
                CelebrationBanner(
                    headline = "Removed \"${template.title}\"",
                    subtext = "You can restore hidden templates anytime at the bottom of Templates.",
                    burstIntensity = 0
                )
            )
        }
    }

    fun restoreAllTemplates() {
        viewModelScope.launch {
            repository.restoreAllTemplates()
        }
    }

    fun addCustomChore(
        title: String,
        category: String,
        iconKey: String,
        energyLevel: EnergyLevel,
        steps: List<Pair<String, String>>,
        repeatFrequency: RepeatFrequency = RepeatFrequency.DAILY,
        saveAsTemplate: Boolean = false
    ) {
        viewModelScope.launch {
            val newId = repository.addCustomChore(
                title = title,
                category = category,
                iconKey = iconKey,
                energyLevel = energyLevel,
                stepDescriptions = steps,
                repeatFrequency = repeatFrequency
            )
            if (saveAsTemplate) {
                repository.saveCustomTemplate(
                    title = title,
                    category = category,
                    iconKey = iconKey,
                    energyLevel = energyLevel,
                    repeatFrequency = repeatFrequency,
                    stepDescriptions = steps
                )
            }
            expandedIds.value = expandedIds.value + newId
            _celebrations.tryEmit(
                CelebrationBanner(
                    headline = "Created \"$title\"",
                    subtext = "First tiny step is ready • Repeat: ${repeatFrequency.label}.",
                    burstIntensity = 1
                )
            )
        }
    }

    fun claimDailyChest() {
        viewModelScope.launch {
            val reward = repository.claimDailyChest() ?: return@launch
            val companionName = uiState.value.preferences.activeCompanionName
            val treatLabel = uiState.value.preferences.activeTreatLabel
            val desc = reward.description.replace("Ace", companionName)
            _celebrations.tryEmit(
                CelebrationBanner(
                    headline = "Unlocked: ${reward.title}!",
                    subtext = "+35 $treatLabel & +${reward.xpBonus} XP • $desc",
                    burstIntensity = 3
                )
            )
        }
    }

    fun setEnergyFilter(filter: EnergyLevel?) {
        viewModelScope.launch {
            repository.setEnergyFilter(filter)
        }
    }

    fun setThemePalette(palette: ThemePalette) {
        viewModelScope.launch {
            repository.setThemePalette(palette)
        }
    }

    fun updateCustomColors(config: CustomColorSchemeConfig) {
        viewModelScope.launch {
            repository.updateCustomColors(config)
        }
    }

    fun setDarkMode(mode: DarkModePreference) {
        viewModelScope.launch {
            repository.setDarkMode(mode)
        }
    }

    fun setDailyStepGoal(goal: Int) {
        viewModelScope.launch {
            repository.setDailyStepGoal(goal)
        }
    }

    fun setGentleMotion(enabled: Boolean) {
        viewModelScope.launch {
            repository.setGentleMotion(enabled)
        }
    }

    fun setHapticsEnabled(enabled: Boolean) {
        viewModelScope.launch {
            repository.setHapticsEnabled(enabled)
        }
    }

    fun setDogName(name: String) {
        viewModelScope.launch {
            repository.setDogName(name)
        }
    }

    fun setRemindersEnabled(enabled: Boolean) {
        viewModelScope.launch {
            repository.setRemindersEnabled(enabled)
            val window = uiState.value.preferences.reminderWindow
            if (enabled) {
                ReminderScheduler.schedule(appContext, window)
            } else {
                ReminderScheduler.cancel(appContext)
            }
        }
    }

    fun setReminderWindow(window: ReminderWindow) {
        viewModelScope.launch {
            repository.setReminderWindow(window)
            if (uiState.value.preferences.remindersEnabled) {
                ReminderScheduler.schedule(appContext, window)
            }
        }
    }

    fun setCompanionBreed(breed: CompanionBreed) {
        viewModelScope.launch {
            repository.setCompanionBreed(breed)
        }
    }

    fun setCustomCompanion(config: CustomCompanionConfig) {
        viewModelScope.launch {
            repository.setCustomCompanion(config)
        }
    }

    fun markOnboardingSeen() {
        viewModelScope.launch {
            repository.markOnboardingSeen()
        }
    }
}
