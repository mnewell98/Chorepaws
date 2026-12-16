package com.example.widget

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.annotation.DrawableRes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.GlanceTheme
import androidx.glance.Image
import androidx.glance.ImageProvider
import androidx.glance.LocalSize
import androidx.glance.action.actionStartActivity
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.SizeMode
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.ContentScale
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.padding
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import com.example.MainActivity
import com.example.R
import com.example.data.local.SproutStepDatabase
import com.example.data.local.UserPreferencesDataStore
import com.example.data.model.DogMoodStage
import com.example.data.repository.SproutStepRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.withContext
import java.util.concurrent.atomic.AtomicLong

@DrawableRes
fun aceMoodDrawableRes(stage: DogMoodStage): Int = when (stage) {
    DogMoodStage.CRYING -> com.example.R.drawable.img_ace_crying
    DogMoodStage.SAD -> com.example.R.drawable.img_ace_sad
    DogMoodStage.NEUTRAL -> com.example.R.drawable.img_ace_neutral
    DogMoodStage.HAPPY -> com.example.R.drawable.img_ace_happy
    DogMoodStage.ECSTATIC -> com.example.R.drawable.img_ace_ecstatic
}

@DrawableRes
fun companionMoodDrawableRes(breed: com.example.data.model.CompanionBreed, stage: DogMoodStage): Int {
    return when (breed) {
        com.example.data.model.CompanionBreed.ACE -> aceMoodDrawableRes(stage)
        com.example.data.model.CompanionBreed.NALA -> when (stage) {
            DogMoodStage.CRYING -> com.example.R.drawable.crying_nala
            DogMoodStage.SAD -> com.example.R.drawable.sad_nala
            DogMoodStage.NEUTRAL -> com.example.R.drawable.neutral_nala
            DogMoodStage.HAPPY -> com.example.R.drawable.happy_nala
            DogMoodStage.ECSTATIC -> com.example.R.drawable.ecstatic_nala
        }
        com.example.data.model.CompanionBreed.KIWI_AND_PEPPER -> when (stage) {
            DogMoodStage.CRYING -> com.example.R.drawable.crying_birds
            DogMoodStage.SAD -> com.example.R.drawable.sad_birds
            DogMoodStage.NEUTRAL -> com.example.R.drawable.neutral_birds
            DogMoodStage.HAPPY -> com.example.R.drawable.happy_birds
            DogMoodStage.ECSTATIC -> com.example.R.drawable.ecstatic_birds
        }
        com.example.data.model.CompanionBreed.BUN_BUNS -> when (stage) {
            DogMoodStage.CRYING -> com.example.R.drawable.crying_bunny
            DogMoodStage.SAD -> com.example.R.drawable.sad_bunny
            DogMoodStage.NEUTRAL -> com.example.R.drawable.neutral_bunny
            DogMoodStage.HAPPY -> com.example.R.drawable.happy_bunny
            DogMoodStage.ECSTATIC -> com.example.R.drawable.ecstatic_bunny
        }
        com.example.data.model.CompanionBreed.RED_PANDA -> when (stage) {
            DogMoodStage.CRYING -> com.example.R.drawable.crying_red_panda
            DogMoodStage.SAD -> com.example.R.drawable.sad_red_panda
            DogMoodStage.NEUTRAL -> com.example.R.drawable.neutral_red_panda
            DogMoodStage.HAPPY -> com.example.R.drawable.happy_red_panda
            DogMoodStage.ECSTATIC -> com.example.R.drawable.ecstatic_red_panda
        }
    }
}

fun aceMoodFrameColor(stage: DogMoodStage): Color = when (stage) {
    DogMoodStage.CRYING -> Color(0xFFD9CEE8)
    DogMoodStage.SAD -> Color(0xFFE5DDD0)
    DogMoodStage.NEUTRAL -> Color(0xFFF3EBD9)
    DogMoodStage.HAPPY -> Color(0xFFCDE3CE)
    DogMoodStage.ECSTATIC -> Color(0xFFF6D992)
}

class AceMoodWidget : GlanceAppWidget() {

    override val sizeMode: SizeMode = SizeMode.Exact

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val initialSnapshot = loadAndPublishSnapshot(context)

