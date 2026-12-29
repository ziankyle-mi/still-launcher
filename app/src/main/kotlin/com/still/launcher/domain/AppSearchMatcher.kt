package com.still.launcher.domain

import com.still.launcher.data.AppEntry
import com.still.launcher.data.AppSection
import kotlin.math.abs

object AppSearchMatcher {

    private val whitespaceRegex = Regex("\\s+")

    fun filterAndRank(
        apps: List<AppEntry>,
        query: String,
        hiddenKeys: Set<String> = emptySet(),
        launchCounts: Map<String, Int> = emptyMap(),
        includeHidden: Boolean = false,
    ): List<AppEntry> {
        val visibleApps = if (includeHidden) {
            apps
        } else {
            apps.filterNot { it.componentKey in hiddenKeys }
        }

        val normalizedQuery = normalize(query)
        if (normalizedQuery.isEmpty()) {
            return visibleApps.sortedWith(
                compareByDescending<AppEntry> { launchCounts[it.componentKey] ?: 0 }
                    .thenBy { it.displayLabel.lowercase() },
            )
        }

        val scored = visibleApps.mapNotNull { app ->
            val labelScore = scoreCandidate(normalize(app.displayLabel), normalizedQuery)
            val rawScore = if (app.customLabel != null) {
                scoreCandidate(normalize(app.rawLabel), normalizedQuery)
            } else {
                0
            }
            val bestScore = maxOf(labelScore, rawScore)
            if (bestScore > 0) {
                ScoredApp(
                    app = app,
                    score = bestScore,
                    launchCount = launchCounts[app.componentKey] ?: 0,
                )
            } else {
                null
            }
        }

        return scored
            .sortedWith(
                compareByDescending<ScoredApp> { it.score }
                    .thenByDescending { it.launchCount }
                    .thenBy { it.app.displayLabel.length }
                    .thenBy { it.app.displayLabel.lowercase() },
            )
            .map { it.app }
    }

    /**
     * Returns the single app to auto-launch when search unambiguously resolves to one app,
     * skipping numeric/math queries and active calculator or dial utilities.
     */
    fun resolveAutoLaunchTarget(
        query: String,
        results: List<AppEntry>,
        utilities: List<QuickSearchUtility>,
    ): AppEntry? {
        val trimmed = query.trim()
        if (trimmed.length < 2) return null
        if (trimmed.none { it.isLetter() && !it.equals('x', ignoreCase = true) } &&
            trimmed.any { it.isDigit() }
        ) {
            return null
        }
        if (utilities.any { it !is QuickSearchUtility.SettingsShortcut }) return null
        return results.singleOrNull()
    }

    fun groupBySection(
        apps: List<AppEntry>,
        hiddenKeys: Set<String> = emptySet(),
    ): List<AppSection> {
        val visibleSorted = apps
            .filterNot { it.componentKey in hiddenKeys }
            .sortedBy { it.displayLabel.lowercase() }

        return visibleSorted
            .groupBy { it.sectionLetter }
            .entries
            .sortedWith(
                compareBy<Map.Entry<Char, List<AppEntry>>> { it.key == '#' }
                    .thenBy { it.key },
            )
            .map { (letter, groupApps) -> AppSection(letter = letter, apps = groupApps) }
    }

    fun seedDefaultFavorites(apps: List<AppEntry>, maxCount: Int = 5): List<String> {
        if (apps.isEmpty()) return emptyList()
        val buckets = listOf(
            listOf("dialer", "phone", "call"),
            listOf("messaging", "messages", "sms", "mms"),
            listOf("firefox", "chrome", "browser", "brave", "duckduckgo"),
            listOf("spotify", "music", "youtube", "audio", "camera"),
            listOf("notes", "keep", "notion", "files", "documentsui", "calendar"),
        )
        val picked = mutableListOf<AppEntry>()
        for (keywords in buckets) {
            if (picked.size >= maxCount) break
            val match = apps.firstOrNull { app ->
                app !in picked && keywords.any { kw ->
                    app.displayLabel.lowercase().contains(kw) ||
                        app.packageName.lowercase().contains(kw)
                }
            }
            if (match != null) picked += match
        }
        if (picked.size < maxCount) {
            for (app in apps.sortedBy { it.displayLabel.lowercase() }) {
                if (picked.size >= maxCount) break
                if (app !in picked) picked += app
            }
        }
        return picked.map { it.componentKey }
    }

    private fun normalize(text: String): String =
        text.trim().lowercase().replace(whitespaceRegex, " ")

