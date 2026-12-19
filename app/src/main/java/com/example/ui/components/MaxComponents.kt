package com.example.ui.components

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.GroundingSource
import com.example.data.model.MatchStatus
import com.example.data.model.SportMatch
import com.example.ui.theme.BallDot
import com.example.ui.theme.BallFour
import com.example.ui.theme.BallRun
import com.example.ui.theme.BallSix
import com.example.ui.theme.BallWicket
import com.example.ui.theme.DisplayFontFamily
import com.example.ui.theme.MaxGold
import com.example.ui.theme.MaxLivePulse
import com.example.ui.theme.MaxPrimaryRed
import com.example.ui.theme.ScoreFontFamily

@Composable
fun MaxSportsWordmark(
    modifier: Modifier = Modifier,
    compact: Boolean = false,
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Icon(
            imageVector = Icons.Filled.EmojiEvents,
            contentDescription = null,
            tint = MaxGold,
            modifier = Modifier.size(if (compact) 14.dp else 22.dp),
        )
        Text(
            text = "MAX",
            fontFamily = DisplayFontFamily,
            fontWeight = FontWeight.ExtraBold,
            fontStyle = FontStyle.Italic,
            fontSize = if (compact) 21.sp else 46.sp,
            lineHeight = if (compact) 18.sp else 40.sp,
            color = Color.White,
            letterSpacing = 1.sp,
        )
        Text(
            text = "SPORTS",
            fontFamily = DisplayFontFamily,
            fontWeight = FontWeight.ExtraBold,
            fontStyle = FontStyle.Italic,
            fontSize = if (compact) 14.sp else 30.sp,
            lineHeight = if (compact) 13.sp else 26.sp,
            color = MaxGold,
            letterSpacing = 1.5.sp,
        )
    }
}

@Composable
fun LivePulseBadge(
    label: String = "LIVE",
    modifier: Modifier = Modifier,
) {
    val transition = rememberInfiniteTransition(label = "live_pulse")
    val alpha by transition.animateFloat(
        initialValue = 1f,
        targetValue = 0.25f,
        animationSpec = infiniteRepeatable(
            animation = tween(700),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "pulse_alpha",
    )
    Surface(
        modifier = modifier,
        color = MaxPrimaryRed,
        shape = RoundedCornerShape(6.dp),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .alpha(alpha)
                    .clip(CircleShape)
                    .background(Color.White),
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = Color.White,
            )
        }
    }
}

@Composable
fun TeamCrestBadge(
    shortName: String,
    colorLong: Long,
    size: Dp = 42.dp,
    modifier: Modifier = Modifier,
) {
    val baseColor = Color(colorLong)
    val darker = Color(
        red = (baseColor.red * 0.65f).coerceIn(0f, 1f),
        green = (baseColor.green * 0.65f).coerceIn(0f, 1f),
        blue = (baseColor.blue * 0.65f).coerceIn(0f, 1f),
    )
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(Brush.linearGradient(listOf(baseColor, darker)))
            .border(2.dp, Color.White.copy(alpha = 0.85f), CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = shortName.take(3).uppercase(),
            fontFamily = DisplayFontFamily,
            fontWeight = FontWeight.ExtraBold,
            fontSize = (size.value * 0.34f).sp,
            color = Color.White,
            maxLines = 1,
        )
    }
}

@Composable
fun PointsPill(
    points: Long,
    onClick: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier
            .testTag("points_balance_pill")
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(50),
        color = Color.Black.copy(alpha = 0.35f),
        border = androidx.compose.foundation.BorderStroke(1.dp, MaxGold.copy(alpha = 0.7f)),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            Text(
                text = "%,d".format(points),
                fontFamily = ScoreFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp,
                color = Color.White,
            )
            Box(
                modifier = Modifier
                    .size(16.dp)
                    .clip(CircleShape)
                    .background(MaxGold),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "P",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color(0xFF3E2700),
                )
            }
        }
    }
}