        provideContent {
            val latestSnapshot by snapshot.collectAsState()
            val visibleSnapshot = latestSnapshot ?: initialSnapshot
            GlanceTheme {
                AceMoodWidgetBody(
                    stage = visibleSnapshot.stage,
                    bitmap = visibleSnapshot.bitmap,
                    dogName = visibleSnapshot.dogName
                )
            }
        }
    }

    companion object {
        private val snapshot = MutableStateFlow<AceMoodSnapshot?>(null)
        private val snapshotGeneration = AtomicLong()

        suspend fun refreshSnapshot(context: Context) {
            loadAndPublishSnapshot(context.applicationContext)
        }

        private suspend fun loadAndPublishSnapshot(context: Context): AceMoodSnapshot {
            val generation = snapshotGeneration.incrementAndGet()
            val currentSnapshot = withContext(Dispatchers.IO) {
                val appContext = context.applicationContext
                val repo = SproutStepRepository.getInstance(appContext) {
                    SproutWidgetUpdater.refreshAll(appContext)
                }
                repo.ensureSeeded()
                repo.syncDailyResetIfNeeded()
                val prefs = UserPreferencesDataStore(appContext).getPreferencesOnce()
                val history = SproutStepDatabase.getInstance(appContext)
                    .sproutStepDao()
                    .getAllDailyProgressOnce()
                val (stage, _) = repo.computeDogMood(history, prefs)
                val imageUri = if (prefs.isCustomCompanionActive) {
                    prefs.customCompanion.imageUriFor(stage).takeIf(String::isNotBlank)
                } else {
                    null
                }
                val fallbackDrawable = companionMoodDrawableRes(prefs.companionBreed, stage)
                val bitmap = imageUri?.let { decodeDownsampledAceBitmap(appContext, fallbackDrawable, it) }
                    ?: decodeDownsampledAceBitmap(appContext, fallbackDrawable)
                val companionName = if (prefs.isCustomCompanionActive) {
                    prefs.customCompanion.customName
                } else {
                    prefs.dogName
                }
                AceMoodSnapshot(stage, bitmap, companionName)
            }
            if (snapshotGeneration.get() == generation) {
                snapshot.value = currentSnapshot
            }
            return currentSnapshot
        }

        private fun decodeDownsampledAceBitmap(
            context: Context,
            @DrawableRes resId: Int,
            imageUri: String? = null
        ): Bitmap? {
            return runCatching {
                val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                if (imageUri == null) {
                    BitmapFactory.decodeResource(context.resources, resId, bounds)
                } else {
                    context.contentResolver.openInputStream(Uri.parse(imageUri))?.use {
                        BitmapFactory.decodeStream(it, null, bounds)
                    }
                }
                val targetPx = 180
                var sampleSize = 1
                while (bounds.outWidth / sampleSize > targetPx * 2 &&
                    bounds.outHeight / sampleSize > targetPx * 2
                ) {
                    sampleSize *= 2
                }
                val decodeOpts = BitmapFactory.Options().apply {
                    inSampleSize = sampleSize
                    inPreferredConfig = Bitmap.Config.RGB_565
                }
                val decoded = if (imageUri == null) {
                    BitmapFactory.decodeResource(context.resources, resId, decodeOpts)
                } else {
                    context.contentResolver.openInputStream(Uri.parse(imageUri))?.use {
                        BitmapFactory.decodeStream(it, null, decodeOpts)
                    }
                } ?: return@runCatching null
                if (decoded.width > targetPx || decoded.height > targetPx) {
                    val scaled = Bitmap.createScaledBitmap(decoded, targetPx, targetPx, true)
                    if (scaled !== decoded) decoded.recycle()
                    scaled
                } else {
                    decoded
                }
            }.getOrNull()
        }
    }
}

private data class AceMoodSnapshot(
    val stage: DogMoodStage,
    val bitmap: Bitmap?,
    val dogName: String
)

@Composable
private fun AceMoodWidgetBody(
    stage: DogMoodStage,
    bitmap: Bitmap?,
    dogName: String
) {
    val size = LocalSize.current
    val showLabel = size.height >= 120.dp

    val frameColor = aceMoodFrameColor(stage)

    Box(
        modifier = GlanceModifier
            .fillMaxSize()
            .background(frameColor)
            .cornerRadius(22.dp)
            .padding(4.dp)
            .clickable(actionStartActivity<MainActivity>()),
        contentAlignment = Alignment.BottomCenter
    ) {
        if (bitmap != null) {
            Image(
                provider = ImageProvider(bitmap),
                contentDescription = "$dogName mood: ${stage.title}",
                contentScale = ContentScale.Crop,
                modifier = GlanceModifier
                    .fillMaxSize()
                    .cornerRadius(18.dp)
            )
        } else {
            Column(
                modifier = GlanceModifier.fillMaxSize(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "$dogName: ${stage.shortLabel}",
                    style = TextStyle(
                        color = ColorProvider(Color(0xFF1F2A22)),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                )
            }
        }

        if (showLabel) {
            Box(
                modifier = GlanceModifier
                    .fillMaxWidth()
                    .padding(bottom = 4.dp, start = 6.dp, end = 6.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "$dogName • ${stage.shortLabel}",
                    style = TextStyle(
                        color = ColorProvider(Color(0xFF1F2A22)),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    modifier = GlanceModifier
                        .background(Color(0xE6FAF6EE))
                        .cornerRadius(10.dp)
                        .padding(horizontal = 8.dp, vertical = 2.dp)
                )
            }
        }
    }
}

class AceMoodWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = AceMoodWidget()
}
