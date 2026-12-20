package com.example.data.model

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import androidx.room.Relation

enum class EnergyLevel(
    val label: String,
    val tagline: String,
    val treatsPerStep: Int,
    val choreBonusTreats: Int
) {
    LOW("Low", "Tiny, gentle wins from bed or nearby", treatsPerStep = 10, choreBonusTreats = 10),
    STEADY("Normal", "Comfortable 2–5 minute mini-resets", treatsPerStep = 15, choreBonusTreats = 15),
    BRIGHT("High", "Bigger momentum when focus feels flowing", treatsPerStep = 25, choreBonusTreats = 25)
}

enum class ThemePalette(val displayName: String, val subtitle: String) {
    WARM_BOTANICAL("Warm Cozy", "Soft sage, cream parchment & amber"),
    LAVENDER_SANCTUARY("Lavender Mist", "Calming dusk lavender & soft rose"),
    SUNLIT_TERRACOTTA("Sunlit Clay", "Warm terracotta, peach & honey"),
    MINT_CALM("Forest Mint", "Crisp eucalyptus, teal & moss"),
    CUSTOM("Custom Mix", "Customize with your own primary, accent & backdrop colors")
}

enum class DarkModePreference(val label: String) {
    SYSTEM("System"),
    LIGHT("Light"),
    DARK("Dark")
}

enum class ReminderWindow(val label: String, val hourOfDay: Int, val minute: Int) {
    MORNING("Morning (9:30 AM)", 9, 30),
    AFTERNOON("Afternoon (2:00 PM)", 14, 0),
    EVENING("Evening (7:00 PM)", 19, 0)
}

data class CompanionCareAction(
    val id: String,
    val title: String,
    val costTreats: Int,
    val moodBoost: Int,
    val iconKey: String,
    val reaction: String
)

private fun careAction(
    id: String,
    title: String,
    costTreats: Int = 10,
    moodBoost: Int = 12,
    iconKey: String = "heart",
    reaction: String = "{companion} enjoys a caring moment."
) = CompanionCareAction(id, title, costTreats, moodBoost, iconKey, reaction)

