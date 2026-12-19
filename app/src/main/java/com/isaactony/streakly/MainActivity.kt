package com.isaactony.streakly

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.isaactony.streakly.ui.HabitViewModel
import com.isaactony.streakly.ui.screens.HabitDetailScreen
import com.isaactony.streakly.ui.screens.HomeScreen
import com.isaactony.streakly.ui.theme.StreaklyTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            StreaklyTheme {
                val vm: HabitViewModel = viewModel()
                val habits by vm.habits.collectAsStateWithLifecycle()
                var openId by rememberSaveable { mutableStateOf<Long?>(null) }
                val open = habits?.firstOrNull { it.id == openId }

                BackHandler(enabled = open != null) { openId = null }

                AnimatedContent(
                    targetState = open,
                    contentKey = { it?.id },
                    transitionSpec = {
                        if (targetState != null) {
                            (slideInHorizontally { it / 3 } + fadeIn()) togetherWith fadeOut()
                        } else {
                            fadeIn() togetherWith (slideOutHorizontally { it / 3 } + fadeOut())
                        }
                    },
                    label = "nav",
                ) { habit ->
                    if (habit == null) {
                        HomeScreen(
                            habits = habits,
                            onToggle = vm::toggle,
                            onOpen = { openId = it },
                            onAdd = vm::addHabit,
                        )
                    } else {
                        HabitDetailScreen(
                            habit = habit,
                            onBack = { openId = null },
                            onToggle = { day -> vm.toggle(habit.id, day) },
                            onDelete = { vm.delete(habit.id); openId = null },
                        )
                    }
                }
            }
        }
    }
}
