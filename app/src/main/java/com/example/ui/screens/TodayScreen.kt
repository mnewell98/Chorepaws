package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BookmarkAdd
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.Spa
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.ChoreWithSteps
import com.example.data.model.EnergyLevel
import com.example.data.model.NextTinyStepSpotlight
import com.example.data.model.RepeatFrequency
import com.example.data.model.TinyStepEntity
import com.example.data.model.activeCompanionName
import com.example.data.model.activeTreatLabel
import com.example.data.model.messageFor
import com.example.data.model.parseDurationHintSeconds
import com.example.ui.SproutUiState
import com.example.ui.StepTimerState
import com.example.ui.components.BotanicalProgressBar
import com.example.ui.components.CompanionAvatarView
import com.example.ui.components.choreIconForKey
import com.example.ui.theme.LocalSproutColors
import com.example.widget.companionMoodDrawableRes
import com.example.widget.aceMoodFrameColor
import java.util.Calendar
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TodayScreen(
    uiState: SproutUiState,
    onCompleteSpotlight: (Long) -> Unit,
    onSkipSpotlight: (Long) -> Unit,
    onToggleStep: (Long) -> Unit,
    onToggleChoreExpand: (Long) -> Unit,
    onResetChore: (Long) -> Unit,
    onChangeChoreRepeat: (Long, RepeatFrequency) -> Unit,
    onEditChore: (ChoreWithSteps) -> Unit,
    onSaveChoreAsTemplate: (ChoreWithSteps) -> Unit,
    onDeleteChore: (Long) -> Unit,
    onSelectEnergyFilter: (EnergyLevel?) -> Unit,
    onToggleStepTimer: (Long, Int) -> Unit,
    onResetStepTimer: () -> Unit,
    onOpenCreateChore: () -> Unit,
    onOpenRewards: () -> Unit,
    onOpenTemplates: () -> Unit,
    modifier: Modifier = Modifier
) {
    val sproutColors = LocalSproutColors.current
    val haptics = LocalHapticFeedback.current
    val hapticsEnabled = uiState.preferences.hapticsEnabled
    val companionName = uiState.preferences.activeCompanionName
    val treatLabel = uiState.preferences.activeTreatLabel
    val dailyGoal = uiState.preferences.dailyStepGoal
    val stepsToday = uiState.todayProgress.stepsCompleted
    val chestReady = stepsToday >= dailyGoal && !uiState.todayProgress.chestClaimed

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 1. Cozy Botanical Companion Greeting & Streak/XP Header
            item {
                CompanionGreetingCard(
                    uiState = uiState,
                    onOpenRewards = onOpenRewards
                )
            }

            // 2. Daily Progress Bar & Reward Chest Callout
            item {
                DailyGoalProgressCard(
                    companionName = companionName,
                    treatLabel = treatLabel,
                    stepsToday = stepsToday,
                    dailyGoal = dailyGoal,
                    chestReady = chestReady,
                    chestClaimed = uiState.todayProgress.chestClaimed,
                    onOpenRewards = onOpenRewards
                )
            }

            // 3. One-Step Focus Spotlight Card (Prevents Overwhelm)
            item {
                val spotlight = uiState.spotlight
                if (spotlight != null) {
                    NextTinyStepSpotlightCard(
                        spotlight = spotlight,
                        timerState = uiState.timerState,
                        treatLabel = treatLabel,
                        onToggleTimer = {
                            val secs = parseDurationHintSeconds(spotlight.step.durationHint)
                            onToggleStepTimer(spotlight.step.id, secs)
                        },
                        onResetTimer = onResetStepTimer,
                        onDone = {
                            if (hapticsEnabled) {
                                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                            }
                            onCompleteSpotlight(spotlight.step.id)
                        },
                        onSkip = { onSkipSpotlight(spotlight.step.id) }
                    )
                } else {
                    AllDoneRestCard(
                        companionName = companionName,
                        onBrowseTemplates = onOpenTemplates
                    )
                }
            }

            // 4. Gentle Energy Check-In Filter Chips
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = stringResource(R.string.energy_prompt),
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.8f)
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val activeFilter = uiState.preferences.energyFilter
                        FilterChip(
                            selected = activeFilter == null,
                            onClick = { onSelectEnergyFilter(null) },
                            label = { Text(stringResource(R.string.energy_all)) },
                            modifier = Modifier.testTag("energy_chip_all"),
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer
                            )
                        )
                        EnergyLevel.entries.forEach { level ->
                            FilterChip(
                                selected = activeFilter == level,
                                onClick = {
                                    onSelectEnergyFilter(if (activeFilter == level) null else level)
                                },
                                label = { Text("${level.label} (+${level.treatsPerStep} $treatLabel)") },
                                modifier = Modifier.testTag("energy_chip_${level.name.lowercase()}"),
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer
                                )
                            )
                        }
                    }
                }
            }

            // 5. Chore Cards with Individual Progress Bars & Tiny Steps
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Your Gentle Chores",
                            style = MaterialTheme.typography.headlineSmall
                        )
                        Text(
                            text = "${uiState.chores.count { it.isFullyComplete }}/${uiState.chores.size} finished",
                            style = MaterialTheme.typography.labelMedium,
                            color = sproutColors.gentleSuccess
                        )
                    }
                    FilledTonalButton(
                        onClick = onOpenCreateChore,
                        shape = RoundedCornerShape(14.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("add_chore_fab")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(stringResource(R.string.add_chore_fab))
                    }
                }
            }

            if (uiState.filteredChores.isEmpty()) {
                item {
                    val activeFilter = uiState.preferences.energyFilter
                    if (activeFilter != null && uiState.chores.isNotEmpty()) {
                        FilteredEmptyChoresCard(
                            energyLabel = activeFilter.label,
                            onShowAll = { onSelectEnergyFilter(null) }
                        )
                    } else {
                        EmptyChoresCard(onOpenTemplates = onOpenTemplates)
                    }
                }
            } else {
                items(
                    items = uiState.filteredChores,
                    key = { it.chore.id }
                ) { choreWithSteps ->
                    ChoreExpandableCard(
                        choreWithSteps = choreWithSteps,
                        treatLabel = treatLabel,
                        isExpanded = choreWithSteps.chore.id in uiState.expandedChoreIds,
                        onToggleExpand = { onToggleChoreExpand(choreWithSteps.chore.id) },
                        onToggleStep = { stepId ->
                            if (hapticsEnabled) {
                                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                            }
                            onToggleStep(stepId)
                        },
                        onResetChore = { onResetChore(choreWithSteps.chore.id) },
                        onChangeRepeat = { frequency -> onChangeChoreRepeat(choreWithSteps.chore.id, frequency) },
                        onEditChore = { onEditChore(choreWithSteps) },
                        onSaveAsTemplate = { onSaveChoreAsTemplate(choreWithSteps) },
                        onDeleteChore = { onDeleteChore(choreWithSteps.chore.id) }
                    )
                }
            }
        }
    }
}

