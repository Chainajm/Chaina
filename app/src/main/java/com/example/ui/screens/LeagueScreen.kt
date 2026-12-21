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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.FastForward
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SecondaryTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.ClubEntity
import com.example.data.local.FixtureEntity
import com.example.data.local.LeagueEntity
import com.example.data.local.PlayerEntity
import com.example.data.local.SeasonHistoryEntity
import com.example.data.local.StandingEntity
import com.example.ui.components.ClubBadge
import com.example.ui.components.PlayerPortraitAvatar
import com.example.ui.theme.CardCrimson
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.PitchEmerald
import com.example.ui.theme.PromotionGreen
import com.example.ui.theme.RelegationRed
import com.example.ui.theme.StadiumBorder
import com.example.ui.theme.StadiumSurface
import com.example.ui.theme.StadiumSurfaceElevated
import com.example.ui.theme.TrophyGold

@Composable
fun LeagueScreen(
    leagues: List<LeagueEntity>,
    selectedLeagueId: String,
    allClubs: List<ClubEntity>,
    standings: List<StandingEntity>,
    fixtures: List<FixtureEntity>,
    topScorers: List<PlayerEntity>,
    topMotm: List<PlayerEntity>,
    seasonHistory: List<SeasonHistoryEntity>,
    onSelectLeague: (String) -> Unit,
    onPlayFixture: (FixtureEntity) -> Unit,
    onSimulateMatchday: (String) -> Unit,
    onSimulateSeason: (String) -> Unit,
    onStartNewSeason: (String) -> Unit,
    onShowTrophy: (SeasonHistoryEntity) -> Unit,
    onBack: () -> Unit,
    contentPadding: PaddingValues,
) {
    BackHandler { onBack() }

    val league = leagues.firstOrNull { it.id == selectedLeagueId } ?: leagues.firstOrNull()
    val clubsById = remember(allClubs) { allClubs.associateBy { it.id } }
    var activeTab by remember { mutableIntStateOf(0) }
    var viewMatchday by remember(league?.id, league?.currentMatchday) {
        mutableIntStateOf(league?.currentMatchday ?: 1)
    }

    val allFixturesPlayed = fixtures.isNotEmpty() && fixtures.all { it.isPlayed }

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
                .padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = onBack, modifier = Modifier.size(48.dp)) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = stringResource(R.string.cd_back), tint = Color.White)
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    league?.name ?: "LEAGUES",
                    style = MaterialTheme.typography.headlineLarge,
                    color = if (league?.isCustomOwned == true) TrophyGold else Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (league != null) {
                    Text(
                        "Season ${league.currentSeason} • Matchday ${league.currentMatchday}/38 • ${league.trophyName}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }

        // 6-League Horizontal Selector Strip
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 14.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            leagues.forEach { lg ->
                FilterChip(
                    selected = lg.id == selectedLeagueId,
                    onClick = { onSelectLeague(lg.id) },
                    label = {
                        Text(
                            if (lg.isCustomOwned) "★ CHAINA SL" else lg.name,
                            style = MaterialTheme.typography.labelMedium,
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = if (lg.isCustomOwned) TrophyGold else PitchEmerald,
                        selectedLabelColor = ObsidianBg,
                    ),
                )
            }
        }

        // Action Bar: Sim Matchday / Sim Season / New Season
        if (league != null) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                if (allFixturesPlayed) {
                    Button(
                        onClick = { onStartNewSeason(league.id) },
                        colors = ButtonDefaults.buttonColors(containerColor = TrophyGold, contentColor = ObsidianBg),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("start_new_season_button"),
                    ) {
                        Icon(Icons.Rounded.EmojiEvents, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text("START SEASON ${league.currentSeason + 1} (PROMO/REL)", style = MaterialTheme.typography.labelLarge)
                    }
                } else {
                    Button(
                        onClick = { onSimulateMatchday(league.id) },
                        colors = ButtonDefaults.buttonColors(containerColor = PitchEmerald, contentColor = ObsidianBg),
                        modifier = Modifier
                            .weight(1f)
                            .height(44.dp)
                            .testTag("sim_matchday_button"),
                    ) {
                        Icon(Icons.Rounded.FastForward, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("SIM MD ${league.currentMatchday}", style = MaterialTheme.typography.labelLarge)
                    }
                    OutlinedButton(
                        onClick = { onSimulateSeason(league.id) },
                        modifier = Modifier
                            .weight(1f)
                            .height(44.dp)
                            .testTag("sim_season_button"),
                    ) {
                        Text("SIM SEASON", style = MaterialTheme.typography.labelLarge, color = TrophyGold)
                    }
                }
            }
        }

        // Tabs: Table | Fixtures | Scorers | History
        val tabs = listOf("TABLE", "FIXTURES", "AWARDS", "HISTORY")
        SecondaryTabRow(
            selectedTabIndex = activeTab,
            containerColor = StadiumSurface,
            contentColor = PitchEmerald,
        ) {
            tabs.forEachIndexed { idx, label ->
                Tab(
                    selected = activeTab == idx,
                    onClick = { activeTab = idx },
                    text = { Text(label, style = MaterialTheme.typography.labelMedium) },
                )
            }
        }

        when (activeTab) {
            0 -> StandingsTab(
                standings = standings,
                clubsById = clubsById,
                relegatedCount = league?.relegatedCount ?: 3,
                bottomPad = contentPadding.calculateBottomPadding(),
            )
            1 -> FixturesTab(
                fixtures = fixtures,
                clubsById = clubsById,
                viewMatchday = viewMatchday,
                onChangeMatchday = { viewMatchday = it.coerceIn(1, 38) },
                onPlayFixture = onPlayFixture,
                bottomPad = contentPadding.calculateBottomPadding(),
            )
            2 -> AwardsTab(
                topScorers = topScorers,
                topMotm = topMotm,
                clubsById = clubsById,
                bottomPad = contentPadding.calculateBottomPadding(),
            )
            3 -> HistoryTab(
                history = seasonHistory.filter { it.leagueId == selectedLeagueId },
                onShowTrophy = onShowTrophy,
                bottomPad = contentPadding.calculateBottomPadding(),
            )
        }
    }
}