enum class CompanionSpecies(
    val displayName: String,
    val treatLabel: String,
    val careActions: List<CompanionCareAction>
) {
    DOG(
        "Dog",
        "Biscuits",
        listOf(
            careAction("belly_rubs", "Belly Rubs", reaction = "{companion} leans into the affection with a happy wiggle."),
            careAction("give_biscuit", "Honey Biscuit", 15, 18, "cookie", "{companion} happily enjoys the biscuit."),
            careAction("feed_meal", "Yummy Dinner Bowl", 25, 25, "bowl", "{companion} enjoys dinner and does a happy little spin."),
            careAction("play_fetch", "Play Fetch", 30, 30, "ball", "Playtime engaged! {companion} is ready for another round."),
            careAction("cozy_nap", "Warm Blanket Tuck", 15, 15, "blanket", "{companion} sighs softly and curls up cozy beside you.")
        )
    ),
    CAT(
        "Cat",
        "Cat Treats",
        listOf(
            careAction("head_scritches", "Head Scritches"),
            careAction("give_biscuit", "Salmon Bites", 15, 18, "cookie"),
            careAction("feed_meal", "Cozy Dinner Bowl", 25, 25, "bowl"),
            careAction("wand_chase", "Wand Chase", 30, 30, "ball"),
            careAction("window_perch", "Sunny Window Perch", 15, 15, "blanket")
        )
    ),
    BIRD(
        "Bird",
        "Seed Treats",
        listOf(
            careAction("gentle_whistle", "Gentle Whistle"),
            careAction("give_biscuit", "Seed Stick", 15, 18, "cookie"),
            careAction("foraging_mix", "Foraging Mix", 25, 25, "bowl"),
            careAction("bell_play", "Bell Play", 30, 30, "ball"),
            careAction("cozy_perch", "Cozy Perch", 15, 15, "blanket")
        )
    ),
    RABBIT(
        "Rabbit",
        "Hay Bites",
        listOf(
            careAction("gentle_pets", "Gentle Pets"),
            careAction("give_biscuit", "Carrot Crunch", 15, 18, "cookie"),
            careAction("fresh_hay", "Fresh Hay", 25, 25, "bowl"),
            careAction("tunnel_time", "Tunnel Time", 30, 30, "ball"),
            careAction("cozy_hideaway", "Cozy Hideaway", 15, 15, "blanket")
        )
    ),
    FISH(
        "Fish",
        "Fish Flakes",
        listOf(
            careAction("aquarium_plants", "Aquarium Plants"),
            careAction("give_biscuit", "Fish Flakes", 15, 18, "cookie"),
            careAction("feeding_time", "Feeding Time", 25, 25, "bowl"),
            careAction("bubble_chase", "Bubble Chase", 30, 30, "ball"),
            careAction("quiet_current", "Quiet Current", 15, 15, "blanket")
        )
    ),
    HAMSTER(
        "Hamster",
        "Seed Treats",
        listOf(
            careAction("digging_box", "Fresh Digging Box"),
            careAction("give_biscuit", "Seed Treat", 15, 18, "cookie"),
            careAction("fresh_bedding", "Fresh Bedding", 25, 25, "bowl"),
            careAction("wheel_time", "Wheel Time", 30, 30, "ball"),
            careAction("cozy_nest", "Cozy Nest", 15, 15, "blanket")
        )
    ),
    GUINEA_PIG(
        "Guinea Pig",
        "Hay Bites",
        listOf(
            careAction("gentle_cuddles", "Gentle Cuddles"),
            careAction("give_biscuit", "Hay Bite", 15, 18, "cookie"),
            careAction("veggie_nibbles", "Veggie Nibbles", 25, 25, "bowl"),
            careAction("floor_time", "Floor Time", 30, 30, "ball"),
            careAction("hidey_house", "Hidey House", 15, 15, "blanket")
        )
    ),
    REPTILE(
        "Reptile",
        "Reptile Treats",
        listOf(
            careAction("habitat_enrichment", "Habitat Enrichment"),
            careAction("give_biscuit", "Favorite Treat", 15, 18, "cookie"),
            careAction("feeding_time", "Feeding Time", 25, 25, "bowl"),
            careAction("explore_time", "Explore Time", 30, 30, "ball"),
            careAction("basking_spot", "Sunny Basking Spot", 15, 15, "blanket")
        )
    ),
    FERRET(
        "Ferret",
        "Ferret Treats",
        listOf(
            careAction("tunnel_play", "Tunnel Play"),
            careAction("give_biscuit", "Meat Bite", 15, 18, "cookie"),
            careAction("dinner_time", "Dinner Bowl", 25, 25, "bowl"),
            careAction("toy_chase", "Chase a Toy", 30, 30, "ball"),
            careAction("hammock_nap", "Hammock Nap", 15, 15, "blanket")
        )
    ),
    RED_PANDA(
        "Red Panda",
        "Treats",
        listOf(
            careAction("bamboo_bites", "Bamboo Bites", 15, 18, "cookie"),
            careAction("puzzle_feeder", "Puzzle Feeder", 25, 25, "bowl"),
            careAction("enrichment_toy", "Enrichment Toy"),
            careAction("forest_adventure", "Forest Adventure", 30, 30, "ball"),
            careAction("cozy_rest", "Cozy Rest", 15, 15, "blanket")
        )
    ),
    OTHER(
        "Other",
        "Treats",
        listOf(
            careAction("gentle_attention", "Gentle Attention"),
            careAction("give_biscuit", "Favorite Treat", 15, 18, "cookie"),
            careAction("favorite_meal", "Favorite Meal", 25, 25, "bowl"),
            careAction("enrichment_play", "Enrichment Play", 30, 30, "ball"),
            careAction("cozy_rest", "Cozy Rest", 15, 15, "blanket")
        )
    )
}

