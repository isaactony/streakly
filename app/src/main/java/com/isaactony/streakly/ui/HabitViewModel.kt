package com.isaactony.streakly.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.isaactony.streakly.data.Habit
import com.isaactony.streakly.data.HabitRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate

class HabitViewModel(app: Application) : AndroidViewModel(app) {
    private val repo = HabitRepository(app)

    val habits: StateFlow<List<Habit>?> = repo.habits
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    fun addHabit(name: String, emoji: String, color: Long) = viewModelScope.launch {
        repo.update { list ->
            list + Habit(
                id = System.currentTimeMillis(),
                name = name.trim(),
                emoji = emoji,
                color = color,
                createdEpochDay = LocalDate.now().toEpochDay(),
            )
        }
    }

    fun toggle(habitId: Long, day: Long) = viewModelScope.launch {
        if (day > LocalDate.now().toEpochDay()) return@launch
        repo.update { list ->
            list.map { h ->
                if (h.id != habitId) h
                else h.copy(
                    completions = if (day in h.completions) h.completions - day else h.completions + day,
                    // Back-filling a day before the habit existed moves its start date back.
                    createdEpochDay = minOf(h.createdEpochDay, day),
                )
            }
        }
    }

    fun delete(habitId: Long) = viewModelScope.launch {
        repo.update { list -> list.filterNot { it.id == habitId } }
    }
}
