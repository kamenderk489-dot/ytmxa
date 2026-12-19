package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.ALL_SPORTS
import com.example.data.model.AdminLog
import com.example.data.model.AppBanner
import com.example.data.model.AppNotification
import com.example.data.model.AppSettingsConfig
import com.example.data.model.GroundedMatchDetail
import com.example.data.model.GroundedSportUpdate
import com.example.data.model.GroundingSource
import com.example.data.model.LoadUiState
import com.example.data.model.NewsItem
import com.example.data.model.Prediction
import com.example.data.model.SportMatch
import com.example.data.model.UserProfile
import com.example.data.repository.LiveSportsGroundingService
import com.example.data.repository.MaxSportsRepository
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class AppTab(val label: String) {
    HOME("Home"),
    MATCHES("Matches"),
    SPORTS("Sports"),
    NEWS("News"),
    PROFILE("Profile"),
}

class MaxSportsViewModel(
    private val repository: MaxSportsRepository,
    private val groundingService: LiveSportsGroundingService = LiveSportsGroundingService(),
) : ViewModel() {

    val isAdmin: Boolean get() = repository.isCurrentUserAdmin()

    private fun <T> kotlinx.coroutines.flow.Flow<T>.safeStateIn(
        initial: T,
    ): StateFlow<T> = catch { error ->
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        emit(initial)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), initial)

    val userProfile: StateFlow<UserProfile?> = repository.observeUserProfile()
        .safeStateIn(null)

    private val dbMatches: StateFlow<List<SportMatch>> = repository.observeMatches()
        .safeStateIn(emptyList())

    private val dbNews: StateFlow<List<NewsItem>> = repository.observeNews()
        .safeStateIn(emptyList())

    val banners: StateFlow<List<AppBanner>> = repository.observeBanners()
        .safeStateIn(emptyList())

    val settings: StateFlow<AppSettingsConfig> = repository.observeSettings()
        .safeStateIn(AppSettingsConfig())

    val predictions: StateFlow<List<Prediction>> = repository.observePredictions()
        .safeStateIn(emptyList())

    val notifications: StateFlow<List<AppNotification>> = repository.observeNotifications()
        .safeStateIn(emptyList())

    val allUsersForAdmin: StateFlow<List<UserProfile>> = repository.observeAllUsersForAdmin()
        .safeStateIn(emptyList())

    val adminLogs: StateFlow<List<AdminLog>> = repository.observeAdminLogs()
        .safeStateIn(emptyList())

    // Live Search Grounding state
    private val _groundedState = MutableStateFlow<LoadUiState<GroundedSportUpdate>>(LoadUiState.Idle)
    val groundedState: StateFlow<LoadUiState<GroundedSportUpdate>> = _groundedState.asStateFlow()

    private val _matchDetailState = MutableStateFlow<LoadUiState<GroundedMatchDetail>>(LoadUiState.Idle)
    val matchDetailState: StateFlow<LoadUiState<GroundedMatchDetail>> = _matchDetailState.asStateFlow()

    private val _selectedSportFilter = MutableStateFlow("All")
    val selectedSportFilter: StateFlow<String> = _selectedSportFilter.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()

    private val _darkLiveMode = MutableStateFlow(false)
    val darkLiveMode: StateFlow<Boolean> = _darkLiveMode.asStateFlow()

    private val _selectedMatch = MutableStateFlow<SportMatch?>(null)
    val selectedMatch: StateFlow<SportMatch?> = _selectedMatch.asStateFlow()

    // Merge admin-published Firestore matches with live Search Grounding matches
    val combinedMatches: StateFlow<List<SportMatch>> = combine(
        dbMatches,
        _groundedState,
    ) { firestoreMatches, grounded ->
        val liveMatches = (grounded as? LoadUiState.Success)?.data?.matches.orEmpty()
        (firestoreMatches + liveMatches).distinctBy {
            "${it.sport}:${it.teamAShort}:${it.teamBShort}:${it.dateLabel}".lowercase()
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val combinedNews: StateFlow<List<NewsItem>> = combine(
        dbNews,
        _groundedState,
    ) { firestoreNews, grounded ->
        val liveNews = (grounded as? LoadUiState.Success)?.data?.newsItems.orEmpty()
        (firestoreNews + liveNews).distinctBy { it.title.lowercase().take(48) }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val groundingSources: StateFlow<List<GroundingSource>> = _groundedState
        .map { (it as? LoadUiState.Success)?.data?.sources.orEmpty() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val lastUpdatedLabel: StateFlow<String> = _groundedState
        .map { (it as? LoadUiState.Success)?.data?.fetchedAtLabel.orEmpty() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), "")

    val unreadNotificationCount: StateFlow<Int> = notifications
        .map { list -> list.count { !it.read } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), 0)

    init {
        viewModelScope.launch {
            repository.ensureUserProfile()
        }
        refreshLiveScores("All")
    }

    fun selectSportFilter(sport: String) {
        _selectedSportFilter.value = sport
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun toggleDarkLiveMode(enabled: Boolean) {
        _darkLiveMode.value = enabled
    }

    fun consumeToast() {
        _toastMessage.value = null
    }

    fun showMessage(msg: String) {
        _toastMessage.value = msg
    }

    fun openMatch(match: SportMatch) {
        _selectedMatch.value = match
        fetchMatchDetails(match)
    }

    fun closeMatch() {
        _selectedMatch.value = null
        _matchDetailState.value = LoadUiState.Idle
    }

    fun refreshLiveScores(sport: String = _selectedSportFilter.value) {
        if (_groundedState.value is LoadUiState.Loading) return
        viewModelScope.launch {
            _groundedState.value = LoadUiState.Loading
            groundingService.fetchLiveSportsAndNews(sport)
                .onSuccess { update ->
                    _groundedState.value = LoadUiState.Success(update)
                }
                .onFailure { err ->
                    _groundedState.value = LoadUiState.Error(
                        err.localizedMessage ?: "Unable to fetch live sports updates right now."
                    )
                }
        }
    }

    fun fetchMatchDetails(match: SportMatch) {
        viewModelScope.launch {
            _matchDetailState.value = LoadUiState.Loading
            groundingService.fetchMatchDeepDive(match)
                .onSuccess { detail ->
                    _matchDetailState.value = LoadUiState.Success(detail)
                }
                .onFailure { err ->
                    _matchDetailState.value = LoadUiState.Error(
                        err.localizedMessage ?: "Could not load match insights."
                    )
                }
        }
    }

    fun placeFreePrediction(match: SportMatch, pickedTeam: String, points: Long) {
        val currentBalance = userProfile.value?.virtualPoints ?: 0L
        viewModelScope.launch {
            repository.placeFreePrediction(
                matchId = match.id.ifBlank { "${match.teamAShort}_${match.teamBShort}" },
                matchLabel = "${match.teamAShort} vs ${match.teamBShort}",
                pickedTeam = pickedTeam,
                points = points,
                currentBalance = currentBalance,
            ).onSuccess {
                _toastMessage.value = "Locked prediction: $pickedTeam ($points pts)"
            }.onFailure { err ->
                _toastMessage.value = err.localizedMessage ?: "Failed to save prediction."
            }
        }
    }

    fun saveProfile(displayName: String, favouriteTeams: List<String>, favouriteSports: List<String>) {
        viewModelScope.launch {
            repository.updateProfilePreferences(displayName, favouriteTeams, favouriteSports)
                .onSuccess { _toastMessage.value = "Profile saved." }
                .onFailure { _toastMessage.value = it.localizedMessage ?: "Failed to update profile." }
        }
    }

    fun markNotificationRead(id: String) {
        viewModelScope.launch {
            repository.markNotificationRead(id)
        }
    }

    // --- Admin Actions ---
    fun adminSaveMatch(match: SportMatch) {
        viewModelScope.launch {
            repository.saveMatch(match)
                .onSuccess { _toastMessage.value = "Match saved to cloud." }
                .onFailure { _toastMessage.value = it.localizedMessage ?: "Failed to save match." }
        }
    }

    fun adminDeleteMatch(match: SportMatch) {
        if (match.id.isBlank() || match.createdBy == "google_search_grounding") {
            _toastMessage.value = "Only admin-created database matches can be deleted."
            return
        }
        viewModelScope.launch {
            repository.deleteMatch(match.id, "${match.teamAShort} vs ${match.teamBShort}")
                .onSuccess { _toastMessage.value = "Match deleted." }
                .onFailure { _toastMessage.value = it.localizedMessage ?: "Failed to delete match." }
        }
    }

    fun adminPublishNews(item: NewsItem) {
        viewModelScope.launch {
            repository.saveNews(item)
                .onSuccess { _toastMessage.value = "News headline published." }
                .onFailure { _toastMessage.value = it.localizedMessage ?: "Failed to publish news." }
        }
    }

    fun adminDeleteNews(item: NewsItem) {
        if (item.id.isBlank() || item.createdBy == "google_search_grounding") {
            _toastMessage.value = "Only admin-created articles can be deleted."
            return
        }
        viewModelScope.launch {
            repository.deleteNews(item.id, item.title)
                .onSuccess { _toastMessage.value = "Article removed." }
                .onFailure { _toastMessage.value = it.localizedMessage ?: "Failed to delete article." }
        }
    }

    fun adminSaveBanner(banner: AppBanner) {
        viewModelScope.launch {
            repository.saveBanner(banner)
                .onSuccess { _toastMessage.value = "Home banner added." }
                .onFailure { _toastMessage.value = it.localizedMessage ?: "Failed to add banner." }
        }
    }

    fun adminToggleUserBlocked(user: UserProfile) {
        viewModelScope.launch {
            repository.toggleUserBlocked(user.userId, !user.blocked)
                .onSuccess {
                    _toastMessage.value = if (!user.blocked) "User blocked." else "User unblocked."
                }
                .onFailure { _toastMessage.value = it.localizedMessage ?: "Failed to update user status." }
        }
    }

    fun adminSaveSettings(tagline: String, predictionsEnabled: Boolean, enabledSports: List<String>) {
        viewModelScope.launch {
            repository.saveAppSettings(
                AppSettingsConfig(
                    appTagline = tagline.ifBlank { "WATCH. PLAY. FOLLOW." },
                    predictionsEnabled = predictionsEnabled,
                    sportsEnabled = enabledSports.ifEmpty { ALL_SPORTS },
                    apiProviderNote = "Google Search Grounding via Firebase AI Logic",
                )
            ).onSuccess { _toastMessage.value = "App settings updated." }
                .onFailure { _toastMessage.value = it.localizedMessage ?: "Failed to update settings." }
        }
    }

    fun adminSyncGroundedToFirestore() {
        val current = (_groundedState.value as? LoadUiState.Success)?.data
        if (current == null) {
            _toastMessage.value = "Refresh live scores first before syncing."
            return
        }
        viewModelScope.launch {
            var synced = 0
            current.matches.take(5).forEach { m ->
                val res = repository.saveMatch(m.copy(id = ""))
                if (res.isSuccess) synced++
            }
            _toastMessage.value = "Synced $synced live matches to Firestore."
        }
    }
}
