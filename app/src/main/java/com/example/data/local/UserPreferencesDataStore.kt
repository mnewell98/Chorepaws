package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.CompanionBreed
import com.example.data.model.CompanionSpecies
import com.example.data.model.CustomColorSchemeConfig
import com.example.data.model.CustomCompanionConfig
import com.example.data.model.DarkModePreference
import com.example.data.model.EnergyLevel
import com.example.data.model.ReminderWindow
import com.example.data.model.ThemePalette
import com.example.data.model.UserPreferences
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.userPrefsDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "sproutstep_preferences"
)

class UserPreferencesDataStore(private val dataStore: DataStore<Preferences>) {

    constructor(context: Context) : this(context.userPrefsDataStore)

    private object Keys {
        val THEME_PALETTE = stringPreferencesKey("theme_palette")
        val DARK_MODE = stringPreferencesKey("dark_mode")
        val CUSTOM_PRIMARY = longPreferencesKey("custom_primary_argb")
        val CUSTOM_ACCENT = longPreferencesKey("custom_accent_argb")
        val CUSTOM_BACKDROP = longPreferencesKey("custom_backdrop_argb")
        val DAILY_STEP_GOAL = intPreferencesKey("daily_step_goal")
        val TOTAL_XP = intPreferencesKey("total_xp")
        val TREATS_BALANCE = intPreferencesKey("treats_balance")
        val TOTAL_CARE_POINTS = intPreferencesKey("total_care_points")
        val LAST_CARE_DATE = stringPreferencesKey("last_care_date")
        val TODAY_CARE_BOOST = intPreferencesKey("today_care_boost")
        val GENTLE_MOTION = booleanPreferencesKey("gentle_motion")
        val HAPTICS_ENABLED = booleanPreferencesKey("haptics_enabled")
        val DOG_NAME = stringPreferencesKey("dog_name")
        val REMINDERS_ENABLED = booleanPreferencesKey("reminders_enabled")
        val REMINDER_WINDOW = stringPreferencesKey("reminder_window")
        val ENERGY_FILTER = stringPreferencesKey("energy_filter")
        val HAS_SEEDED_INITIAL = booleanPreferencesKey("has_seeded_initial")
        val HAS_SEEN_ONBOARDING = booleanPreferencesKey("has_seen_onboarding")
        val SKIPPED_STEP_ID = longPreferencesKey("skipped_step_id")
        val HIDDEN_TEMPLATE_IDS = stringSetPreferencesKey("hidden_template_ids")
        val COMPANION_BREED = stringPreferencesKey("companion_breed")
        val IS_CUSTOM_COMPANION = booleanPreferencesKey("is_custom_companion")
        val CUSTOM_COMPANION_NAME = stringPreferencesKey("custom_companion_name")
        val CUSTOM_COMPANION_SPECIES = stringPreferencesKey("custom_companion_species")
        val CUSTOM_COMPANION_CRYING = stringPreferencesKey("custom_companion_crying")
        val CUSTOM_COMPANION_SAD = stringPreferencesKey("custom_companion_sad")
        val CUSTOM_COMPANION_NEUTRAL = stringPreferencesKey("custom_companion_neutral")
        val CUSTOM_COMPANION_HAPPY = stringPreferencesKey("custom_companion_happy")
        val CUSTOM_COMPANION_ECSTATIC = stringPreferencesKey("custom_companion_ecstatic")
    }

