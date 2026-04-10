package com.jashmadhani.gymtracker.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jashmadhani.gymtracker.model.User
import com.jashmadhani.gymtracker.ui.theme.GymBlue
import com.jashmadhani.gymtracker.ui.theme.toComposeColor
import com.jashmadhani.gymtracker.viewmodel.AppViewModel

@Composable
fun WelcomeScreen(vm: AppViewModel) {
    var name by remember { mutableStateOf("") }
    var selectedColor by remember { mutableStateOf(User.colorPresets[0]) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(Modifier.weight(1f))

        // Branding
        Icon(
            imageVector = Icons.Default.FitnessCenter,
            contentDescription = "GymTracker",
            modifier = Modifier.size(72.dp),
            tint = GymBlue
        )

        Spacer(Modifier.height(16.dp))

        Text(
            text = "Welcome to GymTracker",
            style = MaterialTheme.typography.headlineLarge,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )

        Spacer(Modifier.height(8.dp))

        Text(
            text = "Create your profile to get started",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )

        Spacer(Modifier.height(32.dp))

        // Name field
        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            label = { Text("Your Name") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(24.dp))

        // Color picker
        Text(
            text = "Pick a Color",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.align(Alignment.Start)
        )

        Spacer(Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            User.colorPresets.forEach { hex ->
                val color = hex.toComposeColor()
                val isSelected = hex == selectedColor
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(color)
                        .then(
                            if (isSelected) Modifier.border(3.dp, MaterialTheme.colorScheme.onSurface, CircleShape)
                            else Modifier
                        )
                        .clickable { selectedColor = hex },
                    contentAlignment = Alignment.Center
                ) {
                    if (isSelected) {
                        Text("✓", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    }
                }
            }
        }

        Spacer(Modifier.weight(1f))

        // Get Started button
        val trimmedName = name.trim()
        Button(
            onClick = {
                val user = vm.addUser(trimmedName, selectedColor)
                vm.setActiveUser(user.id)
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            enabled = trimmedName.isNotEmpty()
        ) {
            Text("Get Started", fontSize = 16.sp)
        }
    }
}
