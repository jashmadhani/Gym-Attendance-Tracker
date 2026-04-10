package com.jashmadhani.gymtracker.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.outlined.Circle
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jashmadhani.gymtracker.model.CalendarDate
import com.jashmadhani.gymtracker.model.User
import com.jashmadhani.gymtracker.ui.theme.*
import com.jashmadhani.gymtracker.util.*
import com.jashmadhani.gymtracker.viewmodel.AppViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(vm: AppViewModel) {
    val appData by vm.appData.collectAsState()
    val user = vm.activeUser ?: return

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Dashboard") },
                navigationIcon = {
                    IconButton(onClick = { vm.logout() }) {
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(user.colorHex.toComposeColor()),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = user.displayName.take(1).uppercase(),
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                        }
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            QuickLogCard(vm, user)
            PlanSummaryCard(vm, user)
            ActiveBagCard(vm)
            RecentActivityStrip(vm, user)
        }
    }
}

// ── Quick Log Card ──────────────────────────────────────────────────────

@Composable
private fun QuickLogCard(vm: AppViewModel, user: User) {
    val today = CalendarDate.today()
    val gymAttended = vm.isAttending(user.id, today)
    val proteinConsumed = vm.isProteinConsumed(user.id, today)

    ElevatedCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Today", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Spacer(Modifier.weight(1f))
                Text(fullDateString(today), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }

            Spacer(Modifier.height(12.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                // Gym button
                Button(
                    onClick = { vm.toggleAttendance(user.id, today) },
                    modifier = Modifier.weight(1f).height(56.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (gymAttended) GymGreen else MaterialTheme.colorScheme.surfaceVariant,
                        contentColor = if (gymAttended) Color.White else MaterialTheme.colorScheme.onSurface
                    )
                ) {
                    Icon(
                        imageVector = if (gymAttended) Icons.Filled.CheckCircle else Icons.Outlined.Circle,
                        contentDescription = null,
                        modifier = Modifier.size(24.dp),
                        tint = if (gymAttended) Color.White else GymGreen
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(if (gymAttended) "Gym ✓" else "Gym", fontWeight = FontWeight.Bold)
                }

                // Protein button
                Button(
                    onClick = { vm.toggleProtein(user.id, today) },
                    modifier = Modifier.weight(1f).height(56.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (proteinConsumed) GymOrange else MaterialTheme.colorScheme.surfaceVariant,
                        contentColor = if (proteinConsumed) Color.White else MaterialTheme.colorScheme.onSurface
                    )
                ) {
                    Icon(
                        imageVector = if (proteinConsumed) Icons.Filled.CheckCircle else Icons.Outlined.Circle,
                        contentDescription = null,
                        modifier = Modifier.size(24.dp),
                        tint = if (proteinConsumed) Color.White else GymOrange
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(if (proteinConsumed) "Protein ✓" else "Protein", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

// ── Plan Summary Card ───────────────────────────────────────────────────

@Composable
private fun PlanSummaryCard(vm: AppViewModel, user: User) {
    val used = vm.totalUsedForDisplay(user.id)
    val total = vm.sessionsLimit(user.id)
    val remaining = vm.sessionsRemaining(user.id)
    val overflow = vm.isOverflow(user.id)
    val userTeam = vm.teamForUser(user.id)

    ElevatedCard(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp)) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = userTeam?.let { "Team: ${it.name}" } ?: "Individual Plan",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.weight(1f))
                Text("$total sessions", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }

            Spacer(Modifier.height(8.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    "$used/$total used",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = if (overflow) GymRed else MaterialTheme.colorScheme.onSurface
                )
                Spacer(Modifier.weight(1f))
                Text(
                    "$remaining remaining",
                    style = MaterialTheme.typography.bodyMedium,
                    color = progressColor(remaining, total)
                )
            }

            Spacer(Modifier.height(8.dp))

            // Progress bar
            LinearProgressIndicator(
                progress = { if (total > 0) (used.toFloat() / total).coerceIn(0f, 1f) else 0f },
                modifier = Modifier.fillMaxWidth().height(12.dp).clip(RoundedCornerShape(6.dp)),
                color = progressColor(remaining, total),
                trackColor = MaterialTheme.colorScheme.surfaceVariant,
            )

            // Team breakdown
            if (userTeam != null) {
                Spacer(Modifier.height(8.dp))
                HorizontalDivider()
                Spacer(Modifier.height(8.dp))
                val appData by vm.appData.collectAsState()
                userTeam.memberUserIds.forEach { memberId ->
                    val member = appData.users.find { it.id == memberId }
                    if (member != null) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(vertical = 2.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(member.colorHex.toComposeColor())
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                "${member.displayName}: ${vm.sessionsUsed(memberId)} used",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}

// ── Active Bag Card ─────────────────────────────────────────────────────

@Composable
private fun ActiveBagCard(vm: AppViewModel) {
    val bag = vm.activeBag

    ElevatedCard(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp)) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("Current Protein Bag", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(4.dp))
            if (bag != null) {
                Text(bag.label.ifEmpty { "Unnamed Bag" }, style = MaterialTheme.typography.bodyMedium)
                val elapsed = daysBetween(bag.startDate, CalendarDate.today())
                Text(
                    "Started: ${shortDateString(bag.startDate)} · Day $elapsed",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                Text("No active protein bag", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text("Add one from the Protein tab", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

// ── Recent 7 Days Strip ─────────────────────────────────────────────────

@Composable
private fun RecentActivityStrip(vm: AppViewModel, user: User) {
    val days = recentDays()
    val today = CalendarDate.today()

    ElevatedCard(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp)) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("Last 7 Days", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(8.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                days.forEach { date ->
                    val attended = vm.isAttending(user.id, date)
                    val protein = vm.isProteinConsumed(user.id, date)
                    val isToday = date == today

                    Column(
                        modifier = Modifier
                            .width(44.dp)
                            .then(
                                if (isToday) Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.1f))
                                else Modifier
                            )
                            .padding(vertical = 4.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(dayAbbreviation(date), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(
                            "${date.day}",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = if (isToday) FontWeight.Bold else FontWeight.Normal
                        )
                        Spacer(Modifier.height(2.dp))
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(if (attended) user.colorHex.toComposeColor() else MaterialTheme.colorScheme.surfaceVariant)
                        )
                        Spacer(Modifier.height(2.dp))
                        Box(
                            modifier = Modifier
                                .size(4.dp)
                                .clip(CircleShape)
                                .background(if (protein) user.colorHex.toComposeColor().copy(alpha = 0.5f) else Color.Transparent)
                        )
                    }
                }
            }
        }
    }
}