enum class CompanionBreed(
    val displayName: String,
    val description: String,
    val iconKey: String,
    val species: CompanionSpecies
) {
    ACE("Ace", "Your loyal and original dog companion.", "pets", CompanionSpecies.DOG),
    NALA("Nala", "Sweet and cuddly black cat companion.", "cat", CompanionSpecies.CAT),
    KIWI_AND_PEPPER("Kiwi & Pepper", "Cheerful and chatty bird companions.", "pets", CompanionSpecies.BIRD),
    BUN_BUNS("Bun Buns", "Gentle, hoppy, and peaceful bunny companion.", "spa", CompanionSpecies.RABBIT),
    RED_PANDA(
        "Red Panda",
        "Clever, energetic, and adventurous red panda companion.",
        "auto_awesome",
        CompanionSpecies.RED_PANDA
    )
}

data class AnalyticsSummary(
    val totalStepsCompletedAllTime: Int,
    val totalChoresCompletedAllTime: Int,
    val averageCompletionRate: Float,
    val energyDistribution: Map<EnergyLevel, Int>,
    val weeklyCompletions: List<DailyCompletionStat>
)

data class DailyCompletionStat(
    val dateKey: String,
    val dayLabel: String,
    val stepsCompleted: Int,
    val choresCompleted: Int
)

enum class RepeatFrequency(val label: String) {
    DAILY("Daily"),
    WEEKLY("Weekly"),
    FORTNIGHTLY("Fortnightly"),
    MONTHLY("Monthly")
}

@Entity(tableName = "chores")
data class ChoreEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val category: String,
    val iconKey: String,
    val energyLevel: String,
    val sortOrder: Int = 0,
    val isArchived: Boolean = false,
    val createdAtMillis: Long = System.currentTimeMillis(),
    val repeatFrequency: String = RepeatFrequency.DAILY.name,
    val lastResetDateKey: String = ""
) {
    fun parsedEnergy(): EnergyLevel =
        EnergyLevel.entries.firstOrNull { it.name == energyLevel } ?: EnergyLevel.LOW

    fun parsedRepeatFrequency(): RepeatFrequency =
        RepeatFrequency.entries.firstOrNull { it.name == repeatFrequency } ?: RepeatFrequency.DAILY
}

@Entity(
    tableName = "tiny_steps",
    foreignKeys = [
        ForeignKey(
            entity = ChoreEntity::class,
            parentColumns = ["id"],
            childColumns = ["choreId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("choreId")]
)
data class TinyStepEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val choreId: Long,
    val description: String,
    val durationHint: String = "1 min",
    val stepOrder: Int = 0,
    val isCompleted: Boolean = false,
    val completedAtMillis: Long? = null
)

data class ChoreWithSteps(
    @Embedded val chore: ChoreEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "choreId"
    )
    val steps: List<TinyStepEntity>
) {
    val orderedSteps: List<TinyStepEntity>
        get() = steps.sortedBy { it.stepOrder }

    val completedCount: Int
        get() = steps.count { it.isCompleted }

    val totalCount: Int
        get() = steps.size

    val progressFraction: Float
        get() = if (steps.isEmpty()) 0f else completedCount.toFloat() / steps.size.toFloat()

    val isFullyComplete: Boolean
        get() = steps.isNotEmpty() && completedCount == steps.size

    val nextStep: TinyStepEntity?
        get() = orderedSteps.firstOrNull { !it.isCompleted }
}

@Entity(tableName = "daily_progress")
data class DailyProgressEntity(
    @PrimaryKey val dateKey: String,
    val stepsCompleted: Int = 0,
    val xpEarned: Int = 0,
    val chestClaimed: Boolean = false,
    val isGraceDay: Boolean = false
)

@Entity(tableName = "unlocked_rewards")
data class UnlockedRewardEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val description: String,
    val badgeKey: String,
    val xpBonus: Int,
    val unlockedDateKey: String,
    val unlockedAtMillis: Long = System.currentTimeMillis()
)

data class TemplateStep(
    val description: String,
    val durationHint: String
)

data class ChoreTemplate(
    val id: String,
    val title: String,
    val category: String,
    val iconKey: String,
    val energyLevel: EnergyLevel,
    val encouragingNote: String,
    val steps: List<TemplateStep>
)

