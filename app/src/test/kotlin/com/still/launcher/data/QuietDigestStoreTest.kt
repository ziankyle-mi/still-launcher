package com.still.launcher.data

import java.nio.file.Files
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class QuietDigestStoreTest {

    @Test
    fun resolveFullBodyPrefersMessagesThenInboxLinesThenBigTextThenText() {
        assertEquals(
            "Alex: hey\nSam: on my way",
            QuietDigestLogic.resolveFullBody(
                text = "2 messages",
                bigText = "fallback",
                textLines = listOf("line1"),
                messageLines = listOf("Alex: hey", "Sam: on my way"),
            ),
        )
        assertEquals(
            "Video A\nVideo B",
            QuietDigestLogic.resolveFullBody(
                text = "2 new videos",
                bigText = "fallback",
                textLines = listOf("Video A", " ", "Video B"),
            ),
        )
        assertEquals(
            "Full expanded comment text here",
            QuietDigestLogic.resolveFullBody(
                text = "Short preview...",
                bigText = "Full expanded comment text here",
            ),
        )
        assertEquals(
            "Short preview",
            QuietDigestLogic.resolveFullBody(text = "Short preview", bigText = ""),
        )
    }

    @Test
    fun mergeCaughtKeepsMultipleNotificationsWithReusedSystemKeyAndDedupesBurst() {
        val first = CaughtNotification(
            id = "yt_key@1000",
            key = "yt_key",
            packageName = "com.google.android.youtube",
            appLabel = "YouTube",
            title = "Channel A uploaded",
            text = "Video 1",
            postedAtMillis = 1_000L,
        )
        val burstDuplicate = first.copy(
            id = "yt_key@2500",
            postedAtMillis = 2_500L,
        )
        val secondDistinct = CaughtNotification(
            id = "yt_key@10000",
            key = "yt_key",
            packageName = "com.google.android.youtube",
            appLabel = "YouTube",
            title = "Channel B uploaded",
            text = "Video 2",
            postedAtMillis = 10_000L,
        )

        val afterFirst = QuietDigestLogic.mergeCaught(emptyList(), first)
        val afterBurst = QuietDigestLogic.mergeCaught(afterFirst, burstDuplicate)
        assertEquals(1, afterBurst.size)
        assertEquals(2_500L, afterBurst.first().postedAtMillis)

        val afterSecond = QuietDigestLogic.mergeCaught(afterBurst, secondDistinct)
        assertEquals(2, afterSecond.size)
        assertEquals("Channel B uploaded", afterSecond[0].title)
        assertEquals("Channel A uploaded", afterSecond[1].title)
    }

    @Test
    fun groupByAppSortsGroupsAndItemsNewestFirstAndTracksUnreadCounts() {
        val items = listOf(
            CaughtNotification(
                id = "yt1",
                key = "k1",
                packageName = "com.google.android.youtube",
                appLabel = "YouTube",
                title = "Older video",
                text = "body",
                postedAtMillis = 1_000L,
                isRead = true,
            ),
            CaughtNotification(
                id = "ig1",
                key = "k2",
                packageName = "com.instagram.android",
                appLabel = "Instagram",
                title = "New comment",
                text = "nice shot",
                postedAtMillis = 3_000L,
                isRead = false,
            ),
            CaughtNotification(
                id = "yt2",
                key = "k3",
                packageName = "com.google.android.youtube",
                appLabel = "YouTube",
                title = "Latest video",
                text = "body 2",
                postedAtMillis = 5_000L,
                isRead = false,
            ),
        )

        val groups = QuietDigestLogic.groupByApp(items)
        assertEquals(2, groups.size)
        assertEquals("com.google.android.youtube", groups[0].packageName)
        assertEquals(2, groups[0].count)
        assertEquals(1, groups[0].unreadCount)
        assertEquals("Latest video", groups[0].latest.title)

        assertEquals("com.instagram.android", groups[1].packageName)
        assertEquals(1, groups[1].count)
        assertEquals(1, groups[1].unreadCount)
    }

    @Test
    fun fileStoreRoundTripsAndDeletesFileWhenCleared() {
        val dir = Files.createTempDirectory("still_digest_test").toFile()
        try {
            val file = dir.resolve("digest.json")
            val store = QuietDigestStore(file)
            assertTrue(store.load().isEmpty())

            val sample = listOf(
                CaughtNotification(
                    id = "yt@5000",
                    key = "0|com.google.android.youtube|1|null|101",
                    packageName = "com.google.android.youtube",
                    appLabel = "YouTube",
                    title = "Fireship",
                    text = "New upload",
                    bigText = "Full description line 1\nLine 2",
                    subText = "Subscriptions",
                    channelId = "uploads",
                    postedAtMillis = 5_000L,
                    isRead = false,
                ),
            )
            store.save(sample)
            assertTrue(file.exists())
            assertEquals(sample, store.load())

            store.save(emptyList())
            assertFalse(file.exists())
            assertTrue(store.load().isEmpty())
        } finally {
            dir.deleteRecursively()
        }
    }

    @Test
    fun decodeHandlesCorruptJsonGracefully() {
        assertTrue(QuietDigestLogic.decode("").isEmpty())
        assertTrue(QuietDigestLogic.decode("{broken-json").isEmpty())
    }
}
