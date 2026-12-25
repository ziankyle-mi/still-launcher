package com.still.launcher.domain

import com.still.launcher.data.AppEntry
import com.still.launcher.data.AppSection

object AppSearchMatcher {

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

        val normalizedQuery = query.trim().lowercase()
        if (normalizedQuery.isEmpty()) {
            return visibleApps.sortedWith(
                compareByDescending<AppEntry> { launchCounts[it.componentKey] ?: 0 }
                    .thenBy { it.displayLabel.lowercase() },
            )
        }

        val scored = visibleApps.mapNotNull { app ->
            val labelScore = scoreCandidate(app.displayLabel.lowercase(), normalizedQuery)
            val rawScore = if (app.customLabel != null) {
                scoreCandidate(app.rawLabel.lowercase(), normalizedQuery)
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

    private fun scoreCandidate(candidate: String, query: String): Int {
        if (candidate == query) return 1000
        if (candidate.startsWith(query)) return 800
        val words = candidate.split(' ', '-', '_', '.')
        if (words.any { it.startsWith(query) }) return 650
        val substringIndex = candidate.indexOf(query)
        if (substringIndex >= 0) {
            return (500 - substringIndex).coerceAtLeast(350)
        }
        if (isSubsequence(candidate, query)) {
            return 200
        }
        return 0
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

    private data class ScoredApp(
        val app: AppEntry,
        val score: Int,
        val launchCount: Int,
    )
}
