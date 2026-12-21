package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.ClubEntity
import com.example.data.local.LeagueEntity
import com.example.data.model.Difficulty
import com.example.data.model.GameSettings
import com.example.ui.components.ClubBadge
import com.example.ui.components.KitPreview
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.PitchEmerald
import com.example.ui.theme.StadiumBorder
import com.example.ui.theme.StadiumSurface
import com.example.ui.theme.StadiumSurfaceElevated
import com.example.ui.theme.TrophyGold

@Composable
fun QuickMatchSetupScreen(
    leagues: List<LeagueEntity>,
    allClubs: List<ClubEntity>,
    settings: GameSettings,
    onUpdateDifficulty: (Difficulty) -> Unit,
    onKickOff: (ClubEntity, ClubEntity, Boolean) -> Unit,
    onBack: () -> Unit,
    contentPadding: PaddingValues,
) {
    BackHandler { onBack() }

    var homeLeagueId by remember(leagues) { mutableStateOf(leagues.firstOrNull()?.id ?: "CSL") }
    var awayLeagueId by remember(leagues) { mutableStateOf(leagues.firstOrNull()?.id ?: "CSL") }
    var pickingHome by remember { mutableStateOf(true) }
    var useAwayKit by remember { mutableStateOf(settings.preferAwayKit) }

    var homeClub by remember(allClubs) { mutableStateOf(allClubs.firstOrNull { it.leagueId == "CSL" } ?: allClubs.firstOrNull()) }
    var awayClub by remember(allClubs) { mutableStateOf(allClubs.filter { it.leagueId == "CSL" }.getOrNull(1) ?: allClubs.getOrNull(1)) }

    val activeLeagueId = if (pickingHome) homeLeagueId else awayLeagueId
    val clubsInActiveLeague = remember(allClubs, activeLeagueId) {
        allClubs.filter { it.leagueId == activeLeagueId }.sortedByDescending { it.overallRating }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg)
            .padding(top = contentPadding.calculateTopPadding()),
    ) {
        // Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = onBack, modifier = Modifier.size(48.dp)) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = stringResource(R.string.cd_back), tint = Color.White)
            }
            Text("QUICK MATCH", style = MaterialTheme.typography.headlineLarge, color = Color.White)
        }

        // VS Showcase Card
        val hc = homeClub
        val ac = awayClub
        if (hc != null && ac != null) {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = StadiumSurface,
                border = BorderStroke(1.dp, StadiumBorder),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
            ) {
                Column(modifier = Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        hc.stadiumName.uppercase(),
                        style = MaterialTheme.typography.labelSmall,
                        color = PitchEmerald,
                    )
                    Spacer(Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceEvenly,
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .weight(1f)
                                .clickable { pickingHome = true },
                        ) {
                            ClubBadge(club = hc, size = 58.dp, useAwayKit = useAwayKit)
                            Spacer(Modifier.height(6.dp))
                            KitPreview(
                                primaryHex = if (useAwayKit) hc.awayKitPrimaryHex else hc.homeKitPrimaryHex,
                                secondaryHex = if (useAwayKit) hc.awayKitSecondaryHex else hc.homeKitSecondaryHex,
                                shortsHex = if (useAwayKit) hc.awayKitShortsHex else hc.homeKitShortsHex,
                                socksHex = if (useAwayKit) hc.awayKitSocksHex else hc.homeKitSocksHex,
                                patternName = if (useAwayKit) hc.awayKitPattern else hc.homeKitPattern,
                                size = 40.dp,
                            )
                            Text(
                                hc.name,
                                style = MaterialTheme.typography.titleSmall,
                                color = if (pickingHome) PitchEmerald else Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                textAlign = TextAlign.Center,
                            )
                            Text("OVR ${hc.overallRating}", style = MaterialTheme.typography.labelSmall, color = TrophyGold)
                        }

                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("VS", style = MaterialTheme.typography.displaySmall, color = TrophyGold)
                            OutlinedButton(
                                onClick = { useAwayKit = !useAwayKit },
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                modifier = Modifier.padding(top = 6.dp),
                            ) {
                                Icon(Icons.Rounded.SwapHoriz, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(if (useAwayKit) "AWAY" else "HOME", style = MaterialTheme.typography.labelSmall)
                            }
                        }

                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .weight(1f)
                                .clickable { pickingHome = false },
                        ) {
                            ClubBadge(club = ac, size = 58.dp, useAwayKit = false)
                            Spacer(Modifier.height(6.dp))
                            KitPreview(
                                primaryHex = ac.homeKitPrimaryHex,
                                secondaryHex = ac.homeKitSecondaryHex,
                                shortsHex = ac.homeKitShortsHex,
                                socksHex = ac.homeKitSocksHex,
                                patternName = ac.homeKitPattern,
                                size = 40.dp,
                            )
                            Text(
                                ac.name,
                                style = MaterialTheme.typography.titleSmall,
                                color = if (!pickingHome) PitchEmerald else Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                textAlign = TextAlign.Center,
                            )
                            Text("OVR ${ac.overallRating}", style = MaterialTheme.typography.labelSmall, color = TrophyGold)
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    // Difficulty selector strip
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Difficulty.entries.forEach { d ->
                            FilterChip(
                                selected = settings.difficulty == d,
                                onClick = { onUpdateDifficulty(d) },
                                label = { Text(d.label, style = MaterialTheme.typography.labelSmall) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = PitchEmerald,
                                    selectedLabelColor = ObsidianBg,
                                ),
                            )
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    Button(
                        onClick = { onKickOff(hc, ac, useAwayKit) },
                        colors = ButtonDefaults.buttonColors(containerColor = PitchEmerald, contentColor = ObsidianBg),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("kick_off_button"),
                    ) {
                        Icon(Icons.Rounded.PlayArrow, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text("KICK OFF", style = MaterialTheme.typography.titleLarge)
                    }
                }
            }
        }

        Spacer(Modifier.height(12.dp))

        // Toggle editing Home vs Away side
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            FilterChip(
                selected = pickingHome,
                onClick = { pickingHome = true },
                label = { Text("PICK HOME CLUB") },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = PitchEmerald,
                    selectedLabelColor = ObsidianBg,
                ),
                modifier = Modifier.weight(1f),
            )
            FilterChip(
                selected = !pickingHome,
                onClick = { pickingHome = false },
                label = { Text("PICK AWAY CLUB") },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = TrophyGold,
                    selectedLabelColor = ObsidianBg,
                ),
                modifier = Modifier.weight(1f),
            )
        }

        // League Filter Chips
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            leagues.forEach { lg ->
                FilterChip(
                    selected = activeLeagueId == lg.id,
                    onClick = {
                        if (pickingHome) homeLeagueId = lg.id else awayLeagueId = lg.id
                    },
                    label = { Text(lg.shortCode, style = MaterialTheme.typography.labelMedium) },
                )
            }
        }

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = contentPadding.calculateBottomPadding() + 16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            items(clubsInActiveLeague, key = { it.id }) { club ->
                val isSelected = if (pickingHome) homeClub?.id == club.id else awayClub?.id == club.id
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = if (isSelected) StadiumSurfaceElevated else StadiumSurface,
                    border = BorderStroke(1.dp, if (isSelected) PitchEmerald else StadiumBorder),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            if (pickingHome) homeClub = club else awayClub = club
                        },
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        ClubBadge(club = club, size = 36.dp)
                        Column(modifier = Modifier.weight(1f)) {
                            Text(club.name, style = MaterialTheme.typography.titleMedium, color = Color.White)
                            Text(club.stadiumName, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = ObsidianBg,
                        ) {
                            Text(
                                "${club.overallRating}",
                                style = MaterialTheme.typography.titleLarge,
                                color = TrophyGold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}
