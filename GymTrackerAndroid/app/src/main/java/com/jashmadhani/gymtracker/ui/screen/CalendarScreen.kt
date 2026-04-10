package com.jashmadhani.gymtracker.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.outlined.Circle
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.jashmadhani.gymtracker.model.CalendarDate
import com.jashmadhani.gymtracker.ui.theme.*
import com.jashmadhani.gymtracker.util.*
import com.jashmadhani.gymtracker.viewmodel.AppViewModel
import java.time.LocalDate
import java.time.YearMonth

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalendarScreen(vm: AppViewModel) {
    val appData by vm.appData.collectAsState()
    val user = vm.activeUser ?: return
    val today = LocalDate.now()

    var displayYear by remember { mutableIntStateOf(today.year) }
    var displayMonth by remember { mutableIntStateOf(today.monthValue) }
    var selectedDate by remember { mutableStateOf<CalendarDate?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        // Month navigation
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            IconButton(onClick = {
                if (displayMonth == 1) {
                    displayMonth = 12; displayYear--
                } else displayMonth--
            }) {
                Icon(Icons.Default.ChevronLeft, contentDescription = "Previous")
            }

            Text(
                "${monthName(displayMonth)} $displayYear",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )

            IconButton(onClick = {
                if (displayMonth == 12) {
                    displayMonth = 1; displayYear++
                } else displayMonth++
            }) {
                Icon(Icons.Default.ChevronRight, contentDescription = "Next")
            }
        }

        Spacer(Modifier.height(8.dp))

        // Day-of-week headers
        Row(modifier = Modifier.fillMaxWidth()) {
            listOf("S", "M", "T", "W", "T", "F", "S").forEach { day ->
                Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
                    Text(
                        day,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        Spacer(Modifier.height(4.dp))

        // Calendar grid
        val grid = generateCalendarGrid(displayYear, displayMonth)
        val todayCal = CalendarDate.today()

        grid.chunked(7).forEach { week ->
            Row(modifier = Modifier.fillMaxWidth()) {
                week.forEach { date ->
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(56.dp)
                            .then(
                                if (date != null) Modifier.clickable { selectedDate = date }
                                else Modifier
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        if (date != null) {
                            val isToday = date == todayCal
                            val attended = vm.isAttending(user.id, date)
                            val protein = vm.isProteinConsumed(user.id, date)

                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                // Day number
                                Box(
                                    modifier = Modifier
                                        .size(32.dp)
                                        .then(
                                            if (isToday) Modifier
                                                .clip(CircleShape)
                                                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.15f))
                                            else Modifier
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        "${date.day}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = if (isToday) FontWeight.Bold else FontWeight.Normal,
                                        color = if (isToday) MaterialTheme.colorScheme.primary
                                        else MaterialTheme.colorScheme.onSurface
                                    )
                                }
                                // Attendance dot
                                Box(
                                    modifier = Modifier
                                        .size(6.dp)
                                        .clip(CircleShape)
                                        .background(
                                            if (attended) user.colorHex.toComposeColor()
                                            else Color.Transparent
                                        )
                                )
                                // Protein dot
                                Box(
                                    modifier = Modifier
                                        .size(4.dp)
                                        .clip(CircleShape)
                                        .background(
                                            if (protein) user.colorHex.toComposeColor().copy(alpha = 0.5f)
                                            else Color.Transparent
                                        )
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // Day detail bottom sheet
    if (selectedDate != null) {
        ModalBottomSheet(
            onDismissRequest = { selectedDate = null }
        ) {
            DayDetailContent(vm, user, selectedDate!!)
        }
    }
}

@Composable
private fun DayDetailContent(vm: AppViewModel, user: com.jashmadhani.gymtracker.model.User, date: CalendarDate) {
    val gymAttended = vm.isAttending(user.id, date)
    val proteinConsumed = vm.isProteinConsumed(user.id, date)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp)
            .padding(bottom = 32.dp)
    ) {
        Text(
            fullDateString(date),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )

        Spacer(Modifier.height(20.dp))

        // Attendance
        Text("ATTENDANCE", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.height(8.dp))
        Card(
            onClick = { vm.toggleAttendance(user.id, date) },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(10.dp),
            colors = CardDefaults.cardColors(
                containerColor = if (gymAttended) GymGreen.copy(alpha = 0.1f)
                else MaterialTheme.colorScheme.surfaceVariant
            )
        ) {
            Row(
                modifier = Modifier.padding(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = if (gymAttended) Icons.Filled.CheckCircle else Icons.Outlined.Circle,
                    contentDescription = null,
                    tint = if (gymAttended) GymGreen else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(28.dp)
                )
                Spacer(Modifier.width(12.dp))
                Text("Went to Gym", style = MaterialTheme.typography.bodyLarge)
            }
        }

        Spacer(Modifier.height(16.dp))

        // Protein
        Text("PROTEIN", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.height(8.dp))
        Card(
            onClick = { vm.toggleProtein(user.id, date) },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(10.dp),
            colors = CardDefaults.cardColors(
                containerColor = if (proteinConsumed) GymOrange.copy(alpha = 0.1f)
                else MaterialTheme.colorScheme.surfaceVariant
            )
        ) {
            Row(
                modifier = Modifier.padding(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = if (proteinConsumed) Icons.Filled.CheckCircle else Icons.Outlined.Circle,
                    contentDescription = null,
                    tint = if (proteinConsumed) GymOrange else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(28.dp)
                )
                Spacer(Modifier.width(12.dp))
                Text("Had Protein", style = MaterialTheme.typography.bodyLarge)
            }
        }
    }
}
