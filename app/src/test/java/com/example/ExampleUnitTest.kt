package com.example

import com.example.data.model.ChoreEntity
import com.example.data.model.ChoreWithSteps
import com.example.data.model.CompanionBreed
import com.example.data.model.CompanionSpecies
import com.example.data.model.CustomCompanionConfig
import com.example.data.model.DogBondLevel
import com.example.data.model.DogMoodStage
import com.example.data.model.EnergyLevel
import com.example.data.model.RepeatFrequency
import com.example.data.model.StarterTemplates
import com.example.data.model.TinyStepEntity
import com.example.data.model.UserPreferences
import com.example.data.model.activeCompanionName
import com.example.data.model.activeCompanionSpecies
import com.example.data.model.activeTreatLabel
import com.example.data.model.messageFor
import com.example.data.repository.SproutStepRepository
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar

class ExampleUnitTest {

    @Test
    fun choreProgressAndNextStepAreComputedAccurately() {
        val chore = ChoreEntity(
            id = 1L,
            title = "Kitchen Reset",
            category = "Kitchen",
            iconKey = "kitchen",
            energyLevel = EnergyLevel.LOW.name
        )
        val steps = listOf(
            TinyStepEntity(id = 10L, choreId = 1L, description = "Step 1", stepOrder = 0, isCompleted = true),
            TinyStepEntity(id = 11L, choreId = 1L, description = "Step 2", stepOrder = 1, isCompleted = false),
            TinyStepEntity(id = 12L, choreId = 1L, description = "Step 3", stepOrder = 2, isCompleted = false)
        )
        val combined = ChoreWithSteps(chore, steps)

        assertEquals(1, combined.completedCount)
        assertEquals(3, combined.totalCount)
        assertEquals(1f / 3f, combined.progressFraction, 0.001f)
        assertFalse(combined.isFullyComplete)
        assertNotNull(combined.nextStep)
        assertEquals(11L, combined.nextStep?.id)
    }

    @Test
    fun starterTemplatesHaveGentleMicroSteps() {
        assertTrue(StarterTemplates.allTemplates.isNotEmpty())
        StarterTemplates.allTemplates.forEach { template ->
            assertTrue(template.steps.isNotEmpty())
            assertTrue(template.title.isNotBlank())
        }
    }

    @Test
    fun dogMoodHasFiveDistinctStages() {
        assertEquals(5, DogMoodStage.entries.size)
        assertEquals(listOf(1, 2, 3, 4, 5), DogMoodStage.entries.map { it.level })
    }

    @Test
    fun customCompanionImageFallsBackToNeutralThenHappy() {
        val config = CustomCompanionConfig(
            cryingUri = "crying",
            sadUri = "sad",
            happyUri = "happy",
            ecstaticUri = "ecstatic"
        )

        assertEquals("crying", config.imageUriFor(DogMoodStage.CRYING))
        assertEquals("sad", config.imageUriFor(DogMoodStage.SAD))
        assertEquals("happy", config.imageUriFor(DogMoodStage.NEUTRAL))
        assertEquals("happy", config.imageUriFor(DogMoodStage.HAPPY))
        assertEquals("ecstatic", config.imageUriFor(DogMoodStage.ECSTATIC))

        val neutralFallback = config.copy(neutralUri = "neutral", happyUri = "")
        assertEquals("neutral", neutralFallback.imageUriFor(DogMoodStage.HAPPY))
    }

    @Test
    fun activeCompanionNameFollowsSelectedBreedAndCustomCompanion() {
        assertEquals(
            "Nala",
            UserPreferences(companionBreed = CompanionBreed.NALA).activeCompanionName
        )
        assertEquals(
            "Kiwi & Pepper",
            UserPreferences(companionBreed = CompanionBreed.KIWI_AND_PEPPER).activeCompanionName
        )
        assertEquals(
            "Mochi",
            UserPreferences(
                companionBreed = CompanionBreed.NALA,
                isCustomCompanionActive = true,
                customCompanion = CustomCompanionConfig(customName = "Mochi")
            ).activeCompanionName
        )
    }

    @Test
    fun companionSpeciesAndTreatsFollowTheSelectedCompanion() {
        val expectedSpecies = mapOf(
            CompanionBreed.ACE to CompanionSpecies.DOG,
            CompanionBreed.NALA to CompanionSpecies.CAT,
            CompanionBreed.KIWI_AND_PEPPER to CompanionSpecies.BIRD,
            CompanionBreed.BUN_BUNS to CompanionSpecies.RABBIT,
            CompanionBreed.RED_PANDA to CompanionSpecies.RED_PANDA
        )

        expectedSpecies.forEach { (breed, species) ->
            val preferences = UserPreferences(companionBreed = breed)
            assertEquals(species, preferences.activeCompanionSpecies)
            assertEquals(species.treatLabel, preferences.activeTreatLabel)
        }

        val customPet = UserPreferences(
            isCustomCompanionActive = true,
            customCompanion = CustomCompanionConfig(
                customName = "Mochi",
                species = CompanionSpecies.GUINEA_PIG
            )
        )
        assertEquals(CompanionSpecies.GUINEA_PIG, customPet.activeCompanionSpecies)
        assertEquals("Hay Bites", customPet.activeTreatLabel)
        assertEquals(
            "Seed Stick",
            CompanionSpecies.BIRD.careActions.single { it.id == "give_biscuit" }.title
        )
        assertFalse(CompanionSpecies.BIRD.careActions.any { it.id == "play_fetch" })
        assertTrue(CompanionSpecies.entries.all { it.careActions.isNotEmpty() })
        assertEquals(
            "Hay Bite",
            customPet.activeCompanionSpecies.careActions.single { it.id == "give_biscuit" }.title
        )
    }

