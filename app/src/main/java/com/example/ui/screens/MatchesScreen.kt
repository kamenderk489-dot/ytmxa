package com.example.ui.screens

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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SportsScore
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.ALL_SPORTS
import com.example.data.model.GroundedSportUpdate
import com.example.data.model.GroundingSource
import com.example.data.model.LoadUiState
import com.example.data.model.MatchStatus
import com.example.data.model.SportMatch
import com.example.ui.components.GroundingAttributionCard
import com.example.ui.components.LivePulseBadge
import com.example.ui.components.MatchCard
import com.example.ui.theme.MaxCrimson
import com.example.ui.theme.MaxDarkBg
import com.example.ui.theme.MaxDarkBurgundy
import com.example.ui.theme.MaxGold
import com.example.ui.theme.MaxLightBg
import com.example.ui.theme.MaxPrimaryRed

@Composable
fun MatchesScreen(
    matches: List<SportMatch>,
    selectedSport: String,
    searchQuery: String,
    darkMode: Boolean,
    groundedState: LoadUiState<GroundedSportUpdate>,
    sources: List<GroundingSource>,
    lastUpdatedLabel: String,
    onSelectSport: (String) -> Unit,
    onSearchChange: (String) -> Unit,
    onToggleDarkMode: (Boolean) -> Unit,
    onRefreshLive: (String) -> Unit,
    onOpenMatch: (SportMatch) -> Unit,
    onOpenUrl: (String) -> Unit,
) {
    var selectedTab by remember { mutableStateOf(MatchStatus.LIVE) }
    var searchExpanded by remember { mutableStateOf(searchQuery.isNotBlank()) }

    val bg = if (darkMode) MaxDarkBg else MaxLightBg
    val headerBrush = if (darkMode) {
        Brush.verticalGradient(listOf(Color(0xFF1A0306), Color(0xFF0E121B)))
    } else {
        Brush.verticalGradient(listOf(MaxDarkBurgundy, MaxCrimson))
    }

    val filteredBySportAndQuery = remember(matches, selectedSport, searchQuery) {
        matches.filter { match ->
            val sportOk = selectedSport == "All" || match.sport.equals(selectedSport, ignoreCase = true)
            val queryOk = searchQuery.isBlank() ||
                match.teamAName.contains(searchQuery, ignoreCase = true) ||
                match.teamBName.contains(searchQuery, ignoreCase = true) ||
                match.teamAShort.contains(searchQuery, ignoreCase = true) ||
                match.teamBShort.contains(searchQuery, ignoreCase = true) ||
                match.tournament.contains(searchQuery, ignoreCase = true)
            sportOk && queryOk
        }
    }

    val liveMatches = filteredBySportAndQuery.filter { MatchStatus.safeParse(it.status) == MatchStatus.LIVE }
    val tabMatches = filteredBySportAndQuery.filter { MatchStatus.safeParse(it.status) == selectedTab }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(bg),
    ) {
        // Header bar
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(headerBrush)
                .statusBarsPadding()
                .padding(bottom = 12.dp),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = if (darkMode) stringResource(id = R.string.live_matches) else stringResource(id = R.string.all_matches),
                        style = MaterialTheme.typography.headlineMedium,
                        color = Color.White,
                    )
                    if (liveMatches.isNotEmpty()) {
                        LivePulseBadge(label = "${liveMatches.size} LIVE")
                    }
                }
                Row {
                    IconButton(
                        onClick = { onToggleDarkMode(!darkMode) },
                        modifier = Modifier.testTag("matches_theme_toggle"),
                    ) {
                        Icon(
                            imageVector = if (darkMode) Icons.Filled.LightMode else Icons.Filled.DarkMode,
                            contentDescription = "Toggle dark live stadium theme",
                            tint = MaxGold,
                        )
                    }
                    IconButton(
                        onClick = {
                            if (searchExpanded && searchQuery.isNotBlank()) onSearchChange("")
                            searchExpanded = !searchExpanded
                        },
                        modifier = Modifier.testTag("matches_search_toggle"),
                    ) {
                        Icon(
                            imageVector = if (searchExpanded) Icons.Filled.Close else Icons.Filled.Search,
                            contentDescription = stringResource(id = R.string.cd_search),
                            tint = Color.White,
                        )
                    }
                    IconButton(
                        onClick = { onRefreshLive(selectedSport) },
                        modifier = Modifier.testTag("matches_refresh_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Refresh,
                            contentDescription = stringResource(id = R.string.refresh_live_scores),
                            tint = Color.White,
                        )
                    }
                }
            }

            if (searchExpanded) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = onSearchChange,
                    placeholder = { Text("Search team or tournament…", color = Color.White.copy(alpha = 0.6f)) },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 4.dp)
                        .testTag("matches_search_input"),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedBorderColor = MaxGold,
                        unfocusedBorderColor = Color.White.copy(alpha = 0.35f),
                        cursorColor = MaxGold,
                    ),
                )
            }

            // Segmented Live / Upcoming / Completed tabs
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                listOf(
                    MatchStatus.LIVE to "Live",
                    MatchStatus.UPCOMING to "Upcoming",
                    MatchStatus.COMPLETED to "Completed",
                ).forEach { (status, label) ->
                    val active = selectedTab == status
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .height(42.dp)
                            .clip(RoundedCornerShape(50))
                            .testTag("matches_tab_${status.wire.lowercase()}")
                            .clickable { selectedTab = status },
                        shape = RoundedCornerShape(50),
                        color = if (active) MaxPrimaryRed else Color.White.copy(alpha = 0.14f),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelLarge,
                                color = Color.White,
                                fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                            )
                        }
                    }
                }
            }

            // Sport filter chips
            LazyRow(
                contentPadding = PaddingValues(horizontal = 14.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(listOf("All") + ALL_SPORTS, key = { it }) { sport ->
                    val selected = sport.equals(selectedSport, ignoreCase = true)
                    FilterChip(
                        selected = selected,
                        onClick = { onSelectSport(sport) },
                        label = { Text(sport, style = MaterialTheme.typography.labelMedium) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaxGold,
                            selectedLabelColor = Color(0xFF211600),
                            containerColor = Color.White.copy(alpha = 0.12f),
                            labelColor = Color.White,
                        ),
                        border = null,
                    )
                }
            }
        }

        // Scrollable matches list
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            if (darkMode && liveMatches.isNotEmpty() && selectedTab != MatchStatus.LIVE) {
                item {
                    Text(
                        text = "Live Highlights",
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White,
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(liveMatches, key = { "dark_car_${it.id}_${it.teamAShort}" }) { match ->
                            Box(modifier = Modifier.width(290.dp)) {
                                MatchCard(match = match, darkStyle = true, onClick = { onOpenMatch(match) })
                            }
                        }
                    }
                }
            }

            if (groundedState is LoadUiState.Loading) {
                item {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        color = if (darkMode) MaterialTheme.colorScheme.surface else Color.White,
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                color = MaxPrimaryRed,
                                strokeWidth = 2.5.dp,
                            )
                            Text(
                                text = "Syncing real-time scores for $selectedSport…",
                                style = MaterialTheme.typography.bodyMedium,
                                color = if (darkMode) Color.White else Color(0xFF14171F),
                            )
                        }
                    }
                }
            }

            if (tabMatches.isEmpty() && groundedState !is LoadUiState.Loading) {
                item {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        color = if (darkMode) MaterialTheme.colorScheme.surface else Color.White,
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(28.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Icon(
                                imageVector = Icons.Filled.SportsScore,
                                contentDescription = null,
                                tint = MaxPrimaryRed,
                                modifier = Modifier.size(40.dp),
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = "No ${selectedTab.wire.lowercase()} $selectedSport matches right now",
                                style = MaterialTheme.typography.titleMedium,
                                color = if (darkMode) Color.White else Color(0xFF14171F),
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Try switching tabs, changing sport filter, or refreshing live Google Search scores.",
                                style = MaterialTheme.typography.bodySmall,
                                color = if (darkMode) Color(0xFF9EA8BC) else Color(0xFF5D6472),
                            )
                            Spacer(modifier = Modifier.height(14.dp))
                            Button(
                                onClick = { onRefreshLive(selectedSport) },
                                colors = ButtonDefaults.buttonColors(containerColor = MaxPrimaryRed),
                            ) {
                                Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Fetch $selectedSport Live")
                            }
                        }
                    }
                }
            } else {
                items(tabMatches, key = { "${selectedTab.wire}_${it.id}_${it.teamAShort}_${it.teamBShort}" }) { match ->
                    MatchCard(
                        match = match,
                        darkStyle = darkMode,
                        onClick = { onOpenMatch(match) },
                    )
                }
            }

            if (sources.isNotEmpty()) {
                item {
                    GroundingAttributionCard(
                        sources = sources,
                        lastUpdatedLabel = lastUpdatedLabel,
                        darkStyle = darkMode,
                        onSourceClick = onOpenUrl,
                    )
                }
            }
        }
    }
}
