package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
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
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.ALL_SPORTS
import com.example.data.model.AdminLog
import com.example.data.model.AppBanner
import com.example.data.model.AppSettingsConfig
import com.example.data.model.MatchStatus
import com.example.data.model.NewsItem
import com.example.data.model.SportMatch
import com.example.data.model.UserProfile
import com.example.ui.theme.MaxCrimson
import com.example.ui.theme.MaxDarkBurgundy
import com.example.ui.theme.MaxGold
import com.example.ui.theme.MaxLightBg
import com.example.ui.theme.MaxPrimaryRed
import com.example.ui.theme.ScoreFontFamily

private val ADMIN_TABS = listOf("Overview", "Matches", "News", "Banners", "Users", "Settings")

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AdminPanelScreen(
    matches: List<SportMatch>,
    news: List<NewsItem>,
    users: List<UserProfile>,
    logs: List<AdminLog>,
    settings: AppSettingsConfig,
    onBack: () -> Unit,
    onSaveMatch: (SportMatch) -> Unit,
    onDeleteMatch: (SportMatch) -> Unit,
    onPublishNews: (NewsItem) -> Unit,
    onDeleteNews: (NewsItem) -> Unit,
    onSaveBanner: (AppBanner) -> Unit,
    onToggleUserBlocked: (UserProfile) -> Unit,
    onSaveSettings: (String, Boolean, List<String>) -> Unit,
    onSyncGrounded: () -> Unit,
) {
    BackHandler(onBack = onBack)
    var activeTab by remember { mutableStateOf("Overview") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaxLightBg)
            .navigationBarsPadding(),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Brush.verticalGradient(listOf(MaxDarkBurgundy, MaxCrimson)))
                .statusBarsPadding()
                .padding(bottom = 10.dp),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("admin_back_button")) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(id = R.string.cd_back), tint = Color.White)
                }
                Column {
                    Text(stringResource(id = R.string.admin_panel), style = MaterialTheme.typography.headlineMedium, color = Color.White)
                    Text("Secure RBAC Controls • Cloud Firestore", style = MaterialTheme.typography.bodySmall, color = MaxGold)
                }
            }
            LazyRow(
                contentPadding = PaddingValues(horizontal = 14.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(ADMIN_TABS, key = { it }) { tab ->
                    val selected = activeTab == tab
                    Surface(
                        modifier = Modifier
                            .height(36.dp)
                            .clip(RoundedCornerShape(50))
                            .testTag("admin_tab_${tab.lowercase()}")
                            .clickable { activeTab = tab },
                        shape = RoundedCornerShape(50),
                        color = if (selected) MaxGold else Color.White.copy(alpha = 0.16f),
                    ) {
                        Box(modifier = Modifier.padding(horizontal = 14.dp), contentAlignment = Alignment.Center) {
                            Text(
                                text = tab,
                                style = MaterialTheme.typography.labelLarge,
                                color = if (selected) Color.Black else Color.White,
                            )
                        }
                    }
                }
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            when (activeTab) {
                "Overview" -> {
                    item {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            KpiCard("Users", users.size.toString(), Modifier.weight(1f))
                            KpiCard("Matches", matches.size.toString(), Modifier.weight(1f))
                        }
                    }
                    item {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            KpiCard("Live Now", matches.count { MatchStatus.safeParse(it.status) == MatchStatus.LIVE }.toString(), Modifier.weight(1f))
                            KpiCard("News", news.size.toString(), Modifier.weight(1f))
                        }
                    }
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text("Live Data & Search Grounding", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    "Status: Connected via Firebase AI Logic (Google Search Grounding). Zero API keys exposed on client.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color(0xFF424A59),
                                )
                                Spacer(modifier = Modifier.height(10.dp))
                                Button(
                                    onClick = onSyncGrounded,
                                    colors = ButtonDefaults.buttonColors(containerColor = MaxPrimaryRed),
                                ) {
                                    Icon(Icons.Filled.CloudSync, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Sync Grounded Matches to Firestore")
                                }
                            }
                        }
                    }
                    item {
                        Text("Recent Activity Log", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    }
                    items(logs, key = { it.id }) { log ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(10.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Text(log.action, style = MaterialTheme.typography.labelLarge, color = MaxPrimaryRed)
                                Text(log.target, style = MaterialTheme.typography.bodySmall, color = Color(0xFF424A59))
                            }
                        }
                    }
                }
                "Matches" -> {
                    item {
                        var tournament by remember { mutableStateOf("") }
                        var sport by remember { mutableStateOf("Cricket") }
                        var teamA by remember { mutableStateOf("") }
                        var shortA by remember { mutableStateOf("") }
                        var teamB by remember { mutableStateOf("") }
                        var shortB by remember { mutableStateOf("") }
                        var scoreA by remember { mutableStateOf("") }
                        var scoreB by remember { mutableStateOf("") }
                        var venue by remember { mutableStateOf("") }
                        var status by remember { mutableStateOf("UPCOMING") }

                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text("Add Match", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                OutlinedTextField(tournament, { tournament = it }, label = { Text("Tournament") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    listOf("Cricket", "Football", "Basketball", "Tennis", "Kabaddi").forEach { s ->
                                        FilterChip(selected = sport == s, onClick = { sport = s }, label = { Text(s) })
                                    }
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedTextField(teamA, { teamA = it }, label = { Text("Team A") }, modifier = Modifier.weight(1f), singleLine = true)
                                    OutlinedTextField(shortA, { shortA = it }, label = { Text("Code A") }, modifier = Modifier.width(96.dp), singleLine = true)
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedTextField(teamB, { teamB = it }, label = { Text("Team B") }, modifier = Modifier.weight(1f), singleLine = true)
                                    OutlinedTextField(shortB, { shortB = it }, label = { Text("Code B") }, modifier = Modifier.width(96.dp), singleLine = true)
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedTextField(scoreA, { scoreA = it }, label = { Text("Score A") }, modifier = Modifier.weight(1f), singleLine = true)
                                    OutlinedTextField(scoreB, { scoreB = it }, label = { Text("Score B") }, modifier = Modifier.weight(1f), singleLine = true)
                                }
                                OutlinedTextField(venue, { venue = it }, label = { Text("Venue") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    listOf("LIVE", "UPCOMING", "COMPLETED").forEach { st ->
                                        FilterChip(selected = status == st, onClick = { status = st }, label = { Text(st) })
                                    }
                                }
                                Button(
                                    onClick = {
                                        if (teamA.isNotBlank() && teamB.isNotBlank()) {
                                            onSaveMatch(
                                                SportMatch(
                                                    tournament = tournament.ifBlank { "Featured Series" },
                                                    sport = sport,
                                                    teamAName = teamA,
                                                    teamAShort = shortA.ifBlank { teamA.take(3) }.uppercase(),
                                                    teamBName = teamB,
                                                    teamBShort = shortB.ifBlank { teamB.take(3) }.uppercase(),
                                                    teamAScore = scoreA,
                                                    teamBScore = scoreB,
                                                    status = status,
                                                    venue = venue,
                                                    dateLabel = "Today",
                                                )
                                            )
                                            tournament = ""; teamA = ""; shortA = ""; teamB = ""; shortB = ""; scoreA = ""; scoreB = ""; venue = ""
                                        }
                                    },
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = ButtonDefaults.buttonColors(containerColor = MaxPrimaryRed),
                                ) {
                                    Icon(Icons.Filled.Add, contentDescription = null)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Publish Match")
                                }
                            }
                        }
                    }
                    items(matches, key = { "adm_m_${it.id}_${it.teamAShort}" }) { m ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("${m.teamAShort} vs ${m.teamBShort} (${m.status})", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                    Text("${m.sport} • ${m.tournament}", style = MaterialTheme.typography.bodySmall, color = Color(0xFF5D6472))
                                }
                                if (m.createdBy != "google_search_grounding") {
                                    IconButton(onClick = { onDeleteMatch(m) }) {
                                        Icon(Icons.Filled.Delete, contentDescription = "Delete match", tint = MaxPrimaryRed)
                                    }
                                }
                            }
                        }
                    }
                }
                "News" -> {
                    item {
                        var title by remember { mutableStateOf("") }
                        var summary by remember { mutableStateOf("") }
                        var sport by remember { mutableStateOf("Cricket") }
                        var source by remember { mutableStateOf("MAX SPORTS Desk") }

                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text("Publish News Headline", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                OutlinedTextField(title, { title = it }, label = { Text("Headline") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                                OutlinedTextField(summary, { summary = it }, label = { Text("Summary") }, modifier = Modifier.fillMaxWidth(), minLines = 2)
                                OutlinedTextField(source, { source = it }, label = { Text("Source") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    listOf("Cricket", "Football", "Basketball", "Tennis").forEach { s ->
                                        FilterChip(selected = sport == s, onClick = { sport = s }, label = { Text(s) })
                                    }
                                }
                                Button(
                                    onClick = {
                                        if (title.length >= 3 && summary.length >= 3) {
                                            onPublishNews(NewsItem(title = title, summary = summary, sport = sport, source = source, highlightTag = "Breaking"))
                                            title = ""; summary = ""
                                        }
                                    },
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = ButtonDefaults.buttonColors(containerColor = MaxPrimaryRed),
                                ) {
                                    Text("Publish Article")
                                }
                            }
                        }
                    }
                    items(news, key = { "adm_n_${it.id}_${it.title.take(10)}" }) { item ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(item.title, style = MaterialTheme.typography.titleSmall, maxLines = 1)
                                    Text("${item.sport} • ${item.source}", style = MaterialTheme.typography.bodySmall, color = Color(0xFF5D6472))
                                }
                                if (item.createdBy != "google_search_grounding") {
                                    IconButton(onClick = { onDeleteNews(item) }) {
                                        Icon(Icons.Filled.Delete, contentDescription = "Delete news", tint = MaxPrimaryRed)
                                    }
                                }
                            }
                        }
                    }
                }
                "Banners" -> {
                    item {
                        var title by remember { mutableStateOf("") }
                        var subtitle by remember { mutableStateOf("") }
                        var badge by remember { mutableStateOf("FEATURED") }
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text("Add Home Banner", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                OutlinedTextField(title, { title = it }, label = { Text("Banner Title") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                                OutlinedTextField(subtitle, { subtitle = it }, label = { Text("Subtitle") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                                OutlinedTextField(badge, { badge = it }, label = { Text("Badge Label") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                                Button(
                                    onClick = {
                                        if (title.length >= 2 && subtitle.length >= 2) {
                                            onSaveBanner(AppBanner(title = title, subtitle = subtitle, badge = badge, ctaLabel = "Explore", active = true))
                                            title = ""; subtitle = ""
                                        }
                                    },
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = ButtonDefaults.buttonColors(containerColor = MaxPrimaryRed),
                                ) {
                                    Text("Create Banner")
                                }
                            }
                        }
                    }
                }
                "Users" -> {
                    items(users, key = { it.userId.ifBlank { it.id } }) { user ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(user.displayName, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                    Text("${user.email} • ${user.virtualPoints} pts", style = MaterialTheme.typography.bodySmall, color = Color(0xFF5D6472))
                                }
                                OutlinedButton(onClick = { onToggleUserBlocked(user) }) {
                                    Text(if (user.blocked) "Unblock" else "Block", color = MaxPrimaryRed)
                                }
                            }
                        }
                    }
                }
                "Settings" -> {
                    item {
                        var tagline by remember(settings.appTagline) { mutableStateOf(settings.appTagline) }
                        var predictionsEnabled by remember(settings.predictionsEnabled) { mutableStateOf(settings.predictionsEnabled) }
                        var sportsEnabled by remember(settings.sportsEnabled) { mutableStateOf(settings.sportsEnabled.toSet()) }

                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                Text("App Configuration", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                OutlinedTextField(tagline, { tagline = it }, label = { Text("App Tagline") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("Free Prediction Mode", style = MaterialTheme.typography.titleSmall)
                                        Text("Virtual points only — never real money", style = MaterialTheme.typography.bodySmall, color = Color(0xFF5D6472))
                                    }
                                    Switch(checked = predictionsEnabled, onCheckedChange = { predictionsEnabled = it })
                                }
                                Text("Enabled Sports Categories", style = MaterialTheme.typography.titleSmall)
                                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    ALL_SPORTS.forEach { sp ->
                                        FilterChip(
                                            selected = sp in sportsEnabled,
                                            onClick = { sportsEnabled = if (sp in sportsEnabled) sportsEnabled - sp else sportsEnabled + sp },
                                            label = { Text(sp) },
                                        )
                                    }
                                }
                                Button(
                                    onClick = { onSaveSettings(tagline, predictionsEnabled, sportsEnabled.toList()) },
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = ButtonDefaults.buttonColors(containerColor = MaxPrimaryRed),
                                ) {
                                    Text("Save App Settings")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun KpiCard(label: String, value: String, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(label, style = MaterialTheme.typography.labelLarge, color = Color(0xFF5D6472))
            Spacer(modifier = Modifier.height(6.dp))
            Text(value, fontFamily = ScoreFontFamily, fontSize = 28.sp, fontWeight = FontWeight.Bold, color = MaxPrimaryRed)
        }
    }
}