    private fun scoreCandidate(candidate: String, query: String): Int {
        if (candidate == query) return 1000
        if (candidate.startsWith(query)) return 800
        val words = candidate.split(' ', '-', '_', '.').filter { it.isNotEmpty() }
        if (words.any { it.startsWith(query) }) return 650
        val substringIndex = candidate.indexOf(query)
        if (substringIndex >= 0) {
            return (500 - substringIndex).coerceAtLeast(350)
        }
        if (isSubsequence(candidate, query)) {
            return 200
        }
        return scoreTypoMatch(candidate, words, query)
    }

    private fun isSubsequence(candidate: String, query: String): Boolean {
        var qi = 0
        for (ch in candidate) {
            if (qi < query.length && ch == query[qi]) {
                qi++
            }
        }
        return qi == query.length
    }

    private fun scoreTypoMatch(
        candidate: String,
        words: List<String>,
        query: String,
    ): Int {
        if (query.length < 4) return 0
        val maxDistance = typoBudget(query.length)
        var bestScore = 0

        // 1. Full app name edit distance (handles leading/middle/trailing typos like "vclash royale")
        val fullDist = damerauLevenshtein(query, candidate, maxDistance)
        if (fullDist <= maxDistance) {
            bestScore = maxOf(bestScore, 180 - fullDist * 25)
        }

        // 2. Spaceless full comparison (handles missing/extra spaces like "vclashroyale")
        val compactQuery = query.replace(" ", "")
        val compactCandidate = candidate.replace(" ", "")
        if (compactQuery.length >= 4) {
            val compactBudget = typoBudget(compactQuery.length)
            val compactDist = damerauLevenshtein(compactQuery, compactCandidate, compactBudget)
            if (compactDist <= compactBudget) {
                bestScore = maxOf(bestScore, 170 - compactDist * 25)
            }
        }

        // 3. Leading prefix of candidate (handles partial typo queries like "vclash" -> "clash royale")
        if (candidate.length >= query.length - 1) {
            val prefixLengths = listOf(
                query.length - 1,
                query.length,
                query.length + 1,
            ).filter { it in 3..candidate.length }.distinct()
            for (len in prefixLengths) {
                val dist = damerauLevenshtein(query, candidate.substring(0, len), maxDistance)
                if (dist <= maxDistance) {
                    bestScore = maxOf(bestScore, 145 - dist * 25)
                }
            }
        }

        // 4. Individual words (handles single-word typo like "royel" -> "clash royale")
        if (' ' !in query) {
            for (word in words) {
                if (word.length < 3) continue
                val dist = damerauLevenshtein(query, word, maxDistance)
                if (dist <= maxDistance) {
                    bestScore = maxOf(bestScore, 135 - dist * 25)
                }
            }
        }

        return bestScore
    }

    private fun typoBudget(length: Int): Int = when {
        length <= 5 -> 1
        length <= 9 -> 2
        else -> 3
    }

    /**
     * Optimal string alignment (Damerau-Levenshtein) distance with early exit
     * when the distance exceeds [maxDistance].
     */
    private fun damerauLevenshtein(a: String, b: String, maxDistance: Int): Int {
        val lenA = a.length
        val lenB = b.length
        if (abs(lenA - lenB) > maxDistance) return maxDistance + 1
        if (lenA == 0) return lenB
        if (lenB == 0) return lenA

        val dp = Array(lenA + 1) { IntArray(lenB + 1) }
        for (i in 0..lenA) dp[i][0] = i
        for (j in 0..lenB) dp[0][j] = j

        for (i in 1..lenA) {
            var rowMin = Int.MAX_VALUE
            val chA = a[i - 1]
            for (j in 1..lenB) {
                val chB = b[j - 1]
                val cost = if (chA == chB) 0 else 1
                var value = minOf(
                    dp[i - 1][j] + 1,
                    dp[i][j - 1] + 1,
                    dp[i - 1][j - 1] + cost,
                )
                if (i > 1 && j > 1 && chA == b[j - 2] && a[i - 2] == chB) {
                    value = minOf(value, dp[i - 2][j - 2] + 1)
                }
                dp[i][j] = value
                if (value < rowMin) rowMin = value
            }
            if (rowMin > maxDistance) return maxDistance + 1
        }
        return dp[lenA][lenB]
    }

    private data class ScoredApp(
        val app: AppEntry,
        val score: Int,
        val launchCount: Int,
    )
}
