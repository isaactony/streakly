package com.isaactony.streakly.data

import org.json.JSONArray
import org.json.JSONObject
import java.time.LocalDate

data class Habit(
    val id: Long,
    val name: String,
    val emoji: String,
    val color: Long,
    val createdEpochDay: Long,
    val completions: Set<Long> = emptySet(),
) {
    fun isDoneOn(day: Long) = day in completions

    /** Consecutive days completed ending today, or ending yesterday if today isn't done yet. */
    fun currentStreak(today: Long = LocalDate.now().toEpochDay()): Int {
        var day = if (isDoneOn(today)) today else today - 1
        var streak = 0
        while (isDoneOn(day)) { streak++; day-- }
        return streak
    }

    fun bestStreak(): Int {
        if (completions.isEmpty()) return 0
        val sorted = completions.sorted()
        var best = 1
        var run = 1
        for (i in 1 until sorted.size) {
            run = if (sorted[i] == sorted[i - 1] + 1) run + 1 else 1
            if (run > best) best = run
        }
        return best
    }

    /** Share of days completed over the last [days] days (bounded by the habit's age). */
    fun completionRate(days: Int = 30, today: Long = LocalDate.now().toEpochDay()): Float {
        val start = maxOf(today - days + 1, createdEpochDay)
        val span = (today - start + 1).coerceAtLeast(1)
        val done = completions.count { it in start..today }
        return (done.toFloat() / span).coerceAtMost(1f)
    }

    fun toJson(): JSONObject = JSONObject()
        .put("id", id)
        .put("name", name)
        .put("emoji", emoji)
        .put("color", color)
        .put("created", createdEpochDay)
        .put("done", JSONArray(completions.sorted()))

    companion object {
        fun fromJson(o: JSONObject): Habit {
            val arr = o.optJSONArray("done") ?: JSONArray()
            return Habit(
                id = o.getLong("id"),
                name = o.getString("name"),
                emoji = o.getString("emoji"),
                color = o.getLong("color"),
                createdEpochDay = o.getLong("created"),
                completions = (0 until arr.length()).map { arr.getLong(it) }.toSet(),
            )
        }
    }
}

object HabitPalette {
    val colors = listOf(
        0xFF5B3DF5, 0xFFE5484D, 0xFFF76B15, 0xFFFFB224,
        0xFF30A46C, 0xFF12A594, 0xFF0090FF, 0xFFD6409F,
    )
    val emojis = listOf(
        "💧", "🏃", "📚", "🧘", "🥗", "💪", "😴", "✍️",
        "🎸", "🧠", "🚭", "☀️", "🦷", "💊", "🌱", "📵",
    )
}
