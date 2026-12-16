package com.example.widget

import android.content.Context
import android.content.res.Configuration
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.Button
import androidx.glance.ButtonDefaults
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.GlanceTheme
import androidx.glance.action.ActionParameters
import androidx.glance.action.actionParametersOf
import androidx.glance.action.actionStartActivity
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.SizeMode
import androidx.glance.appwidget.action.ActionCallback
import androidx.glance.appwidget.action.actionRunCallback
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.provideContent
import androidx.glance.appwidget.updateAll
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.width
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import com.example.MainActivity
import com.example.data.local.SproutStepDatabase
import com.example.data.local.UserPreferencesDataStore
import com.example.data.model.CustomColorSchemeConfig
import com.example.data.model.DarkModePreference
import com.example.data.model.NextTinyStepSpotlight
import com.example.data.model.ThemePalette
import com.example.data.repository.SproutStepRepository
import com.example.ui.theme.schemeFor
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private val STEP_ID_KEY = ActionParameters.Key<Long>("sprout_widget_step_id")

data class WidgetSnapshot(
    val spotlight: NextTinyStepSpotlight?,
    val todayCompleted: Int,
    val dailyGoal: Int,
    val streakDays: Int,
    val palette: ThemePalette,
    val isDark: Boolean,
    val dogName: String,
    val customColors: CustomColorSchemeConfig
)

class SproutStepWidget : GlanceAppWidget() {

    override val sizeMode: SizeMode = SizeMode.Exact

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val snapshot = withContext(Dispatchers.IO) {
            val repo = SproutStepRepository.getInstance(context.applicationContext) {
                SproutWidgetUpdater.refreshAll(context.applicationContext)
            }
            val (spotlight, progressPair) = repo.getSpotlightForWidget()
            val prefs = UserPreferencesDataStore(context.applicationContext).getPreferencesOnce()
            val history = SproutStepDatabase.getInstance(context.applicationContext)
                .sproutStepDao()
                .getAllDailyProgressOnce()
            val streak = repo.computeStreakSummary(history, prefs.dailyStepGoal)
            val systemDark = (context.resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) ==
                Configuration.UI_MODE_NIGHT_YES
            val isDark = when (prefs.darkMode) {
                DarkModePreference.SYSTEM -> systemDark
                DarkModePreference.LIGHT -> false
                DarkModePreference.DARK -> true
            }
            WidgetSnapshot(
                spotlight = spotlight,
                todayCompleted = progressPair.first,
                dailyGoal = progressPair.second,
                streakDays = streak.currentStreakDays,
                palette = prefs.themePalette,
                isDark = isDark,
                dogName = prefs.dogName,
                customColors = prefs.customColors
            )
        }

        provideContent {
            GlanceTheme {
                WidgetBody(snapshot = snapshot)
            }
        }
    }
}

