package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.ClubEntity
import com.example.data.local.PlayerEntity
import com.example.data.local.SeasonHistoryEntity
import com.example.data.model.MatchResultData
import com.example.ui.components.ClubBadge
import com.example.ui.components.PlayerPortraitAvatar
import com.example.ui.theme.BroadcastCyan
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.PitchEmerald
import com.example.ui.theme.StadiumBorder
import com.example.ui.theme.StadiumSurface
import com.example.ui.theme.StadiumSurfaceElevated
import com.example.ui.theme.TrophyGold
import kotlin.math.sin

@Composable
fun MatchResultScreen(
    result: MatchResultData,
    homeClub: ClubEntity?,
    awayClub: ClubEntity?,
    motmPlayer: PlayerEntity?,
    onRematch: () -> Unit,
    onContinue: () -> Unit,
    contentPadding: PaddingValues,
) {
    BackHandler { onContinue() }

    val outcomeLabel = when {
        result.homeScore > result.awayScore -> "VICTORY"
        result.homeScore < result.awayScore -> "FULL-TIME"
        else -> "DRAW"
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg),
        contentPadding = PaddingValues(
            top = contentPadding.calculateTopPadding() + 16.dp,
            bottom = contentPadding.calculateBottomPadding() + 24.dp,
            start = 16.dp,
            end = 16.dp,
        ),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = StadiumSurfaceElevated,
                border = BorderStroke(1.5.dp, if (result.homeScore > result.awayScore) PitchEmerald else TrophyGold),
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Text(outcomeLabel, style = MaterialTheme.typography.labelLarge, color = TrophyGold)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceEvenly,
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                            if (homeClub != null) ClubBadge(homeClub, size = 56.dp)
                            Spacer(Modifier.height(6.dp))
                            Text(result.homeClubShort, style = MaterialTheme.typography.titleLarge, color = Color.White)
                        }
                        Text("${result.homeScore}  -  ${result.awayScore}", style = MaterialTheme.typography.displayLarge, color = PitchEmerald)
                        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                            if (awayClub != null) ClubBadge(awayClub, size = 56.dp)
                            Spacer(Modifier.height(6.dp))
                            Text(result.awayClubShort, style = MaterialTheme.typography.titleLarge, color = Color.White)
                        }
                    }

                    if (result.goals.isNotEmpty()) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            result.goals.forEach { g ->
                                Text(
                                    "${g.minute}'  ${g.scorerName} (${if (g.isHomeTeam) result.homeClubShort else result.awayClubShort})",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                }
            }
        }

        // Player of the Match Card
        item {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = StadiumSurface,
                border = BorderStroke(1.5.dp, TrophyGold.copy(alpha = 0.65f)),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    if (motmPlayer != null) {
                        PlayerPortraitAvatar(
                            player = motmPlayer,
                            club = if (motmPlayer.clubId == homeClub?.id) homeClub else awayClub,
                            size = 56.dp,
                        )
                    } else {
                        Icon(Icons.Rounded.Star, contentDescription = null, tint = TrophyGold, modifier = Modifier.size(44.dp))
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text("PLAYER OF THE MATCH", style = MaterialTheme.typography.labelSmall, color = TrophyGold)
                        Text(result.motmPlayerName, style = MaterialTheme.typography.headlineMedium, color = Color.White)
                        Text(result.motmClubName, style = MaterialTheme.typography.bodySmall, color = PitchEmerald)
                    }
                    Surface(shape = RoundedCornerShape(12.dp), color = TrophyGold) {
                        Text(
                            String.format("%.1f", result.motmRating),
                            style = MaterialTheme.typography.headlineLarge,
                            color = ObsidianBg,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        )
                    }
                }
            }
        }

        // Match Statistics Bars
        item {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = StadiumSurface,
                border = BorderStroke(1.dp, StadiumBorder),
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("MATCH STATS", style = MaterialTheme.typography.titleLarge, color = Color.White)
                    MatchStatBar("Possession", result.homePossession, 100 - result.homePossession, "%")
                    MatchStatBar("Shots", result.homeShots, result.awayShots)
                    MatchStatBar("On Target", result.homeShotsOnTarget, result.awayShotsOnTarget)
                    MatchStatBar("Passes", result.homePasses, result.awayPasses)
                    MatchStatBar("Tackles", result.homeTackles, result.awayTackles)
                    MatchStatBar("Yellow Cards", result.homeYellows, result.awayYellows)
                }
            }
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedButton(
                    onClick = onRematch,
                    modifier = Modifier.weight(1f).height(52.dp),
                ) {
                    Icon(Icons.Rounded.Refresh, contentDescription = null)
                    Spacer(Modifier.width(6.dp))
                    Text("REMATCH", style = MaterialTheme.typography.labelLarge)
                }
                Button(
                    onClick = onContinue,
                    colors = ButtonDefaults.buttonColors(containerColor = PitchEmerald, contentColor = ObsidianBg),
                    modifier = Modifier.weight(1.3f).height(52.dp),
                ) {
                    Text("CONTINUE", style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
}

@Composable
private fun MatchStatBar(label: String, home: Int, away: Int, suffix: String = "") {
    val total = (home + away).coerceAtLeast(1).toFloat()
    val ratio = (home / total).coerceIn(0f, 1f)
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("$home$suffix", style = MaterialTheme.typography.titleSmall, color = PitchEmerald)
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text("$away$suffix", style = MaterialTheme.typography.titleSmall, color = BroadcastCyan)
        }
        LinearProgressIndicator(
            progress = { ratio },
            modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(4.dp)),
            color = PitchEmerald,
            trackColor = BroadcastCyan.copy(alpha = 0.55f),
        )
    }
}

