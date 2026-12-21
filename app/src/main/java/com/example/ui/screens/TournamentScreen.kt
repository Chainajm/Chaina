package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.FastForward
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.ClubEntity
import com.example.data.local.TournamentMatchEntity
import com.example.ui.components.ClubBadge
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.PitchEmerald
import com.example.ui.theme.StadiumBorder
import com.example.ui.theme.StadiumSurface
import com.example.ui.theme.StadiumSurfaceElevated
import com.example.ui.theme.TrophyGold

@Composable
fun TournamentScreen(
    matches: List<TournamentMatchEntity>,
    allClubs: List<ClubEntity>,
    onPlayMatch: (TournamentMatchEntity) -> Unit,
    onSimulateMatch: (Long) -> Unit,
    onNewTournament: () -> Unit,
    onBack: () -> Unit,
    contentPadding: PaddingValues,
) {
    BackHandler { onBack() }

    val clubsById = remember(allClubs) { allClubs.associateBy { it.id } }
    val finalMatch = matches.firstOrNull { it.roundNumber == 4 }
    val champion = finalMatch?.winnerClubId?.let { clubsById[it] }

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
            Text("CHAMPIONS CUP", style = MaterialTheme.typography.headlineLarge, color = TrophyGold, modifier = Modifier.weight(1f))
            OutlinedButton(onClick = onNewTournament, modifier = Modifier.testTag("new_tournament_button")) {
                Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text("NEW CUP", style = MaterialTheme.typography.labelSmall)
            }
        }

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 6.dp, bottom = contentPadding.calculateBottomPadding() + 24.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            if (champion != null) {
                item {
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = StadiumSurfaceElevated,
                        border = BorderStroke(2.dp, TrophyGold),
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp),
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.img_super_league_trophy),
                                contentDescription = stringResource(id = R.string.cd_trophy),
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.size(72.dp).clip(RoundedCornerShape(14.dp)),
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Icon(Icons.Rounded.EmojiEvents, contentDescription = null, tint = TrophyGold, modifier = Modifier.size(16.dp))
                                    Text("TOURNAMENT CHAMPION", style = MaterialTheme.typography.labelSmall, color = TrophyGold)
                                }
                                Text(champion.name, style = MaterialTheme.typography.headlineLarge, color = Color.White)
                                Text("Winner of the 16-team Chaina Champions Cup!", style = MaterialTheme.typography.bodySmall, color = PitchEmerald)
                            }
                        }
                    }
                }
            }

            listOf(
                4 to "FINAL",
                3 to "SEMI-FINALS",
                2 to "QUARTER-FINALS",
                1 to "ROUND OF 16",
            ).forEach { (round, title) ->
                val roundMatches = matches.filter { it.roundNumber == round }
                if (roundMatches.isNotEmpty()) {
                    item {
                        Text(
                            title,
                            style = MaterialTheme.typography.titleLarge,
                            color = if (round == 4) TrophyGold else PitchEmerald,
                            modifier = Modifier.padding(top = 6.dp),
                        )
                    }
                    items(roundMatches, key = { it.id }) { m ->
                        val home = m.homeClubId?.let { clubsById[it] }
                        val away = m.awayClubId?.let { clubsById[it] }
                        val ready = home != null && away != null
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = if (round == 4) StadiumSurfaceElevated else StadiumSurface,
                            border = BorderStroke(1.dp, if (round == 4) TrophyGold.copy(alpha = 0.6f) else StadiumBorder),
                        ) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                        if (home != null) {
                                            ClubBadge(home, size = 30.dp)
                                            Spacer(Modifier.width(8.dp))
                                            Text(home.name, style = MaterialTheme.typography.titleSmall, color = if (m.winnerClubId == home.id) TrophyGold else Color.White, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        } else {
                                            Text("TBD", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        }
                                    }
                                    if (m.isPlayed) {
                                        Surface(shape = RoundedCornerShape(8.dp), color = ObsidianBg) {
                                            Text(
                                                "${m.homeScore} - ${m.awayScore}",
                                                style = MaterialTheme.typography.titleLarge,
                                                color = PitchEmerald,
                                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                                            )
                                        }
                                    } else {
                                        Text("VS", style = MaterialTheme.typography.titleMedium, color = TrophyGold)
                                    }
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.End, modifier = Modifier.weight(1f)) {
                                        if (away != null) {
                                            Text(away.name, style = MaterialTheme.typography.titleSmall, color = if (m.winnerClubId == away.id) TrophyGold else Color.White, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                            Spacer(Modifier.width(8.dp))
                                            ClubBadge(away, size = 30.dp)
                                        } else {
                                            Text("TBD", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        }
                                    }
                                }
                                if (ready && !m.isPlayed) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Button(
                                            onClick = { onPlayMatch(m) },
                                            colors = ButtonDefaults.buttonColors(containerColor = PitchEmerald, contentColor = ObsidianBg),
                                            modifier = Modifier.weight(1f).height(40.dp),
                                        ) {
                                            Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Text("PLAY", style = MaterialTheme.typography.labelLarge)
                                        }
                                        OutlinedButton(
                                            onClick = { onSimulateMatch(m.id) },
                                            modifier = Modifier.weight(1f).height(40.dp),
                                        ) {
                                            Icon(Icons.Rounded.FastForward, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(Modifier.width(4.dp))
                                            Text("SIM", style = MaterialTheme.typography.labelLarge)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