@Composable
private fun WidgetBody(snapshot: WidgetSnapshot) {
    val (colorScheme, extended) = schemeFor(snapshot.palette, snapshot.isDark, snapshot.customColors)
    val bgColor = colorScheme.surface
    val pillColor = colorScheme.surfaceVariant
    val primaryColor = colorScheme.primary
    val onPrimaryColor = colorScheme.onPrimary
    val accentColor = extended.rewardGold
    val onBgColor = colorScheme.onSurface

    val spotlight = snapshot.spotlight

    Column(
        modifier = GlanceModifier
            .fillMaxSize()
            .background(bgColor)
            .cornerRadius(24.dp)
            .padding(14.dp)
            .clickable(actionStartActivity<MainActivity>()),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            modifier = GlanceModifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = spotlight?.chore?.title ?: "Pawgress",
                style = TextStyle(
                    color = ColorProvider(primaryColor),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                ),
                maxLines = 1,
                modifier = GlanceModifier.defaultWeight()
            )
            Spacer(modifier = GlanceModifier.width(8.dp))
            Text(
                text = "${snapshot.todayCompleted}/${snapshot.dailyGoal} today  •  ${snapshot.streakDays}d",
                style = TextStyle(
                    color = ColorProvider(accentColor),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium
                ),
                modifier = GlanceModifier
                    .background(pillColor)
                    .cornerRadius(12.dp)
                    .padding(horizontal = 8.dp, vertical = 3.dp)
            )
        }

        Spacer(modifier = GlanceModifier.height(8.dp))

        if (spotlight != null) {
            Text(
                text = spotlight.step.description,
                style = TextStyle(
                    color = ColorProvider(onBgColor),
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                ),
                maxLines = 2
            )

            Spacer(modifier = GlanceModifier.height(10.dp))

            Row(
                modifier = GlanceModifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Step ${spotlight.stepNumber}/${spotlight.totalStepsInChore} • ${spotlight.step.durationHint}",
                    style = TextStyle(
                        color = ColorProvider(onBgColor.copy(alpha = 0.7f)),
                        fontSize = 12.sp
                    ),
                    modifier = GlanceModifier.defaultWeight()
                )
                Button(
                    text = "Done!",
                    onClick = actionRunCallback<CompleteStepWidgetAction>(
                        actionParametersOf(STEP_ID_KEY to spotlight.step.id)
                    ),
                    colors = ButtonDefaults.buttonColors(
                        backgroundColor = ColorProvider(primaryColor),
                        contentColor = ColorProvider(onPrimaryColor)
                    )
                )
            }
        } else {
            Text(
                text = "All tiny steps done for now!",
                style = TextStyle(
                    color = ColorProvider(onBgColor),
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )
            )
            Spacer(modifier = GlanceModifier.height(6.dp))
            Row(
                modifier = GlanceModifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Rest gently with ${snapshot.dogName} or add a template",
                    style = TextStyle(
                        color = ColorProvider(onBgColor.copy(alpha = 0.72f)),
                        fontSize = 12.sp
                    ),
                    modifier = GlanceModifier.defaultWeight()
                )
                Button(
                    text = "Open",
                    onClick = actionStartActivity<MainActivity>(),
                    colors = ButtonDefaults.buttonColors(
                        backgroundColor = ColorProvider(primaryColor),
                        contentColor = ColorProvider(onPrimaryColor)
                    )
                )
            }
        }
    }
}

class CompleteStepWidgetAction : ActionCallback {
    override suspend fun onAction(
        context: Context,
        glanceId: GlanceId,
        parameters: ActionParameters
    ) {
        val stepId = parameters[STEP_ID_KEY] ?: return
        val appContext = context.applicationContext
        withContext(Dispatchers.IO) {
            val repo = SproutStepRepository.getInstance(appContext) {
                SproutWidgetUpdater.refreshAll(appContext)
            }
            repo.completeTinyStep(stepId)
        }
        SproutWidgetUpdater.refreshAll(appContext)
    }
}

class SproutStepWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = SproutStepWidget()
}

object SproutWidgetUpdater {
    suspend fun refreshAll(context: Context) {
        val appContext = context.applicationContext
        runCatching {
            SproutStepWidget().updateAll(appContext)
        }
        runCatching {
            AceMoodWidget().updateAll(appContext)
        }
        runCatching {
            val manager = android.appwidget.AppWidgetManager.getInstance(appContext)
            val sproutIds = manager.getAppWidgetIds(android.content.ComponentName(appContext, SproutStepWidgetReceiver::class.java))
            if (sproutIds.isNotEmpty()) {
                val intent = android.content.Intent(appContext, SproutStepWidgetReceiver::class.java).apply {
                    action = android.appwidget.AppWidgetManager.ACTION_APPWIDGET_UPDATE
                    putExtra(android.appwidget.AppWidgetManager.EXTRA_APPWIDGET_IDS, sproutIds)
                }
                appContext.sendBroadcast(intent)
            }
            val aceIds = manager.getAppWidgetIds(android.content.ComponentName(appContext, AceMoodWidgetReceiver::class.java))
            if (aceIds.isNotEmpty()) {
                val intent = android.content.Intent(appContext, AceMoodWidgetReceiver::class.java).apply {
                    action = android.appwidget.AppWidgetManager.ACTION_APPWIDGET_UPDATE
                    putExtra(android.appwidget.AppWidgetManager.EXTRA_APPWIDGET_IDS, aceIds)
                }
                appContext.sendBroadcast(intent)
            }
        }
    }
}
