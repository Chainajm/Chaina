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
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.FastForward
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.CareerStateEntity
import com.example.data.local.ClubEntity
import com.example.data.local.FixtureEntity
import com.example.data.local.LeagueEntity
import com.example.data.local.StandingEntity
import com.example.data.model.MatchMode
import com.example.ui.components.ClubBadge
import com.example.ui.components.KitPreview
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.PitchEmerald
import com.example.ui.theme.StadiumBorder
import com.example.ui.theme.StadiumSurface
import com.example.ui.theme.StadiumSurfaceElevated
import com.example.ui.theme.TrophyGold

@Composable
fun CareerScreen(
    careerState: CareerStateEntity?,
    leagues: List<LeagueEntity>,
    allClubs: List<ClubEntity>,
    standings: List<StandingEntity>,
    fixtures: List<FixtureEntity>,
    onStartCareer: (ClubEntity, String) -> Unit,
    onPlayFixture: (FixtureEntity, MatchMode) -> Unit,
    onSimulateMatchday: (String, Long?) -> Unit,
    onStartNewSeason: (String) -> Unit,
    onOpenLeagueTable: (String) -> Unit,
    onSelectLeague: (String) -> Unit,
    onBack: () -> Unit,
    contentPadding: PaddingValues,
) {
    BackHandler { onBack() }

    val clubsById = remember(allClubs) { allClubs.associateBy { it.id } }
    var pickingClub by remember { mutableStateOf(careerState == null) }
    var filterLeagueId by remember(leagues) { mutableStateOf(leagues.firstOrNull()?.id ?: "CSL") }
    var managerName by remember { mutableStateOf(careerState?.managerName ?: "Coach Chaina") }

    LaunchedEffect(careerState?.leagueId) {
        if (careerState != null) {
            onSelectLeague(careerState.leagueId)
        }
    }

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
            Text("CAREER MODE", style = MaterialTheme.typography.headlineLarge, color = TrophyGold, modifier = Modifier.weight(1f))
            if (careerState != null && !pickingClub) {
                OutlinedButton(onClick = { pickingClub = true }) {
                    Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("CHANGE", style = MaterialTheme.typography.labelSmall)
                }
            }
        }

        if (careerState == null || pickingClub) {
            // Club Selection Flow
            Column(modifier = Modifier.fillMaxSize()) {
                OutlinedTextField(
                    value = managerName,
                    onValueChange = { managerName = it },
                    label = { Text("Manager Name") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp),
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    leagues.forEach { lg ->
                        FilterChip(
                            selected = filterLeagueId == lg.id,
                            onClick = { filterLeagueId = lg.id },
                            label = { Text(if (lg.isCustomOwned) "★ CSL" else lg.shortCode) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = TrophyGold,
                                selectedLabelColor = ObsidianBg,
                            ),
                        )
                    }
                }
                val filtered = allClubs.filter { it.leagueId == filterLeagueId }.sortedByDescending { it.overallRating }
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 6.dp, bottom = contentPadding.calculateBottomPadding() + 20.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    items(filtered, key = { it.id }) { club ->
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = StadiumSurface,
                            border = BorderStroke(1.dp, StadiumBorder),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    onStartCareer(club, managerName)
                                    pickingClub = false
                                }
                                .testTag("career_pick_${club.shortName}"),
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                ClubBadge(club = club, size = 44.dp)
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(club.name, style = MaterialTheme.typography.titleMedium, color = Color.White)
                                    Text("${club.stadiumName} • ${club.city}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text("OVR ${club.overallRating}", style = MaterialTheme.typography.titleMedium, color = TrophyGold)
                                    Text("SELECT", style = MaterialTheme.typography.labelSmall, color = PitchEmerald)
                                }
                            }
                        }
                    }
                }
            }
        } else {
            // Active Career Dashboard
            val club = clubsById[careerState.clubId]
            val league = leagues.firstOrNull { it.id == careerState.leagueId }
            val myPosIdx = standings.indexOfFirst { it.clubId == careerState.clubId }
            val myStanding = if (myPosIdx >= 0) standings[myPosIdx] else null
            val nextFixture = fixtures.firstOrNull {
                !it.isPlayed && (it.homeClubId == careerState.clubId || it.awayClubId == careerState.clubId)
            }
            val recentResults = fixtures.filter {
                it.isPlayed && (it.homeClubId == careerState.clubId || it.awayClubId == careerState.clubId)
            }.takeLast(5).reversed()

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 6.dp, bottom = contentPadding.calculateBottomPadding() + 24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                // Club Hero Card
                if (club != null) {
                    item {
                        Surface(
                            shape = RoundedCornerShape(22.dp),
                            color = StadiumSurfaceElevated,
                            border = BorderStroke(1.5.dp, TrophyGold.copy(alpha = 0.55f)),
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                                    ClubBadge(club = club, size = 60.dp)
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(league?.name ?: "", style = MaterialTheme.typography.labelSmall, color = TrophyGold)
                                        Text(club.name, style = MaterialTheme.typography.headlineLarge, color = Color.White, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        Text("Manager: ${careerState.managerName} • Season ${careerState.season}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                    KitPreview(club.homeKitPrimaryHex, club.homeKitSecondaryHex, club.homeKitShortsHex, club.homeKitSocksHex, club.homeKitPattern, size = 44.dp)
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    StatTile("POS", if (myPosIdx >= 0) "#${myPosIdx + 1}" else "-", TrophyGold, Modifier.weight(1f))
                                    StatTile("PTS", "${myStanding?.points ?: 0}", PitchEmerald, Modifier.weight(1f))
                                    StatTile("W-D-L", "${myStanding?.won ?: 0}-${myStanding?.drawn ?: 0}-${myStanding?.lost ?: 0}", Color.White, Modifier.weight(1.2f))
                                    StatTile("CUPS", "${careerState.trophiesWon}", TrophyGold, Modifier.weight(0.9f))
                                }

                                val progress = ((myStanding?.played ?: 0) / 38f).coerceIn(0f, 1f)
                                Column {
                                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text("Season Progress", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        Text("${myStanding?.played ?: 0} / 38 matches", style = MaterialTheme.typography.labelSmall, color = PitchEmerald)
                                    }
                                    Spacer(Modifier.height(4.dp))
                                    LinearProgressIndicator(
                                        progress = { progress },
                                        modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(4.dp)),
                                        color = PitchEmerald,
                                        trackColor = ObsidianBg,
                                    )
                                }
                            }
                        }
                    }
                }

                // Next Fixture Action Card
                item {
                    if (nextFixture != null) {
                        val home = clubsById[nextFixture.homeClubId]
                        val away = clubsById[nextFixture.awayClubId]
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = StadiumSurface,
                            border = BorderStroke(1.dp, PitchEmerald.copy(alpha = 0.55f)),
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                Text("NEXT FIXTURE • MATCHDAY ${nextFixture.matchday}", style = MaterialTheme.typography.labelSmall, color = PitchEmerald)
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceEvenly,
                                ) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                                        if (home != null) ClubBadge(home, size = 46.dp)
                                        Spacer(Modifier.height(4.dp))
                                        Text(home?.name ?: "", style = MaterialTheme.typography.titleSmall, color = Color.White, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    }
                                    Text("VS", style = MaterialTheme.typography.headlineLarge, color = TrophyGold)
                                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                                        if (away != null) ClubBadge(away, size = 46.dp)
                                        Spacer(Modifier.height(4.dp))
                                        Text(away?.name ?: "", style = MaterialTheme.typography.titleSmall, color = Color.White, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    }
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Button(
                                        onClick = { onPlayFixture(nextFixture, MatchMode.CAREER) },
                                        colors = ButtonDefaults.buttonColors(containerColor = PitchEmerald, contentColor = ObsidianBg),
                                        modifier = Modifier.weight(1.4f).height(48.dp).testTag("career_play_match"),
                                    ) {
                                        Icon(Icons.Rounded.PlayArrow, contentDescription = null)
                                        Spacer(Modifier.width(6.dp))
                                        Text("PLAY MATCH", style = MaterialTheme.typography.labelLarge)
                                    }
                                    OutlinedButton(
                                        onClick = { onSimulateMatchday(careerState.leagueId, null) },
                                        modifier = Modifier.weight(1f).height(48.dp),
                                    ) {
                                        Icon(Icons.Rounded.FastForward, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("SIM MD", style = MaterialTheme.typography.labelLarge)
                                    }
                                }
                            }
                        }
                    } else if (league != null) {
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = StadiumSurfaceElevated,
                            border = BorderStroke(1.5.dp, TrophyGold),
                        ) {
                            Column(modifier = Modifier.padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Icon(Icons.Rounded.EmojiEvents, contentDescription = null, tint = TrophyGold, modifier = Modifier.size(42.dp))
                                Text("SEASON ${league.currentSeason} COMPLETE!", style = MaterialTheme.typography.headlineLarge, color = TrophyGold)
                                Button(
                                    onClick = { onStartNewSeason(league.id) },
                                    colors = ButtonDefaults.buttonColors(containerColor = TrophyGold, contentColor = ObsidianBg),
                                    modifier = Modifier.fillMaxWidth().height(48.dp),
                                ) {
                                    Text("START SEASON ${league.currentSeason + 1}", style = MaterialTheme.typography.labelLarge)
                                }
                            }
                        }
                    }
                }

                // Career Lifetime Stats
                item {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = StadiumSurface,
                        border = BorderStroke(1.dp, StadiumBorder),
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Text("CAREER TOTALS", style = MaterialTheme.typography.titleMedium, color = Color.White)
                                Text(
                                    "VIEW TABLE →",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = PitchEmerald,
                                    modifier = Modifier.clickable { onOpenLeagueTable(careerState.leagueId) },
                                )
                            }
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                StatTile("PLAYED", "${careerState.totalMatchesPlayed}", Color.White, Modifier.weight(1f))
                                StatTile("WINS", "${careerState.totalWins}", PitchEmerald, Modifier.weight(1f))
                                StatTile("GOALS", "${careerState.totalGoalsScored}", TrophyGold, Modifier.weight(1f))
                                StatTile("MOTM", "${careerState.totalMotmAwards}", PitchEmerald, Modifier.weight(1f))
                            }
                        }
                    }
                }

                if (recentResults.isNotEmpty()) {
                    item {
                        Text("RECENT RESULTS", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    items(recentResults, key = { it.id }) { fx ->
                        val h = clubsById[fx.homeClubId]
                        val a = clubsById[fx.awayClubId]
                        Surface(shape = RoundedCornerShape(12.dp), color = StadiumSurface, border = BorderStroke(1.dp, StadiumBorder)) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text("MD ${fx.matchday}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text("${h?.shortName ?: ""} ${fx.homeScore} - ${fx.awayScore} ${a?.shortName ?: ""}", style = MaterialTheme.typography.titleMedium, color = Color.White)
                                Text(fx.motmPlayerName?.substringAfterLast(" ") ?: "-", style = MaterialTheme.typography.bodySmall, color = TrophyGold)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StatTile(label: String, value: String, valueColor: Color, modifier: Modifier = Modifier) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = ObsidianBg,
        modifier = modifier,
    ) {
        Column(
            modifier = Modifier.padding(vertical = 8.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(value, style = MaterialTheme.typography.titleLarge, color = valueColor)
        }
    }
}