    val preferencesFlow: Flow<UserPreferences> = dataStore.data.map { prefs ->
        UserPreferences(
            themePalette = prefs[Keys.THEME_PALETTE]
                ?.let { name -> ThemePalette.entries.firstOrNull { it.name == name } }
                ?: ThemePalette.CUSTOM,
            darkMode = prefs[Keys.DARK_MODE]
                ?.let { name -> DarkModePreference.entries.firstOrNull { it.name == name } }
                ?: DarkModePreference.SYSTEM,
            customColors = CustomColorSchemeConfig(
                primaryArgb = prefs[Keys.CUSTOM_PRIMARY] ?: 0xFFD96218L,
                accentArgb = prefs[Keys.CUSTOM_ACCENT] ?: 0xFFF4C430L,
                backdropArgb = prefs[Keys.CUSTOM_BACKDROP] ?: 0xFFF7F4EEL
            ),
            dailyStepGoal = (prefs[Keys.DAILY_STEP_GOAL] ?: 3).coerceIn(1, 10),
            totalXp = prefs[Keys.TOTAL_XP] ?: 0,
            treatsBalance = prefs[Keys.TREATS_BALANCE] ?: 20,
            totalCarePoints = prefs[Keys.TOTAL_CARE_POINTS] ?: 0,
            lastCareDateKey = prefs[Keys.LAST_CARE_DATE] ?: "",
            todayCareBoost = prefs[Keys.TODAY_CARE_BOOST] ?: 0,
            gentleMotion = prefs[Keys.GENTLE_MOTION] ?: false,
            hapticsEnabled = prefs[Keys.HAPTICS_ENABLED] ?: true,
            dogName = (prefs[Keys.DOG_NAME] ?: "Ace").ifBlank { "Ace" },
            remindersEnabled = prefs[Keys.REMINDERS_ENABLED] ?: false,
            reminderWindow = prefs[Keys.REMINDER_WINDOW]
                ?.let { name -> ReminderWindow.entries.firstOrNull { it.name == name } }
                ?: ReminderWindow.AFTERNOON,
            companionBreed = prefs[Keys.COMPANION_BREED]
                ?.let { name -> CompanionBreed.entries.firstOrNull { it.name == name } }
                ?: CompanionBreed.ACE,
            isCustomCompanionActive = prefs[Keys.IS_CUSTOM_COMPANION] ?: false,
            customCompanion = CustomCompanionConfig(
                customName = prefs[Keys.CUSTOM_COMPANION_NAME] ?: "My Pet",
                species = prefs[Keys.CUSTOM_COMPANION_SPECIES]
                    ?.let { name -> CompanionSpecies.entries.firstOrNull { it.name == name } }
                    ?: CompanionSpecies.DOG,
                cryingUri = prefs[Keys.CUSTOM_COMPANION_CRYING] ?: "",
                sadUri = prefs[Keys.CUSTOM_COMPANION_SAD] ?: "",
                neutralUri = prefs[Keys.CUSTOM_COMPANION_NEUTRAL] ?: "",
                happyUri = prefs[Keys.CUSTOM_COMPANION_HAPPY] ?: "",
                ecstaticUri = prefs[Keys.CUSTOM_COMPANION_ECSTATIC] ?: ""
            ),
            energyFilter = prefs[Keys.ENERGY_FILTER]
                ?.let { name -> EnergyLevel.entries.firstOrNull { it.name == name } },
            hasSeededInitialData = prefs[Keys.HAS_SEEDED_INITIAL] ?: false,
            hasSeenOnboarding = prefs[Keys.HAS_SEEN_ONBOARDING]
                ?: (prefs[Keys.HAS_SEEDED_INITIAL] ?: false),
            skippedStepId = prefs[Keys.SKIPPED_STEP_ID],
            hiddenTemplateIds = prefs[Keys.HIDDEN_TEMPLATE_IDS] ?: emptySet()
        )
    }

    suspend fun getPreferencesOnce(): UserPreferences = preferencesFlow.first()

    suspend fun setThemePalette(palette: ThemePalette) {
        dataStore.edit { it[Keys.THEME_PALETTE] = palette.name }
    }

    suspend fun setDarkMode(mode: DarkModePreference) {
        dataStore.edit { it[Keys.DARK_MODE] = mode.name }
    }

    suspend fun updateCustomColors(config: CustomColorSchemeConfig) {
        dataStore.edit {
            it[Keys.CUSTOM_PRIMARY] = config.primaryArgb
            it[Keys.CUSTOM_ACCENT] = config.accentArgb
            it[Keys.CUSTOM_BACKDROP] = config.backdropArgb
            it[Keys.THEME_PALETTE] = ThemePalette.CUSTOM.name
        }
    }

    suspend fun setDailyStepGoal(goal: Int) {
        dataStore.edit { it[Keys.DAILY_STEP_GOAL] = goal.coerceIn(1, 10) }
    }

    suspend fun addRewards(xpDelta: Int, treatsDelta: Int) {
        dataStore.edit { prefs ->
            val currentXp = prefs[Keys.TOTAL_XP] ?: 0
            val currentTreats = prefs[Keys.TREATS_BALANCE] ?: 20
            prefs[Keys.TOTAL_XP] = (currentXp + xpDelta).coerceAtLeast(0)
            prefs[Keys.TREATS_BALANCE] = (currentTreats + treatsDelta).coerceAtLeast(0)
        }
    }

