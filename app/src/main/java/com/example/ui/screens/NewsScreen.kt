package com.example.ui.screens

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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Newspaper
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.GroundedSportUpdate
import com.example.data.model.GroundingSource
import com.example.data.model.LoadUiState
import com.example.data.model.NewsItem
import com.example.ui.components.GroundingAttributionCard
import com.example.ui.components.sportCategoryDrawable
import com.example.ui.theme.MaxCrimson
import com.example.ui.theme.MaxDarkBurgundy
import com.example.ui.theme.MaxGold
import com.example.ui.theme.MaxLightBg
import com.example.ui.theme.MaxPrimaryRed

private val NEWS_TABS = listOf("All", "Cricket", "Football", "Basketball", "Tennis", "Others")

@Composable
fun NewsScreen(
    newsItems: List<NewsItem>,
    groundedState: LoadUiState<GroundedSportUpdate>,
    sources: List<GroundingSource>,
    lastUpdatedLabel: String,
    onRefreshNews: () -> Unit,
    onOpenUrl: (String) -> Unit,
) {
    var activeFilter by remember { mutableStateOf("All") }
    var selectedArticle by remember { mutableStateOf<NewsItem?>(null) }

    val filtered = remember(newsItems, activeFilter) {
        when (activeFilter) {
            "All" -> newsItems
            "Others" -> newsItems.filter {
                it.sport !in listOf("Cricket", "Football", "Basketball", "Tennis")
            }
            else -> newsItems.filter { it.sport.equals(activeFilter, ignoreCase = true) }
        }
    }

    val featured = filtered.firstOrNull()
    val rest = if (filtered.size > 1) filtered.drop(1) else emptyList()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaxLightBg),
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
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = stringResource(id = R.string.sports_news),
                    style = MaterialTheme.typography.headlineMedium,
                    color = Color.White,
                )
                IconButton(
                    onClick = onRefreshNews,
                    modifier = Modifier.testTag("news_refresh_button"),
                ) {
                    Icon(
                        imageVector = Icons.Filled.Refresh,
                        contentDescription = "Refresh sports news",
                        tint = MaxGold,
                    )
                }
            }
            LazyRow(
                contentPadding = PaddingValues(horizontal = 14.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(NEWS_TABS, key = { it }) { tab ->
                    FilterChip(
                        selected = activeFilter == tab,
                        onClick = { activeFilter = tab },
                        label = { Text(tab) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaxGold,
                            selectedLabelColor = Color(0xFF211600),
                            containerColor = Color.White.copy(alpha = 0.14f),
                            labelColor = Color.White,
                        ),
                        border = null,
                    )
                }
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (groundedState is LoadUiState.Loading) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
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
                            Text("Fetching breaking sports headlines…")
                        }
                    }
                }
            }

            if (featured == null && groundedState !is LoadUiState.Loading) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(26.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Icon(Icons.Filled.Newspaper, contentDescription = null, tint = MaxPrimaryRed, modifier = Modifier.size(38.dp))
                            Spacer(modifier = Modifier.height(8.dp))
                            Text("No news stories in $activeFilter yet", style = MaterialTheme.typography.titleMedium)
                            Spacer(modifier = Modifier.height(6.dp))
                            Button(
                                onClick = onRefreshNews,
                                colors = ButtonDefaults.buttonColors(containerColor = MaxPrimaryRed),
                            ) {
                                Text("Load Latest News")
                            }
                        }
                    }
                }
            }

            if (featured != null) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(216.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .testTag("featured_news_card")
                            .clickable { selectedArticle = featured },
                    ) {
                        Image(
                            painter = painterResource(
                                id = if (featured.sport.equals("Cricket", ignoreCase = true)) {
                                    R.drawable.img_featured_clash
                                } else {
                                    sportCategoryDrawable(featured.sport)
                                }
                            ),
                            contentDescription = featured.title,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize(),
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        0.2f to Color.Transparent,
                                        1.0f to Color.Black.copy(alpha = 0.92f),
                                    )
                                ),
                        )
                        Surface(
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .padding(12.dp),
                            shape = RoundedCornerShape(6.dp),
                            color = MaxPrimaryRed,
                        ) {
                            Text(
                                text = featured.highlightTag.ifBlank { "BREAKING" }.uppercase(),
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            )
                        }
                        if (featured.videoHighlight) {
                            Icon(
                                imageVector = Icons.Filled.PlayCircle,
                                contentDescription = "Highlight video",
                                tint = Color.White.copy(alpha = 0.9f),
                                modifier = Modifier
                                    .align(Alignment.Center)
                                    .size(52.dp),
                            )
                        }
                        Column(
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(14.dp),
                        ) {
                            Text(
                                text = featured.title,
                                style = MaterialTheme.typography.headlineMedium,
                                color = Color.White,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "${featured.source} • ${featured.publishedLabel}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaxGold,
                            )
                        }
                    }
                }
            }

            items(rest, key = { "${it.id}_${it.title.take(16)}" }) { article ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { selectedArticle = article },
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            modifier = Modifier
                                .width(104.dp)
                                .height(80.dp)
                                .clip(RoundedCornerShape(10.dp)),
                        ) {
                            Image(
                                painter = painterResource(id = sportCategoryDrawable(article.sport)),
                                contentDescription = article.sport,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize(),
                            )
                            if (article.videoHighlight) {
                                Icon(
                                    imageVector = Icons.Filled.PlayCircle,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier
                                        .align(Alignment.Center)
                                        .size(28.dp),
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Surface(
                                    color = Color(0xFFFFE5E5),
                                    shape = RoundedCornerShape(4.dp),
                                ) {
                                    Text(
                                        text = article.sport.uppercase(),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaxPrimaryRed,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                    )
                                }
                                Text(
                                    text = article.publishedLabel,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color(0xFF70788A),
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = article.title,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF14171F),
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = article.source,
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFF5D6472),
                                maxLines = 1,
                            )
                        }
                    }
                }
            }

            if (sources.isNotEmpty()) {
                item {
                    GroundingAttributionCard(
                        sources = sources,
                        lastUpdatedLabel = lastUpdatedLabel,
                        darkStyle = false,
                        onSourceClick = onOpenUrl,
                    )
                }
            }
        }
    }

    selectedArticle?.let { article ->
        AlertDialog(
            onDismissRequest = { selectedArticle = null },
            title = { Text(article.title, style = MaterialTheme.typography.titleLarge) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "${article.sport} • ${article.source} • ${article.publishedLabel}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaxPrimaryRed,
                    )
                    Text(text = article.summary, style = MaterialTheme.typography.bodyMedium)
                }
            },
            confirmButton = {
                TextButton(onClick = { selectedArticle = null }) {
                    Text("Close", color = MaxPrimaryRed)
                }
            },
        )
    }
}
