package com.arjun.commandcentre.settings

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.arjun.commandcentre.core.AssistantMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.arjunDataStore by preferencesDataStore(name = "arjun_settings")

class ModePreferences(private val context: Context) {
    private val modeKey = stringPreferencesKey("assistant_mode")

    val mode: Flow<AssistantMode> = context.arjunDataStore.data.map { preferences ->
        AssistantMode.fromStored(preferences[modeKey])
    }

    suspend fun setMode(mode: AssistantMode) {
        context.arjunDataStore.edit { preferences ->
            preferences[modeKey] = mode.name
        }
    }
}