@Composable
fun TrophyPresentationOverlay(
    history: SeasonHistoryEntity,
    onStartNextSeason: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    val inf = rememberInfiniteTransition(label = "confetti")
    val phase by inf.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(4200, easing = LinearEasing), RepeatMode.Restart),
        label = "confetti_fall",
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xE8060B09)),
        contentAlignment = Alignment.Center,
    ) {
        // Animated championship confetti particles
        Canvas(modifier = Modifier.fillMaxSize()) {
            val colors = listOf(TrophyGold, PitchEmerald, Color.White, BroadcastCyan)
            for (i in 0 until 40) {
                val seedX = ((i * 73) % 100) / 100f
                val drift = sin((phase * 6.28f) + i) * 28f
                val y = ((phase + (i * 0.07f)) % 1f) * size.height
                drawCircle(
                    color = colors[i % colors.size].copy(alpha = 0.72f),
                    radius = 5f + (i % 4) * 2f,
                    center = Offset(seedX * size.width + drift, y),
                )
            }
        }

        Surface(
            shape = RoundedCornerShape(28.dp),
            color = StadiumSurface,
            border = BorderStroke(2.dp, TrophyGold),
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Icon(Icons.Rounded.EmojiEvents, contentDescription = null, tint = TrophyGold)
                    Text("${history.leagueName} • SEASON ${history.season}", style = MaterialTheme.typography.labelLarge, color = TrophyGold)
                }
                Image(
                    painter = painterResource(id = R.drawable.img_super_league_trophy),
                    contentDescription = stringResource(id = R.string.cd_trophy),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.size(168.dp).clip(RoundedCornerShape(22.dp)),
                )
                Text("CHAMPIONS!", style = MaterialTheme.typography.displayMedium, color = TrophyGold)
                Text(
                    history.championClubName,
                    style = MaterialTheme.typography.displaySmall,
                    color = Color.White,
                    textAlign = TextAlign.Center,
                )
                Text(
                    "${history.championPoints} Points  •  Runner-up: ${history.runnerUpClubName}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = PitchEmerald,
                    textAlign = TextAlign.Center,
                )
                Surface(shape = RoundedCornerShape(14.dp), color = ObsidianBg, modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("GOLDEN BOOT WINNER", style = MaterialTheme.typography.labelSmall, color = TrophyGold)
                        Text("${history.topScorerName} (${history.topScorerClubName}) — ${history.topScorerGoals} Goals", style = MaterialTheme.typography.titleSmall, color = Color.White)
                        if (history.relegatedSummary.isNotBlank()) {
                            Spacer(Modifier.height(4.dp))
                            Text("Relegated: ${history.relegatedSummary}  •  Promoted: ${history.promotedSummary}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)
                        }
                    }
                }
                Button(
                    onClick = { onStartNextSeason(history.leagueId) },
                    colors = ButtonDefaults.buttonColors(containerColor = TrophyGold, contentColor = ObsidianBg),
                    modifier = Modifier.fillMaxWidth().height(50.dp),
                ) {
                    Text("START SEASON ${history.season + 1}", style = MaterialTheme.typography.labelLarge)
                }
                OutlinedButton(
                    onClick = onDismiss,
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                ) {
                    Text("CLOSE", color = Color.White)
                }
            }
        }
    }
}