@Composable
private fun CompanionGreetingCard(
    uiState: SproutUiState,
    onOpenRewards: () -> Unit
) {
    val sproutColors = LocalSproutColors.current
    val companionName = uiState.preferences.activeCompanionName
    val greeting = remember(uiState.todayProgress.dateKey) {
        val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        when {
            hour < 12 -> "Soft morning"
            hour < 17 -> "Gentle afternoon"
            else -> "Cozy evening"
        }
    }

    Card(
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(28.dp))
            .clickable(onClick = onOpenRewards)
            .testTag("ace_companion_card")
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(
                            sproutColors.ambientGlowStart.copy(alpha = 0.45f),
                            sproutColors.ambientGlowEnd.copy(alpha = 0.35f)
                        )
                    )
                )
                .padding(18.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(82.dp)
                        .clip(RoundedCornerShape(22.dp))
                        .background(aceMoodFrameColor(uiState.dogMood))
                        .padding(4.dp)
                ) {
                    CompanionAvatarView(
                        breed = uiState.preferences.companionBreed,
                        stage = uiState.dogMood,
                        isCustom = uiState.preferences.isCustomCompanionActive,
                        customConfig = uiState.preferences.customCompanion,
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(RoundedCornerShape(18.dp))
                    )
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = greeting,
                            style = MaterialTheme.typography.headlineSmall,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Surface(
                            color = MaterialTheme.colorScheme.primaryContainer,
                            shape = CircleShape
                        ) {
                            Text(
                                text = "$companionName: ${uiState.dogMood.title}",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                            )
                        }
                    }
                    Text(
                        text = uiState.dogMood.messageFor(companionName),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            color = sproutColors.rewardGoldContainer,
                            shape = CircleShape,
                            modifier = Modifier
                                .clip(CircleShape)
                                .clickable(onClick = onOpenRewards)
                                .testTag("header_streak_pill")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.LocalFireDepartment,
                                    contentDescription = "Streak",
                                    tint = sproutColors.streakWarm,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = "${uiState.streakSummary.currentStreakDays}d streak",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = sproutColors.onRewardGoldContainer
                                )
                            }
                        }
                        Surface(
                            color = MaterialTheme.colorScheme.primaryContainer,
                            shape = CircleShape,
                            modifier = Modifier
                                .clip(CircleShape)
                                .clickable(onClick = onOpenRewards)
                                .testTag("header_treats_pill")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.AutoAwesome,
                                    contentDescription = uiState.preferences.activeTreatLabel,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(15.dp)
                                )
                                Text(
                                    text = "${uiState.preferences.treatsBalance} ${uiState.preferences.activeTreatLabel}",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DailyGoalProgressCard(
    companionName: String,
    treatLabel: String,
    stepsToday: Int,
    dailyGoal: Int,
    chestReady: Boolean,
    chestClaimed: Boolean,
    onOpenRewards: () -> Unit
) {
    val sproutColors = LocalSproutColors.current
    val fraction = if (dailyGoal <= 0) 1f else (stepsToday.toFloat() / dailyGoal.toFloat()).coerceIn(0f, 1f)

    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Today's Gentle Goal",
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = "$stepsToday of $dailyGoal tiny steps",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            BotanicalProgressBar(
                progress = fraction,
                height = 14.dp
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = when {
                        chestClaimed -> "Treat box opened—$companionName is ecstatic!"
                        chestReady -> "$companionName's Daily Treat Box is ready to open!"
                        stepsToday == 0 ->
                            "Just 1 tiny step earns ${treatLabel.lowercase()} to care for $companionName."
                        else -> "${(dailyGoal - stepsToday).coerceAtLeast(1)} more tiny step(s) for $companionName's treat box."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f)
                )
                if (chestReady) {
                    Surface(
                        color = sproutColors.rewardGoldContainer,
                        shape = CircleShape,
                        modifier = Modifier
                            .padding(start = 8.dp)
                            .clip(CircleShape)
                            .clickable(onClick = onOpenRewards)
                            .testTag("chest_ready_chip")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CardGiftcard,
                                contentDescription = null,
                                tint = sproutColors.rewardGold,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "Feed",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = sproutColors.onRewardGoldContainer
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun NextTinyStepSpotlightCard(
    spotlight: NextTinyStepSpotlight,
    timerState: StepTimerState?,
    treatLabel: String,
    onToggleTimer: () -> Unit,
    onResetTimer: () -> Unit,
    onDone: () -> Unit,
    onSkip: () -> Unit
) {
    val sproutColors = LocalSproutColors.current
    val defaultSeconds = remember(spotlight.step.durationHint) {
        parseDurationHintSeconds(spotlight.step.durationHint)
    }

    Card(
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.58f)
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("spotlight_step_card")
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = MaterialTheme.colorScheme.primary,
                    shape = CircleShape
                ) {
                    Text(
                        text = stringResource(R.string.spotlight_badge),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                    )
                }
                Text(
                    text = "Step ${spotlight.stepNumber} of ${spotlight.totalStepsInChore} • ${spotlight.step.durationHint}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = choreIconForKey(spotlight.chore.iconKey),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = spotlight.chore.title,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            Text(
                text = spotlight.step.description,
                style = MaterialTheme.typography.headlineSmall
            )

            // Optional Gentle Micro-Timer
            val remaining = timerState?.remainingSeconds ?: defaultSeconds
            val mins = remaining / 60
            val secs = remaining % 60
            val formattedTime = String.format(Locale.US, "%d:%02d", mins, secs)

            Surface(
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.65f),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Timer,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = when {
                                timerState?.isFinished == true -> "Timer complete ($formattedTime)"
                                timerState != null -> "Gentle timer • $formattedTime"
                                else -> "Try a ${spotlight.step.durationHint} timer"
                            },
                            style = MaterialTheme.typography.labelLarge,
                            modifier = Modifier.weight(1f)
                        )
                        TextButton(
                            onClick = onToggleTimer,
                            modifier = Modifier.testTag("spotlight_timer_toggle")
                        ) {
                            Icon(
                                imageVector = if (timerState?.isRunning == true) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                when {
                                    timerState?.isRunning == true -> "Pause"
                                    timerState != null && !timerState.isFinished -> "Resume"
                                    else -> "Start"
                                }
                            )
                        }
                        if (timerState != null) {
                            TextButton(
                                onClick = onResetTimer,
                                modifier = Modifier.testTag("spotlight_timer_reset")
                            ) {
                                Text("Reset")
                            }
                        }
                    }
                    if (timerState != null) {
                        BotanicalProgressBar(
                            progress = timerState.progressFraction,
                            height = 6.dp
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(
                    onClick = onDone,
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .height(52.dp)
                        .testTag("spotlight_done_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Check,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "${stringResource(R.string.spotlight_done_cta)} (+${spotlight.chore.parsedEnergy().treatsPerStep} $treatLabel)",
                        style = MaterialTheme.typography.labelLarge
                    )
                }

                OutlinedButton(
                    onClick = onSkip,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .height(52.dp)
                        .testTag("spotlight_skip_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.SkipNext,
                        contentDescription = stringResource(R.string.spotlight_skip_cta),
                        tint = sproutColors.streakWarm
                    )
                }
            }
        }
    }
}

