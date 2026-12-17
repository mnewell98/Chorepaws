package com.example.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.ChoreTemplate
import com.example.data.model.EnergyLevel
import com.example.data.model.RepeatFrequency
import com.example.data.model.StarterTemplates
import com.example.ui.components.choreIconForKey

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TemplatesScreen(
    hiddenTemplateIds: Set<String>,
    onAddTemplate: (ChoreTemplate, RepeatFrequency) -> Unit,
    onDeleteTemplate: (ChoreTemplate) -> Unit,
    onRestoreTemplates: () -> Unit,
    onOpenCustomBuilder: () -> Unit,
    treatLabel: String = "Treats",
    modifier: Modifier = Modifier
) {
    var selectedFilter by remember { mutableStateOf<EnergyLevel?>(null) }
    val visibleTemplates = remember(selectedFilter, hiddenTemplateIds) {
        StarterTemplates.allTemplates
            .filter { it.id !in hiddenTemplateIds }
            .let { list ->
                if (selectedFilter == null) list
                else list.filter { it.energyLevel == selectedFilter }
            }
    }

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 104.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = stringResource(R.string.templates_title),
                        style = MaterialTheme.typography.headlineMedium
                    )
                    Text(
                        text = stringResource(R.string.templates_subtitle),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            item {
                Button(
                    onClick = onOpenCustomBuilder,
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .minimumInteractiveComponentSize()
                        .testTag("create_custom_chore_button")
                ) {
                    Icon(Icons.Rounded.EditNote, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.add_custom_chore),
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }

            item {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = selectedFilter == null,
                        onClick = { selectedFilter = null },
                        label = { Text("All Energy Levels") }
                    )
                    EnergyLevel.entries.forEach { level ->
                        FilterChip(
                            selected = selectedFilter == level,
                            onClick = { selectedFilter = if (selectedFilter == level) null else level },
                            label = { Text(level.label) }
                        )
                    }
                }
            }

            items(visibleTemplates, key = { it.id }) { template ->
                TemplateCard(
                    template = template,
                    treatLabel = treatLabel,
                    onAdd = { repeat -> onAddTemplate(template, repeat) },
                    onDelete = { onDeleteTemplate(template) }
                )
            }

            if (hiddenTemplateIds.isNotEmpty()) {
                item {
                    OutlinedButton(
                        onClick = onRestoreTemplates,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .minimumInteractiveComponentSize()
                            .testTag("restore_templates_button")
                    ) {
                        Icon(Icons.Rounded.Restore, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Restore ${hiddenTemplateIds.size} deleted template(s)")
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun TemplateCard(
    template: ChoreTemplate,
    treatLabel: String,
    onAdd: (RepeatFrequency) -> Unit,
    onDelete: () -> Unit
) {
    var selectedRepeat by remember(template.id) { mutableStateOf(RepeatFrequency.DAILY) }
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
                        imageVector = choreIconForKey(template.iconKey),
                        contentDescription = template.category,
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = template.title,
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = "${template.energyLevel.label} • ${template.steps.size} tiny steps • +${template.energyLevel.treatsPerStep} $treatLabel/step",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                IconButton(
                    onClick = onDelete,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("delete_template_${template.id}")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.DeleteOutline,
                        contentDescription = "Delete ${template.title} template",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Text(
                text = template.encouragingNote,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                template.steps.forEachIndexed { index, step ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            shape = CircleShape
                        ) {
                            Text(
                                text = "${index + 1}",
                                style = MaterialTheme.typography.labelMedium,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                            )
                        }
                        Text(
                            text = step.description,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            text = step.durationHint,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "Repeat",
                    style = MaterialTheme.typography.labelLarge
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    RepeatFrequency.entries.forEach { freq ->
                        FilterChip(
                            selected = selectedRepeat == freq,
                            onClick = { selectedRepeat = freq },
                            label = { Text(freq.label) }
                        )
                    }
                }
            }

            OutlinedButton(
                onClick = { onAdd(selectedRepeat) },
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .minimumInteractiveComponentSize()
                    .testTag("add_template_${template.id}")
            ) {
                Icon(Icons.Rounded.Add, contentDescription = null)
                Spacer(modifier = Modifier.width(6.dp))
                Text("Add to Today")
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun CustomChoreBottomSheet(
    onDismiss: () -> Unit,
    treatLabel: String = "Treats",
    onCreateChore: (
        title: String,
        category: String,
        iconKey: String,
        energy: EnergyLevel,
        steps: List<Pair<String, String>>,
        repeatFrequency: RepeatFrequency
    ) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var energy by remember { mutableStateOf(EnergyLevel.LOW) }
    var iconKey by remember { mutableStateOf("home") }
    var repeatFrequency by remember { mutableStateOf(RepeatFrequency.DAILY) }
    val stepInputs = remember {
        mutableStateListOf(
            "" to "1 min",
            "" to "1 min"
        )
    }

    val iconChoices = listOf(
        "home" to "General",
        "kitchen" to "Kitchen",
        "bed" to "Bedroom",
        "laundry" to "Laundry",
        "desk" to "Desk",
        "spa" to "Self-Care"
    )

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = "Break a Chore Into Tiny Steps",
                style = MaterialTheme.typography.headlineSmall
            )
            Text(
                text = "Start ridiculously small—like a 30-second first move.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("Chore name") },
                placeholder = { Text("e.g., Tidy the coffee table") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("custom_chore_title_input")
            )

            Text("Energy match", style = MaterialTheme.typography.labelLarge)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                EnergyLevel.entries.forEach { level ->
                    FilterChip(
                        selected = energy == level,
                        onClick = { energy = level },
                        label = { Text("${level.label} (+${level.treatsPerStep} $treatLabel)") }
                    )
                }
            }

            Text("Repeat", style = MaterialTheme.typography.labelLarge)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                RepeatFrequency.entries.forEach { freq ->
                    FilterChip(
                        selected = repeatFrequency == freq,
                        onClick = { repeatFrequency = freq },
                        label = { Text(freq.label) },
                        modifier = Modifier.testTag("custom_repeat_chip_${freq.name.lowercase()}")
                    )
                }
            }

            Text("Space / Icon", style = MaterialTheme.typography.labelLarge)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                iconChoices.forEach { (key, label) ->
                    FilterChip(
                        selected = iconKey == key,
                        onClick = { iconKey = key },
                        leadingIcon = {
                            Icon(
                                imageVector = choreIconForKey(key),
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                        },
                        label = { Text(label) }
                    )
                }
            }

            Text("Tiny steps", style = MaterialTheme.typography.labelLarge)
            stepInputs.forEachIndexed { index, pair ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = pair.first,
                        onValueChange = { newText ->
                            stepInputs[index] = newText to pair.second
                        },
                        label = { Text("Tiny step ${index + 1}") },
                        placeholder = {
                            Text(
                                if (index == 0) "e.g., Pick up just 2 cups"
                                else "e.g., Wipe one small spot"
                            )
                        },
                        singleLine = true,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("custom_step_input_$index")
                    )
                    if (stepInputs.size > 1) {
                        IconButton(
                            onClick = { stepInputs.removeAt(index) },
                            modifier = Modifier.minimumInteractiveComponentSize()
                        ) {
                            Icon(Icons.Rounded.Close, contentDescription = "Remove step")
                        }
                    }
                }
            }

            TextButton(
                onClick = { stepInputs.add("" to "1 min") },
                modifier = Modifier.testTag("add_another_tiny_step_button")
            ) {
                Icon(Icons.Rounded.Add, contentDescription = null)
                Spacer(modifier = Modifier.width(6.dp))
                Text("Add another tiny step")
            }

            val validSteps = stepInputs.filter { it.first.isNotBlank() }
            val canSave = title.isNotBlank() && validSteps.isNotEmpty()

            Button(
                onClick = {
                    val category = iconChoices.firstOrNull { it.first == iconKey }?.second ?: "Home"
                    onCreateChore(title, category, iconKey, energy, validSteps, repeatFrequency)
                    onDismiss()
                },
                enabled = canSave,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .minimumInteractiveComponentSize()
                    .testTag("save_custom_chore_button")
            ) {
                Text("Save Gentle Chore", fontWeight = FontWeight.Bold)
            }

            Spacer(modifier = Modifier.height(18.dp))
        }
    }
}
