package com.isaactony.streakly.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.json.JSONArray

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "streakly")

class HabitRepository(private val context: Context) {
    private val key = stringPreferencesKey("habits")

    val habits: Flow<List<Habit>> = context.dataStore.data.map { prefs ->
        decode(prefs[key])
    }

    suspend fun update(transform: (List<Habit>) -> List<Habit>) {
        context.dataStore.edit { prefs ->
            val next = transform(decode(prefs[key]))
            prefs[key] = JSONArray(next.map { it.toJson() }).toString()
        }
    }

    private fun decode(raw: String?): List<Habit> {
        if (raw.isNullOrBlank()) return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            (0 until arr.length()).map { Habit.fromJson(arr.getJSONObject(it)) }
        }.getOrDefault(emptyList())
    }
}
