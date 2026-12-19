package com.example.ui.screens

import android.content.Intent
import androidx.activity.compose.BackHandler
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
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.GroundedMatchDetail
import com.example.data.model.LoadUiState
import com.example.data.model.MatchStatus
import com.example.data.model.SportMatch
import com.example.ui.components.CricketBallChip
import com.example.ui.components.GroundingAttributionCard
import com.example.ui.components.LivePulseBadge
import com.example.ui.components.TeamCrestBadge
import com.example.ui.theme.MaxCrimson
import com.example.ui.theme.MaxGold
import com.example.ui.theme.MaxLightBg
import com.example.ui.theme.MaxPrimaryRed
import com.example.ui.theme.ScoreFontFamily

private val DETAIL_TABS = listOf("Overview", "Scorecard", "Commentary", "Teams", "Stats")

@Composable
fun MatchDetailScreen(
    match: SportMatch,
    detailState: LoadUiState<GroundedMatchDetail>,
    predictionsEnabled: Boolean,
    virtualPointsBalance: Long,
    onBack: () -> Unit,
    onRefreshDetail: () -> Unit,
    onPlacePrediction: (String, Long) -> Unit,
    onOpenUrl: (String) -> Unit,
) {
    BackHandler(onBack = onBack)
    val context = LocalContext.current
    var activeTab by remember { mutableStateOf("Overview") }
    var pickedPoints by remember { mutableStateOf(100L) }
    val status = MatchStatus.safeParse(match.status)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaxLightBg)
            .navigationBarsPadding(),
    ) {
        // Stadium Scoreboard Hero Header
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(256.dp),
        ) {
            Image(
                painter = painterResource(id = R.drawable.img_stadium_arena),
                contentDescription = match.tournament,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            0.0f to Color(0xCC06090F),
                            0.5f to Color(0x880B0F1A),
                            1.0f to Color(0xF50B0E14),
                        )
                    ),
            )
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("match_detail_back"),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(id = R.string.cd_back),
                            tint = Color.White,
                        )
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = match.tournament.ifBlank { match.sport },
                            style = MaterialTheme.typography.titleSmall,
                            color = Color.White,
                            maxLines = 1,
                        )
                        if (match.venue.isNotBlank()) {
                            Text(
                                text = match.venue,
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.72f),
                                maxLines = 1,
                            )
                        }
                    }
                    IconButton(
                        onClick = {
                            val shareText = "${match.tournament}: ${match.teamAName} (${match.teamAScore}) vs ${match.teamBName} (${match.teamBScore}) — ${match.statusNote}"
                            val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_TEXT, shareText)
                            }
                            context.startActivity(Intent.createChooser(sendIntent, "Share Match Score"))
                        },
                        modifier = Modifier.testTag("match_detail_share"),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Share,
                            contentDescription = stringResource(id = R.string.cd_share),
                            tint = Color.White,
                        )
                    }
                }

                // Giant Scoreboard Row
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.weight(1f),
                    ) {
                        TeamCrestBadge(shortName = match.teamAShort, colorLong = match.teamAColor, size = 56.dp)
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = match.teamAShort,
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                        )
                    }

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.weight(1.4f),
                    ) {
                        if (status == MatchStatus.LIVE) {
                            LivePulseBadge()
                            Spacer(modifier = Modifier.height(4.dp))
                        }
                        val scoreDisplay = if (match.sport.equals("Cricket", ignoreCase = true)) {
                            match.teamAScore.ifBlank { "VS" }
                        } else {
                            "${match.teamAScore.ifBlank { "0" }} - ${match.teamBScore.ifBlank { "0" }}"
                        }
                        Text(
                            text = scoreDisplay,
                            fontFamily = ScoreFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 30.sp,
                            color = Color.White,
                            textAlign = TextAlign.Center,
                        )
                        val infoLine = match.timer.ifBlank {
                            match.teamAInfo.ifBlank { "${match.dateLabel} ${match.timeLabel}".trim() }
                        }
                        if (infoLine.isNotBlank()) {
                            Text(
                                text = infoLine,
                                style = MaterialTheme.typography.labelMedium,
                                color = if (status == MatchStatus.LIVE) Color(0xFF00E676) else MaxGold,
                            )
                        }
                    }

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.weight(1f),
                    ) {
                        TeamCrestBadge(shortName = match.teamBShort, colorLong = match.teamBColor, size = 56.dp)
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = match.teamBShort,
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }

                // Status bar pill
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 6.dp, vertical = 6.dp),
                    shape = RoundedCornerShape(10.dp),
                    color = MaxCrimson.copy(alpha = 0.92f),
                ) {
                    Text(
                        text = match.statusNote.ifBlank { "${match.teamAName} vs ${match.teamBName} • ${match.status}" },
                        style = MaterialTheme.typography.labelLarge,
                        color = Color.White,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    )
                }
            }
        }

        // Scrollable detail tabs
        LazyRow(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White)
                .padding(vertical = 8.dp),
            contentPadding = PaddingValues(horizontal = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items(DETAIL_TABS, key = { it }) { tab ->
                val selected = activeTab == tab
                Surface(
                    modifier = Modifier
                        .height(38.dp)
                        .clip(RoundedCornerShape(50))
                        .testTag("detail_tab_${tab.lowercase()}")
                        .clickable { activeTab = tab },
                    shape = RoundedCornerShape(50),
                    color = if (selected) MaxPrimaryRed else Color(0xFFF0F2F7),
                ) {
                    Box(
                        modifier = Modifier.padding(horizontal = 16.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = tab,
                            style = MaterialTheme.typography.labelLarge,
                            color = if (selected) Color.White else Color(0xFF424A59),
                        )
                    }
                }
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // Free Prediction Box (only if enabled by Admin and not completed)
            if (predictionsEnabled && status != MatchStatus.COMPLETED) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF151923)),
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    Icon(Icons.Filled.EmojiEvents, contentDescription = null, tint = MaxGold, modifier = Modifier.size(18.dp))
                                    Text(
                                        text = "Free Winner Prediction",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = Color.White,
                                    )
                                }
                                Text(
                                    text = "Bal: %,d P".format(virtualPointsBalance),
                                    fontFamily = ScoreFontFamily,
                                    fontSize = 11.sp,
                                    color = MaxGold,
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Virtual points only — no real money involved.",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFF9EA8BC),
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                listOf(50L, 100L, 200L).forEach { pts ->
                                    val sel = pickedPoints == pts
                                    Surface(
                                        modifier = Modifier
                                            .height(36.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                            .clickable { pickedPoints = pts },
                                        shape = RoundedCornerShape(8.dp),
                                        color = if (sel) MaxGold else Color(0xFF23293A),
                                    ) {
                                        Box(
                                            modifier = Modifier.padding(horizontal = 12.dp),
                                            contentAlignment = Alignment.Center,
                                        ) {
                                            Text(
                                                text = "$pts P",
                                                style = MaterialTheme.typography.labelMedium,
                                                color = if (sel) Color.Black else Color.White,
                                            )
                                        }
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Button(
                                    onClick = { onPlacePrediction(match.teamAShort, pickedPoints) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("predict_team_a_button"),
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(match.teamAColor)),
                                ) {
                                    Text("Pick ${match.teamAShort}")
                                }
                                Button(
                                    onClick = { onPlacePrediction(match.teamBShort, pickedPoints) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("predict_team_b_button"),
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(match.teamBColor)),
                                ) {
                                    Text("Pick ${match.teamBShort}")
                                }
                            }
                        }
                    }
                }
            }

            // Tab-specific grounded details
            when (detailState) {
                is LoadUiState.Loading -> item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                    ) {
                        Row(
                            modifier = Modifier.padding(20.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(22.dp),
                                color = MaxPrimaryRed,
                                strokeWidth = 2.5.dp,
                            )
                            Text("Loading real match scorecard, commentary & stats…")
                        }
                    }
                }
                is LoadUiState.Error -> item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFFFEBEE)),
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(
                                text = detailState.message,
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFFB71C1C),
                                modifier = Modifier.weight(1f),
                            )
                            IconButton(onClick = onRefreshDetail) {
                                Icon(Icons.Filled.Refresh, contentDescription = "Retry", tint = MaxPrimaryRed)
                            }
                        }
                    }
                }
                is LoadUiState.Success -> {
                    val detail = detailState.data
                    when (activeTab) {
                        "Overview" -> {
                            item {
                                DetailCard(title = "Match Overview") {
                                    Text(
                                        text = detail.summary.ifBlank { match.statusNote.ifBlank { "Match summary will update as play progresses." } },
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = Color(0xFF282E3A),
                                    )
                                    if (match.recentBalls.isNotEmpty()) {
                                        Spacer(modifier = Modifier.height(12.dp))
                                        Text(
                                            text = "Recent Action",
                                            style = MaterialTheme.typography.titleSmall,
                                            color = Color(0xFF14171F),
                                        )
                                        Spacer(modifier = Modifier.height(6.dp))
                                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                            match.recentBalls.forEach { ball -> CricketBallChip(ball) }
                                        }
                                    }
                                }
                            }
                        }
                        "Scorecard" -> {
                            item {
                                DetailCard(title = "Scorecard Summary") {
                                    Text(
                                        text = "${match.teamAName}: ${match.teamAScore.ifBlank { "-" }} ${match.teamAInfo}\n${match.teamBName}: ${match.teamBScore.ifBlank { "-" }} ${match.teamBInfo}",
                                        fontFamily = ScoreFontFamily,
                                        fontSize = 13.sp,
                                        color = Color(0xFF14171F),
                                    )
                                    if (detail.scorecardText.isNotBlank()) {
                                        Spacer(modifier = Modifier.height(10.dp))
                                        Text(
                                            text = detail.scorecardText,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = Color(0xFF333B4A),
                                        )
                                    }
                                }
                            }
                        }
                        "Commentary" -> {
                            item {
                                DetailCard(title = "Live Commentary & Highlights") {
                                    if (detail.commentary.isEmpty()) {
                                        Text("No commentary updates yet.", style = MaterialTheme.typography.bodyMedium)
                                    } else {
                                        detail.commentary.forEachIndexed { idx, line ->
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(vertical = 6.dp),
                                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                            ) {
                                                Surface(
                                                    color = MaxPrimaryRed,
                                                    shape = RoundedCornerShape(6.dp),
                                                ) {
                                                    Text(
                                                        text = "${idx + 1}",
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = Color.White,
                                                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                                                    )
                                                }
                                                Text(
                                                    text = line,
                                                    style = MaterialTheme.typography.bodyMedium,
                                                    color = Color(0xFF1F2430),
                                                    modifier = Modifier.weight(1f),
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                        "Teams" -> {
                            item {
                                DetailCard(title = "${match.teamAName} Lineup") {
                                    if (detail.teamALineup.isEmpty()) {
                                        Text("Official squad awaiting announcement.", style = MaterialTheme.typography.bodySmall)
                                    } else {
                                        detail.teamALineup.forEach { player ->
                                            Text("• $player", style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(vertical = 3.dp))
                                        }
                                    }
                                }
                            }
                            item {
                                DetailCard(title = "${match.teamBName} Lineup") {
                                    if (detail.teamBLineup.isEmpty()) {
                                        Text("Official squad awaiting announcement.", style = MaterialTheme.typography.bodySmall)
                                    } else {
                                        detail.teamBLineup.forEach { player ->
                                            Text("• $player", style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(vertical = 3.dp))
                                        }
                                    }
                                }
                            }
                        }
                        "Stats" -> {
                            item {
                                DetailCard(title = "Match Comparison") {
                                    if (detail.stats.isEmpty()) {
                                        Text("Detailed stats will appear once available.", style = MaterialTheme.typography.bodyMedium)
                                    } else {
                                        detail.stats.forEach { stat ->
                                            Column(modifier = Modifier.padding(vertical = 8.dp)) {
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.SpaceBetween,
                                                ) {
                                                    Text(stat.valueA, fontFamily = ScoreFontFamily, fontWeight = FontWeight.Bold, color = Color(match.teamAColor))
                                                    Text(stat.label, style = MaterialTheme.typography.labelLarge, color = Color(0xFF14171F))
                                                    Text(stat.valueB, fontFamily = ScoreFontFamily, fontWeight = FontWeight.Bold, color = Color(match.teamBColor))
                                                }
                                                Spacer(modifier = Modifier.height(6.dp))
                                                Row(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .height(8.dp)
                                                        .clip(RoundedCornerShape(50))
                                                        .background(Color(0xFFE6EAF2)),
                                                ) {
                                                    Box(
                                                        modifier = Modifier
                                                            .weight(stat.ratioA.coerceIn(0.05f, 0.95f))
                                                            .fillMaxSize()
                                                            .background(Color(match.teamAColor)),
                                                    )
                                                    Box(
                                                        modifier = Modifier
                                                            .weight((1f - stat.ratioA).coerceIn(0.05f, 0.95f))
                                                            .fillMaxSize()
                                                            .background(Color(match.teamBColor)),
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    if (detail.sources.isNotEmpty()) {
                        item {
                            GroundingAttributionCard(
                                sources = detail.sources,
                                lastUpdatedLabel = "Live match search",
                                darkStyle = false,
                                onSourceClick = onOpenUrl,
                            )
                        }
                    }
                }
                else -> {}
            }
        }
    }
}

@Composable
private fun DetailCard(
    title: String,
    content: @Composable () -> Unit,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF14171F),
            )
            Spacer(modifier = Modifier.height(8.dp))
            content()
        }
    }
}