    @Test
    fun rewardAndCelebrationCopyIsNotDogSpecific() {
        val oldRewardTitles = StarterTemplates.rewardPool.mapNotNull { it.legacyTitle }.toSet()
        assertEquals(null, StarterTemplates.firstUnclaimedReward(oldRewardTitles))

        val allCopy = (
            StarterTemplates.rewardPool.flatMap { listOf(it.title, it.description) } +
                StarterTemplates.positiveAffirmations
            ).joinToString(" ").lowercase()

        assertFalse(Regex("\\bace\\b").containsMatchIn(allCopy))
        assertFalse(allCopy.contains("pup"))
        assertFalse(allCopy.contains("tail wag"))
        assertFalse(allCopy.contains("fetch"))
    }

    @Test
    fun moodMessagesUseTheSelectedCompanionName() {
        assertEquals(
            "Nala misses you! Even one 30-second step earns them a crunchy snack.",
            DogMoodStage.CRYING.messageFor("Nala")
        )
    }

    @Test
    fun dogBondLevelsAdvanceWithCarePoints() {
        assertEquals(DogBondLevel.NEW_PALS, DogBondLevel.entries.lastOrNull { 0 >= it.minCarePoints })
        assertEquals(DogBondLevel.TREAT_BUDDIES, DogBondLevel.entries.lastOrNull { 35 >= it.minCarePoints })
        assertEquals(DogBondLevel.SPOILED_PRINCE, DogBondLevel.entries.lastOrNull { 300 >= it.minCarePoints })
    }

    @Test
    fun dateKeyFormattingUsesIsoPattern() {
        val cal = Calendar.getInstance().apply {
            set(2026, Calendar.DECEMBER, 12)
        }
        assertEquals("2026-12-12", SproutStepRepository.formatDateKey(cal))
    }

    @Test
    fun energyLevelTreatsScaleFromLowToEnergized() {
        val lowStep = SproutStepRepository.computeTreatsForStep(EnergyLevel.LOW, choreCompleted = false)
        val steadyStep = SproutStepRepository.computeTreatsForStep(EnergyLevel.STEADY, choreCompleted = false)
        val brightStep = SproutStepRepository.computeTreatsForStep(EnergyLevel.BRIGHT, choreCompleted = false)

        assertTrue(lowStep < steadyStep)
        assertTrue(steadyStep < brightStep)
        assertEquals(10, lowStep)
        assertEquals(15, steadyStep)
        assertEquals(25, brightStep)

        val lowFinish = SproutStepRepository.computeTreatsForStep(EnergyLevel.LOW, choreCompleted = true)
        val steadyFinish = SproutStepRepository.computeTreatsForStep(EnergyLevel.STEADY, choreCompleted = true)
        val brightFinish = SproutStepRepository.computeTreatsForStep(EnergyLevel.BRIGHT, choreCompleted = true)

        assertTrue(lowFinish < steadyFinish)
        assertTrue(steadyFinish < brightFinish)
        assertEquals(listOf("Low", "Normal", "High"), EnergyLevel.entries.map { it.label })
    }

    @Test
    fun repeatFrequenciesCoverDailyWeeklyFortnightlyMonthly() {
        assertEquals(
            listOf("Daily", "Weekly", "Fortnightly", "Monthly"),
            RepeatFrequency.entries.map { it.label }
        )
    }

    @Test
    fun choreResetScheduleRespectsEachRepeatFrequency() {
        fun cal(year: Int, month: Int, day: Int) = Calendar.getInstance().apply {
            set(year, month, day, 0, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }

        // Daily
        assertFalse(SproutStepRepository.isChoreDueForReset("2026-12-13", RepeatFrequency.DAILY, cal(2026, Calendar.DECEMBER, 13)))
        assertTrue(SproutStepRepository.isChoreDueForReset("2026-12-13", RepeatFrequency.DAILY, cal(2026, Calendar.DECEMBER, 14)))

        // Weekly (7 days)
        assertFalse(SproutStepRepository.isChoreDueForReset("2026-12-13", RepeatFrequency.WEEKLY, cal(2026, Calendar.DECEMBER, 19)))
        assertTrue(SproutStepRepository.isChoreDueForReset("2026-12-13", RepeatFrequency.WEEKLY, cal(2026, Calendar.DECEMBER, 20)))

        // Fortnightly (14 days)
        assertFalse(SproutStepRepository.isChoreDueForReset("2026-12-13", RepeatFrequency.FORTNIGHTLY, cal(2026, Calendar.DECEMBER, 26)))
        assertTrue(SproutStepRepository.isChoreDueForReset("2026-12-13", RepeatFrequency.FORTNIGHTLY, cal(2026, Calendar.DECEMBER, 27)))

        // Monthly (calendar month)
        assertFalse(SproutStepRepository.isChoreDueForReset("2026-12-13", RepeatFrequency.MONTHLY, cal(2027, Calendar.JANUARY, 12)))
        assertTrue(SproutStepRepository.isChoreDueForReset("2026-12-13", RepeatFrequency.MONTHLY, cal(2027, Calendar.JANUARY, 13)))
        assertTrue(SproutStepRepository.isChoreDueForReset("2026-01-31", RepeatFrequency.MONTHLY, cal(2026, Calendar.FEBRUARY, 28)))
    }
}
