package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.Pets
import androidx.compose.material.icons.outlined.Spa
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Pets
import androidx.compose.material.icons.rounded.Spa
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.notifications.WidgetSyncWorker
import com.example.widget.SproutWidgetUpdater
import com.example.data.model.activeTreatLabel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.ui.CelebrationBanner
import com.example.ui.SproutStepViewModel
import com.example.ui.components.CelebrationToastBanner
import com.example.ui.components.SparkleBurstOverlay
import com.example.ui.screens.AnalyticsScreen
import com.example.ui.screens.CustomChoreBottomSheet
import com.example.ui.screens.CustomizeScreen
import com.example.ui.screens.RewardsScreen
import com.example.ui.screens.TemplatesScreen
import com.example.ui.screens.TodayScreen
import com.example.ui.theme.SproutStepTheme
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.milliseconds
import kotlinx.serialization.Serializable

@Serializable
object TodayRoute

@Serializable
object TemplatesRoute

@Serializable
object RewardsRoute

@Serializable
object CustomizeRoute

@Serializable
object AnalyticsRoute

private data class NavDestinationItem(
    val route: Any,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        WidgetSyncWorker.schedulePeriodic(applicationContext)
        setContent {
            SproutStepApp()
        }
    }
}

@Composable
fun SproutStepApp(viewModel: SproutStepViewModel = viewModel()) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val lifecycleOwner = LocalLifecycleOwner.current
    val context = LocalContext.current
    val appContext = context.applicationContext
    var activeBanner by remember { mutableStateOf<CelebrationBanner?>(null) }
    var burstEvent by remember { mutableStateOf<CelebrationBanner?>(null) }
    var showCustomChoreSheet by remember { mutableStateOf(false) }
    var showQuickStart by remember { mutableStateOf(false) }

    LaunchedEffect(uiState.isLoading, uiState.preferences.hasSeenOnboarding) {
        if (!uiState.isLoading && !uiState.preferences.hasSeenOnboarding) {
            showQuickStart = true
        }
    }

    fun finishQuickStart() {
        showQuickStart = false
        viewModel.markOnboardingSeen()
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.refreshForCurrentDay()
                CoroutineScope(Dispatchers.IO).launch {
                    SproutWidgetUpdater.refreshAll(appContext)
                }
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    LaunchedEffect(Unit) {
        viewModel.celebrations.collect { event ->
            activeBanner = event
            burstEvent = event
        }
    }

    LaunchedEffect(activeBanner?.id) {
        if (activeBanner != null) {
            delay(2800.milliseconds)
            activeBanner = null
        }
    }

    LaunchedEffect(burstEvent?.id) {
        if (burstEvent != null) {
            delay(1000.milliseconds)
            burstEvent = null
        }
    }

    val navItems = remember {
        listOf(
            NavDestinationItem(
                route = TodayRoute,
                labelRes = R.string.nav_today,
                selectedIcon = Icons.Rounded.Spa,
                unselectedIcon = Icons.Outlined.Spa,
                testTag = "nav_today"
            ),
            NavDestinationItem(
                route = TemplatesRoute,
                labelRes = R.string.nav_templates,
                selectedIcon = Icons.Rounded.AutoAwesome,
                unselectedIcon = Icons.Outlined.AutoAwesome,
                testTag = "nav_templates"
            ),
            NavDestinationItem(
                route = RewardsRoute,
                labelRes = R.string.nav_rewards,
                selectedIcon = Icons.Rounded.Pets,
                unselectedIcon = Icons.Outlined.Pets,
                testTag = "nav_rewards"
            ),
            NavDestinationItem(
                route = CustomizeRoute,
                labelRes = R.string.nav_settings,
                selectedIcon = Icons.Rounded.Palette,
                unselectedIcon = Icons.Outlined.Palette,
                testTag = "nav_customize"
            ),
            NavDestinationItem(
                route = AnalyticsRoute,
                labelRes = R.string.nav_analytics,
                selectedIcon = Icons.Rounded.BarChart,
                unselectedIcon = Icons.Outlined.BarChart,
                testTag = "nav_analytics"
            )
        )
    }

    SproutStepTheme(
        palette = uiState.preferences.themePalette,
        darkModePreference = uiState.preferences.darkMode,
        customColors = uiState.preferences.customColors
    ) {
        val navController = rememberNavController()
        val backStackEntry by navController.currentBackStackEntryAsState()
        val currentDestination = backStackEntry?.destination

        val navigateToTab: (Any) -> Unit = { route ->
            navController.navigate(route) {
                popUpTo(navController.graph.findStartDestination().id) {
                    saveState = true
                }
                launchSingleTop = true
                restoreState = true
            }
        }

        val showFab = currentDestination?.hasRoute(TodayRoute::class) == true ||
            currentDestination?.hasRoute(TemplatesRoute::class) == true

        val configuration = LocalConfiguration.current
        val useRail = configuration.screenWidthDp >= 720

        Box(modifier = Modifier.fillMaxSize()) {

            Scaffold(
                modifier = Modifier.fillMaxSize(),
                containerColor = MaterialTheme.colorScheme.background,
                contentWindowInsets = WindowInsets.safeDrawing,
                floatingActionButton = {
                    if (showFab) {
                        ExtendedFloatingActionButton(
                            onClick = { showCustomChoreSheet = true },
                            icon = { Icon(Icons.Rounded.Add, contentDescription = null) },
                            text = { Text(stringResource(R.string.add_chore_fab)) },
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.testTag("add_chore_fab")
                        )
                    }
                },
                bottomBar = {
                    if (!useRail) {
                        NavigationBar(
                            containerColor = MaterialTheme.colorScheme.surface
                        ) {
                            navItems.forEach { item ->
                                val selected = currentDestination?.hasRoute(item.route::class) == true
                                val label = stringResource(item.labelRes)
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { navigateToTab(item.route) },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                            contentDescription = label
                                        )
                                    },
                                    label = { Text(label) },
                                    modifier = Modifier.testTag(item.testTag)
                                )
                            }
                        }
                    }
                }
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    if (useRail) {
                        NavigationRail(
                            containerColor = MaterialTheme.colorScheme.surface,
                            modifier = Modifier.fillMaxHeight()
                        ) {
                            Spacer(modifier = Modifier.weight(0.15f))
                            navItems.forEach { item ->
                                val selected = currentDestination?.hasRoute(item.route::class) == true
                                val label = stringResource(item.labelRes)
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = { navigateToTab(item.route) },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                            contentDescription = label
                                        )
                                    },
                                    label = { Text(label) },
                                    modifier = Modifier.testTag(item.testTag)
                                )
                            }
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }

                    Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                        NavHost(
                            navController = navController,
                            startDestination = TodayRoute,
                            modifier = Modifier.fillMaxSize()
                        ) {
                            composable<TodayRoute> {
                                TodayScreen(
                                    uiState = uiState,
                                    onCompleteSpotlight = viewModel::completeSpotlightStep,
                                    onSkipSpotlight = viewModel::skipSpotlightStep,
                                    onToggleStep = viewModel::toggleTinyStep,
                                    onToggleChoreExpand = viewModel::toggleChoreExpanded,
                                    onResetChore = viewModel::resetChoreSteps,
                                    onChangeChoreRepeat = viewModel::updateChoreRepeatFrequency,
                                    onEditChore = { choreWithSteps ->
                                        viewModel.updateChore(
                                            choreWithSteps.chore.id,
                                            choreWithSteps.chore.title,
                                            choreWithSteps.chore.category,
                                            choreWithSteps.chore.iconKey,
                                            choreWithSteps.chore.parsedEnergy(),
                                            choreWithSteps.chore.parsedRepeatFrequency(),
                                            choreWithSteps.orderedSteps.map { Triple(it.id, it.description, it.durationHint) }
                                        )
                                    },
                                    onSaveChoreAsTemplate = { choreWithSteps ->
                                        viewModel.saveChoreAsTemplate(choreWithSteps.chore.id, choreWithSteps.chore.title)
                                    },
                                    onDeleteChore = viewModel::deleteChore,
                                    onSelectEnergyFilter = viewModel::setEnergyFilter,
                                    onToggleStepTimer = viewModel::startOrToggleStepTimer,
                                    onResetStepTimer = viewModel::resetStepTimer,
                                    onOpenCreateChore = { showCustomChoreSheet = true },
                                    onOpenRewards = { navigateToTab(RewardsRoute) },
                                    onOpenTemplates = { navigateToTab(TemplatesRoute) }
                                )
                            }
                            composable<TemplatesRoute> {
                                TemplatesScreen(
                                    hiddenTemplateIds = uiState.preferences.hiddenTemplateIds,
                                    onAddTemplate = { template, repeatFrequency ->
                                        viewModel.addChoreFromTemplate(template, repeatFrequency)
                                        navigateToTab(TodayRoute)
                                    },
                                    onDeleteTemplate = viewModel::deleteTemplate,
                                    onRestoreTemplates = viewModel::restoreAllTemplates,
                                    onOpenCustomBuilder = { showCustomChoreSheet = true },
                                    treatLabel = uiState.preferences.activeTreatLabel
                                )
                            }
                            composable<RewardsRoute> {
                                RewardsScreen(
                                    uiState = uiState,
                                    onPerformCareAction = viewModel::performCareAction,
                                    onClaimDailyChest = viewModel::claimDailyChest
                                )
                            }
                            composable<CustomizeRoute> {
                                CustomizeScreen(
                                    uiState = uiState,
                                    onSelectTheme = viewModel::setThemePalette,
                                    onUpdateCustomColors = viewModel::updateCustomColors,
                                    onSelectDarkMode = viewModel::setDarkMode,
                                    onChangeDailyGoal = viewModel::setDailyStepGoal,
                                    onToggleGentleMotion = viewModel::setGentleMotion,
                                    onToggleReminders = viewModel::setRemindersEnabled,
                                    onSelectReminderWindow = viewModel::setReminderWindow,
                                    onSelectCompanionBreed = viewModel::setCompanionBreed,
                                    onSaveCustomCompanion = viewModel::setCustomCompanion,
                                    onShowQuickStart = { showQuickStart = true }
                                )
                            }
                            composable<AnalyticsRoute> {
                                AnalyticsScreen(
                                    uiState = uiState
                                )
                            }
                        }

                        CelebrationToastBanner(
                            banner = activeBanner,
                            modifier = Modifier.align(Alignment.TopCenter)
                        )
                    }
                }
            }

            SparkleBurstOverlay(
                triggerId = burstEvent?.id,
                intensity = burstEvent?.burstIntensity ?: 1,
                gentleMotion = uiState.preferences.gentleMotion
            )
        }

        if (showCustomChoreSheet) {
            CustomChoreBottomSheet(
                onDismiss = { showCustomChoreSheet = false },
                treatLabel = uiState.preferences.activeTreatLabel,
                onCreateChore = { title, category, iconKey, energy, steps, repeatFrequency ->
                    viewModel.addCustomChore(title, category, iconKey, energy, steps, repeatFrequency)
                    navigateToTab(TodayRoute)
                }
            )
        }

        if (showQuickStart) {
            AlertDialog(
                onDismissRequest = ::finishQuickStart,
                title = { Text("Welcome to ChorePaws") },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Start small: choose one gentle plan or create a chore, then focus on just its next tiny step.")
                        Text("There’s no account or cloud sync. Your chores and preferences are stored on this device. Android device backup may include app data depending on your settings.")
                        Text("You can explore companions, rewards, themes, and reminders whenever you’re ready.")
                    }
                },
                confirmButton = {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Button(
                            onClick = {
                                finishQuickStart()
                                navigateToTab(TemplatesRoute)
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Browse gentle plans")
                        }
                        TextButton(
                            onClick = {
                                finishQuickStart()
                                showCustomChoreSheet = true
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Create my first chore")
                        }
                        TextButton(
                            onClick = ::finishQuickStart,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Maybe later")
                        }
                    }
                }
            )
        }
    }
}
