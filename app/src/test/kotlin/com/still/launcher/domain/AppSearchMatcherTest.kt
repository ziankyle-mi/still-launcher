package com.still.launcher.domain

import com.still.launcher.data.AppEntry
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AppSearchMatcherTest {

    private val sampleApps = listOf(
        AppEntry("com.android.dialer", "Dialer", 0L, "Phone"),
        AppEntry("com.google.android.apps.messaging", "Main", 0L, "Messages"),
        AppEntry("org.mozilla.firefox", "App", 0L, "Firefox"),
        AppEntry("com.spotify.music", "Main", 0L, "Spotify"),
        AppEntry("com.still.notes", "Main", 0L, "Notes"),
        AppEntry("notion.id", "Main", 0L, "Notion"),
        AppEntry("com.netflix.mediaclient", "Main", 0L, "Netflix"),
        AppEntry("com.google.android.calendar", "Main", 0L, "Google Calendar"),
        AppEntry("com.example.tool", "Main", 0L, "1Password"),
    )

    @Test
    fun prefixMatchesRankAboveSubstringAndFuzzyMatches() {
        val results = AppSearchMatcher.filterAndRank(sampleApps, "no")
        assertEquals(listOf("Notes", "Notion"), results.take(2).map { it.displayLabel })
    }

    @Test
    fun fuzzySubsequenceMatchesOrderedCharacters() {
        val results = AppSearchMatcher.filterAndRank(sampleApps, "nflx")
        assertEquals(listOf("Netflix"), results.map { it.displayLabel })
    }

    @Test
    fun wordBoundaryPrefixMatchesSecondWord() {
        val results = AppSearchMatcher.filterAndRank(sampleApps, "cal")
        assertEquals(listOf("Google Calendar"), results.map { it.displayLabel })
    }

    @Test
    fun hiddenAppsAreExcludedFromSearchAndSections() {
        val netflix = sampleApps.first { it.rawLabel == "Netflix" }
        val hidden = setOf(netflix.componentKey)

        val search = AppSearchMatcher.filterAndRank(sampleApps, "net", hiddenKeys = hidden)
        assertTrue(search.isEmpty())

        val sections = AppSearchMatcher.groupBySection(sampleApps, hiddenKeys = hidden)
        assertTrue(sections.flatMap { it.apps }.none { it.componentKey == netflix.componentKey })
    }

    @Test
    fun customLabelsOverrideDisplayAndSearchMatching() {
        val renamed = sampleApps.map {
            if (it.rawLabel == "Firefox") it.copy(customLabel = "Web") else it
        }
        val byAlias = AppSearchMatcher.filterAndRank(renamed, "web")
        assertEquals("Web", byAlias.first().displayLabel)

        val byOriginal = AppSearchMatcher.filterAndRank(renamed, "firefox")
        assertEquals("Web", byOriginal.first().displayLabel)
    }

    @Test
    fun launchCountBreaksTiesForSameMatchRank() {
        val notion = sampleApps.first { it.rawLabel == "Notion" }
        val results = AppSearchMatcher.filterAndRank(
            apps = sampleApps,
            query = "not",
            launchCounts = mapOf(notion.componentKey to 12),
        )
        assertEquals("Notion", results.first().displayLabel)
    }

    @Test
    fun sectionGroupingPlacesHashLastAndSortsAlphabetically() {
        val sections = AppSearchMatcher.groupBySection(sampleApps)
        assertEquals('#', sections.last().letter)
        assertEquals("1Password", sections.last().apps.single().displayLabel)
        val alphaLetters = sections.dropLast(1).map { it.letter }
        assertEquals(alphaLetters.sorted(), alphaLetters)
    }

    @Test
    fun seedDefaultFavoritesPicksCoreEverydayAppsUpToLimit() {
        val seeded = AppSearchMatcher.seedDefaultFavorites(sampleApps, maxCount = 5)
        assertEquals(5, seeded.size)
        val labels = seeded.map { key -> sampleApps.first { it.componentKey == key }.rawLabel }
        assertEquals(listOf("Phone", "Messages", "Firefox", "Spotify", "Notes"), labels)
    }

    @Test
    fun typoTolerantSearchMatchesLeadingTypoTranspositionAndSpacelessQueries() {
        val withGames = sampleApps + listOf(
            AppEntry("com.supercell.clashroyale", "Main", 0L, "Clash Royale"),
            AppEntry("com.supercell.clashofclans", "Main", 0L, "Clash of Clans"),
        )

        val leadingTypo = AppSearchMatcher.filterAndRank(withGames, "vclash royale")
        assertEquals(listOf("Clash Royale"), leadingTypo.map { it.displayLabel })

        val spacelessTypo = AppSearchMatcher.filterAndRank(withGames, "vclashroyale")
        assertEquals(listOf("Clash Royale"), spacelessTypo.map { it.displayLabel })

        val transposed = AppSearchMatcher.filterAndRank(withGames, "spotfiy")
        assertEquals(listOf("Spotify"), transposed.map { it.displayLabel })

        val partialPrefixTypo = AppSearchMatcher.filterAndRank(withGames, "vclash")
        assertTrue("Clash Royale" in partialPrefixTypo.map { it.displayLabel })
    }

    @Test
    fun resolveAutoLaunchTargetOpensSingleTypoMatchAndSkipsMathOrDialUtilities() {
        val clash = AppEntry("com.supercell.clashroyale", "Main", 0L, "Clash Royale")
        val withGames = sampleApps + clash

        val results = AppSearchMatcher.filterAndRank(withGames, "vclash royale")
        val target = AppSearchMatcher.resolveAutoLaunchTarget(
            query = "vclash royale",
            results = results,
            utilities = emptyList(),
        )
        assertEquals(clash, target)

        // Active calculation utility must prevent auto-launching an app
        val blockedByCalc = AppSearchMatcher.resolveAutoLaunchTarget(
            query = "24x15",
            results = listOf(clash),
            utilities = listOf(QuickSearchUtility.Calculation("24x15", "360")),
        )
        assertEquals(null, blockedByCalc)

        // Ambiguous multi-result query must not auto-launch
        val ambiguous = AppSearchMatcher.filterAndRank(sampleApps, "no")
        assertEquals(
            null,
            AppSearchMatcher.resolveAutoLaunchTarget("no", ambiguous, emptyList()),
        )
    }
}
