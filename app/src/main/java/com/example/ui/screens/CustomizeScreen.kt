package com.example.ui.screens

import android.Manifest
import android.appwidget.AppWidgetManager
import android.content.ActivityNotFoundException
import android.content.ComponentName
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Pets
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Widgets
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.BuildConfig
import com.example.R
import com.example.data.local.AceExamplePictures
import com.example.data.model.CompanionBreed
import com.example.data.model.CompanionSpecies
import com.example.data.model.CustomColorSchemeConfig
import com.example.data.model.CustomCompanionConfig
import com.example.data.model.DarkModePreference
import com.example.data.model.ReminderWindow
import com.example.data.model.ThemePalette
import com.example.ui.SproutUiState
import com.example.ui.theme.CustomThemeSwatches
import com.example.ui.theme.previewSwatchesFor
import com.example.widget.AceMoodWidgetReceiver
import com.example.widget.SproutStepWidgetReceiver
import kotlinx.coroutines.launch

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CustomizeScreen(
    uiState: SproutUiState,
    onSelectTheme: (ThemePalette) -> Unit,
    onUpdateCustomColors: (CustomColorSchemeConfig) -> Unit,
    onSelectDarkMode: (DarkModePreference) -> Unit,
    onChangeDailyGoal: (Int) -> Unit,
    onToggleGentleMotion: (Boolean) -> Unit,
    onToggleReminders: (Boolean) -> Unit,
    onSelectReminderWindow: (ReminderWindow) -> Unit,
    onSelectCompanionBreed: (CompanionBreed) -> Unit,
    onSaveCustomCompanion: (CustomCompanionConfig) -> Unit,
    onShowQuickStart: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val prefs = uiState.preferences
    var permissionDeniedNote by remember { mutableStateOf(false) }
    var widgetPinMessage by remember { mutableStateOf<String?>(null) }
    var customImageError by remember { mutableStateOf<String?>(null) }
    var examplePicturesMessage by remember { mutableStateOf<String?>(null) }
    var feedbackError by remember { mutableStateOf<String?>(null) }
    var isSavingExamplePictures by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    fun saveAceExamplePictures() {
        if (isSavingExamplePictures) return
        isSavingExamplePictures = true
        examplePicturesMessage = "Saving Ace's example pictures..."
        scope.launch {
            try {
                val savedCount = AceExamplePictures.saveToPictures(context)
                examplePicturesMessage =
                    "Saved Ace's $savedCount example pictures to Pictures/ChorePaws Examples."
            } catch (exception: Exception) {
                examplePicturesMessage =
                    "Couldn't save the example pictures. Check storage access and try again."
            } finally {
                isSavingExamplePictures = false
            }
        }
    }

    val examplePicturesPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            saveAceExamplePictures()
        } else {
            examplePicturesMessage = "Storage permission is needed to save the example pictures."
        }
    }

    val notificationLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            permissionDeniedNote = false
            onToggleReminders(true)
        } else {
            permissionDeniedNote = true
            onToggleReminders(false)
        }
    }

    fun requestPinWidget(receiverClass: Class<*>, label: String) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = AppWidgetManager.getInstance(context)
            if (manager.isRequestPinAppWidgetSupported) {
                val provider = ComponentName(context, receiverClass)
                val requested = manager.requestPinAppWidget(provider, null, null)
                widgetPinMessage = if (requested) {
                    "Check your home screen prompt to place the $label!"
                } else {
                    "Long-press your home screen and choose Widgets -> $label."
                }

            } else {
                widgetPinMessage = "Long-press your home screen and choose Widgets -> $label."
            }
        } else {
            widgetPinMessage = "Long-press your home screen and choose Widgets -> $label."
        }
    }

    fun downloadAceExamplePictures() {
        if (
            Build.VERSION.SDK_INT < Build.VERSION_CODES.Q &&
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.WRITE_EXTERNAL_STORAGE
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            examplePicturesPermissionLauncher.launch(Manifest.permission.WRITE_EXTERNAL_STORAGE)
        } else {
            saveAceExamplePictures()
        }
    }

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 104.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Text(
                    text = stringResource(R.string.settings_title),
                    style = MaterialTheme.typography.headlineMedium
                )
            }

            // 1. Color Themes + Custom Multi-Color Theme Builder
            item {
                Card(
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "Color Sanctuary",
                            style = MaterialTheme.typography.titleMedium
                        )
                        ThemePalette.entries.forEach { palette ->
                            val selected = prefs.themePalette == palette
                            val swatches = previewSwatchesFor(palette, prefs.customColors)
                            Card(
                                shape = RoundedCornerShape(18.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = if (selected) {
                                        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)
                                    } else {
                                        MaterialTheme.colorScheme.background.copy(alpha = 0.6f)
                                    }
                                ),
                                border = if (selected) BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary) else null,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(18.dp))
                                    .clickable { onSelectTheme(palette) }
                                    .testTag("theme_option_${palette.name.lowercase()}")
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Row(horizontalArrangement = Arrangement.spacedBy((-6).dp)) {
                                        swatches.forEach { color ->
                                            Box(
                                                modifier = Modifier
                                                    .size(22.dp)
                                                    .clip(CircleShape)
                                                    .background(color)
                                            )
                                        }
                                    }
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = palette.displayName,
                                            style = MaterialTheme.typography.titleSmall
                                        )
                                        Text(
                                            text = palette.subtitle,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    if (selected) {
                                        Icon(
                                            imageVector = Icons.Rounded.CheckCircle,
                                            contentDescription = "Selected",
                                            tint = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                }
                            }
                        }

                        AnimatedVisibility(visible = prefs.themePalette == ThemePalette.CUSTOM) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 8.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                ColorSwatchRow(
                                    title = "Main Color",
                                    choices = CustomThemeSwatches.primaryChoices,
                                    selectedArgb = prefs.customColors.primaryArgb,
                                    onSelect = { argb ->
                                        onUpdateCustomColors(prefs.customColors.copy(primaryArgb = argb))
                                    },
                                    tagPrefix = "custom_primary"
                                )
                                ColorSwatchRow(
                                    title = "Accent & Reward Color",
                                    choices = CustomThemeSwatches.accentChoices,
                                    selectedArgb = prefs.customColors.accentArgb,
                                    onSelect = { argb ->
                                        onUpdateCustomColors(prefs.customColors.copy(accentArgb = argb))
                                    },
                                    tagPrefix = "custom_accent"
                                )
                                ColorSwatchRow(
                                    title = "Background Tint",
                                    choices = CustomThemeSwatches.backdropChoices,
                                    selectedArgb = prefs.customColors.backdropArgb,
                                    onSelect = { argb ->
                                        onUpdateCustomColors(prefs.customColors.copy(backdropArgb = argb))
                                    },
                                    tagPrefix = "custom_backdrop"
                                )
                            }
                        }
                    }
                }
            }

            // 2. Dark Mode & Sensory Comfort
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
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Rounded.DarkMode, contentDescription = null)
                            Text("Appearance Mode", style = MaterialTheme.typography.titleMedium)
                        }

                        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                            DarkModePreference.entries.forEachIndexed { index, mode ->
                                SegmentedButton(
                                    selected = prefs.darkMode == mode,
                                    onClick = { onSelectDarkMode(mode) },
                                    shape = SegmentedButtonDefaults.itemShape(
                                        index = index,
                                        count = DarkModePreference.entries.size
                                    ),
                                    modifier = Modifier.testTag("dark_mode_${mode.name.lowercase()}")
                                ) {
                                    Text(mode.label)
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Gentle Motion", style = MaterialTheme.typography.titleSmall)
                                Text(
                                    text = "Disable confetti bursts for extra sensory calm.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Switch(
                                checked = prefs.gentleMotion,
                                onCheckedChange = onToggleGentleMotion,
                                modifier = Modifier.testTag("gentle_motion_switch")
                            )
                        }
                    }
                }
            }

            // 3. Soft Daily Goal Stepper
            item {
                Card(
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Daily Tiny-Step Goal", style = MaterialTheme.typography.titleMedium)
                            Text(
                                text = "Lower it anytime on low-energy weeks.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(
                                onClick = { onChangeDailyGoal(prefs.dailyStepGoal - 1) },
                                enabled = prefs.dailyStepGoal > 1,
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("decrease_goal_button")
                            ) {
                                Icon(Icons.Rounded.Remove, contentDescription = "Decrease goal")
                            }
                            Text(
                                text = "${prefs.dailyStepGoal}",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 8.dp)
                            )
                            IconButton(
                                onClick = { onChangeDailyGoal(prefs.dailyStepGoal + 1) },
                                enabled = prefs.dailyStepGoal < 10,
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("increase_goal_button")
                            ) {
                                Icon(Icons.Rounded.Add, contentDescription = "Increase goal")
                            }
                        }
                    }
                }
            }

            // Companion Breed Selector
            item {
                Card(
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Text("Companion", style = MaterialTheme.typography.titleMedium)
                        Text(
                            text = "Choose your friendly companion animal.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            CompanionBreed.entries.forEach { breed ->
                                val selected = !prefs.isCustomCompanionActive && prefs.companionBreed == breed
                                FilterChip(
                                    selected = selected,
                                    onClick = { onSelectCompanionBreed(breed) },
                                    label = { Text(breed.displayName) },
                                    leadingIcon = {
                                        Icon(
                                            imageVector = Icons.Rounded.Pets,
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                )
                            }
                        }
                    }
                }
            }

            // Custom Companion Creator
            item {
                Card(
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Text("Upload Custom Pet", style = MaterialTheme.typography.titleMedium)
                        Text(
                            text = "Upload five matching expressions of your pet: crying, sad, neutral, happy, and ecstatic. Use Example pictures as style references, then give your AI image app a clear photo of your pet and ask it to create five separate images in that cute sticker style with a plain background.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        OutlinedButton(
                            onClick = ::downloadAceExamplePictures,
                            enabled = !isSavingExamplePictures,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Example pictures")
                        }
                        examplePicturesMessage?.let { message ->
                            Text(
                                text = if (isSavingExamplePictures) "Saving Ace's example pictures..." else message,
                                color = if (message.startsWith("Couldn't") || message.startsWith("Storage")) {
                                    MaterialTheme.colorScheme.error
                                } else {
                                    MaterialTheme.colorScheme.primary
                                },
                                style = MaterialTheme.typography.bodySmall
                            )
                        }

                        var customName by remember { mutableStateOf(prefs.customCompanion.customName) }
                        var customSpecies by remember(prefs.customCompanion.species) {
                            mutableStateOf(prefs.customCompanion.species)
                        }
                        var cryingUri by remember { mutableStateOf(prefs.customCompanion.cryingUri) }
                        var sadUri by remember { mutableStateOf(prefs.customCompanion.sadUri) }
                        var neutralUri by remember { mutableStateOf(prefs.customCompanion.neutralUri) }
                        var happyUri by remember { mutableStateOf(prefs.customCompanion.happyUri) }
                        var ecstaticUri by remember { mutableStateOf(prefs.customCompanion.ecstaticUri) }

                        OutlinedTextField(
                            value = customName,
                            onValueChange = { customName = it },
                            label = { Text("Pet name") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )

                        Text("Pet species", style = MaterialTheme.typography.labelLarge)
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            CompanionSpecies.entries.forEach { species ->
                                FilterChip(
                                    selected = customSpecies == species,
                                    onClick = { customSpecies = species },
                                    label = { Text(species.displayName) },
                                    modifier = Modifier.testTag(
                                        "custom_companion_species_${species.name.lowercase()}"
                                    )
                                )
                            }
                        }
                        Text(
                            text = "Completed steps earn ${customSpecies.treatLabel}.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        fun acceptCustomImage(uri: Uri?, update: (String) -> Unit) {
                            if (uri == null) return
                            try {
                                context.contentResolver.takePersistableUriPermission(
                                    uri,
                                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                                )
                                update(uri.toString())
                                customImageError = null
                            } catch (exception: SecurityException) {
                                customImageError =
                                    "This image source doesn't allow lasting access. Choose the image from Files instead."
                            }
                        }

                        val cryingLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) {
                            acceptCustomImage(it) { cryingUri = it }
                        }
                        val sadLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) {
                            acceptCustomImage(it) { sadUri = it }
                        }
                        val neutralLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) {
                            acceptCustomImage(it) { neutralUri = it }
                        }
                        val happyLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) {
                            acceptCustomImage(it) { happyUri = it }
                        }
                        val ecstaticLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) {
                            acceptCustomImage(it) { ecstaticUri = it }
                        }

                        val itemsList = listOf(
                            Triple("Crying", cryingUri) { cryingLauncher.launch(arrayOf("image/*")) },
                            Triple("Sad", sadUri) { sadLauncher.launch(arrayOf("image/*")) },
                            Triple("Neutral", neutralUri) { neutralLauncher.launch(arrayOf("image/*")) },
                            Triple("Happy", happyUri) { happyLauncher.launch(arrayOf("image/*")) },
                            Triple("Ecstatic", ecstaticUri) { ecstaticLauncher.launch(arrayOf("image/*")) }
                        )

                        itemsList.forEach { (label, uri, onLaunch) ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(text = "$label Expression", style = MaterialTheme.typography.bodyMedium)
                                OutlinedButton(onClick = onLaunch) {
                                    Text(if (uri.isBlank()) "Upload Image" else "Image Uploaded ✓")
                                }
                            }
                        }
                        customImageError?.let { message ->
                            Text(
                                text = message,
                                color = MaterialTheme.colorScheme.error,
                                style = MaterialTheme.typography.bodySmall
                            )
                        }

                        Button(
                            onClick = {
                                onSaveCustomCompanion(
                                    CustomCompanionConfig(
                                        customName = customName.ifBlank { "My Pet" },
                                        species = customSpecies,
                                        cryingUri = cryingUri,
                                        sadUri = sadUri,
                                        neutralUri = neutralUri,
                                        happyUri = happyUri,
                                        ecstaticUri = ecstaticUri
                                    )
                                )
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(if (prefs.isCustomCompanionActive) "Update Custom Pet" else "Activate Custom Pet")
                        }
                    }
                }
            }

            // 4. Gentle Reminders
            item {
                Card(
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                modifier = Modifier.weight(1f),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(Icons.Rounded.NotificationsActive, contentDescription = null)
                                Column {
                                    Text("Gentle Reminders", style = MaterialTheme.typography.titleMedium)
                                    Text(
                                        text = "One kind check-in per day—zero nagging.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            Switch(
                                checked = prefs.remindersEnabled,
                                onCheckedChange = { wantEnable ->
                                    if (!wantEnable) {
                                        onToggleReminders(false)
                                    } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                        val granted = ContextCompat.checkSelfPermission(
                                            context,
                                            Manifest.permission.POST_NOTIFICATIONS
                                        ) == PackageManager.PERMISSION_GRANTED
                                        if (granted) {
                                            permissionDeniedNote = false
                                            onToggleReminders(true)
                                        } else {
                                            notificationLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                        }
                                    } else {
                                        onToggleReminders(true)
                                    }
                                },
                                modifier = Modifier.testTag("reminders_switch")
                            )
                        }

                        if (permissionDeniedNote) {
                            Text(
                                text = "Notification permission was declined—you can enable it anytime in your phone's app settings.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.error
                            )
                        }

                        if (prefs.remindersEnabled) {
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                ReminderWindow.entries.forEach { window ->
                                    FilterChip(
                                        selected = prefs.reminderWindow == window,
                                        onClick = { onSelectReminderWindow(window) },
                                        label = { Text(window.label) }
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 5. Home Screen Companion Widgets (Both 4x2 Task Widget & 1x1 Companion Mood Widget)
            item {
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
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Rounded.Widgets, contentDescription = null)
                            Text("Home Screen Companion Widgets", style = MaterialTheme.typography.titleMedium)
                        }
                        Text(
                            text = "Place the 1x1 Companion Mood Widget alongside your app icons, or add the quick-complete Next Tiny Step card.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        Button(
                            onClick = {
                                requestPinWidget(
                                    AceMoodWidgetReceiver::class.java,
                                    "Companion Mood Widget (1x1)"
                                )
                            },
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .minimumInteractiveComponentSize()
                                .testTag("pin_ace_widget_button")
                        ) {
                            Icon(Icons.Rounded.Pets, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(stringResource(R.string.pin_ace_widget_cta))
                        }

                        OutlinedButton(
                            onClick = {
                                requestPinWidget(
                                    SproutStepWidgetReceiver::class.java,
                                    "ChorePaws Task Widget"
                                )
                            },
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .minimumInteractiveComponentSize()
                                .testTag("pin_widget_button")
                        ) {
                            Icon(Icons.Rounded.Widgets, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(stringResource(R.string.pin_widget_cta))
                        }

                        widgetPinMessage?.let { msg ->
                            Text(
                                text = msg,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }

            item {
                Card(
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text("Help and app information", style = MaterialTheme.typography.titleMedium)
                        Text(
                            "Your chores and preferences are stored on this device. ChorePaws does not use an account or cloud sync. Android device backup may include app data depending on your device and backup settings. There is no in-app export or cloud restore; uninstalling may remove local data unless Android restores it from backup.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            "Version ${BuildConfig.VERSION_NAME}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        OutlinedButton(
                            onClick = onShowQuickStart,
                            modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize()
                        ) {
                            Text("Show the quick-start guide")
                        }
                        Button(
                            onClick = {
                                feedbackError = null
                                try {
                                    context.startActivity(
                                        Intent(
                                            Intent.ACTION_VIEW,
                                            Uri.parse("https://github.com/mnewell98/pawgress/issues")
                                        )
                                    )
                                } catch (exception: ActivityNotFoundException) {
                                    feedbackError = "No browser is available to open feedback. Visit github.com/mnewell98/pawgress/issues."
                                }
                            },
                            modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize()
                        ) {
                            Text("Send feedback")
                        }
                        Text(
                            "When reporting an issue, include your Android version, device model, app version, and steps to reproduce it. No diagnostics are sent automatically.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        feedbackError?.let { message ->
                            Text(message, color = MaterialTheme.colorScheme.error)
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ColorSwatchRow(
    title: String,
    choices: List<Pair<String, Long>>,
    selectedArgb: Long,
    onSelect: (Long) -> Unit,
    tagPrefix: String
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelLarge
        )
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            choices.forEach { (name, argb) ->
                val color = Color(argb)
                val isSelected = selectedArgb == argb
                val checkTint = if (color.luminance() > 0.55f) Color(0xFF1F2A22) else Color.White

                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(color)
                        .border(
                            width = if (isSelected) 3.dp else 1.dp,
                            color = if (isSelected) {
                                MaterialTheme.colorScheme.onSurface
                            } else {
                                MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
                            },
                            shape = CircleShape
                        )
                        .selectable(
                            selected = isSelected,
                            role = Role.RadioButton,
                            onClick = { onSelect(argb) }
                        )
                        .semantics { contentDescription = "$name color" }
                        .testTag("${tagPrefix}_${name.lowercase()}"),
                    contentAlignment = Alignment.Center
                ) {
                    if (isSelected) {
                        Icon(
                            imageVector = Icons.Rounded.Check,
                            contentDescription = null,
                            tint = checkTint,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }
}