@Composable
private fun StandingsTab(
    standings: List<StandingEntity>,
    clubsById: Map<Long, ClubEntity>,
    relegatedCount: Int,
    bottomPad: androidx.compose.ui.unit.Dp,
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(top = 8.dp, bottom = bottomPad + 20.dp, start = 12.dp, end = 12.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("#", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.width(24.dp))
                Text("CLUB", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.weight(1f))
                Text("P", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.width(24.dp), textAlign = TextAlign.Center)
                Text("W", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.width(22.dp), textAlign = TextAlign.Center)
                Text("D", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.width(22.dp), textAlign = TextAlign.Center)
                Text("L", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.width(22.dp), textAlign = TextAlign.Center)
                Text("GD", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.width(30.dp), textAlign = TextAlign.Center)
                Text("PTS", style = MaterialTheme.typography.labelSmall, color = TrophyGold, modifier = Modifier.width(32.dp), textAlign = TextAlign.End)
            }
        }
        itemsIndexed(standings, key = { _, s -> s.id }) { idx, row ->
            val pos = idx + 1
            val club = clubsById[row.clubId]
            val zoneColor = when {
                pos == 1 -> TrophyGold
                pos <= 4 -> PromotionGreen
                pos > standings.size - relegatedCount -> RelegationRed
                else -> Color.Transparent
            }
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = if (pos == 1) StadiumSurfaceElevated else StadiumSurface,
                border = BorderStroke(1.dp, if (pos == 1) TrophyGold.copy(alpha = 0.45f) else StadiumBorder),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier
                            .width(3.dp)
                            .height(24.dp)
                            .clip(CircleShape)
                            .background(zoneColor),
                    )
                    Spacer(Modifier.width(5.dp))
                    Text(
                        "$pos",
                        style = MaterialTheme.typography.labelMedium,
                        color = if (pos == 1) TrophyGold else Color.White,
                        modifier = Modifier.width(18.dp),
                    )
                    if (club != null) {
                        ClubBadge(club = club, size = 24.dp)
                        Spacer(Modifier.width(8.dp))
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            club?.name ?: "Club",
                            style = MaterialTheme.typography.titleSmall,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        if (row.form.isNotEmpty()) {
                            Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                                row.form.forEach { ch ->
                                    Box(
                                        modifier = Modifier
                                            .size(6.dp)
                                            .clip(CircleShape)
                                            .background(
                                                when (ch) {
                                                    'W' -> PromotionGreen
                                                    'D' -> TrophyGold
                                                    else -> CardCrimson
                                                }
                                            ),
                                    )
                                }
                            }
                        }
                    }
                    Text("${row.played}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.width(24.dp), textAlign = TextAlign.Center)
                    Text("${row.won}", style = MaterialTheme.typography.bodySmall, color = Color.White, modifier = Modifier.width(22.dp), textAlign = TextAlign.Center)
                    Text("${row.drawn}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.width(22.dp), textAlign = TextAlign.Center)
                    Text("${row.lost}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.width(22.dp), textAlign = TextAlign.Center)
                    Text(
                        if (row.goalDifference > 0) "+${row.goalDifference}" else "${row.goalDifference}",
                        style = MaterialTheme.typography.bodySmall,
                        color = if (row.goalDifference > 0) PitchEmerald else if (row.goalDifference < 0) RelegationRed else Color.White,
                        modifier = Modifier.width(30.dp),
                        textAlign = TextAlign.Center,
                    )
                    Text(
                        "${row.points}",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = TrophyGold,
                        modifier = Modifier.width(32.dp),
                        textAlign = TextAlign.End,
                    )
                }
            }
        }
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp, start = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                LegendDot(TrophyGold, "Champion")
                LegendDot(PromotionGreen, "Top 4 Champions Cup")
                LegendDot(RelegationRed, "Relegation Zone")
            }
        }
    }
}

