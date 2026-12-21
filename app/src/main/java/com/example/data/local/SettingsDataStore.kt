package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.Difficulty
import com.example.data.model.GameSettings
import com.example.data.model.MatchDuration
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "chaina_settings")

class SettingsDataStore(private val context: Context) {
    private object Keys {
        val DIFFICULTY = stringPreferencesKey("difficulty")
        val MATCH_DURATION = stringPreferencesKey("match_duration")
        val SOUND_ENABLED = booleanPreferencesKey("sound_enabled")
        val HAPTICS_ENABLED = booleanPreferencesKey("haptics_enabled")
        val AUTO_SWITCH = booleanPreferencesKey("auto_switch")
        val PREFER_AWAY_KIT = booleanPreferencesKey("prefer_away_kit")
        val SHOW_PLAYER_NAMES = booleanPreferencesKey("show_player_names")
    }

    val settingsFlow: Flow<GameSettings> = context.dataStore.data.map { prefs ->
        val difficulty = prefs[Keys.DIFFICULTY]?.let { name ->
            Difficulty.entries.firstOrNull { it.name == name }
        } ?: Difficulty.SEMI_PRO

        val duration = prefs[Keys.MATCH_DURATION]?.let { name ->
            MatchDuration.entries.firstOrNull { it.name == name }
        } ?: MatchDuration.STANDARD

        GameSettings(
            difficulty = difficulty,
            matchDuration = duration,
            soundEnabled = prefs[Keys.SOUND_ENABLED] ?: true,
            hapticsEnabled = prefs[Keys.HAPTICS_ENABLED] ?: true,
            autoSwitch = prefs[Keys.AUTO_SWITCH] ?: true,
            preferAwayKit = prefs[Keys.PREFER_AWAY_KIT] ?: false,
            showPlayerNames = prefs[Keys.SHOW_PLAYER_NAMES] ?: true,
        )
    }

    suspend fun updateSettings(transform: (GameSettings) -> GameSettings) {
        context.dataStore.edit { prefs ->
            val current = GameSettings(
                difficulty = prefs[Keys.DIFFICULTY]?.let { n -> Difficulty.entries.firstOrNull { it.name == n } } ?: Difficulty.SEMI_PRO,
                matchDuration = prefs[Keys.MATCH_DURATION]?.let { n -> MatchDuration.entries.firstOrNull { it.name == n } } ?: MatchDuration.STANDARD,
                soundEnabled = prefs[Keys.SOUND_ENABLED] ?: true,
                hapticsEnabled = prefs[Keys.HAPTICS_ENABLED] ?: true,
                autoSwitch = prefs[Keys.AUTO_SWITCH] ?: true,
                preferAwayKit = prefs[Keys.PREFER_AWAY_KIT] ?: false,
                showPlayerNames = prefs[Keys.SHOW_PLAYER_NAMES] ?: true,
            )
            val updated = transform(current)
            prefs[Keys.DIFFICULTY] = updated.difficulty.name
            prefs[Keys.MATCH_DURATION] = updated.matchDuration.name
            prefs[Keys.SOUND_ENABLED] = updated.soundEnabled
            prefs[Keys.HAPTICS_ENABLED] = updated.hapticsEnabled
            prefs[Keys.AUTO_SWITCH] = updated.autoSwitch
            prefs[Keys.PREFER_AWAY_KIT] = updated.preferAwayKit
            prefs[Keys.SHOW_PLAYER_NAMES] = updated.showPlayerNames
        }
    }
}