@Composable
private fun AllDoneRestCard(
    companionName: String,
    onBrowseTemplates: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("all_done_rest_card")
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Image(
                painter = painterResource(id = R.drawable.img_rest_garden_1797083384848),
                contentDescription = "Peaceful tea and fern sanctuary",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(148.dp)
                    .clip(RoundedCornerShape(20.dp))
            )
            Text(
                text = stringResource(R.string.all_done_title),
                style = MaterialTheme.typography.headlineSmall
            )
            Text(
                text = stringResource(R.string.all_done_body, companionName),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            OutlinedButton(
                onClick = onBrowseTemplates,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("all_done_add_button")
            ) {
                Icon(Icons.Rounded.Add, contentDescription = null)
                Spacer(modifier = Modifier.width(6.dp))
                Text("Pick Another Gentle Template")
            }
        }
    }
}

@Composable
private fun FilteredEmptyChoresCard(
    energyLabel: String,
    onShowAll: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.Spa,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(36.dp)
            )
            Text(
                text = "No $energyLabel energy chores right now",
                style = MaterialTheme.typography.titleMedium
            )
            Text(
                text = "Try showing all tasks or pick a gentle template that matches how you feel.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Button(
                onClick = onShowAll,
                modifier = Modifier.minimumInteractiveComponentSize()
            ) {
                Text("Show All Tasks")
            }
        }
    }
}