@Composable
fun MatchCard(
    match: SportMatch,
    darkStyle: Boolean = false,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val status = MatchStatus.safeParse(match.status)
    val bgColor = if (darkStyle) MaterialTheme.colorScheme.surface else Color.White
    val borderColor = if (darkStyle) MaterialTheme.colorScheme.outline else Color(0xFFE3E6EE)
    val primaryText = if (darkStyle) MaterialTheme.colorScheme.onSurface else Color(0xFF14171F)
    val secondaryText = if (darkStyle) MaterialTheme.colorScheme.onSurfaceVariant else Color(0xFF5D6472)

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("match_card_${match.teamAShort}_${match.teamBShort}")
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = bgColor),
        elevation = CardDefaults.cardElevation(defaultElevation = if (darkStyle) 2.dp else 3.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, borderColor),
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            // Top bar: Status + Tournament + chevron
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    when (status) {
                        MatchStatus.LIVE -> LivePulseBadge()
                        MatchStatus.UPCOMING -> Surface(
                            color = if (darkStyle) Color(0xFF1E3A5F) else Color(0xFFE3F2FD),
                            shape = RoundedCornerShape(6.dp),
                        ) {
                            Text(
                                text = "UPCOMING",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (darkStyle) Color(0xFF90CAF9) else Color(0xFF1565C0),
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                            )
                        }
                        MatchStatus.COMPLETED -> Surface(
                            color = if (darkStyle) Color(0xFF2B3242) else Color(0xFFECEFF1),
                            shape = RoundedCornerShape(6.dp),
                        ) {
                            Text(
                                text = "FINAL",
                                style = MaterialTheme.typography.labelSmall,
                                color = secondaryText,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                            )
                        }
                    }
                    Text(
                        text = match.tournament.ifBlank { match.sport },
                        style = MaterialTheme.typography.labelMedium,
                        color = secondaryText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = null,
                    tint = secondaryText,
                    modifier = Modifier.size(20.dp),
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Middle: Team A - Center Score/Countdown - Team B
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                // Team A
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    TeamCrestBadge(shortName = match.teamAShort, colorLong = match.teamAColor, size = 40.dp)
                    Column {
                        Text(
                            text = match.teamAShort,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = primaryText,
                            maxLines = 1,
                        )
                        Text(
                            text = match.teamAName,
                            style = MaterialTheme.typography.bodySmall,
                            color = secondaryText,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }

                // Center score or countdown
                Column(
                    modifier = Modifier.padding(horizontal = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    if (status == MatchStatus.UPCOMING && match.teamAScore.isBlank() && match.teamBScore.isBlank()) {
                        Text(
                            text = match.countdown.ifBlank { match.dateLabel.ifBlank { "SOON" } },
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaxPrimaryRed,
                            textAlign = TextAlign.Center,
                        )
                        if (match.timeLabel.isNotBlank()) {
                            Text(
                                text = match.timeLabel,
                                style = MaterialTheme.typography.bodySmall,
                                color = secondaryText,
                                textAlign = TextAlign.Center,
                            )
                        }
                    } else {
                        val scoreText = if (match.sport.equals("Cricket", ignoreCase = true)) {
                            match.teamAScore.ifBlank { "-" }
                        } else {
                            "${match.teamAScore.ifBlank { "0" }} - ${match.teamBScore.ifBlank { "0" }}"
                        }
                        Text(
                            text = scoreText,
                            fontFamily = ScoreFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                            color = primaryText,
                            textAlign = TextAlign.Center,
                        )
                        val sub = match.timer.ifBlank { match.teamAInfo.ifBlank { match.countdown } }
                        if (sub.isNotBlank()) {
                            Text(
                                text = sub,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (status == MatchStatus.LIVE) Color(0xFF00C853) else secondaryText,
                                textAlign = TextAlign.Center,
                            )
                        }
                    }
                }

                // Team B
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.End,
                ) {
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = match.teamBShort,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = primaryText,
                            maxLines = 1,
                        )
                        Text(
                            text = match.teamBName,
                            style = MaterialTheme.typography.bodySmall,
                            color = secondaryText,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            textAlign = TextAlign.End,
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    TeamCrestBadge(shortName = match.teamBShort, colorLong = match.teamBColor, size = 40.dp)
                }
            }

            if (match.statusNote.isNotBlank() || match.venue.isNotBlank()) {
                Spacer(modifier = Modifier.height(10.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(1.dp)
                        .background(borderColor),
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    if (match.statusNote.isNotBlank()) {
                        Text(
                            text = match.statusNote,
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.SemiBold,
                            color = if (status == MatchStatus.LIVE) MaxLivePulse else secondaryText,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f),
                        )
                    } else if (match.venue.isNotBlank()) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp),
                            modifier = Modifier.weight(1f),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.LocationOn,
                                contentDescription = null,
                                tint = secondaryText,
                                modifier = Modifier.size(13.dp),
                            )
                            Text(
                                text = match.venue,
                                style = MaterialTheme.typography.bodySmall,
                                color = secondaryText,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                    if (match.dateLabel.isNotBlank() && status != MatchStatus.LIVE) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Schedule,
                                contentDescription = null,
                                tint = secondaryText,
                                modifier = Modifier.size(12.dp),
                            )
                            Text(
                                text = match.dateLabel,
                                style = MaterialTheme.typography.labelSmall,
                                color = secondaryText,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun CricketBallChip(label: String, modifier: Modifier = Modifier) {
    val bg = when (label.uppercase()) {
        "6" -> BallSix
        "4" -> BallFour
        "W" -> BallWicket
        "0" -> BallDot
        else -> BallRun
    }
    Box(
        modifier = modifier
            .size(28.dp)
            .clip(CircleShape)
            .background(bg),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label.uppercase(),
            fontFamily = ScoreFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 11.sp,
            color = Color.White,
        )
    }
}

@Composable
fun GroundingAttributionCard(
    sources: List<GroundingSource>,
    lastUpdatedLabel: String,
    darkStyle: Boolean = false,
    onSourceClick: (String) -> Unit,
) {
    if (sources.isEmpty() && lastUpdatedLabel.isBlank()) return
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = if (darkStyle) MaterialTheme.colorScheme.surfaceVariant else Color(0xFFEDF2FA),
        border = androidx.compose.foundation.BorderStroke(
            1.dp,
            if (darkStyle) MaterialTheme.colorScheme.outline else Color(0xFFD0DCEB),
        ),
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Icon(
                    imageVector = Icons.Filled.Verified,
                    contentDescription = null,
                    tint = Color(0xFF1976D2),
                    modifier = Modifier.size(15.dp),
                )
                Text(
                    text = buildString {
                        append("Grounded with Google Search")
                        if (lastUpdatedLabel.isNotBlank()) append(" • Updated $lastUpdatedLabel")
                    },
                    style = MaterialTheme.typography.labelMedium,
                    color = if (darkStyle) MaterialTheme.colorScheme.onSurface else Color(0xFF16335B),
                )
            }
            if (sources.isNotEmpty()) {
                Spacer(modifier = Modifier.height(6.dp))
                sources.take(3).forEach { src ->
                    Text(
                        text = "↗ ${src.title}",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFF1976D2),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onSourceClick(src.uri) }
                            .padding(vertical = 2.dp),
                    )
                }
            }
        }
    }
}