data class NextTinyStepSpotlight(
    val chore: ChoreEntity,
    val step: TinyStepEntity,
    val stepNumber: Int,
    val totalStepsInChore: Int
)

@Entity(tableName = "custom_templates")
data class CustomTemplateEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val category: String,
    val iconKey: String,
    val energyLevel: String,
    val repeatFrequency: String = RepeatFrequency.DAILY.name,
    val encouragingNote: String = "Saved from your custom chore list.",
    val createdAtMillis: Long = System.currentTimeMillis()
) {
    fun parsedEnergy(): EnergyLevel =
        EnergyLevel.entries.firstOrNull { it.name == energyLevel } ?: EnergyLevel.LOW

    fun parsedRepeatFrequency(): RepeatFrequency =
        RepeatFrequency.entries.firstOrNull { it.name == repeatFrequency } ?: RepeatFrequency.DAILY
}

@Entity(
    tableName = "custom_template_steps",
    foreignKeys = [
        ForeignKey(
            entity = CustomTemplateEntity::class,
            parentColumns = ["id"],
            childColumns = ["templateId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("templateId")]
)
data class CustomTemplateStepEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val templateId: Long,
    val description: String,
    val durationHint: String = "1 min",
    val stepOrder: Int = 0
)

data class CustomTemplateWithSteps(
    @Embedded val template: CustomTemplateEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "templateId"
    )
    val steps: List<CustomTemplateStepEntity>
) {
    val orderedSteps: List<CustomTemplateStepEntity>
        get() = steps.sortedBy { it.stepOrder }

    fun toChoreTemplate(): ChoreTemplate = ChoreTemplate(
        id = "custom_${template.id}",
        title = template.title,
        category = template.category,
        iconKey = template.iconKey,
        energyLevel = template.parsedEnergy(),
        encouragingNote = template.encouragingNote,
        steps = orderedSteps.map { TemplateStep(it.description, it.durationHint) }
    )
}

data class DogMoodBreakdown(
    val baseScore: Int,
    val taskBonus: Int,
    val careBonus: Int,
    val totalScore: Int,
    val stage: DogMoodStage
)

fun parseDurationHintSeconds(hint: String): Int {
    val lower = hint.trim().lowercase()
    val number = Regex("""(\d+)""").find(lower)?.groupValues?.getOrNull(1)?.toIntOrNull()
        ?: return 60
    return when {
        "sec" in lower -> number.coerceIn(10, 3600)
        "min" in lower -> (number * 60).coerceIn(30, 3600)
        else -> 60
    }
}

enum class DogMoodStage(
    val level: Int,
    val title: String,
    val shortLabel: String,
    val message: String
) {
    CRYING(
        level = 1,
        title = "Crying",
        shortLabel = "Crying",
        message = "Ace misses you! Even one 30-second step earns them a crunchy snack."
    ),
    SAD(
        level = 2,
        title = "Sad",
        shortLabel = "Sad",
        message = "Ace could use a little cheer—complete one tiny step to lift their spirits."
    ),
    NEUTRAL(
        level = 3,
        title = "Neutral",
        shortLabel = "Neutral",
        message = "Ace is here and hopeful! Keep going at your own gentle pace."
    ),
    HAPPY(
        level = 4,
        title = "Happy",
        shortLabel = "Happy",
        message = "Ace is glowing with happiness! Look how bright their smile is."
    ),
    ECSTATIC(
        level = 5,
        title = "Ecstatic",
        shortLabel = "Ecstatic",
        message = "Full zoomies and sparkles! Ace is over the moon with you!"
    )
}

enum class DogBondLevel(
    val title: String,
    val minCarePoints: Int,
    val subtitle: String
) {
    NEW_PALS("Cozy Roommates", 0, "Earn treats from tiny steps to spoil Ace."),
    TREAT_BUDDIES("Treat Buddies", 30, "Ace listens for every happy step you take."),
    TAIL_WAG_TEAM("Tail-Wag Team", 80, "You and Ace are unstoppable in small doses."),
    BEST_FRIENDS("Best Friends", 160, "Ace feels safe, fed, and so loved."),
    SPOILED_PRINCE("Spoiled Royal Ace", 260, "Maximum cuddles, treats, and joy!")
}

fun DogMoodStage.messageFor(companionName: String): String {
    val clean = companionName.trim().ifBlank { "Ace" }
    return if (clean == "Ace") message else message.replace("Ace", clean)
}

fun CompanionCareAction.reactionFor(companionName: String): String {
    val clean = companionName.trim().ifBlank { "My Pet" }
    return reaction.replace("{companion}", clean)
}

fun DogBondLevel.titleFor(companionName: String): String {
    val clean = companionName.trim().ifBlank { "Ace" }
    return if (clean == "Ace") title else title.replace("Ace", clean)
}

fun DogBondLevel.subtitleFor(companionName: String): String {
    val clean = companionName.trim().ifBlank { "Ace" }
    return if (clean == "Ace") subtitle else subtitle.replace("Ace", clean)
}

data class StreakSummary(
    val currentStreakDays: Int,
    val longestStreakDays: Int,
    val graceDaysUsedRecently: Int,
    val recentSevenDays: List<DayStatusDot>
)

data class DayStatusDot(
    val dateKey: String,
    val shortLabel: String,
    val stepsCompleted: Int,
    val metGoal: Boolean,
    val isGraceDay: Boolean,
    val isToday: Boolean
)

data class CustomColorSchemeConfig(
    val primaryArgb: Long = 0xFFD96218L,
    val accentArgb: Long = 0xFFF4C430L,
    val backdropArgb: Long = 0xFFF7F4EEL
)

data class CustomCompanionConfig(
    val customName: String = "My Pet",
    val species: CompanionSpecies = CompanionSpecies.DOG,
    val cryingUri: String = "",
    val sadUri: String = "",
    val neutralUri: String = "",
    val happyUri: String = "",
    val ecstaticUri: String = ""
) {
    fun imageUriFor(stage: DogMoodStage): String {
        val stageUri = when (stage) {
            DogMoodStage.CRYING -> cryingUri
            DogMoodStage.SAD -> sadUri
            DogMoodStage.NEUTRAL -> neutralUri
            DogMoodStage.HAPPY -> happyUri
            DogMoodStage.ECSTATIC -> ecstaticUri
        }
        return stageUri.ifBlank { neutralUri.ifBlank { happyUri } }
    }
}

data class UserPreferences(
    val themePalette: ThemePalette = ThemePalette.CUSTOM,
    val darkMode: DarkModePreference = DarkModePreference.SYSTEM,
    val customColors: CustomColorSchemeConfig = CustomColorSchemeConfig(),
    val dailyStepGoal: Int = 3,
    val totalXp: Int = 0,
    val treatsBalance: Int = 20,
    val totalCarePoints: Int = 0,
    val lastCareDateKey: String = "",
    val todayCareBoost: Int = 0,
    val gentleMotion: Boolean = false,
    val hapticsEnabled: Boolean = true,
    val dogName: String = "Ace",
    val remindersEnabled: Boolean = false,
    val reminderWindow: ReminderWindow = ReminderWindow.AFTERNOON,
    val companionBreed: CompanionBreed = CompanionBreed.ACE,
    val isCustomCompanionActive: Boolean = false,
    val customCompanion: CustomCompanionConfig = CustomCompanionConfig(),
    val energyFilter: EnergyLevel? = null,
    val hasSeededInitialData: Boolean = false,
    val hasSeenOnboarding: Boolean = false,
    val skippedStepId: Long? = null,
    val hiddenTemplateIds: Set<String> = emptySet()
)

val UserPreferences.activeCompanionName: String
    get() = when {
        isCustomCompanionActive -> customCompanion.customName.trim().ifBlank { "My Pet" }
        companionBreed == CompanionBreed.ACE -> dogName.trim().ifBlank { "Ace" }
        else -> companionBreed.displayName
    }

val UserPreferences.activeCompanionSpecies: CompanionSpecies
    get() = if (isCustomCompanionActive) customCompanion.species else companionBreed.species

val UserPreferences.activeTreatLabel: String
    get() = activeCompanionSpecies.treatLabel
