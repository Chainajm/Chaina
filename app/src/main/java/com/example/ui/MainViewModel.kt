package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.CareerStateEntity
import com.example.data.local.ChainaDatabase
import com.example.data.local.ClubEntity
import com.example.data.local.FixtureEntity
import com.example.data.local.LeagueEntity
import com.example.data.local.PlayerEntity
import com.example.data.local.SeasonHistoryEntity
import com.example.data.local.SettingsDataStore
import com.example.data.local.StandingEntity
import com.example.data.local.TournamentMatchEntity
import com.example.data.model.Difficulty
import com.example.data.model.GameSettings
import com.example.data.model.MatchDuration
import com.example.data.model.MatchMode
import com.example.data.model.MatchResultData
import com.example.data.repository.FootballRepository
import com.example.data.seed.LeagueSeedData
import com.example.game.MatchLaunchConfig
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class AppScreen {
    MAIN_MENU,
    QUICK_MATCH_SETUP,
    LEAGUE,
    CAREER,
    TEAMS,
    TOURNAMENTS,
    SETTINGS,
    LIVE_MATCH,
    MATCH_RESULT,
}

@OptIn(ExperimentalCoroutinesApi::class)
class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val db = ChainaDatabase.getInstance(application)
    val repo = FootballRepository(db.chainaDao())
    private val settingsStore = SettingsDataStore(application)

    private val _isReady = MutableStateFlow(false)
    val isReady: StateFlow<Boolean> = _isReady.asStateFlow()

    private val _currentScreen = MutableStateFlow(AppScreen.MAIN_MENU)
    val currentScreen: StateFlow<AppScreen> = _currentScreen.asStateFlow()

    private val _returnScreen = MutableStateFlow(AppScreen.MAIN_MENU)

    private val _selectedLeagueId = MutableStateFlow(LeagueSeedData.LEAGUE_CSL)
    val selectedLeagueId: StateFlow<String> = _selectedLeagueId.asStateFlow()

    private val _selectedClubForDetail = MutableStateFlow<ClubEntity?>(null)
    val selectedClubForDetail: StateFlow<ClubEntity?> = _selectedClubForDetail.asStateFlow()

    private val _activeMatchConfig = MutableStateFlow<MatchLaunchConfig?>(null)
    val activeMatchConfig: StateFlow<MatchLaunchConfig?> = _activeMatchConfig.asStateFlow()

    private val _lastMatchResult = MutableStateFlow<MatchResultData?>(null)
    val lastMatchResult: StateFlow<MatchResultData?> = _lastMatchResult.asStateFlow()

    private val _lastResultMotmPlayer = MutableStateFlow<PlayerEntity?>(null)
    val lastResultMotmPlayer: StateFlow<PlayerEntity?> = _lastResultMotmPlayer.asStateFlow()

    private val _lastResultHomeClub = MutableStateFlow<ClubEntity?>(null)
    val lastResultHomeClub: StateFlow<ClubEntity?> = _lastResultHomeClub.asStateFlow()

    private val _lastResultAwayClub = MutableStateFlow<ClubEntity?>(null)
    val lastResultAwayClub: StateFlow<ClubEntity?> = _lastResultAwayClub.asStateFlow()

    private val _trophyOverlay = MutableStateFlow<SeasonHistoryEntity?>(null)
    val trophyOverlay: StateFlow<SeasonHistoryEntity?> = _trophyOverlay.asStateFlow()

    private val _statusMessage = MutableStateFlow<String?>(null)
    val statusMessage: StateFlow<String?> = _statusMessage.asStateFlow()

    val settings: StateFlow<GameSettings> = settingsStore.settingsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), GameSettings())

    val leagues: StateFlow<List<LeagueEntity>> = repo.leagues
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allClubs: StateFlow<List<ClubEntity>> = repo.allClubs
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val careerState: StateFlow<CareerStateEntity?> = repo.careerState
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val seasonHistory: StateFlow<List<SeasonHistoryEntity>> = repo.seasonHistory
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val tournamentMatches: StateFlow<List<TournamentMatchEntity>> = repo.tournamentMatches
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val selectedLeagueStandings: StateFlow<List<StandingEntity>> = _selectedLeagueId
        .flatMapLatest { lid ->
            leagues.flatMapLatest { list ->
                val season = list.firstOrNull { it.id == lid }?.currentSeason ?: 1
                repo.observeStandings(lid, season)
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val selectedLeagueFixtures: StateFlow<List<FixtureEntity>> = _selectedLeagueId
        .flatMapLatest { lid ->
            leagues.flatMapLatest { list ->
                val season = list.firstOrNull { it.id == lid }?.currentSeason ?: 1
                repo.observeFixtures(lid, season)
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val selectedLeagueTopScorers: StateFlow<List<PlayerEntity>> = _selectedLeagueId
        .flatMapLatest { lid -> repo.observeTopScorers(lid) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val selectedLeagueTopMotm: StateFlow<List<PlayerEntity>> = _selectedLeagueId
        .flatMapLatest { lid -> repo.observeTopMotm(lid) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val detailClubSquad: StateFlow<List<PlayerEntity>> = _selectedClubForDetail
        .flatMapLatest { club ->
            if (club == null) flowOf(emptyList()) else repo.observePlayersByClub(club.id)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    init {
        viewModelScope.launch {
            repo.ensureSeeded()
            _isReady.value = true
        }
    }

    fun navigate(screen: AppScreen) {
        _currentScreen.value = screen
    }

    fun selectLeague(leagueId: String) {
        _selectedLeagueId.value = leagueId
    }

    fun openClubDetail(club: ClubEntity?) {
        _selectedClubForDetail.value = club
    }

    fun dismissStatus() {
        _statusMessage.value = null
    }

    fun dismissTrophyOverlay() {
        _trophyOverlay.value = null
    }

    fun showTrophyOverlay(history: SeasonHistoryEntity) {
        _trophyOverlay.value = history
    }

    fun launchQuickMatch(homeClub: ClubEntity, awayClub: ClubEntity, useAwayKit: Boolean) {
        viewModelScope.launch {
            val hSquad = repo.getPlayersByClub(homeClub.id)
            val aSquad = repo.getPlayersByClub(awayClub.id)
            val leagueName = repo.getLeagueById(homeClub.leagueId)?.name ?: "CHAINA SUPER LEAGUE"
            _returnScreen.value = AppScreen.QUICK_MATCH_SETUP
            _activeMatchConfig.value = MatchLaunchConfig(
                mode = MatchMode.QUICK_MATCH,
                homeClub = homeClub,
                awayClub = awayClub,
                homeSquad = hSquad,
                awaySquad = aSquad,
                useAwayKitForHome = useAwayKit,
                leagueName = leagueName,
            )
            _currentScreen.value = AppScreen.LIVE_MATCH
        }
    }

    fun launchFixtureMatch(fixture: FixtureEntity, mode: MatchMode = MatchMode.LEAGUE) {
        viewModelScope.launch {
            val home = repo.getClubById(fixture.homeClubId) ?: return@launch
            val away = repo.getClubById(fixture.awayClubId) ?: return@launch
            val hSquad = repo.getPlayersByClub(home.id)
            val aSquad = repo.getPlayersByClub(away.id)
            val leagueName = repo.getLeagueById(fixture.leagueId)?.name ?: "LEAGUE MATCH"
            _returnScreen.value = if (mode == MatchMode.CAREER) AppScreen.CAREER else AppScreen.LEAGUE
            _activeMatchConfig.value = MatchLaunchConfig(
                mode = mode,
                homeClub = home,
                awayClub = away,
                homeSquad = hSquad,
                awaySquad = aSquad,
                useAwayKitForHome = settings.value.preferAwayKit,
                fixtureId = fixture.id,
                leagueId = fixture.leagueId,
                leagueName = leagueName,
            )
            _currentScreen.value = AppScreen.LIVE_MATCH
        }
    }

    fun launchTournamentMatch(match: TournamentMatchEntity) {
        viewModelScope.launch {
            val hId = match.homeClubId ?: return@launch
            val aId = match.awayClubId ?: return@launch
            val home = repo.getClubById(hId) ?: return@launch
            val away = repo.getClubById(aId) ?: return@launch
            val hSquad = repo.getPlayersByClub(home.id)
            val aSquad = repo.getPlayersByClub(away.id)
            val roundName = when (match.roundNumber) {
                1 -> "ROUND OF 16"
                2 -> "QUARTER-FINAL"
                3 -> "SEMI-FINAL"
                else -> "CHAMPIONS FINAL"
            }
            _returnScreen.value = AppScreen.TOURNAMENTS
            _activeMatchConfig.value = MatchLaunchConfig(
                mode = MatchMode.TOURNAMENT,
                homeClub = home,
                awayClub = away,
                homeSquad = hSquad,
                awaySquad = aSquad,
                useAwayKitForHome = settings.value.preferAwayKit,
                tournamentMatchId = match.id,
                leagueName = "CHAMPIONS CUP • $roundName",
            )
            _currentScreen.value = AppScreen.LIVE_MATCH
        }
    }

    fun rematchLast() {
        val cfg = _activeMatchConfig.value ?: return
        _activeMatchConfig.value = cfg
        _currentScreen.value = AppScreen.LIVE_MATCH
    }

    fun onMatchFinished(result: MatchResultData) {
        viewModelScope.launch {
            _lastMatchResult.value = result
            _lastResultHomeClub.value = repo.getClubById(result.homeClubId)
            _lastResultAwayClub.value = repo.getClubById(result.awayClubId)
            _lastResultMotmPlayer.value = repo.getPlayersByClub(result.homeClubId)
                .plus(repo.getPlayersByClub(result.awayClubId))
                .firstOrNull { it.id == result.motmPlayerId }
            val completedSeason = repo.recordMatchResult(result)
            _currentScreen.value = AppScreen.MATCH_RESULT
            if (completedSeason != null) {
                _trophyOverlay.value = completedSeason
            }
        }
    }

    fun exitMatchToHub() {
        _currentScreen.value = _returnScreen.value
    }

    fun simulateMatchday(leagueId: String, skipClubId: Long? = null) {
        viewModelScope.launch {
            val completed = repo.simulateCurrentMatchday(leagueId, skipClubId)
            if (completed != null) {
                _trophyOverlay.value = completed
            } else {
                _statusMessage.value = "Matchday simulated — standings updated!"
            }
        }
    }

    fun simulateEntireSeason(leagueId: String) {
        viewModelScope.launch {
            val completed = repo.simulateRestOfSeason(leagueId)
            if (completed != null) {
                _trophyOverlay.value = completed
            }
        }
    }

    fun startNewSeason(leagueId: String) {
        viewModelScope.launch {
            val next = repo.startNewSeason(leagueId)
            _trophyOverlay.value = null
            _statusMessage.value = "Season $next kicked off with updated promotion & relegation!"
        }
    }

    fun startCareer(club: ClubEntity, managerName: String) {
        viewModelScope.launch {
            repo.startCareer(club, managerName)
            _selectedLeagueId.value = club.leagueId
            _statusMessage.value = "Career started at ${club.name}!"
        }
    }

    fun simulateTournamentMatch(matchId: Long) {
        viewModelScope.launch {
            repo.simulateTournamentMatch(matchId)
        }
    }

    fun createNewTournament() {
        viewModelScope.launch {
            repo.createNewTournament()
            _statusMessage.value = "New 16-team Chaina Champions Cup bracket drawn!"
        }
    }

    fun updateDifficulty(d: Difficulty) {
        viewModelScope.launch { settingsStore.updateSettings { it.copy(difficulty = d) } }
    }

    fun updateDuration(m: MatchDuration) {
        viewModelScope.launch { settingsStore.updateSettings { it.copy(matchDuration = m) } }
    }

    fun updateSound(enabled: Boolean) {
        viewModelScope.launch { settingsStore.updateSettings { it.copy(soundEnabled = enabled) } }
    }

    fun updateHaptics(enabled: Boolean) {
        viewModelScope.launch { settingsStore.updateSettings { it.copy(hapticsEnabled = enabled) } }
    }

    fun updateAutoSwitch(enabled: Boolean) {
        viewModelScope.launch { settingsStore.updateSettings { it.copy(autoSwitch = enabled) } }
    }

    fun updateShowNames(enabled: Boolean) {
        viewModelScope.launch { settingsStore.updateSettings { it.copy(showPlayerNames = enabled) } }
    }

    fun updatePreferAwayKit(enabled: Boolean) {
        viewModelScope.launch { settingsStore.updateSettings { it.copy(preferAwayKit = enabled) } }
    }

    fun resetAllData() {
        viewModelScope.launch {
            repo.resetAllData()
            _statusMessage.value = "All leagues, careers, and tournaments reset."
        }
    }
}
