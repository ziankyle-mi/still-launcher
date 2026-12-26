package com.still.launcher.data

import org.junit.Assert.assertEquals
import org.junit.Test

class HomeRemovalTest {
    @Test
    fun removalFreesHomeSlotsOnlyForTheRemovedPackageAndProfile() {
        val folder = HomeFolder("work", "Work", listOf("com.a/Main/0", "com.a/Main/10"))
        val original = LauncherSettings(
            favoriteKeys = listOf("com.a/Main/0", "com.ab/Main/0", folder.homeSlotKey, "com.a/Other/0", "com.a/Main/10"),
            folders = listOf(folder),
        )

        val updated = original.withoutHomeApp("com.a", 0)

        assertEquals(listOf("com.ab/Main/0", folder.homeSlotKey, "com.a/Main/10"), updated.favoriteKeys)
        assertEquals(listOf(folder.copy(appKeys = listOf("com.a/Main/10"))), updated.folders)
        assertEquals(updated, updated.withoutHomeApp("com.a", 0))
    }
}