@Composable
private fun EmptyChoresCard(onOpenTemplates: () -> Unit) {
    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.Spa,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(40.dp)
            )
            Text(
                text = "Your list is clear and calm",
                style = MaterialTheme.typography.titleMedium
            )
            Text(
                text = "Tap below to choose a tiny template or make your own gentle checklist.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Button(
                onClick = onOpenTemplates,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("empty_browse_templates_button")
            ) {
                Text("Browse Templates")
            }
        }
    }
}

@Composable
private fun ChoreExpandableCard(
    choreWithSteps: ChoreWithSteps,
    treatLabel: String,
    isExpanded: Boolean,
    onToggleExpand: () -> Unit,
    onToggleStep: (Long) -> Unit,
    onResetChore: () -> Unit,
    onChangeRepeat: (RepeatFrequency) -> Unit,
    onEditChore: () -> Unit,
    onSaveAsTemplate: () -> Unit,
    onDeleteChore: () -> Unit
) {
    val chore = choreWithSteps.chore
    val steps = choreWithSteps.orderedSteps
    val repeat = chore.parsedRepeatFrequency()
    var menuOpen by remember { mutableStateOf(false) }
    var repeatDialogOpen by remember { mutableStateOf(false) }

    val cardBg by animateColorAsState(
        targetValue = if (choreWithSteps.isFullyComplete) {
            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)
        } else {
            MaterialTheme.colorScheme.surface
        },
        animationSpec = spring(stiffness = Spring.StiffnessLow),
        label = "chore_card_bg"
    )

    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = cardBg),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("chore_card_${chore.id}")
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .clickable(onClick = onToggleExpand)
                    .padding(vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(MaterialTheme.colorScheme.primaryContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = choreIconForKey(chore.iconKey),
                        contentDescription = chore.category,
                        tint = MaterialTheme.colorScheme.primary
                    )
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = chore.title,
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    val energy = chore.parsedEnergy()
                    Text(
                        text = "${choreWithSteps.completedCount}/${choreWithSteps.totalCount} steps • ${energy.label} (+${energy.treatsPerStep} $treatLabel) • ${repeat.label}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Box {
                    IconButton(
                        onClick = { menuOpen = true },
                        modifier = Modifier.minimumInteractiveComponentSize()
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.MoreVert,
                            contentDescription = "Chore options"
                        )
                    }
                    DropdownMenu(
                        expanded = menuOpen,
                        onDismissRequest = { menuOpen = false }
                    ) {
                        DropdownMenuItem(
                            text = { Text("Edit chore") },
                            leadingIcon = { Icon(Icons.Rounded.Edit, contentDescription = null) },
                            onClick = {
                                menuOpen = false
                                onEditChore()
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Repeat: ${repeat.label}") },
                            leadingIcon = { Icon(Icons.Rounded.Repeat, contentDescription = null) },
                            onClick = {
                                menuOpen = false
                                repeatDialogOpen = true
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Save as template") },
                            leadingIcon = { Icon(Icons.Rounded.BookmarkAdd, contentDescription = null) },
                            onClick = {
                                menuOpen = false
                                onSaveAsTemplate()
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Reset steps now") },
                            leadingIcon = { Icon(Icons.Rounded.Refresh, contentDescription = null) },
                            onClick = {
                                menuOpen = false
                                onResetChore()
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Remove chore") },
                            leadingIcon = { Icon(Icons.Rounded.DeleteOutline, contentDescription = null) },
                            onClick = {
                                menuOpen = false
                                onDeleteChore()
                            }
                        )
                    }
                }

                Icon(
                    imageVector = if (isExpanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                    contentDescription = if (isExpanded) "Collapse steps" else "Expand steps"
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            BotanicalProgressBar(
                progress = choreWithSteps.progressFraction,
                height = 8.dp
            )

            AnimatedVisibility(
                visible = isExpanded,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                Column(
                    modifier = Modifier.padding(top = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Surface(
                        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.7f),
                        shape = CircleShape,
                        modifier = Modifier
                            .clip(CircleShape)
                            .clickable { repeatDialogOpen = true }
                            .testTag("chore_repeat_pill_${chore.id}")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Repeat,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.size(15.dp)
                            )
                            Text(
                                text = "Repeat: ${repeat.label}",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                        }
                    }
                    steps.forEach { step ->
                        TinyStepRow(
                            step = step,
                            onToggle = { onToggleStep(step.id) }
                        )
                    }
                }
            }
        }
    }

    if (repeatDialogOpen) {
        RepeatScheduleDialog(
            choreTitle = chore.title,
            current = repeat,
            onSelect = { freq ->
                onChangeRepeat(freq)
                repeatDialogOpen = false
            },
            onDismiss = { repeatDialogOpen = false }
        )
    }
}

@Composable
private fun RepeatScheduleDialog(
    choreTitle: String,
    current: RepeatFrequency,
    onSelect: (RepeatFrequency) -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Repeat") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "Choose when \"$choreTitle\" resets at 00:00:",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(4.dp))
                RepeatFrequency.entries.forEach { freq ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { onSelect(freq) }
                            .padding(vertical = 6.dp, horizontal = 4.dp)
                            .testTag("repeat_option_${freq.name.lowercase()}"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        RadioButton(
                            selected = freq == current,
                            onClick = { onSelect(freq) }
                        )
                        Text(
                            text = freq.label,
                            style = MaterialTheme.typography.bodyLarge
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Close")
            }
        }
    )
}

@Composable
private fun TinyStepRow(
    step: TinyStepEntity,
    onToggle: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(14.dp))
            .background(
                if (step.isCompleted) MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                else MaterialTheme.colorScheme.background.copy(alpha = 0.65f)
            )
            .clickable(onClick = onToggle)
            .padding(horizontal = 12.dp, vertical = 10.dp)
            .testTag("tiny_step_row_${step.id}"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Icon(
            imageVector = if (step.isCompleted) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
            contentDescription = if (step.isCompleted) "Completed" else "Mark tiny step done",
            tint = if (step.isCompleted) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(24.dp)
        )
        Text(
            text = step.description,
            style = MaterialTheme.typography.bodyMedium,
            textDecoration = if (step.isCompleted) TextDecoration.LineThrough else TextDecoration.None,
            color = if (step.isCompleted) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f)
        )
        Surface(
            color = MaterialTheme.colorScheme.surfaceVariant,
            shape = CircleShape
        ) {
            Text(
                text = step.durationHint,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
            )
        }
    }
}
