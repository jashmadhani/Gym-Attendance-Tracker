package com.jashmadhani.gymtracker.ui.screen

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.jashmadhani.gymtracker.model.CalendarDate
import com.jashmadhani.gymtracker.model.ProteinBag
import com.jashmadhani.gymtracker.ui.theme.GymGreen
import com.jashmadhani.gymtracker.ui.theme.GymOrange
import com.jashmadhani.gymtracker.util.daysBetween
import com.jashmadhani.gymtracker.util.shortDateString
import com.jashmadhani.gymtracker.viewmodel.AppViewModel
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProteinScreen(vm: AppViewModel) {
    val appData by vm.appData.collectAsState()
    var showForm by remember { mutableStateOf(false) }
    var editingBag by remember { mutableStateOf<ProteinBag?>(null) }

    Scaffold(
        topBar = { TopAppBar(title = { Text("Protein Bags") }) },
        floatingActionButton = {
            FloatingActionButton(onClick = { showForm = true }) {
                Icon(Icons.Default.Add, contentDescription = "Add bag")
            }
        }
    ) { padding ->
        if (appData.proteinBags.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        Icons.Default.LocalFireDepartment,
                        contentDescription = null,
                        modifier = Modifier.size(48.dp),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(12.dp))
                    Text("No protein bags yet", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("Tap + to add your first bag", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        } else {
            val sorted = appData.proteinBags.sortedByDescending { it.isActive }
            LazyColumn(
                modifier = Modifier.padding(padding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(sorted, key = { it.id }) { bag ->
                    ProteinBagCard(
                        bag = bag,
                        onEdit = { editingBag = bag },
                        onDelete = { vm.deleteProteinBag(bag.id) },
                        onToggleActive = {
                            vm.updateProteinBag(bag.copy(isActive = !bag.isActive))
                        }
                    )
                }
            }
        }
    }

    if (showForm || editingBag != null) {
        ProteinBagFormDialog(
            bag = editingBag,
            onDismiss = { showForm = false; editingBag = null },
            onSave = { bag ->
                if (editingBag != null) vm.updateProteinBag(bag)
                else vm.addProteinBag(bag)
                showForm = false; editingBag = null
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ProteinBagCard(
    bag: ProteinBag,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onToggleActive: () -> Unit
) {
    val dismissState = rememberSwipeToDismissBoxState(
        confirmValueChange = { value ->
            if (value == SwipeToDismissBoxValue.EndToStart) {
                onDelete()
                true
            } else false
        }
    )

    SwipeToDismissBox(
        state = dismissState,
        backgroundContent = {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp),
                contentAlignment = Alignment.CenterEnd
            ) {
                Text("Delete", color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.Bold)
            }
        },
        content = {
            ElevatedCard(
                onClick = onEdit,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            bag.label.ifEmpty { "Unnamed Bag" },
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            "Started: ${shortDateString(bag.startDate)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        if (bag.endDate != null) {
                            Text(
                                "Ended: ${shortDateString(bag.endDate)} · ${bag.durationDays} days",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        } else {
                            val elapsed = daysBetween(bag.startDate, CalendarDate.today())
                            Text(
                                "Day $elapsed (ongoing)",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Switch(
                        checked = bag.isActive,
                        onCheckedChange = { onToggleActive() },
                        colors = SwitchDefaults.colors(checkedTrackColor = GymGreen)
                    )
                }
            }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ProteinBagFormDialog(
    bag: ProteinBag?,
    onDismiss: () -> Unit,
    onSave: (ProteinBag) -> Unit
) {
    var label by remember { mutableStateOf(bag?.label ?: "") }
    var startDate by remember { mutableStateOf(bag?.startDate ?: CalendarDate.today()) }
    var endDate by remember { mutableStateOf(bag?.endDate) }
    var isActive by remember { mutableStateOf(bag?.isActive ?: true) }
    var showStartPicker by remember { mutableStateOf(false) }
    var showEndPicker by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (bag != null) "Edit Protein Bag" else "New Protein Bag") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = label,
                    onValueChange = { label = it },
                    label = { Text("Label") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedButton(
                    onClick = { showStartPicker = true },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Start: ${shortDateString(startDate)}")
                }
                OutlinedButton(
                    onClick = { showEndPicker = true },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(endDate?.let { "End: ${shortDateString(it)}" } ?: "End: Not set (ongoing)")
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Active", modifier = Modifier.weight(1f))
                    Switch(
                        checked = isActive,
                        onCheckedChange = { isActive = it },
                        colors = SwitchDefaults.colors(checkedTrackColor = GymGreen)
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                val result = ProteinBag(
                    id = bag?.id ?: java.util.UUID.randomUUID().toString(),
                    label = label.trim(),
                    startDate = startDate,
                    endDate = endDate,
                    isActive = isActive
                )
                onSave(result)
            }) { Text("Save") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )

    // Date pickers
    if (showStartPicker) {
        val state = rememberDatePickerState(
            initialSelectedDateMillis = startDate.asLocalDate
                .atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
        )
        DatePickerDialog(
            onDismissRequest = { showStartPicker = false },
            confirmButton = {
                TextButton(onClick = {
                    state.selectedDateMillis?.let {
                        val ld = Instant.ofEpochMilli(it).atZone(ZoneOffset.UTC).toLocalDate()
                        startDate = CalendarDate.from(ld)
                    }
                    showStartPicker = false
                }) { Text("OK") }
            }
        ) { DatePicker(state = state) }
    }

    if (showEndPicker) {
        val state = rememberDatePickerState(
            initialSelectedDateMillis = (endDate ?: CalendarDate.today()).asLocalDate
                .atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
        )
        DatePickerDialog(
            onDismissRequest = { showEndPicker = false },
            confirmButton = {
                TextButton(onClick = {
                    state.selectedDateMillis?.let {
                        val ld = Instant.ofEpochMilli(it).atZone(ZoneOffset.UTC).toLocalDate()
                        endDate = CalendarDate.from(ld)
                    }
                    showEndPicker = false
                }) { Text("OK") }
            },
            dismissButton = {
                TextButton(onClick = { endDate = null; showEndPicker = false }) { Text("Clear") }
            }
        ) { DatePicker(state = state) }
    }
}
