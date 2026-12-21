package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Stadium
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.ClubEntity
import com.example.data.local.LeagueEntity
import com.example.data.local.PlayerEntity
import com.example.ui.components.ClubBadge
import com.example.ui.components.KitPreview
import com.example.ui.components.PlayerPortraitAvatar
import com.example.ui.theme.BroadcastCyan
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.PitchEmerald
import com.example.ui.theme.StadiumBorder
import com.example.ui.theme.StadiumSurface
import com.example.ui.theme.StadiumSurfaceElevated
import com.example.ui.theme.TrophyGold

@Composable
fun TeamsScreen(
    leagues: List<LeagueEntity>,
    allClubs: List<ClubEntity>,
    selectedClub: ClubEntity?,
    squad: List<PlayerEntity>,
    onSelectClub: (ClubEntity?) -> Unit,
    onBack: () -> Unit,
    contentPadding: PaddingValues,
) {
    BackHandler {
        if (selectedClub != null) onSelectClub(null) else onBack()
    }

    var filterLeagueId by remember(leagues) { mutableStateOf(leagues.firstOrNull()?.id ?: "CSL") }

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
            IconButton(
                onClick = { if (selectedClub != null) onSelectClub(null) else onBack() },
                modifier = Modifier.size(48.dp),
            ) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = stringResource(R.string.cd_back), tint = Color.White)
            }
            Text(
                selectedClub?.name ?: "TEAMS & SQUADS",
                style = MaterialTheme.typography.headlineLarge,
                color = Color.White,
            )
        }

        if (selectedClub == null) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 14.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                leagues.forEach { lg ->
                    FilterChip(
                        selected = lg.id == filterLeagueId,
                        onClick = { filterLeagueId = lg.id },
                        label = { Text(if (lg.isCustomOwned) "★ CHAINA SL" else lg.name) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = if (lg.isCustomOwned) TrophyGold else PitchEmerald,
                            selectedLabelColor = ObsidianBg,
                        ),
                    )
                }
            }
            val clubs = remember(allClubs, filterLeagueId) {
                allClubs.filter { it.leagueId == filterLeagueId }.sortedByDescending { it.overallRating }
            }
            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(start = 14.dp, end = 14.dp, bottom = contentPadding.calculateBottomPadding() + 20.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(clubs, key = { it.id }) { club ->
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = StadiumSurface,
                        border = BorderStroke(1.dp, StadiumBorder),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onSelectClub(club) },
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            ClubBadge(club = club, size = 44.dp)
                            Column(modifier = Modifier.weight(1f)) {
                                Text(club.name, style = MaterialTheme.typography.titleMedium, color = Color.White)
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Icon(Icons.Rounded.Stadium, contentDescription = null, tint = PitchEmerald, modifier = Modifier.size(13.dp))
                                    Text(
                                        "${club.stadiumName} • ${club.city}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                            KitPreview(club.homeKitPrimaryHex, club.homeKitSecondaryHex, club.homeKitShortsHex, club.homeKitSocksHex, club.homeKitPattern, size = 34.dp)
                            Surface(shape = RoundedCornerShape(8.dp), color = ObsidianBg) {
                                Text(
                                    "${club.overallRating}",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = TrophyGold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                )
                            }
                        }
                    }
                }
            }
        } else {
            // Club Detail & Full Human Squad List
            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(start = 14.dp, end = 14.dp, bottom = contentPadding.calculateBottomPadding() + 24.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                item {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = StadiumSurfaceElevated,
                        border = BorderStroke(1.dp, TrophyGold.copy(alpha = 0.5f)),
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                                ClubBadge(selectedClub, size = 62.dp)
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(selectedClub.name, style = MaterialTheme.typography.headlineMedium, color = Color.White)
                                    Text("${selectedClub.stadiumName} (${selectedClub.stadiumCapacity} cap.)", style = MaterialTheme.typography.bodySmall, color = PitchEmerald)
                                    Text("${selectedClub.city} • ATT ${selectedClub.attackRating} / MID ${selectedClub.midfieldRating} / DEF ${selectedClub.defenseRating}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceEvenly,
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    KitPreview(selectedClub.homeKitPrimaryHex, selectedClub.homeKitSecondaryHex, selectedClub.homeKitShortsHex, selectedClub.homeKitSocksHex, selectedClub.homeKitPattern, size = 56.dp)
                                    Text("HOME KIT", style = MaterialTheme.typography.labelSmall, color = PitchEmerald)
                                }
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    KitPreview(selectedClub.awayKitPrimaryHex, selectedClub.awayKitSecondaryHex, selectedClub.awayKitShortsHex, selectedClub.awayKitSocksHex, selectedClub.awayKitPattern, size = 56.dp)
                                    Text("AWAY KIT", style = MaterialTheme.typography.labelSmall, color = BroadcastCyan)
                                }
                            }
                        }
                    }
                }
                item {
                    Text("SQUAD (${squad.size} PLAYERS)", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 6.dp))
                }
                items(squad, key = { it.id }) { p ->
                    val posColor = when (p.position) {
                        "GK" -> TrophyGold
                        "DEF" -> BroadcastCyan
                        "MID" -> PitchEmerald
                        else -> Color(0xFFFB7185)
                    }
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = StadiumSurface,
                        border = BorderStroke(1.dp, StadiumBorder),
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            PlayerPortraitAvatar(player = p, club = selectedClub, size = 44.dp)
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text("#${p.number}", style = MaterialTheme.typography.labelLarge, color = TrophyGold)
                                    Text(p.name, style = MaterialTheme.typography.titleMedium, color = Color.White)
                                }
                                Text(
                                    "PAC ${p.pace}  SHO ${p.shooting}  PAS ${p.passing}  DEF ${p.defending}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                if (p.goals > 0 || p.assists > 0 || p.motmAwards > 0) {
                                    Text(
                                        "Season: ${p.goals}G • ${p.assists}A • ${p.motmAwards} MOTM",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = PitchEmerald,
                                    )
                                }
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Surface(shape = RoundedCornerShape(6.dp), color = posColor.copy(alpha = 0.2f)) {
                                    Text(p.position, style = MaterialTheme.typography.labelSmall, color = posColor, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
                                }
                                Spacer(Modifier.height(2.dp))
                                Text("${p.overall}", style = MaterialTheme.typography.titleLarge, color = Color.White)
                            }
                        }
                    }
                }
            }
        }
    }
}
