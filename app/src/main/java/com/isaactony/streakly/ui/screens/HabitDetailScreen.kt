package com.isaactony.streakly.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.isaactony.streakly.R
import com.isaactony.streakly.data.Habit
import com.isaactony.streakly.ui.components.EmojiBadge
import com.isaactony.streakly.ui.components.ProgressRing
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.format.TextStyle
import java.util.Locale

private const val HEATMAP_WEEKS = 16

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HabitDetailScreen(
    habit: Habit,
    onBack: () -> Unit,
    onToggle: (Long) -> Unit,
    onDelete: () -> Unit,
) {
    val color = Color(habit.color)
    val today = LocalDate.now().toEpochDay()
    var confirmDelete by rememberSaveable { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {},
                navigationIcon = {
                    IconButton(onClick = onBack) { Icon(painterResource(R.drawable.ic_back), "Back") }
                },
                actions = {
                    IconButton(onClick = { confirmDelete = true }) { Icon(painterResource(R.drawable.ic_delete), "Delete habit") }
                },
            )
        },
    ) { padding ->
        Column(
            Modifier.padding(padding).verticalScroll(rememberScrollState()).padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                EmojiBadge(habit.emoji, color, size = 64.dp)
                Spacer(Modifier.width(16.dp))
                Column {
                    Text(habit.name, style = MaterialTheme.typography.headlineMedium)
                    Text(
                        "Since ${LocalDate.ofEpochDay(habit.createdEpochDay).format(java.time.format.DateTimeFormatter.ofPattern("MMM d, yyyy"))}",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                StatCard("Current streak", "${habit.currentStreak(today)}", "days 🔥", Modifier.weight(1f))
                StatCard("Best streak", "${habit.bestStreak()}", "days 🏆", Modifier.weight(1f))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                StatCard("Total check-ins", "${habit.completions.size}", "all time", Modifier.weight(1f))
                Card(
                    Modifier.weight(1f),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                ) {
                    Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        val rate = habit.completionRate(30, today)
                        ProgressRing(rate, size = 52.dp, stroke = 6.dp, color = color, track = color.copy(alpha = 0.2f)) {
                            Text("${(rate * 100).toInt()}%", style = MaterialTheme.typography.labelMedium)
                        }
                        Spacer(Modifier.width(12.dp))
                        Text("30-day\nrate", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }

            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
            ) {
                Column(Modifier.padding(16.dp)) {
                    Text("Last $HEATMAP_WEEKS weeks", style = MaterialTheme.typography.titleMedium)
                    Text(
                        "Tap any day to fix a missed check-in.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(Modifier.height(12.dp))
                    Heatmap(habit, today, color, onToggle)
                }
            }
            Spacer(Modifier.height(24.dp))
        }
    }

    if (confirmDelete) {
        AlertDialog(
            onDismissRequest = { confirmDelete = false },
            title = { Text("Delete “${habit.name}”?") },
            text = { Text("This removes the habit and its whole history. This can't be undone.") },
            confirmButton = {
                TextButton(onClick = { confirmDelete = false; onDelete() }) {
                    Text("Delete", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = { TextButton(onClick = { confirmDelete = false }) { Text("Cancel") } },
        )
    }
}

@Composable
private fun StatCard(label: String, value: String, unit: String, modifier: Modifier = Modifier) {
    Card(
        modifier,
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
    ) {
        Column(Modifier.padding(16.dp)) {
            Text(label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Row(verticalAlignment = Alignment.Bottom) {
                Text(value, style = MaterialTheme.typography.displaySmall)
                Spacer(Modifier.width(6.dp))
                Text(unit, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(bottom = 6.dp))
            }
        }
    }
}

/** GitHub-style contribution grid: columns are weeks (Mon–Sun), newest week on the right. */
@Composable
private fun Heatmap(habit: Habit, today: Long, color: Color, onToggle: (Long) -> Unit) {
    val todayDate = LocalDate.ofEpochDay(today)
    val thisMonday = todayDate.with(DayOfWeek.MONDAY).toEpochDay()
    val firstMonday = thisMonday - (HEATMAP_WEEKS - 1) * 7L
    val empty = MaterialTheme.colorScheme.surfaceContainerHighest

    val gap = 3.dp
    val labelWidth = 18.dp
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        // Fixed square cell size so every column and row lines up exactly.
        val cell = (maxWidth - labelWidth - gap * HEATMAP_WEEKS) / HEATMAP_WEEKS
        Row(horizontalArrangement = Arrangement.spacedBy(gap)) {
            Column(Modifier.width(labelWidth), verticalArrangement = Arrangement.spacedBy(gap)) {
                DayOfWeek.entries.forEach { dow ->
                    Box(Modifier.size(labelWidth, cell), contentAlignment = Alignment.CenterStart) {
                        Text(
                            if (dow.value % 2 == 1) dow.getDisplayName(TextStyle.NARROW, Locale.getDefault()) else "",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
            for (w in 0 until HEATMAP_WEEKS) {
                Column(verticalArrangement = Arrangement.spacedBy(gap)) {
                    for (d in 0 until 7) {
                        val day = firstMonday + w * 7 + d
                        val future = day > today
                        val done = habit.isDoneOn(day)
                        val bg by animateColorAsState(
                            when {
                                future -> Color.Transparent
                                done -> color
                                else -> empty
                            },
                            label = "cell",
                        )
                        Box(
                            Modifier
                                .size(cell)
                                .clip(RoundedCornerShape(4.dp))
                                .background(bg)
                                .then(if (future) Modifier else Modifier.clickable { onToggle(day) }),
                        )
                    }
                }
            }
        }
    }
}
