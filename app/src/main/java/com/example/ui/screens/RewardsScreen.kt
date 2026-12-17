package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Pets
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.DayStatusDot
import com.example.data.model.CompanionCareAction
import com.example.data.model.DogMoodStage
import com.example.data.model.UnlockedRewardEntity
import com.example.data.model.activeCompanionName
import com.example.data.model.activeCompanionSpecies
import com.example.data.model.activeTreatLabel
import com.example.data.model.messageFor
import com.example.data.model.subtitleFor
import com.example.data.model.titleFor
import com.example.ui.SproutUiState
import com.example.ui.components.BotanicalProgressBar
import com.example.ui.components.CompanionAvatarView
import com.example.ui.components.dogCareIconForKey
import com.example.ui.components.rewardBadgeIconForKey
import com.example.ui.theme.LocalSproutColors
import com.example.widget.companionMoodDrawableRes

@Composable
fun RewardsScreen(
    uiState: SproutUiState,
    onPerformCareAction: (CompanionCareAction) -> Unit,
    onClaimDailyChest: () -> Unit,
    modifier: Modifier = Modifier
) {
    val sproutColors = LocalSproutColors.current
    val dailyGoal = uiState.preferences.dailyStepGoal
    val stepsToday = uiState.todayProgress.stepsCompleted
    val chestReady = stepsToday >= dailyGoal && !uiState.todayProgress.chestClaimed
    val treats = uiState.preferences.treatsBalance
    val activeCompanionName = uiState.preferences.activeCompanionName
    val activeCompanionSpecies = uiState.preferences.activeCompanionSpecies
    val treatLabel = uiState.preferences.activeTreatLabel

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 104.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                    if (maxWidth < 440.dp) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = stringResource(R.string.rewards_title, activeCompanionName),
                                style = MaterialTheme.typography.headlineMedium
                            )
                            TreatsBalancePill(
                                treats = treats,
                                treatLabel = treatLabel,
                                modifier = Modifier.align(Alignment.End)
                            )
                        }
                    } else {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = stringResource(R.string.rewards_title, activeCompanionName),
                                style = MaterialTheme.typography.headlineMedium,
                                modifier = Modifier.weight(1f)
                            )
                            TreatsBalancePill(treats = treats, treatLabel = treatLabel)
                        }
                    }
                }
            }

            // 1. Ace's 5-Stage Mood Card
            item {
                Card(
                    shape = RoundedCornerShape(28.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(104.dp)
                                    .clip(RoundedCornerShape(24.dp))
                                    .border(
                                        width = 2.dp,
                                        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.4f),
                                        shape = RoundedCornerShape(24.dp)
                                    )
                            ) {
                                CompanionAvatarView(
                                    breed = uiState.preferences.companionBreed,
                                    stage = uiState.dogMood,
                                    isCustom = uiState.preferences.isCustomCompanionActive,
                                    customConfig = uiState.preferences.customCompanion,
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Surface(
                                    color = MaterialTheme.colorScheme.primaryContainer,
                                    shape = CircleShape
                                ) {
                                    Text(
                                        text = "Stage ${uiState.dogMood.level}/5 • ${uiState.dogMood.title}",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                                Text(
                                    text = "$activeCompanionName's Mood",
                                    style = MaterialTheme.typography.titleLarge
                                )
                                Text(
                                    text = uiState.dogMood.messageFor(activeCompanionName),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        BotanicalProgressBar(
                            progress = (uiState.dogMoodScore / 100f).coerceIn(0.06f, 1f),
                            height = 12.dp
                        )

                        // 5-stage indicator strip
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            DogMoodStage.entries.forEach { stage ->
                                val isActive = uiState.dogMood == stage
                                Surface(
                                    color = if (isActive) {
                                        MaterialTheme.colorScheme.primary
                                    } else {
                                        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)
                                    },
                                    shape = CircleShape
                                ) {
                                    Text(
                                        text = stage.shortLabel,
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = if (isActive) FontWeight.Bold else FontWeight.Normal,
                                        color = if (isActive) {
                                            MaterialTheme.colorScheme.onPrimary
                                        } else {
                                            MaterialTheme.colorScheme.onSurfaceVariant
                                        },
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 2. Feed & Do Things For The Companion
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Feed & Spoil $activeCompanionName",
                        style = MaterialTheme.typography.headlineSmall
                    )
                    Text(
                        text = "Spend ${treatLabel.lowercase()} earned from tiny steps to care for $activeCompanionName, play, and lift their mood!",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            items(activeCompanionSpecies.careActions, key = { it.id }) { action ->
                val canAfford = treats >= action.costTreats
                Card(
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(sproutColors.rewardGoldContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = dogCareIconForKey(action.iconKey),
                                contentDescription = action.title,
                                tint = sproutColors.rewardGold
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = action.title,
                                style = MaterialTheme.typography.titleMedium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "+${action.moodBoost} Mood • Costs ${action.costTreats} $treatLabel",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        if (canAfford) {
                            Button(
                                onClick = { onPerformCareAction(action) },
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("care_action_${action.id}")
                            ) {
                                Text("Give")
                            }
                        } else {
                            OutlinedButton(
                                onClick = { onPerformCareAction(action) },
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("care_action_${action.id}")
                            ) {
                                Text("${action.costTreats}")
                            }
                        }
                    }
                }
            }

            // 3. Daily Treat Box
            item {
                Card(
                    shape = RoundedCornerShape(28.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (chestReady) {
                            sproutColors.rewardGoldContainer
                        } else {
                            MaterialTheme.colorScheme.surface
                        }
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_reward_chest_1797083385252),
                            contentDescription = "Daily treat box",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(148.dp)
                                .clip(RoundedCornerShape(20.dp))
                        )

                        Text(
                            text = stringResource(R.string.daily_chest_title),
                            style = MaterialTheme.typography.headlineSmall
                        )

                        val progress = if (dailyGoal <= 0) 1f else (stepsToday.toFloat() / dailyGoal.toFloat()).coerceIn(0f, 1f)
                        BotanicalProgressBar(
                            progress = progress,
                            height = 12.dp
                        )

                        Text(
                            text = when {
                                uiState.todayProgress.chestClaimed ->
                                    "You opened today's treat box! $activeCompanionName got extra ${treatLabel.lowercase()} and a new toy."
                                chestReady ->
                                    "Ready to open! Tap below for +35 bonus $treatLabel and a toy keepsake for $activeCompanionName."
                                else ->
                                    "Complete ${(dailyGoal - stepsToday).coerceAtLeast(1)} more tiny step(s) today ($stepsToday/$dailyGoal) to unlock."
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        Button(
                            onClick = onClaimDailyChest,
                            enabled = chestReady,
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (chestReady) sproutColors.rewardGold else MaterialTheme.colorScheme.primary
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                                .minimumInteractiveComponentSize()
                                .testTag("claim_daily_chest_button")
                        ) {
                            Icon(Icons.Rounded.CardGiftcard, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (uiState.todayProgress.chestClaimed) {
                                    stringResource(R.string.chest_claimed_label)
                                } else {
                                    stringResource(R.string.open_chest_cta)
                                },
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            // 4. Gentle Streak Tracker
            item {
                Card(
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.LocalFireDepartment,
                                    contentDescription = null,
                                    tint = sproutColors.streakWarm,
                                    modifier = Modifier.size(28.dp)
                                )
                                Column {
                                    Text(
                                        text = "${uiState.streakSummary.currentStreakDays}-Day Gentle Streak",
                                        style = MaterialTheme.typography.titleLarge
                                    )
                                    Text(
                                        text = "Best: ${uiState.streakSummary.longestStreakDays} day(s)",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            Surface(
                                color = MaterialTheme.colorScheme.primaryContainer,
                                shape = CircleShape
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Shield,
                                        contentDescription = "Grace day protection",
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Text(
                                        text = "Grace Shield On",
                                        style = MaterialTheme.typography.labelMedium
                                    )
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            uiState.streakSummary.recentSevenDays.forEach { day ->
                                DayStreakDotItem(day = day)
                            }
                        }

                        Text(
                            text = "One missed day is automatically cushioned as a rest day—no shame resets.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // 5. Bond Level With Ace
            item {
                val bond = uiState.dogBondLevel
                val nextBond = uiState.nextDogBondLevel
                val carePoints = uiState.preferences.totalCarePoints
                val bondFraction = if (nextBond == null) {
                    1f
                } else {
                    val span = (nextBond.minCarePoints - bond.minCarePoints).coerceAtLeast(1)
                    ((carePoints - bond.minCarePoints).toFloat() / span.toFloat()).coerceIn(0f, 1f)
                }

                Card(
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Bond: ${bond.titleFor(activeCompanionName)}",
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                text = "$carePoints Care Pts",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        BotanicalProgressBar(
                            progress = bondFraction,
                            height = 12.dp
                        )
                        Text(
                            text = if (nextBond != null) {
                                "${(nextBond.minCarePoints - carePoints).coerceAtLeast(0)} more Care Pts until ${nextBond.titleFor(activeCompanionName)}"
                            } else {
                                bond.subtitleFor(activeCompanionName)
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // 6. Ace's Toys & Keepsakes
            item {
                Text(
                    text = "$activeCompanionName's Toy Box (${uiState.unlockedRewards.size})",
                    style = MaterialTheme.typography.headlineSmall
                )
            }

            if (uiState.unlockedRewards.isEmpty()) {
                item {
                    Card(
                        shape = RoundedCornerShape(22.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(18.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AutoAwesome,
                                contentDescription = null,
                                tint = sproutColors.rewardGold
                            )
                            Text(
                                text = "Open your first Daily Treat Box to unlock toys and keepsakes for $activeCompanionName.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            } else {
                items(uiState.unlockedRewards, key = { it.id }) { reward ->
                    RewardKeepsakeCard(
                        reward = reward,
                        companionName = activeCompanionName,
                        treatLabel = treatLabel
                    )
                }
            }
        }
    }
}

@Composable
private fun TreatsBalancePill(
    treats: Int,
    treatLabel: String,
    modifier: Modifier = Modifier
) {
    val sproutColors = LocalSproutColors.current
    Surface(
        modifier = modifier,
        color = sproutColors.rewardGoldContainer,
        shape = CircleShape
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.Pets,
                contentDescription = null,
                tint = sproutColors.rewardGold,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = "$treats $treatLabel",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = sproutColors.onRewardGoldContainer,
                maxLines = 1,
                softWrap = false
            )
        }
    }
}

@Composable
private fun DayStreakDotItem(day: DayStatusDot) {
    val sproutColors = LocalSproutColors.current
    val bgColor = when {
        day.metGoal -> MaterialTheme.colorScheme.primary
        day.stepsCompleted > 0 -> MaterialTheme.colorScheme.primaryContainer
        else -> MaterialTheme.colorScheme.surfaceVariant
    }
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(CircleShape)
                .background(bgColor),
            contentAlignment = Alignment.Center
        ) {
            when {
                day.metGoal -> Icon(
                    imageVector = Icons.Rounded.Check,
                    contentDescription = "Goal met",
                    tint = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.size(18.dp)
                )
                day.stepsCompleted > 0 -> Text(
                    text = "${day.stepsCompleted}",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                else -> Icon(
                    imageVector = Icons.Rounded.Favorite,
                    contentDescription = "Rest day",
                    tint = sproutColors.streakWarm.copy(alpha = 0.45f),
                    modifier = Modifier.size(14.dp)
                )
            }
        }
        Text(
            text = if (day.isToday) "Today" else day.shortLabel,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = if (day.isToday) FontWeight.Bold else FontWeight.Normal,
            color = if (day.isToday) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun RewardKeepsakeCard(
    reward: UnlockedRewardEntity,
    companionName: String,
    treatLabel: String
) {
    val sproutColors = LocalSproutColors.current
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(CircleShape)
                    .background(sproutColors.rewardGoldContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = rewardBadgeIconForKey(reward.badgeKey),
                    contentDescription = reward.title,
                    tint = sproutColors.rewardGold
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = reward.title,
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = reward.description.replace("Ace", companionName),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Text(
                text = "+35 $treatLabel",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = sproutColors.rewardGold
            )
        }
    }
}
