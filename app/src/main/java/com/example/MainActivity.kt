package com.example

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Newspaper
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.SportsSoccer
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Newspaper
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.SportsSoccer
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.firebase.configureAppCheck
import com.example.data.firebase.signOutUser
import com.example.data.repository.MaxSportsRepository
import com.example.ui.screens.AdminPanelScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.MatchDetailScreen
import com.example.ui.screens.MatchesScreen
import com.example.ui.screens.NewsScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.SplashScreen
import com.example.ui.screens.SportsCategoryScreen
import com.example.ui.theme.MaxDarkSurface
import com.example.ui.theme.MaxPrimaryRed
import com.example.ui.theme.MaxSportsTheme
import com.example.ui.viewmodel.AppTab
import com.example.ui.viewmodel.MaxSportsViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Must execute BEFORE setContent, ViewModels, or any Firebase operation.
        configureAppCheck(this, intent)
        enableEdgeToEdge()
        setContent {
            MaxSportsApp()
        }
    }
}

@Composable
fun MaxSportsApp() {
    var showSplash by remember { mutableStateOf(true) }
    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }

    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    if (showSplash) {
        MaxSportsTheme(darkTheme = true) {
            SplashScreen(onFinished = { showSplash = false })
        }
    } else if (currentUser == null) {
        MaxSportsTheme(darkTheme = true) {
            AuthScreen(onAuthSuccess = { currentUser = Firebase.auth.currentUser })
        }
    } else {
        val uid = currentUser!!.uid
        key(uid) {
            val context = LocalContext.current
            val repository = remember(context) { MaxSportsRepository(context) }
            val vm: MaxSportsViewModel = viewModel(
                key = uid,
                factory = viewModelFactory {
                    initializer { MaxSportsViewModel(repository) }
                },
            )
            MaxSportsMainShell(viewModel = vm)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MaxSportsMainShell(
    viewModel: MaxSportsViewModel,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    val snackbarHostState = remember { SnackbarHostState() }

    var activeTab by remember { mutableStateOf(AppTab.HOME) }
    var showAdminPanel by remember { mutableStateOf(false) }
    var showNotificationsSheet by remember { mutableStateOf(false) }

    val profile by viewModel.userProfile.collectAsStateWithLifecycle()
    val matches by viewModel.combinedMatches.collectAsStateWithLifecycle()
    val news by viewModel.combinedNews.collectAsStateWithLifecycle()
    val banners by viewModel.banners.collectAsStateWithLifecycle()
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val predictions by viewModel.predictions.collectAsStateWithLifecycle()
    val notifications by viewModel.notifications.collectAsStateWithLifecycle()
    val unreadCount by viewModel.unreadNotificationCount.collectAsStateWithLifecycle()
    val groundedState by viewModel.groundedState.collectAsStateWithLifecycle()
    val matchDetailState by viewModel.matchDetailState.collectAsStateWithLifecycle()
    val sources by viewModel.groundingSources.collectAsStateWithLifecycle()
    val lastUpdatedLabel by viewModel.lastUpdatedLabel.collectAsStateWithLifecycle()
    val selectedSport by viewModel.selectedSportFilter.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val darkLiveMode by viewModel.darkLiveMode.collectAsStateWithLifecycle()
    val selectedMatch by viewModel.selectedMatch.collectAsStateWithLifecycle()
    val toastMsg by viewModel.toastMessage.collectAsStateWithLifecycle()
    val allUsers by viewModel.allUsersForAdmin.collectAsStateWithLifecycle()
    val adminLogs by viewModel.adminLogs.collectAsStateWithLifecycle()

    LaunchedEffect(toastMsg) {
        toastMsg?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.consumeToast()
        }
    }

    val openExternalUrl: (String) -> Unit = { url ->
        try {
            if (url.startsWith("http://") || url.startsWith("https://")) {
                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
            }
        } catch (_: Exception) {
            viewModel.showMessage("Could not open source link.")
        }
    }

    val useDarkChrome = (activeTab == AppTab.MATCHES && darkLiveMode) || activeTab == AppTab.SPORTS

    MaxSportsTheme(darkTheme = useDarkChrome) {
        val currentMatch = selectedMatch
        if (currentMatch != null) {
            MatchDetailScreen(
                match = currentMatch,
                detailState = matchDetailState,
                predictionsEnabled = settings.predictionsEnabled,
                virtualPointsBalance = profile?.virtualPoints ?: 0L,
                onBack = { viewModel.closeMatch() },
                onRefreshDetail = { viewModel.fetchMatchDetails(currentMatch) },
                onPlacePrediction = { team, pts -> viewModel.placeFreePrediction(currentMatch, team, pts) },
                onOpenUrl = openExternalUrl,
            )
            return@MaxSportsTheme
        }

        if (showAdminPanel && viewModel.isAdmin) {
            AdminPanelScreen(
                matches = matches,
                news = news,
                users = allUsers,
                logs = adminLogs,
                settings = settings,
                onBack = { showAdminPanel = false },
                onSaveMatch = viewModel::adminSaveMatch,
                onDeleteMatch = viewModel::adminDeleteMatch,
                onPublishNews = viewModel::adminPublishNews,
                onDeleteNews = viewModel::adminDeleteNews,
                onSaveBanner = viewModel::adminSaveBanner,
                onToggleUserBlocked = viewModel::adminToggleUserBlocked,
                onSaveSettings = viewModel::adminSaveSettings,
                onSyncGrounded = viewModel::adminSyncGroundedToFirestore,
            )
            return@MaxSportsTheme
        }

        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val isWide = maxWidth >= 600.dp
            Scaffold(
                snackbarHost = { SnackbarHost(snackbarHostState) },
                bottomBar = {
                    if (!isWide) {
                        NavigationBar(
                            containerColor = if (useDarkChrome) MaxDarkSurface else Color.White,
                            tonalElevation = 6.dp,
                            modifier = Modifier.navigationBarsPadding(),
                        ) {
                            AppTab.entries.forEach { tab ->
                                val selected = activeTab == tab
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { activeTab = tab },
                                    modifier = Modifier.testTag("nav_${tab.name.lowercase()}"),
                                    icon = {
                                        Icon(
                                            imageVector = tabIcon(tab, selected),
                                            contentDescription = tab.label,
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = tab.label,
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                        )
                                    },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = MaxPrimaryRed,
                                        selectedTextColor = MaxPrimaryRed,
                                        indicatorColor = if (useDarkChrome) MaxPrimaryRed.copy(alpha = 0.2f) else Color(0xFFFFE5E5),
                                        unselectedIconColor = if (useDarkChrome) Color(0xFF9EA8BC) else Color(0xFF667085),
                                        unselectedTextColor = if (useDarkChrome) Color(0xFF9EA8BC) else Color(0xFF667085),
                                    ),
                                )
                            }
                        }
                    }
                },
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(bottom = innerPadding.calculateBottomPadding()),
                ) {
                    if (isWide) {
                        NavigationRail(
                            containerColor = if (useDarkChrome) MaxDarkSurface else Color.White,
                        ) {
                            Spacer(modifier = Modifier.height(16.dp))
                            AppTab.entries.forEach { tab ->
                                val selected = activeTab == tab
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = { activeTab = tab },
                                    icon = { Icon(tabIcon(tab, selected), contentDescription = tab.label) },
                                    label = { Text(tab.label) },
                                    colors = NavigationRailItemDefaults.colors(
                                        selectedIconColor = MaxPrimaryRed,
                                        selectedTextColor = MaxPrimaryRed,
                                        indicatorColor = Color(0xFFFFE5E5),
                                    ),
                                )
                            }
                        }
                    }

                    Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                        when (activeTab) {
                            AppTab.HOME -> HomeScreen(
                                profile = profile,
                                enabledSports = settings.sportsEnabled,
                                banners = banners,
                                matches = matches,
                                groundedState = groundedState,
                                sources = sources,
                                lastUpdatedLabel = lastUpdatedLabel,
                                unreadNotifs = unreadCount,
                                onSelectSport = { sport ->
                                    viewModel.selectSportFilter(sport)
                                    activeTab = AppTab.MATCHES
                                    viewModel.refreshLiveScores(sport)
                                },
                                onOpenMatch = viewModel::openMatch,
                                onSeeAllMatches = { activeTab = AppTab.MATCHES },
                                onRefreshLive = { viewModel.refreshLiveScores("All") },
                                onOpenNotifications = { showNotificationsSheet = true },
                                onOpenProfile = { activeTab = AppTab.PROFILE },
                                onOpenNews = { activeTab = AppTab.NEWS },
                                onOpenUrl = openExternalUrl,
                            )
                            AppTab.MATCHES -> MatchesScreen(
                                matches = matches,
                                selectedSport = selectedSport,
                                searchQuery = searchQuery,
                                darkMode = darkLiveMode,
                                groundedState = groundedState,
                                sources = sources,
                                lastUpdatedLabel = lastUpdatedLabel,
                                onSelectSport = viewModel::selectSportFilter,
                                onSearchChange = viewModel::updateSearchQuery,
                                onToggleDarkMode = viewModel::toggleDarkLiveMode,
                                onRefreshLive = viewModel::refreshLiveScores,
                                onOpenMatch = viewModel::openMatch,
                                onOpenUrl = openExternalUrl,
                            )
                            AppTab.SPORTS -> SportsCategoryScreen(
                                enabledSports = settings.sportsEnabled,
                                matches = matches,
                                onSportSelected = { sport ->
                                    viewModel.selectSportFilter(sport)
                                    activeTab = AppTab.MATCHES
                                    viewModel.refreshLiveScores(sport)
                                },
                            )
                            AppTab.NEWS -> NewsScreen(
                                newsItems = news,
                                groundedState = groundedState,
                                sources = sources,
                                lastUpdatedLabel = lastUpdatedLabel,
                                onRefreshNews = { viewModel.refreshLiveScores("All") },
                                onOpenUrl = openExternalUrl,
                            )
                            AppTab.PROFILE -> ProfileScreen(
                                profile = profile,
                                predictions = predictions,
                                isAdmin = viewModel.isAdmin,
                                unreadNotifs = unreadCount,
                                onSaveProfile = viewModel::saveProfile,
                                onOpenNotifications = { showNotificationsSheet = true },
                                onOpenAdminPanel = { showAdminPanel = true },
                                onSignOut = {
                                    signOutUser(credentialManager = credentialManager, scope = scope)
                                },
                            )
                        }
                    }
                }
            }
        }

        if (showNotificationsSheet) {
            ModalBottomSheet(
                onDismissRequest = { showNotificationsSheet = false },
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                ) {
                    Text("Notifications", style = MaterialTheme.typography.headlineMedium)
                    Spacer(modifier = Modifier.height(10.dp))
                    if (notifications.isEmpty()) {
                        Text(
                            "No alerts right now. Live score updates and predictions will show here.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color(0xFF5D6472),
                            modifier = Modifier.padding(vertical = 24.dp),
                        )
                    } else {
                        LazyColumn(
                            modifier = Modifier.fillMaxWidth().padding(bottom = 24.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            items(notifications, key = { it.id }) { notif ->
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(12.dp),
                                    colors = CardDefaults.cardColors(
                                        containerColor = if (notif.read) Color(0xFFF3F4F8) else Color(0xFFFFF3E0)
                                    ),
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth().padding(12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(notif.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                            Text(notif.body, style = MaterialTheme.typography.bodySmall, color = Color(0xFF424A59))
                                        }
                                        if (!notif.read) {
                                            TextButton(onClick = { viewModel.markNotificationRead(notif.id) }) {
                                                Text("Read", color = MaxPrimaryRed)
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
}

private fun tabIcon(tab: AppTab, selected: Boolean) = when (tab) {
    AppTab.HOME -> if (selected) Icons.Filled.Home else Icons.Outlined.Home
    AppTab.MATCHES -> if (selected) Icons.Filled.EmojiEvents else Icons.Outlined.EmojiEvents
    AppTab.SPORTS -> if (selected) Icons.Filled.SportsSoccer else Icons.Outlined.SportsSoccer
    AppTab.NEWS -> if (selected) Icons.Filled.Newspaper else Icons.Outlined.Newspaper
    AppTab.PROFILE -> if (selected) Icons.Filled.Person else Icons.Outlined.Person
}
