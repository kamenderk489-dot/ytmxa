package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.SportsScore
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
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.model.AppBanner
import com.example.data.model.GroundedSportUpdate
import com.example.data.model.GroundingSource
import com.example.data.model.LoadUiState
import com.example.data.model.MatchStatus
import com.example.data.model.SportMatch
import com.example.data.model.UserProfile
import com.example.ui.components.GroundingAttributionCard
import com.example.ui.components.LivePulseBadge
import com.example.ui.components.MatchCard
import com.example.ui.components.MaxSportsWordmark
import com.example.ui.components.PointsPill
import com.example.ui.components.sportCategoryDrawable
import com.example.ui.theme.MaxCrimson
import com.example.ui.theme.MaxDarkBurgundy
import com.example.ui.theme.MaxGold
import com.example.ui.theme.MaxLightBg
import com.example.ui.theme.MaxPrimaryRed

private val HOME_SPORT_SLIDER = listOf(
    "Cricket", "Football", "Basketball", "Baseball", "Tennis", "Kabaddi",
)

@Composable
fun HomeScreen(
    profile: UserProfile?,
    enabledSports: List<String>,
    banners: List<AppBanner>,
    matches: List<SportMatch>,
    groundedState: LoadUiState<GroundedSportUpdate>,
    sources: List<GroundingSource>,
    lastUpdatedLabel: String,
    unreadNotifs: Int,
    onSelectSport: (String) -> Unit,
    onOpenMatch: (SportMatch) -> Unit,
    onSeeAllMatches: () -> Unit,
    onRefreshLive: () -> Unit,
    onOpenNotifications: () -> Unit,
    onOpenProfile: () -> Unit,
    onOpenNews: () -> Unit,
    onOpenUrl: (String) -> Unit,
) {
    val sliderSports = HOME_SPORT_SLIDER.filter { s -> enabledSports.isEmpty() || s in enabledSports }
    val liveMatches = matches.filter { MatchStatus.safeParse(it.status) == MatchStatus.LIVE }
    val upcomingMatches = matches.filter { MatchStatus.safeParse(it.status) != MatchStatus.LIVE }

    val activeBanners = banners.filter { it.active }.ifEmpty {
        listOf(
            AppBanner(
                id = "default_today",
                title = "Today's Live Action",
                subtitle = "Real-time Cricket, Football, NBA & Tennis scores via Google Search",
                badge = "LIVE PULSE",
                ctaLabel = "Refresh Live Scores",
                sport = "All",
            ),
            AppBanner(
                id = "default_news",
                title = "Breaking Sports News",
                subtitle = "Top headlines, results & match highlights curated fresh today",
                badge = "TOP STORIES",
                ctaLabel = "Read News",
                sport = "News",
            ),
            AppBanner(
                id = "default_predict",
                title = "Free Fan Predictions",
                subtitle = "Use virtual points to predict match winners — 100% free, zero cash",
                badge = "POINTS ZONE",
                ctaLabel = "Pick Matches",
                sport = "Matches",
            ),
        )
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaxLightBg),
        contentPadding = PaddingValues(bottom = 24.dp),
    ) {
        // 1. Deep Crimson Brand Header + Photographic Sports Category Slider
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            listOf(MaxDarkBurgundy, MaxCrimson, Color(0xFFB31217))
                        ),
                        shape = RoundedCornerShape(bottomStart = 22.dp, bottomEnd = 22.dp),
                    )
                    .statusBarsPadding()
                    .padding(bottom = 16.dp),
            ) {
                Column {
                    // Header row: Avatar | MAX SPORTS | Bell | Points Pill
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("home_profile_avatar")
                                .clickable(onClick = onOpenProfile),
                            contentAlignment = Alignment.Center,
                        ) {
                            val photo = profile?.photoUrl.orEmpty()
                            if (photo.isNotBlank()) {
                                AsyncImage(
                                    model = photo,
                                    contentDescription = stringResource(id = R.string.cd_profile_avatar),
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(CircleShape)
                                        .border(2.dp, MaxGold, CircleShape),
                                )
                            } else {
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(CircleShape)
                                        .background(Color.White.copy(alpha = 0.2f))
                                        .border(2.dp, MaxGold, CircleShape),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text(
                                        text = (profile?.displayName?.firstOrNull() ?: 'M').uppercaseChar().toString(),
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 16.sp,
                                    )
                                }
                            }
                        }

                        MaxSportsWordmark(compact = true)

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(contentAlignment = Alignment.TopEnd) {
                                IconButton(
                                    onClick = onOpenNotifications,
                                    modifier = Modifier.testTag("home_notifications_button"),
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Notifications,
                                        contentDescription = stringResource(id = R.string.cd_notifications),
                                        tint = Color.White,
                                    )
                                }
                                if (unreadNotifs > 0) {
                                    Box(
                                        modifier = Modifier
                                            .padding(top = 8.dp, end = 8.dp)
                                            .size(16.dp)
                                            .clip(CircleShape)
                                            .background(MaxGold),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Text(
                                            text = unreadNotifs.coerceAtMost(9).toString(),
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = Color.Black,
                                        )
                                    }
                                }
                            }
                            PointsPill(
                                points = profile?.virtualPoints ?: 1250L,
                                onClick = onOpenProfile,
                            )
                        }
                    }

                    // Sports Category Photographic Slider
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 14.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        items(sliderSports, key = { it }) { sport ->
                            Box(
                                modifier = Modifier
                                    .width(74.dp)
                                    .height(94.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .border(1.dp, Color.White.copy(alpha = 0.28f), RoundedCornerShape(12.dp))
                                    .testTag("sport_slider_$sport")
                                    .clickable { onSelectSport(sport) },
                            ) {
                                Image(
                                    painter = painterResource(id = sportCategoryDrawable(sport)),
                                    contentDescription = sport,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize(),
                                )
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(
                                            Brush.verticalGradient(
                                                0.45f to Color.Transparent,
                                                1.0f to Color.Black.copy(alpha = 0.85f),
                                            )
                                        ),
                                )
                                Text(
                                    text = sport,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White,
                                    maxLines = 1,
                                    modifier = Modifier
                                        .align(Alignment.BottomCenter)
                                        .padding(bottom = 7.dp, start = 4.dp, end = 4.dp),
                                )
                            }
                        }
                    }
                }
            }
        }

        // 2. Promotional Banner Carousel
        item {
            Spacer(modifier = Modifier.height(14.dp))
            val pagerState = rememberPagerState(pageCount = { activeBanners.size })
            HorizontalPager(
                state = pagerState,
                contentPadding = PaddingValues(horizontal = 14.dp),
                pageSpacing = 10.dp,
            ) { page ->
                val banner = activeBanners[page]
                val bgRes = if (page % 2 == 0) R.drawable.img_featured_clash else R.drawable.img_stadium_arena
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(148.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .clickable {
                            when (banner.sport) {
                                "News" -> onOpenNews()
                                "Matches" -> onSeeAllMatches()
                                else -> onRefreshLive()
                            }
                        },
                ) {
                    Image(
                        painter = painterResource(id = bgRes),
                        contentDescription = banner.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.horizontalGradient(
                                    0.0f to Color(0xE60B0E14),
                                    0.65f to Color(0x881A0406),
                                    1.0f to Color.Transparent,
                                )
                            ),
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Surface(
                            color = MaxPrimaryRed,
                            shape = RoundedCornerShape(6.dp),
                        ) {
                            Text(
                                text = banner.badge.ifBlank { "FEATURED" },
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                            )
                        }
                        Column(modifier = Modifier.fillMaxWidth(0.75f)) {
                            Text(
                                text = banner.title,
                                style = MaterialTheme.typography.headlineMedium,
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = banner.subtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.85f),
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        Surface(
                            color = MaxGold,
                            shape = RoundedCornerShape(50),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = banner.ctaLabel.ifBlank { "Explore" },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color(0xFF2B1B00),
                                    fontWeight = FontWeight.ExtraBold,
                                )
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                    contentDescription = null,
                                    tint = Color(0xFF2B1B00),
                                    modifier = Modifier.size(14.dp),
                                )
                            }
                        }
                    }
                }
            }
            // Pager dots
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp),
                horizontalArrangement = Arrangement.Center,
            ) {
                repeat(activeBanners.size) { i ->
                    Box(
                        modifier = Modifier
                            .padding(horizontal = 3.dp)
                            .height(6.dp)
                            .width(if (pagerState.currentPage == i) 18.dp else 6.dp)
                            .clip(CircleShape)
                            .background(if (pagerState.currentPage == i) MaxPrimaryRed else Color(0xFFC8CDD8)),
                    )
                }
            }
        }

        // 3. Live Search Grounding Status / Error Card
        item {
            Spacer(modifier = Modifier.height(12.dp))
            Box(modifier = Modifier.padding(horizontal = 14.dp)) {
                when (groundedState) {
                    is LoadUiState.Loading -> Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        color = Color.White,
                        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE3E6EE)),
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                color = MaxPrimaryRed,
                                strokeWidth = 2.5.dp,
                            )
                            Column {
                                Text(
                                    text = "Fetching real-time sports scores…",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = Color(0xFF14171F),
                                )
                                Text(
                                    text = stringResource(id = R.string.search_grounding_label),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color(0xFF5D6472),
                                )
                            }
                        }
                    }
                    is LoadUiState.Error -> Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        color = Color(0xFFFFEBEE),
                        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFEF9A9A)),
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(
                                text = groundedState.message,
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFFB71C1C),
                                modifier = Modifier.weight(1f),
                            )
                            TextButton(onClick = onRefreshLive) {
                                Text("Retry", color = MaxPrimaryRed, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                    is LoadUiState.Success -> Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        color = Color(0xFF131722),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.AutoAwesome,
                                contentDescription = null,
                                tint = MaxGold,
                                modifier = Modifier.size(18.dp),
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = groundedState.data.headline,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = Color.White,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    text = "Updated ${groundedState.data.fetchedAtLabel} • Live Search",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color(0xFF9EA8BC),
                                )
                            }
                            IconButton(
                                onClick = onRefreshLive,
                                modifier = Modifier.testTag("home_refresh_live_button"),
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Refresh,
                                    contentDescription = stringResource(id = R.string.refresh_live_scores),
                                    tint = MaxGold,
                                )
                            }
                        }
                    }
                    else -> {}
                }
            }
        }

        // 4. Live Now Carousel (if any live matches)
        if (liveMatches.isNotEmpty()) {
            item {
                SectionHeaderRow(
                    title = "Live Now",
                    badge = { LivePulseBadge(label = "${liveMatches.size} LIVE") },
                    onSeeAll = onSeeAllMatches,
                )
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 14.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    items(liveMatches, key = { "live_${it.id}_${it.teamAShort}" }) { match ->
                        Box(modifier = Modifier.width(305.dp)) {
                            MatchCard(
                                match = match,
                                darkStyle = false,
                                onClick = { onOpenMatch(match) },
                            )
                        }
                    }
                }
            }
        }

        // 5. Upcoming & Recent Matches List
        item {
            SectionHeaderRow(
                title = stringResource(id = R.string.upcoming_matches),
                onSeeAll = onSeeAllMatches,
            )
        }

        if (upcomingMatches.isEmpty() && liveMatches.isEmpty() && groundedState !is LoadUiState.Loading) {
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Icon(
                            imageVector = Icons.Filled.SportsScore,
                            contentDescription = null,
                            tint = MaxPrimaryRed,
                            modifier = Modifier.size(38.dp),
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "No matches loaded yet",
                            style = MaterialTheme.typography.titleMedium,
                            color = Color(0xFF14171F),
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Tap below to fetch real live scores and upcoming fixtures via Google Search.",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFF5D6472),
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Button(
                            onClick = onRefreshLive,
                            colors = ButtonDefaults.buttonColors(containerColor = MaxPrimaryRed),
                        ) {
                            Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(stringResource(id = R.string.refresh_live_scores))
                        }
                    }
                }
            }
        } else {
            items(upcomingMatches.take(6), key = { "home_${it.id}_${it.teamAShort}_${it.teamBShort}" }) { match ->
                Box(modifier = Modifier.padding(horizontal = 14.dp, vertical = 5.dp)) {
                    MatchCard(
                        match = match,
                        darkStyle = false,
                        onClick = { onOpenMatch(match) },
                    )
                }
            }
        }

        // 6. Grounding attribution sources
        if (sources.isNotEmpty()) {
            item {
                Box(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
                    GroundingAttributionCard(
                        sources = sources,
                        lastUpdatedLabel = lastUpdatedLabel,
                        darkStyle = false,
                        onSourceClick = onOpenUrl,
                    )
                }
            }
        }

        // 7. Virtual points disclaimer card
        item {
            Spacer(modifier = Modifier.height(4.dp))
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp),
                shape = RoundedCornerShape(12.dp),
                color = Color(0xFFFFF8E1),
                border = androidx.compose.foundation.BorderStroke(1.dp, MaxGold.copy(alpha = 0.55f)),
            ) {
                Text(
                    text = stringResource(id = R.string.virtual_points_note),
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFF5D4000),
                    modifier = Modifier.padding(12.dp),
                )
            }
        }
    }
}

@Composable
private fun SectionHeaderRow(
    title: String,
    badge: (@Composable () -> Unit)? = null,
    onSeeAll: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 14.dp, end = 6.dp, top = 16.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = Color(0xFF14171F),
            )
            badge?.invoke()
        }
        TextButton(onClick = onSeeAll) {
            Text(
                text = "See All",
                style = MaterialTheme.typography.labelLarge,
                color = MaxPrimaryRed,
            )
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = MaxPrimaryRed,
                modifier = Modifier.size(16.dp),
            )
        }
    }
}