    suspend fun recordCareAction(
        costTreats: Int,
        moodBoost: Int,
        todayKey: String
    ): Boolean {
        var success = false
        dataStore.edit { prefs ->
            val currentTreats = prefs[Keys.TREATS_BALANCE] ?: 20
            if (currentTreats >= costTreats) {
                prefs[Keys.TREATS_BALANCE] = currentTreats - costTreats
                val prevDate = prefs[Keys.LAST_CARE_DATE] ?: ""
                val existingTodayBoost = if (prevDate == todayKey) (prefs[Keys.TODAY_CARE_BOOST] ?: 0) else 0
                prefs[Keys.LAST_CARE_DATE] = todayKey
                prefs[Keys.TODAY_CARE_BOOST] = (existingTodayBoost + moodBoost).coerceAtMost(45)
                prefs[Keys.TOTAL_CARE_POINTS] = (prefs[Keys.TOTAL_CARE_POINTS] ?: 0) + costTreats
                success = true
            }
        }
        return success
    }

    suspend fun setGentleMotion(enabled: Boolean) {
        dataStore.edit { it[Keys.GENTLE_MOTION] = enabled }
    }

    suspend fun setHapticsEnabled(enabled: Boolean) {
        dataStore.edit { it[Keys.HAPTICS_ENABLED] = enabled }
    }

    suspend fun setDogName(name: String) {
        val cleaned = name.trim().take(24).ifBlank { "Ace" }
        dataStore.edit { it[Keys.DOG_NAME] = cleaned }
    }

    suspend fun setRemindersEnabled(enabled: Boolean) {
        dataStore.edit { it[Keys.REMINDERS_ENABLED] = enabled }
    }

    suspend fun setReminderWindow(window: ReminderWindow) {
        dataStore.edit { it[Keys.REMINDER_WINDOW] = window.name }
    }

    suspend fun setCompanionBreed(breed: CompanionBreed) {
        dataStore.edit { prefs ->
            prefs[Keys.COMPANION_BREED] = breed.name
            prefs[Keys.IS_CUSTOM_COMPANION] = false
        }
    }

    suspend fun setCustomCompanion(config: CustomCompanionConfig) {
        dataStore.edit { prefs ->
            prefs[Keys.IS_CUSTOM_COMPANION] = true
            prefs[Keys.CUSTOM_COMPANION_NAME] = config.customName
            prefs[Keys.CUSTOM_COMPANION_SPECIES] = config.species.name
            prefs[Keys.CUSTOM_COMPANION_CRYING] = config.cryingUri
            prefs[Keys.CUSTOM_COMPANION_SAD] = config.sadUri
            prefs[Keys.CUSTOM_COMPANION_NEUTRAL] = config.neutralUri
            prefs[Keys.CUSTOM_COMPANION_HAPPY] = config.happyUri
            prefs[Keys.CUSTOM_COMPANION_ECSTATIC] = config.ecstaticUri
        }
    }

    suspend fun clearCustomCompanion() {
        dataStore.edit { prefs ->
            prefs[Keys.IS_CUSTOM_COMPANION] = false
        }
    }

    suspend fun setEnergyFilter(filter: EnergyLevel?) {
        dataStore.edit { prefs ->
            if (filter == null) prefs.remove(Keys.ENERGY_FILTER)
            else prefs[Keys.ENERGY_FILTER] = filter.name
        }
    }

    suspend fun markInitialSeeded() {
        dataStore.edit { it[Keys.HAS_SEEDED_INITIAL] = true }
    }

    suspend fun initializeOnboarding(hasSeededInitialData: Boolean) {
        dataStore.edit { prefs ->
            if (Keys.HAS_SEEN_ONBOARDING !in prefs) {
                prefs[Keys.HAS_SEEN_ONBOARDING] = hasSeededInitialData
            }
        }
    }

    suspend fun markOnboardingSeen() {
        dataStore.edit { it[Keys.HAS_SEEN_ONBOARDING] = true }
    }

    suspend fun setSkippedStepId(stepId: Long?) {
        dataStore.edit { prefs ->
            if (stepId == null) prefs.remove(Keys.SKIPPED_STEP_ID)
            else prefs[Keys.SKIPPED_STEP_ID] = stepId
        }
    }

    suspend fun hideTemplate(templateId: String) {
        dataStore.edit { prefs ->
            val current = prefs[Keys.HIDDEN_TEMPLATE_IDS] ?: emptySet()
            prefs[Keys.HIDDEN_TEMPLATE_IDS] = current + templateId
        }
    }

    suspend fun restoreHiddenTemplates() {
        dataStore.edit { prefs ->
            prefs.remove(Keys.HIDDEN_TEMPLATE_IDS)
        }
    }
}
