package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.seed.LeagueSeedData
import com.example.ui.AppScreen
import com.example.ui.MainViewModel
import com.example.ui.screens.CareerScreen
import com.example.ui.screens.LeagueScreen
import com.example.ui.screens.LiveMatchScreen
import com.example.ui.screens.MainMenuScreen
import com.example.ui.screens.MatchResultScreen
import com.example.ui.screens.QuickMatchSetupScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.TeamsScreen
import com.example.ui.screens.TournamentScreen
import com.example.ui.screens.TrophyPresentationOverlay
import com.example.ui.theme.ChainaFootballTheme
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.PitchEmerald

class MainActivity : ComponentActivity() {
    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ChainaFootballTheme {
                ChainaFootballApp(viewModel = viewModel)
            }
        }
    }
}

@Composable
private fun ChainaFootballApp(viewModel: MainViewModel) {
    val isReady by viewModel.isReady.collectAsStateWithLifecycle()
    val currentScreen by viewModel.currentScreen.collectAsStateWithLifecycle()
    val leagues by viewModel.leagues.collectAsStateWithLifecycle()
    val allClubs by viewModel.allClubs.collectAsStateWithLifecycle()
    val selectedLeagueId by viewModel.selectedLeagueId.collectAsStateWithLifecycle()
    val standings by viewModel.selectedLeagueStandings.collectAsStateWithLifecycle()
    val fixtures by viewModel.selectedLeagueFixtures.collectAsStateWithLifecycle()
    val topScorers by viewModel.selectedLeagueTopScorers.collectAsStateWithLifecycle()
    val topMotm by viewModel.selectedLeagueTopMotm.collectAsStateWithLifecycle()
    val seasonHistory by viewModel.seasonHistory.collectAsStateWithLifecycle()
    val careerState by viewModel.careerState.collectAsStateWithLifecycle()
    val tournamentMatches by viewModel.tournamentMatches.collectAsStateWithLifecycle()
    val selectedClubDetail by viewModel.selectedClubForDetail.collectAsStateWithLifecycle()
    val detailSquad by viewModel.detailClubSquad.collectAsStateWithLifecycle()
    val activeMatchConfig by viewModel.activeMatchConfig.collectAsStateWithLifecycle()
    val lastResult by viewModel.lastMatchResult.collectAsStateWithLifecycle()
    val lastMotmPlayer by viewModel.lastResultMotmPlayer.collectAsStateWithLifecycle()
    val lastHomeClub by viewModel.lastResultHomeClub.collectAsStateWithLifecycle()
    val lastAwayClub by viewModel.lastResultAwayClub.collectAsStateWithLifecycle()
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val trophyOverlay by viewModel.trophyOverlay.collectAsStateWithLifecycle()
    val statusMessage by viewModel.statusMessage.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(statusMessage) {
        statusMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.dismissStatus()
        }
    }

    val careerClub = remember(careerState, allClubs) {
        careerState?.let { cs -> allClubs.firstOrNull { it.id == cs.clubId } }
    }

    if (!isReady) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(ObsidianBg),
            contentAlignment = Alignment.Center,
        ) {
            CircularProgressIndicator(color = PitchEmerald)
        }
        return
    }

    Box(modifier = Modifier.fillMaxSize()) {
        if (currentScreen == AppScreen.LIVE_MATCH && activeMatchConfig != null) {
            LiveMatchScreen(
                config = activeMatchConfig!!,
                settings = settings,
                onMatchFinished = { result -> viewModel.onMatchFinished(result) },
                onQuit = { viewModel.exitMatchToHub() },
            )
        } else {
            Scaffold(
                containerColor = ObsidianBg,
                snackbarHost = { SnackbarHost(snackbarHostState) },
            ) { innerPadding ->
                AnimatedContent(
                    targetState = currentScreen,
                    transitionSpec = { fadeIn() togetherWith fadeOut() },
                    label = "screen_switch",
                ) { screen ->
                    when (screen) {
                        AppScreen.MAIN_MENU -> MainMenuScreen(
                            leagues = leagues,
                            careerState = careerState,
                            careerClub = careerClub,
                            onNavigate = { viewModel.navigate(it) },
                            onOpenChainaSuperLeague = {
                                viewModel.selectLeague(LeagueSeedData.LEAGUE_CSL)
                                viewModel.navigate(AppScreen.LEAGUE)
                            },
                            contentPadding = innerPadding,
                        )
                        AppScreen.QUICK_MATCH_SETUP -> QuickMatchSetupScreen(
                            leagues = leagues,
                            allClubs = allClubs,
                            settings = settings,
                            onUpdateDifficulty = { viewModel.updateDifficulty(it) },
                            onKickOff = { h, a, awayKit -> viewModel.launchQuickMatch(h, a, awayKit) },
                            onBack = { viewModel.navigate(AppScreen.MAIN_MENU) },
                            contentPadding = innerPadding,
                        )
                        AppScreen.LEAGUE -> LeagueScreen(
                            leagues = leagues,
                            selectedLeagueId = selectedLeagueId,
                            allClubs = allClubs,
                            standings = standings,
                            fixtures = fixtures,
                            topScorers = topScorers,
                            topMotm = topMotm,
                            seasonHistory = seasonHistory,
                            onSelectLeague = { viewModel.selectLeague(it) },
                            onPlayFixture = { fx -> viewModel.launchFixtureMatch(fx) },
                            onSimulateMatchday = { lid -> viewModel.simulateMatchday(lid) },
                            onSimulateSeason = { lid -> viewModel.simulateEntireSeason(lid) },
                            onStartNewSeason = { lid -> viewModel.startNewSeason(lid) },
                            onShowTrophy = { viewModel.showTrophyOverlay(it) },
                            onBack = { viewModel.navigate(AppScreen.MAIN_MENU) },
                            contentPadding = innerPadding,
                        )
                        AppScreen.CAREER -> CareerScreen(
                            careerState = careerState,
                            leagues = leagues,
                            allClubs = allClubs,
                            standings = standings,
                            fixtures = fixtures,
                            onStartCareer = { club, name -> viewModel.startCareer(club, name) },
                            onPlayFixture = { fx, mode -> viewModel.launchFixtureMatch(fx, mode) },
                            onSimulateMatchday = { lid, skip -> viewModel.simulateMatchday(lid, skip) },
                            onStartNewSeason = { lid -> viewModel.startNewSeason(lid) },
                            onOpenLeagueTable = { lid ->
                                viewModel.selectLeague(lid)
                                viewModel.navigate(AppScreen.LEAGUE)
                            },
                            onSelectLeague = { lid -> viewModel.selectLeague(lid) },
                            onBack = { viewModel.navigate(AppScreen.MAIN_MENU) },
                            contentPadding = innerPadding,
                        )
                        AppScreen.TEAMS -> TeamsScreen(
                            leagues = leagues,
                            allClubs = allClubs,
                            selectedClub = selectedClubDetail,
                            squad = detailSquad,
                            onSelectClub = { viewModel.openClubDetail(it) },
                            onBack = { viewModel.navigate(AppScreen.MAIN_MENU) },
                            contentPadding = innerPadding,
                        )
                        AppScreen.TOURNAMENTS -> TournamentScreen(
                            matches = tournamentMatches,
                            allClubs = allClubs,
                            onPlayMatch = { m -> viewModel.launchTournamentMatch(m) },
                            onSimulateMatch = { id -> viewModel.simulateTournamentMatch(id) },
                            onNewTournament = { viewModel.createNewTournament() },
                            onBack = { viewModel.navigate(AppScreen.MAIN_MENU) },
                            contentPadding = innerPadding,
                        )
                        AppScreen.SETTINGS -> SettingsScreen(
                            settings = settings,
                            onUpdateDifficulty = { viewModel.updateDifficulty(it) },
                            onUpdateDuration = { viewModel.updateDuration(it) },
                            onUpdateSound = { viewModel.updateSound(it) },
                            onUpdateHaptics = { viewModel.updateHaptics(it) },
                            onUpdateAutoSwitch = { viewModel.updateAutoSwitch(it) },
                            onUpdateShowNames = { viewModel.updateShowNames(it) },
                            onUpdatePreferAwayKit = { viewModel.updatePreferAwayKit(it) },
                            onResetAllData = { viewModel.resetAllData() },
                            onBack = { viewModel.navigate(AppScreen.MAIN_MENU) },
                            contentPadding = innerPadding,
                        )
                        AppScreen.MATCH_RESULT -> {
                            val res = lastResult
                            if (res != null) {
                                MatchResultScreen(
                                    result = res,
                                    homeClub = lastHomeClub,
                                    awayClub = lastAwayClub,
                                    motmPlayer = lastMotmPlayer,
                                    onRematch = { viewModel.rematchLast() },
                                    onContinue = { viewModel.exitMatchToHub() },
                                    contentPadding = innerPadding,
                                )
                            }
                        }
                        AppScreen.LIVE_MATCH -> Box(modifier = Modifier.padding(innerPadding))
                    }
                }
            }
        }

        // Full-screen Championship Trophy Presentation Overlay
        trophyOverlay?.let { history ->
            TrophyPresentationOverlay(
                history = history,
                onStartNextSeason = { lid -> viewModel.startNewSeason(lid) },
                onDismiss = { viewModel.dismissTrophyOverlay() },
            )
        }
    }
}
