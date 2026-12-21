package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Leaderboard
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.SportsSoccer
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.WorkHistory
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.CareerStateEntity
import com.example.data.local.ClubEntity
import com.example.data.local.LeagueEntity
import com.example.ui.AppScreen
import com.example.ui.components.ClubBadge
import com.example.ui.theme.BroadcastCyan
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.PitchEmerald
import com.example.ui.theme.StadiumBorder
import com.example.ui.theme.StadiumSurface
import com.example.ui.theme.StadiumSurfaceElevated
import com.example.ui.theme.TrophyGold

@Composable
fun MainMenuScreen(
    leagues: List<LeagueEntity>,
    careerState: CareerStateEntity?,
    careerClub: ClubEntity?,
    onNavigate: (AppScreen) -> Unit,
    onOpenChainaSuperLeague: () -> Unit,
    contentPadding: PaddingValues,
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg),
        contentPadding = PaddingValues(
            top = contentPadding.calculateTopPadding() + 8.dp,
            bottom = contentPadding.calculateBottomPadding() + 24.dp,
            start = 16.dp,
            end = 16.dp,
        ),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        // --- HERO STADIUM BANNER ---
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(216.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(StadiumSurface),
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_stadium_hero),
                    contentDescription = stringResource(id = R.string.cd_stadium_hero),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color(0x660A120F),
                                    Color(0x990A120F),
                                    Color(0xF50A120F),
                                )
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(18.dp),
                    verticalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Image(
                                painter = painterResource(id = R.drawable.img_app_icon),
                                contentDescription = stringResource(id = R.string.cd_app_logo),
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(RoundedCornerShape(10.dp)),
                            )
                            Spacer(Modifier.width(10.dp))
                            Surface(
                                shape = RoundedCornerShape(99.dp),
                                color = PitchEmerald.copy(alpha = 0.18f),
                                border = BorderStroke(1.dp, PitchEmerald.copy(alpha = 0.65f)),
                            ) {
                                Text(
                                    "SEASON ${leagues.firstOrNull { it.isCustomOwned }?.currentSeason ?: 1}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = PitchEmerald,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                )
                            }
                        }
                        if (careerClub != null && careerState != null) {
                            Surface(
                                shape = RoundedCornerShape(99.dp),
                                color = Color(0xCC121D18),
                                border = BorderStroke(1.dp, TrophyGold.copy(alpha = 0.6f)),
                                modifier = Modifier.clickable { onNavigate(AppScreen.CAREER) },
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                                ) {
                                    ClubBadge(club = careerClub, size = 20.dp)
                                    Text(
                                        careerClub.shortName,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = TrophyGold,
                                    )
                                }
                            }
                        }
                    }

                    Column {
                        Text(
                            "CHAINA FOOTBALL",
                            style = MaterialTheme.typography.displayLarge,
                            color = Color.White,
                        )
                        Text(
                            "6 Full Leagues • 120 Clubs • Realistic Human Pitch Engine",
                            style = MaterialTheme.typography.bodyMedium,
                            color = PitchEmerald,
                        )
                    }
                }
            }
        }

        // --- PRIMARY FEATURE: QUICK MATCH ---
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(126.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .clickable { onNavigate(AppScreen.QUICK_MATCH_SETUP) }
                    .testTag("menu_quick_match"),
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_quick_match_bg),
                    contentDescription = stringResource(id = R.string.cd_quick_match_bg),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(Color(0xEB0A120F), Color(0x990A120F), Color(0x330A120F))
                            )
                        )
                )
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 20.dp, vertical = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            "PLAY NOW",
                            style = MaterialTheme.typography.labelSmall,
                            color = PitchEmerald,
                        )
                        Text(
                            "QUICK MATCH",
                            style = MaterialTheme.typography.displaySmall,
                            color = Color.White,
                        )
                        Text(
                            "Pick any 2 clubs • Home & Away kits",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Surface(
                        shape = CircleShape,
                        color = PitchEmerald,
                        modifier = Modifier.size(54.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                Icons.Rounded.PlayArrow,
                                contentDescription = stringResource(id = R.string.cd_play),
                                tint = ObsidianBg,
                                modifier = Modifier.size(34.dp),
                            )
                        }
                    }
                }
            }
        }

        // --- CHAINA SUPER LEAGUE SIGNATURE BANNER ---
        item {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = StadiumSurfaceElevated,
                border = BorderStroke(1.dp, TrophyGold.copy(alpha = 0.55f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onOpenChainaSuperLeague() }
                    .testTag("menu_chaina_super_league"),
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_super_league_trophy),
                        contentDescription = stringResource(id = R.string.cd_trophy),
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(64.dp)
                            .clip(RoundedCornerShape(14.dp)),
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Icon(Icons.Rounded.Star, contentDescription = null, tint = TrophyGold, modifier = Modifier.size(14.dp))
                            Text(
                                "ORIGINAL FLAGSHIP LEAGUE",
                                style = MaterialTheme.typography.labelSmall,
                                color = TrophyGold,
                            )
                        }
                        Text(
                            "CHAINA SUPER LEAGUE",
                            style = MaterialTheme.typography.headlineMedium,
                            color = Color.White,
                        )
                        Text(
                            "20 original clubs • Custom badges & stadiums",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }

        // --- MAIN MENU 2x2 + SETTINGS GRID ---
        item {
            Text(
                "GAME MODES",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 4.dp, start = 4.dp),
            )
        }
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                MenuTileCard(
                    title = "LEAGUE",
                    subtitle = "6 leagues • 38 matchdays",
                    icon = Icons.Rounded.Leaderboard,
                    accent = PitchEmerald,
                    onClick = { onNavigate(AppScreen.LEAGUE) },
                    testTag = "menu_league",
                    modifier = Modifier.weight(1f),
                )
                MenuTileCard(
                    title = "CAREER MODE",
                    subtitle = if (careerClub != null) careerClub.shortName else "Lead your club",
                    icon = Icons.Rounded.WorkHistory,
                    accent = TrophyGold,
                    onClick = { onNavigate(AppScreen.CAREER) },
                    testTag = "menu_career",
                    modifier = Modifier.weight(1f),
                )
            }
        }
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                MenuTileCard(
                    title = "TEAMS",
                    subtitle = "120 clubs & squads",
                    icon = Icons.Rounded.Groups,
                    accent = BroadcastCyan,
                    onClick = { onNavigate(AppScreen.TEAMS) },
                    testTag = "menu_teams",
                    modifier = Modifier.weight(1f),
                )
                MenuTileCard(
                    title = "TOURNAMENTS",
                    subtitle = "16-team Champions Cup",
                    icon = Icons.Rounded.EmojiEvents,
                    accent = TrophyGold,
                    onClick = { onNavigate(AppScreen.TOURNAMENTS) },
                    testTag = "menu_tournaments",
                    modifier = Modifier.weight(1f),
                )
            }
        }
        item {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = StadiumSurface,
                border = BorderStroke(1.dp, StadiumBorder),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onNavigate(AppScreen.SETTINGS) }
                    .testTag("menu_settings"),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = StadiumBorder,
                        modifier = Modifier.size(42.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Rounded.Settings, contentDescription = null, tint = Color.White)
                        }
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text("SETTINGS", style = MaterialTheme.typography.titleLarge, color = Color.White)
                        Text(
                            "Difficulty, match length, sound, controls & data",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Icon(Icons.Rounded.SportsSoccer, contentDescription = null, tint = PitchEmerald)
                }
            }
        }
    }
}

@Composable
private fun MenuTileCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accent: Color,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = StadiumSurface,
        border = BorderStroke(1.dp, StadiumBorder),
        modifier = modifier
            .height(126.dp)
            .clickable { onClick() }
            .testTag(testTag),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(14.dp),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = accent.copy(alpha = 0.16f),
                modifier = Modifier.size(42.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(24.dp))
                }
            }
            Column {
                Text(title, style = MaterialTheme.typography.titleLarge, color = Color.White)
                Text(
                    subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                )
            }
        }
    }
}
