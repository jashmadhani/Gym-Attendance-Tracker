package com.jashmadhani.gymtracker.ui.screen

import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.Circle
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jashmadhani.gymtracker.model.Team
import com.jashmadhani.gymtracker.model.User
import com.jashmadhani.gymtracker.ui.theme.GymGreen
import com.jashmadhani.gymtracker.ui.theme.toComposeColor
import com.jashmadhani.gymtracker.viewmodel.AppViewModel

// ════════════════════════════════════════════════════════════════════════
// Settings Screen (root)
// ════════════════════════════════════════════════════════════════════════

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(vm: AppViewModel) {
    val appData by vm.appData.collectAsState()
    val user = vm.activeUser

    var subScreen by remember { mutableStateOf<String?>(null) }
    var defaultSessions by remember { mutableStateOf(appData.defaultSessionsPerUser.toString()) }
    var showResetDialog by remember { mutableStateOf(false) }
    var showExportDone by remember { mutableStateOf(false) }
    var showRestoreSuccess by remember { mutableStateOf(false) }
    var showRestoreError by remember { mutableStateOf(false) }

    val context = LocalContext.current
    val exportLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        uri?.let {
            val json = vm.exportJson()
            context.contentResolver.openOutputStream(it)?.bufferedWriter()?.use { w -> w.write(json) }
            showExportDone = true
        }
    }
    val importLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        uri?.let {
            if (vm.restoreFromUri(it)) {
                defaultSessions = vm.appData.value.defaultSessionsPerUser.toString()
                showRestoreSuccess = true
            } else showRestoreError = true
        }
    }

    // Sub-screens
    when (subScreen) {
        "users" -> {
            UserManagementContent(vm, onBack = { subScreen = null })
            return
        }
        "teams" -> {
            TeamManagementContent(vm, onBack = { subScreen = null })
            return
        }
    }

    Scaffold(
        topBar = { TopAppBar(title = { Text("Settings") }) }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            // Account
            if (user != null) {
                item {
                    Text("Account", style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(vertical = 8.dp))
                }
                item {
                    ElevatedCard(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp)) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier.size(36.dp).clip(CircleShape)
                                    .background(user.colorHex.toComposeColor()),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(user.displayName.take(1).uppercase(), color = Color.White, fontWeight = FontWeight.Bold)
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(user.displayName, fontWeight = FontWeight.Medium)
                                Text("Logged in", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
                item {
                    TextButton(onClick = { vm.logout() }, modifier = Modifier.fillMaxWidth()) {
                        Text("Switch User")
                    }
                }
            }

            // People
            item {
                Text("People", style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(top = 16.dp, bottom = 8.dp))
            }
            item {
                ElevatedCard(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp)) {
                    Column {
                        ListItem(
                            headlineContent = { Text("Manage Users") },
                            trailingContent = { Icon(Icons.Default.ChevronRight, null) },
                            modifier = Modifier.clickable { subScreen = "users" }
                        )
                        HorizontalDivider()
                        ListItem(
                            headlineContent = { Text("Manage Teams") },
                            trailingContent = { Icon(Icons.Default.ChevronRight, null) },
                            modifier = Modifier.clickable { subScreen = "teams" }
                        )
                    }
                }
            }

            // Sessions
            item {
                Text("Sessions", style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(top = 16.dp, bottom = 8.dp))
            }
            item {
                ElevatedCard(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp)) {
                    ListItem(
                        headlineContent = { Text("Default per User") },
                        trailingContent = {
                            OutlinedTextField(
                                value = defaultSessions,
                                onValueChange = { newVal ->
                                    defaultSessions = newVal
                                    newVal.toIntOrNull()?.takeIf { it in 1..999 }?.let {
                                        vm.updateDefaultSessions(it)
                                    }
                                },
                                modifier = Modifier.width(72.dp),
                                singleLine = true
                            )
                        }
                    )
                }
            }

            // Data Management
            item {
                Text("Data Management", style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(top = 16.dp, bottom = 8.dp))
            }
            item {
                ElevatedCard(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp)) {
                    Column {
                        ListItem(
                            headlineContent = { Text("Export JSON") },
                            modifier = Modifier.clickable { exportLauncher.launch("gymtracker_data.json") }
                        )
                        HorizontalDivider()
                        ListItem(
                            headlineContent = { Text("Restore from File") },
                            modifier = Modifier.clickable { importLauncher.launch(arrayOf("application/json")) }
                        )
                        HorizontalDivider()
                        ListItem(
                            headlineContent = { Text("Reset All Data") },
                            colors = ListItemDefaults.colors(headlineColor = MaterialTheme.colorScheme.error),
                            modifier = Modifier.clickable { showResetDialog = true }
                        )
                    }
                }
            }

            // App info
            item {
                Text("App", style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(top = 16.dp, bottom = 8.dp))
            }
            item {
                ElevatedCard(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp)) {
                    ListItem(
                        headlineContent = { Text("Version") },
                        trailingContent = { Text("2.0.0", color = MaterialTheme.colorScheme.onSurfaceVariant) }
                    )
                }
            }
        }
    }

    // Dialogs
    if (showResetDialog) {
        AlertDialog(
            onDismissRequest = { showResetDialog = false },
            title = { Text("Reset All Data") },
            text = { Text("This will permanently delete all users, teams, attendance records, protein logs, and bag records. This cannot be undone.") },
            confirmButton = {
                TextButton(onClick = {
                    vm.resetAllData()
                    defaultSessions = "12"
                    showResetDialog = false
                }) { Text("Reset Everything", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = { TextButton(onClick = { showResetDialog = false }) { Text("Cancel") } }
        )
    }
    if (showExportDone) {
        AlertDialog(onDismissRequest = { showExportDone = false }, title = { Text("Exported") },
            text = { Text("Data saved successfully.") },
            confirmButton = { TextButton(onClick = { showExportDone = false }) { Text("OK") } })
    }
    if (showRestoreSuccess) {
        AlertDialog(onDismissRequest = { showRestoreSuccess = false }, title = { Text("Restored") },
            text = { Text("All data has been restored from the selected file.") },
            confirmButton = { TextButton(onClick = { showRestoreSuccess = false }) { Text("OK") } })
    }
    if (showRestoreError) {
        AlertDialog(onDismissRequest = { showRestoreError = false }, title = { Text("Restore Failed") },
            text = { Text("Could not restore. The file may be invalid or corrupted.") },
            confirmButton = { TextButton(onClick = { showRestoreError = false }) { Text("OK") } })
    }
}

// ════════════════════════════════════════════════════════════════════════
// User Management
// ════════════════════════════════════════════════════════════════════════

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun UserManagementContent(vm: AppViewModel, onBack: () -> Unit) {
    val appData by vm.appData.collectAsState()
    var showAddDialog by remember { mutableStateOf(false) }
    var editingUser by remember { mutableStateOf<User?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Manage Users") },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back") } },
                actions = { IconButton(onClick = { showAddDialog = true }) { Icon(Icons.Default.Add, "Add") } }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(appData.users, key = { it.id }) { u ->
                val dismissState = rememberSwipeToDismissBoxState(
                    confirmValueChange = { value ->
                        if (value == SwipeToDismissBoxValue.EndToStart) { vm.deleteUser(u.id); true } else false
                    }
                )
                SwipeToDismissBox(
                    state = dismissState,
                    backgroundContent = {
                        Box(Modifier.fillMaxSize().padding(horizontal = 16.dp), contentAlignment = Alignment.CenterEnd) {
                            Text("Delete", color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.Bold)
                        }
                    }
                ) {
                    ElevatedCard(
                        onClick = { editingUser = u },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier.size(32.dp).clip(CircleShape).background(u.colorHex.toComposeColor()),
                                contentAlignment = Alignment.Center
                            ) { Text(u.displayName.take(1).uppercase(), color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp) }
                            Spacer(Modifier.width(12.dp))
                            Text(u.displayName, modifier = Modifier.weight(1f))
                            if (u.id == appData.activeUserId) {
                                Text("Active", color = GymGreen, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                            }
                            Spacer(Modifier.width(8.dp))
                            Icon(Icons.Default.ChevronRight, null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        AddUserDialog(onDismiss = { showAddDialog = false }, onConfirm = { n, c -> vm.addUser(n, c); showAddDialog = false })
    }
    if (editingUser != null) {
        AddUserDialog(
            onDismiss = { editingUser = null },
            onConfirm = { name, color ->
                vm.updateUser(editingUser!!.copy(displayName = name, colorHex = color))
                editingUser = null
            },
            initialName = editingUser!!.displayName,
            initialColor = editingUser!!.colorHex,
            title = "Edit User"
        )
    }
}

// ════════════════════════════════════════════════════════════════════════
// Team Management
// ════════════════════════════════════════════════════════════════════════

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TeamManagementContent(vm: AppViewModel, onBack: () -> Unit) {
    val appData by vm.appData.collectAsState()
    var showTeamForm by remember { mutableStateOf(false) }
    var editingTeam by remember { mutableStateOf<Team?>(null) }

    val soloUsers = appData.users.filter { user ->
        appData.teams.none { user.id in it.memberUserIds }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Teams") },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back") } },
                actions = {
                    IconButton(
                        onClick = { showTeamForm = true },
                        enabled = appData.users.size >= 2
                    ) { Icon(Icons.Default.Add, "Add") }
                }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (appData.teams.isEmpty()) {
                item {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("No teams yet", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text("Create a team to share sessions", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
            items(appData.teams, key = { it.id }) { team ->
                val dismissState = rememberSwipeToDismissBoxState(
                    confirmValueChange = { v -> if (v == SwipeToDismissBoxValue.EndToStart) { vm.deleteTeam(team.id); true } else false }
                )
                SwipeToDismissBox(
                    state = dismissState,
                    backgroundContent = {
                        Box(Modifier.fillMaxSize().padding(horizontal = 16.dp), contentAlignment = Alignment.CenterEnd) {
                            Text("Delete", color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.Bold)
                        }
                    }
                ) {
                    ElevatedCard(onClick = { editingTeam = team }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp)) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row {
                                Text(team.name, fontWeight = FontWeight.Medium, modifier = Modifier.weight(1f))
                                Text("${team.totalSessions} sessions", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            val memberNames = team.memberUserIds.mapNotNull { id -> appData.users.find { it.id == id }?.displayName }.joinToString(", ")
                            Text(memberNames, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
            if (soloUsers.isNotEmpty()) {
                item {
                    Text("Individual Users", style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(top = 16.dp, bottom = 8.dp))
                }
                items(soloUsers, key = { it.id }) { u ->
                    Row(modifier = Modifier.padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.size(24.dp).clip(CircleShape).background(u.colorHex.toComposeColor()))
                        Spacer(Modifier.width(10.dp))
                        Text(u.displayName, modifier = Modifier.weight(1f))
                        Text("${appData.defaultSessionsPerUser} sessions", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
    }

    if (showTeamForm || editingTeam != null) {
        TeamFormDialog(
            vm = vm,
            team = editingTeam,
            onDismiss = { showTeamForm = false; editingTeam = null },
            onSave = { team ->
                if (editingTeam != null) vm.updateTeam(team) else vm.createTeam(team.name, team.memberUserIds, team.totalSessions)
                showTeamForm = false; editingTeam = null
            }
        )
    }
}

@Composable
private fun TeamFormDialog(
    vm: AppViewModel,
    team: Team?,
    onDismiss: () -> Unit,
    onSave: (Team) -> Unit
) {
    val appData by vm.appData.collectAsState()
    var name by remember { mutableStateOf(team?.name ?: "") }
    var selectedIds by remember { mutableStateOf(team?.memberUserIds?.toSet() ?: emptySet()) }
    var totalSessions by remember { mutableStateOf(team?.totalSessions?.toString() ?: "12") }

    val availableUsers = appData.users.filter { user ->
        val otherTeams = appData.teams.filter { it.id != team?.id }
        otherTeams.none { user.id in it.memberUserIds }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (team != null) "Edit Team" else "New Team") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Team Name") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Text("Members (select 2+)", style = MaterialTheme.typography.labelLarge)
                availableUsers.forEach { u ->
                    val selected = u.id in selectedIds
                    Row(
                        modifier = Modifier.fillMaxWidth().clickable {
                            selectedIds = if (selected) selectedIds - u.id else selectedIds + u.id
                        }.padding(vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            if (selected) Icons.Filled.CheckCircle else Icons.Outlined.Circle,
                            null,
                            tint = if (selected) GymGreen else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Box(Modifier.size(20.dp).clip(CircleShape).background(u.colorHex.toComposeColor()))
                        Spacer(Modifier.width(8.dp))
                        Text(u.displayName)
                    }
                }
                OutlinedTextField(
                    value = totalSessions,
                    onValueChange = { totalSessions = it },
                    label = { Text("Total Sessions") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val sessions = totalSessions.toIntOrNull()?.coerceAtLeast(1) ?: 12
                    onSave(Team(id = team?.id ?: java.util.UUID.randomUUID().toString(), name = name.trim(), memberUserIds = selectedIds.toList(), totalSessions = sessions))
                },
                enabled = name.trim().isNotEmpty() && selectedIds.size >= 2
            ) { Text("Save") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}
