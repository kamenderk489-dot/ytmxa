package com.example.data.repository

import android.util.Log
import com.example.data.model.GroundedMatchDetail
import com.example.data.model.GroundedSportUpdate
import com.example.data.model.GroundingSource
import com.example.data.model.MatchStatus
import com.example.data.model.NewsItem
import com.example.data.model.SportMatch
import com.example.data.model.StatComparison
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.GenerateContentResponse
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.Tool
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private const val TAG = "LiveSportsGrounding"
private const val PRIMARY_TIMEOUT_MS = 28_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded",
)

class LiveSportsGroundingService {

    private fun createGroundedModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            tools = listOf(Tool.googleSearch()),
            generationConfig = generationConfig {
                maxOutputTokens = 4096
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            }
        )

    private val primaryModel by lazy {
        createGroundedModel(modelName = "gemini-4-hydrogen", level = ThinkingLevel.LOW)
    }

    private val fallbackModel by lazy {
        createGroundedModel(modelName = "gemini-3.5-flash-lite", level = ThinkingLevel.MINIMAL)
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) return true
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { it in message }
        }
        return false
    }

    private suspend fun <T> runWithFallback(block: suspend (GenerativeModel) -> T): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primaryModel) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary grounded model timed out; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) throw e
            Log.w(TAG, "Primary grounded model hit transient failure; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallbackModel) }
    }

    private fun extractJsonObject(raw: String): JSONObject {
        val trimmed = raw.trim()
        val cleaned = if (trimmed.startsWith("```")) {
            trimmed
                .removePrefix("```json")
                .removePrefix("```JSON")
                .removePrefix("```")
                .removeSuffix("```")
                .trim()
        } else {
            trimmed
        }
        val start = cleaned.indexOf('{')
        val end = cleaned.lastIndexOf('}')
        if (start >= 0 && end > start) {
            return JSONObject(cleaned.substring(start, end + 1))
        }
        throw IllegalStateException("Live sports feed returned an unreadable format. Please tap refresh.")
    }

    private fun extractGroundingMeta(response: GenerateContentResponse): Pair<List<GroundingSource>, List<String>> {
        val metadata = response.candidates.firstOrNull()?.groundingMetadata
        val sources = metadata?.groundingChunks
            ?.mapNotNull { it.web }
            ?.mapNotNull { web ->
                val uri = web.uri ?: return@mapNotNull null
                val title = web.title?.takeIf { it.isNotBlank() } ?: uri
                GroundingSource(title = title, uri = uri)
            }
            ?.distinctBy { it.uri }
            ?.take(8)
            .orEmpty()
        val queries = metadata?.webSearchQueries?.take(5).orEmpty()
        return sources to queries
    }

    suspend fun fetchLiveSportsAndNews(sportFilter: String = "All"): Result<GroundedSportUpdate> {
        val today = SimpleDateFormat("MMMM d, yyyy", Locale.US).format(Date())
        val scopeDesc = if (sportFilter.equals("All", ignoreCase = true)) {
            "Cricket, Football (Premier League / La Liga / Champions League), Basketball (NBA), Tennis, and Kabaddi"
        } else {
            sportFilter
        }
        val prompt = """
            Today is $today. Search Google for REAL, UP-TO-DATE live scores, recent completed results, upcoming matches, and breaking sports news across: $scopeDesc.
            Do NOT invent fake scores or fake matches. Only report real matches and news found in Google Search.
            Return ONLY valid JSON matching this exact structure (no markdown commentary outside JSON):
            {
              "headline": "Short crisp headline summarizing today's biggest live sports moment",
              "liveScoresSummary": "2-sentence overview of today's action",
              "matches": [
                {
                  "id": "unique_snake_id",
                  "tournament": "Tournament or league name",
                  "sport": "Cricket|Football|Basketball|Baseball|Tennis|Kabaddi|Handball",
                  "teamAName": "Full team name",
                  "teamAShort": "3-letter code",
                  "teamAColorHex": "#1565C0",
                  "teamAScore": "Real score or empty string if upcoming",
                  "teamAInfo": "Overs or info e.g. 18.2 ov or empty",
                  "teamBName": "Full team name",
                  "teamBShort": "3-letter code",
                  "teamBColorHex": "#D32F2F",
                  "teamBScore": "Real score or Yet to bat or empty",
                  "teamBInfo": "Overs or info",
                  "status": "LIVE|UPCOMING|COMPLETED",
                  "statusNote": "Concise match situation or result",
                  "dateLabel": "Today / Tomorrow / Date",
                  "timeLabel": "Local match time e.g. 7:30 PM",
                  "countdown": "LIVE or e.g. 6h 20m or FT",
                  "venue": "Stadium name",
                  "timer": "e.g. 68' or Q3 04:12 or 18.2 ov",
                  "recentBalls": ["1","4","0","6","W"]
                }
              ],
              "news": [
                {
                  "id": "unique_news_id",
                  "title": "Real headline from today or this week",
                  "summary": "2 concise factual sentences",
                  "sport": "Cricket|Football|Basketball|Tennis|Baseball|Kabaddi",
                  "source": "Publisher name",
                  "publishedLabel": "e.g. 2h ago or Today",
                  "highlightTag": "Breaking|Result|Transfer|Highlight",
                  "videoHighlight": false
                }
              ]
            }
            Include up to 8 real matches (mix of LIVE, UPCOMING, and COMPLETED) and up to 6 real news items.
        """.trimIndent()

        return try {
            val response = runWithFallback { model -> model.generateContent(prompt) }
            val text = response.text
            if (text.isNullOrBlank()) {
                return Result.failure(IllegalStateException("Live search returned no sports updates."))
            }
            val json = extractJsonObject(text)
            val (sources, queries) = extractGroundingMeta(response)

            val matchesArr = json.optJSONArray("matches") ?: JSONArray()
            val matches = (0 until matchesArr.length()).mapNotNull { i ->
                val obj = matchesArr.optJSONObject(i) ?: return@mapNotNull null
                val rawId = obj.optString("id", "live_${sportFilter.lowercase()}_$i")
                    .replace(Regex("[^a-zA-Z0-9_\\-]"), "_")
                val recentArr = obj.optJSONArray("recentBalls") ?: JSONArray()
                val recentBalls = (0 until minOf(recentArr.length(), 6)).map { b ->
                    recentArr.optString(b)
                }.filter { it.isNotBlank() }
                SportMatch(
                    id = rawId,
                    tournament = obj.optString("tournament", "International Series"),
                    sport = obj.optString("sport", if (sportFilter == "All") "Cricket" else sportFilter),
                    teamAName = obj.optString("teamAName", "Team A"),
                    teamAShort = obj.optString("teamAShort", "TMA").take(5).uppercase(),
                    teamAColor = parseColorLong(obj.optString("teamAColorHex"), 0xFF1565C0L),
                    teamAScore = obj.optString("teamAScore"),
                    teamAInfo = obj.optString("teamAInfo"),
                    teamBName = obj.optString("teamBName", "Team B"),
                    teamBShort = obj.optString("teamBShort", "TMB").take(5).uppercase(),
                    teamBColor = parseColorLong(obj.optString("teamBColorHex"), 0xFFD32F2FL),
                    teamBScore = obj.optString("teamBScore"),
                    teamBInfo = obj.optString("teamBInfo"),
                    status = MatchStatus.safeParse(obj.optString("status")).wire,
                    statusNote = obj.optString("statusNote"),
                    dateLabel = obj.optString("dateLabel", "Today"),
                    timeLabel = obj.optString("timeLabel", ""),
                    countdown = obj.optString("countdown", ""),
                    venue = obj.optString("venue", ""),
                    timer = obj.optString("timer", ""),
                    recentBalls = recentBalls,
                    createdBy = "google_search_grounding",
                )
            }

            val newsArr = json.optJSONArray("news") ?: JSONArray()
            val newsItems = (0 until newsArr.length()).mapNotNull { i ->
                val obj = newsArr.optJSONObject(i) ?: return@mapNotNull null
                val title = obj.optString("title").trim()
                if (title.isBlank()) return@mapNotNull null
                NewsItem(
                    id = obj.optString("id", "news_$i").replace(Regex("[^a-zA-Z0-9_\\-]"), "_"),
                    title = title,
                    summary = obj.optString("summary", "Verified update from live sports search."),
                    sport = obj.optString("sport", "Cricket"),
                    source = obj.optString("source", "Google Search"),
                    publishedLabel = obj.optString("publishedLabel", "Today"),
                    highlightTag = obj.optString("highlightTag", "Update"),
                    videoHighlight = obj.optBoolean("videoHighlight", false),
                    createdBy = "google_search_grounding",
                )
            }

            val timestampLabel = SimpleDateFormat("h:mm a", Locale.US).format(Date())
            Result.success(
                GroundedSportUpdate(
                    sport = sportFilter,
                    headline = json.optString("headline", "Live Sports Pulse"),
                    liveScoresSummary = json.optString("liveScoresSummary", ""),
                    matches = matches,
                    newsItems = newsItems,
                    sources = sources,
                    searchQueries = queries,
                    fetchedAtLabel = timestampLabel,
                )
            )
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "Grounded search timed out", e)
            Result.failure(Exception("Live search timed out. Please try refreshing."))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Grounded sports fetch failed", e)
            Result.failure(e)
        }
    }

    suspend fun fetchMatchDeepDive(match: SportMatch): Result<GroundedMatchDetail> {
        val prompt = """
            Search Google for real match details, scorecard, commentary highlights, team lineups, and statistics for:
            ${match.tournament} (${match.sport}): ${match.teamAName} vs ${match.teamBName} (${match.dateLabel} ${match.timeLabel}).
            If the match has not started yet, provide verified preview facts, probable lineups, and head-to-head stats.
            Do NOT fabricate live scores. Return ONLY valid JSON:
            {
              "summary": "2-3 factual sentences about current match status or preview",
              "scorecardText": "Compact key batters/bowlers or goalscorers/leaders summary lines separated by newlines",
              "commentary": ["Line 1", "Line 2", "Line 3", "Line 4"],
              "stats": [
                { "label": "Possession or Run Rate", "valueA": "58%", "valueB": "42%", "ratioA": 0.58 }
              ],
              "teamALineup": ["Player 1", "Player 2", "Player 3", "Player 4", "Player 5"],
              "teamBLineup": ["Player 1", "Player 2", "Player 3", "Player 4", "Player 5"]
            }
        """.trimIndent()

        return try {
            val response = runWithFallback { model -> model.generateContent(prompt) }
            val text = response.text ?: return Result.failure(IllegalStateException("Empty match details response."))
            val json = extractJsonObject(text)
            val (sources, _) = extractGroundingMeta(response)

            val commArr = json.optJSONArray("commentary") ?: JSONArray()
            val commentary = (0 until commArr.length()).map { commArr.optString(it) }.filter { it.isNotBlank() }

            val statsArr = json.optJSONArray("stats") ?: JSONArray()
            val stats = (0 until statsArr.length()).mapNotNull { i ->
                val obj = statsArr.optJSONObject(i) ?: return@mapNotNull null
                StatComparison(
                    label = obj.optString("label", "Stat"),
                    valueA = obj.optString("valueA", "-"),
                    valueB = obj.optString("valueB", "-"),
                    ratioA = obj.optDouble("ratioA", 0.5).toFloat().coerceIn(0.05f, 0.95f),
                )
            }

            val aArr = json.optJSONArray("teamALineup") ?: JSONArray()
            val bArr = json.optJSONArray("teamBLineup") ?: JSONArray()
            val lineupA = (0 until aArr.length()).map { aArr.optString(it) }.filter { it.isNotBlank() }
            val lineupB = (0 until bArr.length()).map { bArr.optString(it) }.filter { it.isNotBlank() }

            Result.success(
                GroundedMatchDetail(
                    summary = json.optString("summary", match.statusNote),
                    scorecardText = json.optString("scorecardText", ""),
                    commentary = commentary,
                    stats = stats,
                    teamALineup = lineupA,
                    teamBLineup = lineupB,
                    sources = sources,
                )
            )
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "Match detail fetch timed out", e)
            Result.failure(Exception("Match details request timed out. Please retry."))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Match detail fetch failed", e)
            Result.failure(e)
        }
    }

    private fun parseColorLong(hex: String, fallback: Long): Long {
        return try {
            val clean = hex.trim().removePrefix("#")
            if (clean.length == 6) {
                (0xFF000000L or clean.toLong(16))
            } else fallback
        } catch (_: Exception) {
            fallback
        }
    }
}
