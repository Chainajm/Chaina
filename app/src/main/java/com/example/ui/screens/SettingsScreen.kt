package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.Difficulty
import com.example.data.model.GameSettings
import com.example.data.model.MatchDuration
import com.example.ui.theme.CardCrimson
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.PitchEmerald
import com.example.ui.theme.StadiumBorder
import com.example.ui.theme.StadiumSurface
import com.example.ui.theme.TrophyGold

@Composable
fun SettingsScreen(
    settings: GameSettings,
    onUpdateDifficulty: (Difficulty) -> Unit,
    onUpdateDuration: (MatchDuration) -> Unit,
    onUpdateSound: (Boolean) -> Unit,
    onUpdateHaptics: (Boolean) -> Unit,
    onUpdateAutoSwitch: (Boolean) -> Unit,
    onUpdateShowNames: (Boolean) -> Unit,
    onUpdatePreferAwayKit: (Boolean) -> Unit,
    onResetAllData: () -> Unit,
    onBack: () -> Unit,
    contentPadding: PaddingValues,
) {
    BackHandler { onBack() }
    var showResetDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg)
            .padding(top = contentPadding.calculateTopPadding()),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = onBack, modifier = Modifier.size(48.dp)) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = stringResource(R.string.cd_back), tint = Color.White)
            }
            Text("SETTINGS", style = MaterialTheme.typography.headlineLarge, color = Color.White)
        }

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = contentPadding.calculateBottomPadding() + 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                Surface(shape = RoundedCornerShape(18.dp), color = StadiumSurface, border = BorderStroke(1.dp, StadiumBorder)) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("AI DIFFICULTY", style = MaterialTheme.typography.titleLarge, color = TrophyGold)
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Difficulty.entries.forEach { d ->
                                FilterChip(
                                    selected = settings.difficulty == d,
                                    onClick = { onUpdateDifficulty(d) },
                                    label = { Text(d.label, style = MaterialTheme.typography.labelSmall) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = PitchEmerald,
                                        selectedLabelColor = ObsidianBg,
                                    ),
                                    modifier = Modifier.weight(1f),
                                )
                            }
                        }
                        Spacer(Modifier.height(4.dp))
                        Text("MATCH LENGTH", style = MaterialTheme.typography.titleLarge, color = TrophyGold)
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            MatchDuration.entries.forEach { m ->
                                FilterChip(
                                    selected = settings.matchDuration == m,
                                    onClick = { onUpdateDuration(m) },
                                    label = { Text(m.label, style = MaterialTheme.typography.labelMedium) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = TrophyGold,
                                        selectedLabelColor = ObsidianBg,
                                    ),
                                    modifier = Modifier.weight(1f),
                                )
                            }
                        }
                    }
                }
            }

            item {
                Surface(shape = RoundedCornerShape(18.dp), color = StadiumSurface, border = BorderStroke(1.dp, StadiumBorder)) {
                    Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)) {
                        SettingToggleRow("Sound Effects", "Whistle, kicks, post clang & goal fanfare", settings.soundEnabled, onUpdateSound)
                        SettingToggleRow("Haptic Feedback", "Subtle vibration on shots, tackles & goals", settings.hapticsEnabled, onUpdateHaptics)
                        SettingToggleRow("Auto-Switch Defender", "Automatically control closest player when defending", settings.autoSwitch, onUpdateAutoSwitch)
                        SettingToggleRow("Show Player Nameplates", "Display surname & jersey number under active player", settings.showPlayerNames, onUpdateShowNames)
                        SettingToggleRow("Prefer Away Kit", "Wear your club's away kit by default in matches", settings.preferAwayKit, onUpdatePreferAwayKit)
                    }
                }
            }

            item {
                Surface(shape = RoundedCornerShape(18.dp), color = StadiumSurface, border = BorderStroke(1.dp, CardCrimson.copy(alpha = 0.4f))) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("SAVE DATA", style = MaterialTheme.typography.titleLarge, color = CardCrimson)
                        Text(
                            "All 6 leagues, career progress, player stats, and tournaments are saved automatically on this device between sessions.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        OutlinedButton(
                            onClick = { showResetDialog = true },
                            modifier = Modifier.fillMaxWidth().height(48.dp).testTag("reset_data_button"),
                        ) {
                            Text("RESET ALL LEAGUE & CAREER DATA", color = CardCrimson)
                        }
                    }
                }
            }
        }
    }

    if (showResetDialog) {
        AlertDialog(
            onDismissRequest = { showResetDialog = false },
            title = { Text("Reset all progress?") },
            text = { Text("This clears all saved league standings, fixtures, career stats, and tournament brackets, starting fresh at Season 1.") },
            confirmButton = {
                Button(
                    onClick = {
                        onResetAllData()
                        showResetDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CardCrimson, contentColor = Color.White),
                ) {
                    Text("Reset")
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetDialog = false }) { Text("Cancel") }
            },
        )
    }
}

@Composable
private fun SettingToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium, color = Color.White)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}
