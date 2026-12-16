package com.example.ui.components

import coil.compose.AsyncImage
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bed
import androidx.compose.material.icons.rounded.Computer
import androidx.compose.material.icons.rounded.Countertops
import androidx.compose.material.icons.rounded.Eco
import androidx.compose.material.icons.rounded.EmojiNature
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LocalCafe
import androidx.compose.material.icons.rounded.LocalFlorist
import androidx.compose.material.icons.rounded.LocalLaundryService
import androidx.compose.material.icons.rounded.Shower
import androidx.compose.material.icons.rounded.Spa
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material.icons.rounded.Weekend
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.CelebrationBanner
import com.example.ui.theme.LocalSproutColors
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

private data class SparkleParticle(
    val angleRad: Float,
    val distanceFactor: Float,
    val radiusDp: Float,
    val colorIndex: Int,
    val startDelay: Float
)

@Composable
fun SparkleBurstOverlay(
    triggerId: Long?,
    intensity: Int,
    gentleMotion: Boolean,
    modifier: Modifier = Modifier
) {
    if (triggerId == null || gentleMotion || intensity <= 0) return

    val colors = LocalSproutColors.current.confettiColors
    val progress = remember(triggerId) { Animatable(0f) }
    val particles = remember(triggerId, intensity) {
        val count = (22 * intensity).coerceIn(18, 60)
        val rng = Random(triggerId)
        List(count) { idx ->
            SparkleParticle(
                angleRad = rng.nextFloat() * (2f * PI.toFloat()),
                distanceFactor = 0.28f + rng.nextFloat() * 0.72f,
                radiusDp = 3.5f + rng.nextFloat() * 5.5f,
                colorIndex = idx % colors.size,
                startDelay = rng.nextFloat() * 0.14f
            )
        }
    }

    LaunchedEffect(triggerId) {
        progress.snapTo(0f)
        progress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 950, easing = FastOutSlowInEasing)
        )
    }

    val p = progress.value
    if (p > 0f && p < 1f) {
        Canvas(modifier = modifier.fillMaxSize()) {
            val origin = Offset(size.width * 0.5f, size.height * 0.28f)
            val maxRadius = size.minDimension * 0.52f
            particles.forEach { particle ->
                val localP = ((p - particle.startDelay) / (1f - particle.startDelay)).coerceIn(0f, 1f)
                if (localP > 0f) {
                    val dist = maxRadius * particle.distanceFactor * localP
                    val gravity = 90f * localP * localP
                    val x = origin.x + cos(particle.angleRad) * dist
                    val y = origin.y + sin(particle.angleRad) * dist + gravity
                    val alpha = (1f - localP).coerceIn(0f, 1f)
                    drawCircle(
                        color = colors[particle.colorIndex].copy(alpha = alpha),
                        radius = particle.radiusDp.dp.toPx() * (1f - localP * 0.35f),
                        center = Offset(x, y)
                    )
                }
            }
        }
    }
}

@Composable
fun CelebrationToastBanner(
    banner: CelebrationBanner?,
    onUndo: ((Long) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val sproutColors = LocalSproutColors.current
    AnimatedVisibility(
        visible = banner != null,
        enter = slideInVertically { -it } + fadeIn(),
        exit = slideOutVertically { -it } + fadeOut(),
        modifier = modifier
    ) {
        if (banner != null) {
            Surface(
                color = sproutColors.rewardGoldContainer,
                contentColor = sproutColors.onRewardGoldContainer,
                shape = RoundedCornerShape(22.dp),
                shadowElevation = 6.dp,
                tonalElevation = 4.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(sproutColors.rewardGold.copy(alpha = 0.28f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = sproutColors.rewardGold
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = banner.headline,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = banner.subtext,
                            style = MaterialTheme.typography.bodySmall,
                            color = sproutColors.onRewardGoldContainer.copy(alpha = 0.85f)
                        )
                    }
                    val undoId = banner.undoStepId
                    if (undoId != null && onUndo != null) {
                        TextButton(onClick = { onUndo(undoId) }) {
                            Text(
                                text = "Undo",
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun BotanicalProgressBar(
    progress: Float,
    modifier: Modifier = Modifier,
    height: Dp = 12.dp,
    trackColor: Color = MaterialTheme.colorScheme.surfaceVariant,
    startColor: Color = MaterialTheme.colorScheme.primary,
    endColor: Color = LocalSproutColors.current.rewardGold
) {
    val clamped = progress.coerceIn(0f, 1f)
    val animatedProgress by animateFloatAsState(
        targetValue = clamped,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "progress_bar"
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .clip(CircleShape)
            .background(trackColor)
    ) {
        if (animatedProgress > 0.005f) {
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(animatedProgress)
                    .clip(CircleShape)
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(startColor, endColor)
                        )
                    )
            )
        }
    }
}

fun choreIconForKey(iconKey: String): ImageVector = when (iconKey) {
    "spa" -> Icons.Rounded.Spa
    "kitchen" -> Icons.Rounded.Countertops
    "bed" -> Icons.Rounded.Bed
    "laundry" -> Icons.Rounded.LocalLaundryService
    "desk" -> Icons.Rounded.Computer
    "shower" -> Icons.Rounded.Shower
    "sofa" -> Icons.Rounded.Weekend
    else -> Icons.Rounded.Home
}

fun rewardBadgeIconForKey(badgeKey: String): ImageVector = when (badgeKey) {
    "toy" -> Icons.Rounded.AutoAwesome
    "bone" -> Icons.Rounded.LocalCafe
    "sun" -> Icons.Rounded.WbSunny
    "tag" -> Icons.Rounded.EmojiNature
    "bed" -> Icons.Rounded.Bed
    "ball" -> Icons.Rounded.LocalFlorist
    else -> Icons.Rounded.Eco
}

fun dogCareIconForKey(iconKey: String): ImageVector = when (iconKey) {
    "heart" -> Icons.Rounded.Eco
    "cookie" -> Icons.Rounded.LocalCafe
    "bowl" -> Icons.Rounded.Countertops
    "ball" -> Icons.Rounded.WbSunny
    "blanket" -> Icons.Rounded.Bed
    else -> Icons.Rounded.AutoAwesome
}

@Composable
fun CompanionAvatarView(
    breed: com.example.data.model.CompanionBreed,
    stage: com.example.data.model.DogMoodStage,
    isCustom: Boolean = false,
    customConfig: com.example.data.model.CustomCompanionConfig = com.example.data.model.CustomCompanionConfig(),
    modifier: Modifier = Modifier
) {
    if (isCustom) {
        val uriStr = customConfig.imageUriFor(stage)

        if (uriStr.isNotBlank()) {
            coil.compose.AsyncImage(
                model = uriStr,
                contentDescription = "${customConfig.customName} is ${stage.title}",
                contentScale = androidx.compose.ui.layout.ContentScale.Crop,
                modifier = modifier
            )
        } else {
            Box(
                modifier = modifier.background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = customNameInitials(customConfig.customName),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
        }
    } else {
        androidx.compose.foundation.Image(
            painter = androidx.compose.ui.res.painterResource(id = com.example.widget.companionMoodDrawableRes(breed, stage)),
            contentDescription = "${breed.displayName} is ${stage.title}",
            contentScale = androidx.compose.ui.layout.ContentScale.Crop,
            modifier = modifier
        )
    }
}

private fun customNameInitials(name: String): String {
    return name.trim().split(" ").mapNotNull { it.firstOrNull()?.uppercase() }.take(2).joinToString("")
}
