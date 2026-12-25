package com.still.launcher.domain

import com.still.launcher.data.AppEntry
import org.junit.Assert.assertEquals
import org.junit.Test

class MinimalGlyphMapperTest {

    @Test
    fun mapsCommonMockupAppsToExpectedMinimalGlyphs() {
        assertEquals(StillGlyph.PHONE, MinimalGlyphMapper.glyphForApp(AppEntry("com.google.android.dialer", "A", 0L, "Phone")))
        assertEquals(StillGlyph.MESSAGES, MinimalGlyphMapper.glyphForApp(AppEntry("com.google.android.apps.messaging", "A", 0L, "Messages")))
        assertEquals(StillGlyph.BROWSER, MinimalGlyphMapper.glyphForApp(AppEntry("org.mozilla.firefox", "A", 0L, "Firefox")))
        assertEquals(StillGlyph.CHROME, MinimalGlyphMapper.glyphForApp(AppEntry("com.android.chrome", "A", 0L, "Chrome")))
        assertEquals(StillGlyph.MUSIC, MinimalGlyphMapper.glyphForApp(AppEntry("com.spotify.music", "A", 0L, "Spotify")))
        assertEquals(StillGlyph.NOTES, MinimalGlyphMapper.glyphForApp(AppEntry("com.google.android.keep", "A", 0L, "Notes")))
        assertEquals(StillGlyph.NOTION, MinimalGlyphMapper.glyphForApp(AppEntry("notion.id", "A", 0L, "Notion")))
        assertEquals(StillGlyph.SHIELD, MinimalGlyphMapper.glyphForApp(AppEntry("com.google.android.apps.authenticator2", "A", 0L, "Authenticator")))
        assertEquals(StillGlyph.CALCULATOR, MinimalGlyphMapper.glyphForApp(AppEntry("com.google.android.calculator", "A", 0L, "Calculator")))
        assertEquals(StillGlyph.CALENDAR, MinimalGlyphMapper.glyphForApp(AppEntry("com.google.android.calendar", "A", 0L, "Calendar")))
        assertEquals(StillGlyph.CAMERA, MinimalGlyphMapper.glyphForApp(AppEntry("com.android.camera2", "A", 0L, "Camera")))
        assertEquals(StillGlyph.FILES, MinimalGlyphMapper.glyphForApp(AppEntry("com.google.android.documentsui", "A", 0L, "Files")))
        assertEquals(StillGlyph.MICROPHONE, MinimalGlyphMapper.glyphForApp(AppEntry("com.google.android.googlequicksearchbox", "Voice", 0L, "Voice Search")))
        assertEquals(StillGlyph.SEARCH, MinimalGlyphMapper.glyphForApp(AppEntry("com.google.android.googlequicksearchbox", "Search", 0L, "Google")))
        assertEquals(StillGlyph.GENERIC_APP, MinimalGlyphMapper.glyphForApp(AppEntry("com.unknown.xyz", "A", 0L, "Quasar")))
    }
}
