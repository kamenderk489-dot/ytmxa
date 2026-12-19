package com.example.data.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

const val ADMIN_BOOTSTRAP_EMAIL = "ashukr579@gmail.com"

val ALL_SPORTS = listOf(
    "Cricket",
    "Football",
    "Basketball",
    "Baseball",
    "Tennis",
    "Kabaddi",
    "Handball",
)

enum class MatchStatus(val wire: String) {
    LIVE("LIVE"),
    UPCOMING("UPCOMING"),
    COMPLETED("COMPLETED");

    companion object {
        fun safeParse(raw: String?): MatchStatus =
            entries.firstOrNull { it.wire.equals(raw, ignoreCase = true) } ?: UPCOMING
    }
}

enum class PredictionStatus(val wire: String) {
    PENDING("PENDING"),
    WON("WON"),
    LOST("LOST");

    companion object {
        fun safeParse(raw: String?): PredictionStatus =
            entries.firstOrNull { it.wire.equals(raw, ignoreCase = true) } ?: PENDING
    }
}

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "",
    val email: String = "",
    val photoUrl: String = "",
    val virtualPoints: Long = 1250L,
    val favouriteTeams: List<String> = emptyList(),
    val favouriteSports: List<String> = emptyList(),
    val blocked: Boolean = false,
    val role: String = "user",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class SportMatch(
    @DocumentId val id: String = "",
    val tournament: String = "",
    val sport: String = "Cricket",
    val teamAName: String = "",
    val teamAShort: String = "",
    val teamAColor: Long = 0xFF1565C0L,
    val teamAScore: String = "",
    val teamAInfo: String = "",
    val teamBName: String = "",
    val teamBShort: String = "",
    val teamBColor: Long = 0xFFD32F2FL,
    val teamBScore: String = "",
    val teamBInfo: String = "",
    val status: String = MatchStatus.UPCOMING.wire,
    val statusNote: String = "",
    val dateLabel: String = "",
    val timeLabel: String = "",
    val countdown: String = "",
    val venue: String = "",
    val timer: String = "",
    val recentBalls: List<String> = emptyList(),
    val createdBy: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class NewsItem(
    @DocumentId val id: String = "",
    val title: String = "",
    val summary: String = "",
    val sport: String = "Cricket",
    val source: String = "MAX SPORTS Wire",
    val publishedLabel: String = "Just now",
    val highlightTag: String = "Update",
    val videoHighlight: Boolean = false,
    val createdBy: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class Prediction(
    @DocumentId val id: String = "",
    val userId: String = "",
    val matchId: String = "",
    val matchLabel: String = "",
    val pickedTeam: String = "",
    val pointsWagered: Long = 50L,
    val status: String = PredictionStatus.PENDING.wire,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class AppNotification(
    @DocumentId val id: String = "",
    val title: String = "",
    val body: String = "",
    val type: String = "score",
    val read: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class AppBanner(
    @DocumentId val id: String = "",
    val title: String = "",
    val subtitle: String = "",
    val badge: String = "FEATURED",
    val ctaLabel: String = "View Details",
    val sport: String = "Cricket",
    val active: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class AppSettingsConfig(
    @DocumentId val id: String = "",
    val appTagline: String = "WATCH. PLAY. FOLLOW.",
    val predictionsEnabled: Boolean = true,
    val sportsEnabled: List<String> = ALL_SPORTS,
    val apiProviderNote: String = "Google Search Grounding via Firebase AI Logic",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class AdminLog(
    @DocumentId val id: String = "",
    val adminUid: String = "",
    val action: String = "",
    val target: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
)

data class GroundingSource(
    val title: String,
    val uri: String,
)

data class GroundedSportUpdate(
    val sport: String,
    val headline: String,
    val liveScoresSummary: String,
    val matches: List<SportMatch>,
    val newsItems: List<NewsItem>,
    val sources: List<GroundingSource>,
    val searchQueries: List<String>,
    val fetchedAtLabel: String,
)

data class GroundedMatchDetail(
    val summary: String,
    val scorecardText: String,
    val commentary: List<String>,
    val stats: List<StatComparison>,
    val teamALineup: List<String>,
    val teamBLineup: List<String>,
    val sources: List<GroundingSource>,
)

data class StatComparison(
    val label: String,
    val valueA: String,
    val valueB: String,
    val ratioA: Float,
)

sealed interface LoadUiState<out T> {
    data object Idle : LoadUiState<Nothing>
    data object Loading : LoadUiState<Nothing>
    data class Success<T>(val data: T) : LoadUiState<T>
    data class Error(val message: String) : LoadUiState<Nothing>
}