@Composable
private fun LegendDot(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(color))
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun FixturesTab(
    fixtures: List<FixtureEntity>,
    clubsById: Map<Long, ClubEntity>,
    viewMatchday: Int,
    onChangeMatchday: (Int) -> Unit,
    onPlayFixture: (FixtureEntity) -> Unit,
    bottomPad: androidx.compose.ui.unit.Dp,
) {
    val mdFixtures = remember(fixtures, viewMatchday) {
        fixtures.filter { it.matchday == viewMatchday }
    }
    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            IconButton(onClick = { onChangeMatchday(viewMatchday - 1) }, modifier = Modifier.size(48.dp)) {
                Icon(Icons.Rounded.ChevronLeft, contentDescription = "Previous matchday", tint = Color.White)
            }
            Text(
                "MATCHDAY $viewMatchday / 38",
                style = MaterialTheme.typography.titleLarge,
                color = TrophyGold,
            )
            IconButton(onClick = { onChangeMatchday(viewMatchday + 1) }, modifier = Modifier.size(48.dp)) {
                Icon(Icons.Rounded.ChevronRight, contentDescription = "Next matchday", tint = Color.White)
            }
        }

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(start = 12.dp, end = 12.dp, bottom = bottomPad + 20.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items(mdFixtures, key = { it.id }) { fx ->
                val home = clubsById[fx.homeClubId]
                val away = clubsById[fx.awayClubId]
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = StadiumSurface,
                    border = BorderStroke(1.dp, StadiumBorder),
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Row(
                                modifier = Modifier.weight(1f),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                if (home != null) ClubBadge(club = home, size = 28.dp)
                                Text(
                                    home?.shortName ?: "HOME",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = Color.White,
                                )
                            }

                            if (fx.isPlayed) {
                                Surface(shape = RoundedCornerShape(8.dp), color = StadiumSurfaceElevated) {
                                    Text(
                                        "${fx.homeScore} - ${fx.awayScore}",
                                        style = MaterialTheme.typography.titleLarge,
                                        color = PitchEmerald,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                                    )
                                }
                            } else {
                                Button(
                                    onClick = { onPlayFixture(fx) },
                                    colors = ButtonDefaults.buttonColors(containerColor = PitchEmerald, contentColor = ObsidianBg),
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                                    modifier = Modifier.height(36.dp),
                                ) {
                                    Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Text("PLAY", style = MaterialTheme.typography.labelSmall)
                                }
                            }

                            Row(
                                modifier = Modifier.weight(1f),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.End,
                            ) {
                                Text(
                                    away?.shortName ?: "AWAY",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = Color.White,
                                )
                                Spacer(Modifier.width(6.dp))
                                if (away != null) ClubBadge(club = away, size = 28.dp)
                            }
                        }
                        if (!fx.scorerSummary.isNullOrBlank()) {
                            Spacer(Modifier.height(4.dp))
                            Text(
                                fx.scorerSummary,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AwardsTab(
    topScorers: List<PlayerEntity>,
    topMotm: List<PlayerEntity>,
    clubsById: Map<Long, ClubEntity>,
    bottomPad: androidx.compose.ui.unit.Dp,
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(top = 10.dp, start = 14.dp, end = 14.dp, bottom = bottomPad + 20.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        item {
            Text("GOLDEN BOOT • TOP SCORERS", style = MaterialTheme.typography.titleLarge, color = TrophyGold)
        }
        if (topScorers.isEmpty()) {
            item {
                Text(
                    "Play or simulate fixtures to populate season scorers & MOTM rankings.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        itemsIndexed(topScorers.take(10), key = { _, p -> p.id }) { idx, p ->
            val club = clubsById[p.clubId]
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = StadiumSurface,
                border = BorderStroke(1.dp, if (idx == 0) TrophyGold.copy(alpha = 0.6f) else StadiumBorder),
            ) {
                Row(
                    modifier = Modifier.padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Text("${idx + 1}", style = MaterialTheme.typography.titleLarge, color = if (idx == 0) TrophyGold else Color.White, modifier = Modifier.width(24.dp), textAlign = TextAlign.Center)
                    PlayerPortraitAvatar(player = p, club = club, size = 38.dp)
                    Column(modifier = Modifier.weight(1f)) {
                        Text(p.name, style = MaterialTheme.typography.titleSmall, color = Color.White)
                        Text("${club?.name ?: ""} • ${p.position} • ${p.assists} ast", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Surface(shape = RoundedCornerShape(8.dp), color = PitchEmerald.copy(alpha = 0.16f)) {
                        Text(
                            "${p.goals} G",
                            style = MaterialTheme.typography.titleLarge,
                            color = PitchEmerald,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        )
                    }
                }
            }
        }

        item {
            Spacer(Modifier.height(10.dp))
            Text("PLAYER OF THE MATCH LEADERS", style = MaterialTheme.typography.titleLarge, color = PitchEmerald)
        }
        itemsIndexed(topMotm.take(8), key = { _, p -> "motm_${p.id}" }) { idx, p ->
            val club = clubsById[p.clubId]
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
                    Icon(Icons.Rounded.Star, contentDescription = null, tint = if (idx == 0) TrophyGold else PitchEmerald)
                    PlayerPortraitAvatar(player = p, club = club, size = 36.dp)
                    Column(modifier = Modifier.weight(1f)) {
                        Text(p.name, style = MaterialTheme.typography.titleSmall, color = Color.White)
                        Text(club?.name ?: "", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Text("${p.motmAwards} MOTM", style = MaterialTheme.typography.titleMedium, color = TrophyGold)
                }
            }
        }
    }
}

@Composable
private fun HistoryTab(
    history: List<SeasonHistoryEntity>,
    onShowTrophy: (SeasonHistoryEntity) -> Unit,
    bottomPad: androidx.compose.ui.unit.Dp,
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(top = 10.dp, start = 14.dp, end = 14.dp, bottom = bottomPad + 20.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        if (history.isEmpty()) {
            item {
                Text(
                    "Complete a full season (or press Sim Season) to crown a champion and unlock the Trophy Presentation!",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        items(history, key = { it.id }) { h ->
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = StadiumSurface,
                border = BorderStroke(1.dp, TrophyGold.copy(alpha = 0.5f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onShowTrophy(h) },
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                        Text("SEASON ${h.season} CHAMPION", style = MaterialTheme.typography.labelSmall, color = TrophyGold)
                        Icon(Icons.Rounded.EmojiEvents, contentDescription = null, tint = TrophyGold)
                    }
                    Text("${h.championClubName} (${h.championPoints} pts)", style = MaterialTheme.typography.headlineMedium, color = Color.White)
                    Text("Runner-up: ${h.runnerUpClubName}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("Golden Boot: ${h.topScorerName} (${h.topScorerClubName}) — ${h.topScorerGoals} goals", style = MaterialTheme.typography.bodySmall, color = PitchEmerald)
                    if (h.relegatedSummary.isNotBlank()) {
                        Text("Relegated: ${h.relegatedSummary}  •  Promoted: ${h.promotedSummary}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
    }
}
