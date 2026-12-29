package com.still.launcher.domain

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathBuilder
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp
import com.still.launcher.data.AppEntry

enum class StillGlyph {
    // App categories matching mockup
    PHONE,
    MESSAGES,
    BROWSER,
    CHROME,
    MUSIC,
    NOTES,
    NOTION,
    VIDEO,
    SHIELD,
    CALCULATOR,
    CALENDAR,
    CAMERA,
    CONTACTS,
    DRIVE,
    CHAT,
    FILES,
    MAIL,
    MAPS,
    PHOTOS,
    CLOCK,
    SETTINGS,
    STORE,
    TERMINAL,
    MICROPHONE,
    GENERIC_APP,

    // Chrome / UI icons
    SEARCH,
    BACK,
    CHEVRON_RIGHT,
    ARROW_UP_RIGHT,
    CLOSE,
    APPEARANCE,
    HOME,
    DRAWER_GRID,
    GESTURES,
    FOCUS,
    BELL,
    BELL_OFF,
    FOLDER,
    CLOUD_BACKUP,
    INFO,
    CHECK,
    PIN,
    EYE_OFF,
    EDIT,
    TRASH,
}

object MinimalGlyphMapper {

    fun glyphForApp(entry: AppEntry): StillGlyph {
        val pkg = entry.packageName.lowercase()
        val label = entry.displayLabel.lowercase()
        val combined = "$pkg $label"

        return when {
            combined.containsAny("dialer", "phone", "telecom") && !combined.contains("headphone") -> StillGlyph.PHONE
            combined.containsAny("messaging", "messages", "sms", "mms", "signal", "whatsapp", "telegram") -> StillGlyph.MESSAGES
            combined.containsAny("firefox", "fenix", "focus", "brave", "browser", "duckduckgo", "vivaldi", "edge") -> StillGlyph.BROWSER
            combined.containsAny("chrome", "chromium") -> StillGlyph.CHROME
            combined.containsAny("spotify", "music", "audio", "podcast", "soundcloud", "tidal") -> StillGlyph.MUSIC
            combined.containsAny("notion") -> StillGlyph.NOTION
            combined.containsAny("notes", "keep", "obsidian", "memo", "journal", "todo", "tasks") -> StillGlyph.NOTES
            combined.containsAny("netflix", "youtube", "video", "vlc", "plex", "twitch", "cinema", "tv") -> StillGlyph.VIDEO
            combined.containsAny("authenticator", "auth", "aegis", "bitwarden", "1password", "security", "safety", "vpn") -> StillGlyph.SHIELD
            combined.containsAny("calculator", "calc") -> StillGlyph.CALCULATOR
            combined.containsAny("calendar", "agenda") -> StillGlyph.CALENDAR
            combined.containsAny("camera", "opencamera") -> StillGlyph.CAMERA
            combined.containsAny("contacts", "people") -> StillGlyph.CONTACTS
            combined.containsAny("drive", "dropbox", "onedrive", "nextcloud", "cloud") -> StillGlyph.DRIVE
            combined.containsAny("discord", "slack", "teams", "chat") -> StillGlyph.CHAT
            combined.containsAny("files", "documentsui", "filemanager", "explorer", "folder") -> StillGlyph.FILES
            combined.containsAny("gmail", "mail", "email", "outlook", "protonmail", "inbox") -> StillGlyph.MAIL
            combined.containsAny("maps", "waze", "navigation", "osmand") -> StillGlyph.MAPS
            combined.containsAny("photos", "gallery", "albums") -> StillGlyph.PHOTOS
            combined.containsAny("deskclock", "clock", "alarm", "timer") -> StillGlyph.CLOCK
            combined.containsAny("settings", "preferences") -> StillGlyph.SETTINGS
            combined.containsAny("vending", "play store", "f-droid", "aurora", "store", "shop") -> StillGlyph.STORE
            combined.containsAny("voice", "recorder", "mic", "assistant") -> StillGlyph.MICROPHONE
            combined.containsAny("quicksearchbox") || label == "google" -> StillGlyph.SEARCH
            combined.containsAny("termux", "terminal", "shell", "code", "github", "dev") -> StillGlyph.TERMINAL
            else -> StillGlyph.GENERIC_APP
        }
    }

    private fun String.containsAny(vararg needles: String): Boolean =
        needles.any { this.contains(it) }

    private val vectorCache = mutableMapOf<StillGlyph, ImageVector>()

    fun imageVector(glyph: StillGlyph): ImageVector = vectorCache.getOrPut(glyph) {
        buildGlyphVector(glyph)
    }

    private fun buildGlyphVector(glyph: StillGlyph): ImageVector {
        val builder = ImageVector.Builder(
            name = glyph.name,
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
        )
        when (glyph) {
            StillGlyph.PHONE -> builder.strokePath {
                moveTo(6.5f, 4.5f)
                lineTo(9.5f, 4.5f)
                lineTo(10.8f, 8.2f)
                lineTo(8.8f, 9.8f)
                curveTo(9.9f, 12.1f, 11.9f, 14.1f, 14.2f, 15.2f)
                lineTo(15.8f, 13.2f)
                lineTo(19.5f, 14.5f)
                lineTo(19.5f, 17.5f)
                curveTo(19.5f, 18.7f, 18.5f, 19.6f, 17.3f, 19.5f)
                curveTo(10.2f, 19.0f, 5.0f, 13.8f, 4.5f, 6.7f)
                curveTo(4.4f, 5.5f, 5.3f, 4.5f, 6.5f, 4.5f)
                close()
            }

            StillGlyph.MESSAGES -> builder.strokePath {
                moveTo(5.5f, 5.5f)
                horizontalLineTo(18.5f)
                curveTo(19.3f, 5.5f, 20f, 6.2f, 20f, 7f)
                verticalLineTo(15f)
                curveTo(20f, 15.8f, 19.3f, 16.5f, 18.5f, 16.5f)
                horizontalLineTo(9.5f)
                lineTo(5.5f, 19.5f)
                verticalLineTo(16.5f)
                horizontalLineTo(5.5f)
                curveTo(4.7f, 16.5f, 4f, 15.8f, 4f, 15f)
                verticalLineTo(7f)
                curveTo(4f, 6.2f, 4.7f, 5.5f, 5.5f, 5.5f)
                close()
            }

            StillGlyph.BROWSER -> {
                builder.strokeCircle(12f, 12f, 8f)
                builder.strokePath {
                    moveTo(4.5f, 12f)
                    horizontalLineTo(19.5f)
                    moveTo(12f, 4f)
                    curveTo(14.5f, 6.5f, 14.5f, 17.5f, 12f, 20f)
                    moveTo(12f, 4f)
                    curveTo(9.5f, 6.5f, 9.5f, 17.5f, 12f, 20f)
                }
            }

            StillGlyph.CHROME -> {
                builder.strokeCircle(12f, 12f, 8f)
                builder.strokeCircle(12f, 12f, 3.2f)
                builder.strokePath {
                    moveTo(12f, 8.8f)
                    horizontalLineTo(19.3f)
                    moveTo(9.2f, 13.6f)
                    lineTo(5.5f, 7.2f)
                    moveTo(14.8f, 13.6f)
                    lineTo(11.1f, 19.9f)
                }
            }

            StillGlyph.MUSIC -> builder.strokePath {
                moveTo(5.5f, 9.5f)
                curveTo(9.5f, 7.8f, 14.5f, 7.8f, 18.5f, 9.5f)
                moveTo(6.8f, 13f)
                curveTo(10f, 11.7f, 14f, 11.7f, 17.2f, 13f)
                moveTo(8.5f, 16.3f)
                curveTo(10.8f, 15.4f, 13.2f, 15.4f, 15.5f, 16.3f)
            }

            StillGlyph.NOTES -> builder.strokePath {
                moveTo(6f, 4.5f)
                horizontalLineTo(18f)
                verticalLineTo(19.5f)
                horizontalLineTo(6f)
                close()
                moveTo(9f, 9f)
                horizontalLineTo(15f)
                moveTo(9f, 12.5f)
                horizontalLineTo(15f)
                moveTo(9f, 16f)
                horizontalLineTo(12.5f)
            }

            StillGlyph.NOTION -> builder.strokePath {
                moveTo(5.5f, 5f)
                horizontalLineTo(18.5f)
                verticalLineTo(19f)
                horizontalLineTo(5.5f)
                close()
                moveTo(9.2f, 15.5f)
                verticalLineTo(8.5f)
                lineTo(14.8f, 15.5f)
                verticalLineTo(8.5f)
            }

            StillGlyph.VIDEO -> builder.strokePath {
                moveTo(5f, 6f)
                horizontalLineTo(19f)
                verticalLineTo(18f)
                horizontalLineTo(5f)
                close()
                moveTo(10.2f, 9.3f)
                lineTo(15.2f, 12f)
                lineTo(10.2f, 14.7f)
                close()
            }

            StillGlyph.SHIELD -> builder.strokePath {
                moveTo(12f, 4f)
                lineTo(18.5f, 6.5f)
                verticalLineTo(11.8f)
                curveTo(18.5f, 15.8f, 15.7f, 18.7f, 12f, 20f)
                curveTo(8.3f, 18.7f, 5.5f, 15.8f, 5.5f, 11.8f)
                verticalLineTo(6.5f)
                close()
            }

            StillGlyph.CALCULATOR -> builder.strokePath {
                moveTo(6f, 4.5f)
                horizontalLineTo(18f)
                verticalLineTo(19.5f)
                horizontalLineTo(6f)
                close()
                moveTo(8.8f, 7.8f)
                horizontalLineTo(15.2f)
                moveTo(9.5f, 12f)
                horizontalLineTo(10.5f)
                moveTo(13.5f, 12f)
                horizontalLineTo(14.5f)
                moveTo(9.5f, 15.5f)
                horizontalLineTo(10.5f)
                moveTo(13.5f, 15.5f)
                horizontalLineTo(14.5f)
            }

            StillGlyph.CALENDAR -> builder.strokePath {
                moveTo(5f, 6.5f)
                horizontalLineTo(19f)
                verticalLineTo(19f)
                horizontalLineTo(5f)
                close()
                moveTo(5f, 10.5f)
                horizontalLineTo(19f)
                moveTo(8.5f, 4.5f)
                verticalLineTo(7.5f)
                moveTo(15.5f, 4.5f)
                verticalLineTo(7.5f)
            }

            StillGlyph.CAMERA -> {
                builder.strokePath {
                    moveTo(4.5f, 8f)
                    horizontalLineTo(8f)
                    lineTo(9.5f, 5.8f)
                    horizontalLineTo(14.5f)
                    lineTo(16f, 8f)
                    horizontalLineTo(19.5f)
                    verticalLineTo(18.5f)
                    horizontalLineTo(4.5f)
                    close()
                }
                builder.strokeCircle(12f, 13.2f, 3.1f)
            }

            StillGlyph.CONTACTS -> {
                builder.strokeCircle(12f, 8.8f, 3.2f)
                builder.strokePath {
                    moveTo(5.8f, 19f)
                    curveTo(6.6f, 15.6f, 9f, 14.2f, 12f, 14.2f)
                    curveTo(15f, 14.2f, 17.4f, 15.6f, 18.2f, 19f)
                }
            }

            StillGlyph.DRIVE -> builder.strokePath {
                moveTo(12f, 5f)
                lineTo(19f, 17.5f)
                horizontalLineTo(5f)
                close()
                moveTo(8.5f, 14.2f)
                horizontalLineTo(17.2f)
            }

            StillGlyph.CHAT -> builder.strokePath {
                moveTo(5.5f, 7.5f)
                curveTo(8.5f, 5.8f, 15.5f, 5.8f, 18.5f, 7.5f)
                lineTo(19.5f, 15.5f)
                curveTo(17f, 17.2f, 15f, 17.2f, 13.8f, 16f)
                horizontalLineTo(10.2f)
                curveTo(9f, 17.2f, 7f, 17.2f, 4.5f, 15.5f)
                close()
                moveTo(9.3f, 11.8f)
                horizontalLineTo(9.6f)
                moveTo(14.4f, 11.8f)
                horizontalLineTo(14.7f)
            }

            StillGlyph.FILES -> builder.strokePath {
                moveTo(4.5f, 6.5f)
                horizontalLineTo(10f)
                lineTo(11.8f, 8.5f)
                horizontalLineTo(19.5f)
                verticalLineTo(18f)
                horizontalLineTo(4.5f)
                close()
            }

            StillGlyph.MAIL -> builder.strokePath {
                moveTo(4.5f, 6.5f)
                horizontalLineTo(19.5f)
                verticalLineTo(17.5f)
                horizontalLineTo(4.5f)
                close()
                moveTo(4.8f, 7f)
                lineTo(12f, 12.6f)
                lineTo(19.2f, 7f)
            }

            StillGlyph.MAPS -> {
                builder.strokePath {
                    moveTo(12f, 20f)
                    curveTo(12f, 20f, 17.8f, 14.5f, 17.8f, 10.2f)
                    curveTo(17.8f, 7f, 15.2f, 4.5f, 12f, 4.5f)
                    curveTo(8.8f, 4.5f, 6.2f, 7f, 6.2f, 10.2f)
                    curveTo(6.2f, 14.5f, 12f, 20f, 12f, 20f)
                    close()
                }
                builder.strokeCircle(12f, 10.2f, 2.2f)
            }

            StillGlyph.PHOTOS -> {
                builder.strokePath {
                    moveTo(5f, 5.5f)
                    horizontalLineTo(19f)
                    verticalLineTo(18.5f)
                    horizontalLineTo(5f)
                    close()
                    moveTo(5.5f, 16f)
                    lineTo(10f, 11.5f)
                    lineTo(13.5f, 14.8f)
                    lineTo(15.8f, 12.5f)
                    lineTo(18.5f, 15.5f)
                }
                builder.strokeCircle(9.2f, 8.8f, 1.1f)
            }

            StillGlyph.CLOCK, StillGlyph.FOCUS -> {
                builder.strokeCircle(12f, 12f, 7.8f)
                builder.strokePath {
                    moveTo(12f, 7.8f)
                    verticalLineTo(12f)
                    lineTo(15.2f, 13.8f)
                }
            }

            StillGlyph.SETTINGS -> {
                builder.strokeCircle(12f, 12f, 2.8f)
                builder.strokePath {
                    moveTo(10.4f, 3.6f)
                    horizontalLineTo(13.6f)
                    lineTo(14.2f, 5.8f)
                    lineTo(16.1f, 6.6f)
                    lineTo(18.0f, 5.6f)
                    lineTo(19.6f, 8.4f)
                    lineTo(17.8f, 9.8f)
                    verticalLineTo(14.2f)
                    lineTo(19.6f, 15.6f)
                    lineTo(18.0f, 18.4f)
                    lineTo(16.1f, 17.4f)
                    lineTo(14.2f, 18.2f)
                    lineTo(13.6f, 20.4f)
                    horizontalLineTo(10.4f)
                    lineTo(9.8f, 18.2f)
                    lineTo(7.9f, 17.4f)
                    lineTo(6.0f, 18.4f)
                    lineTo(4.4f, 15.6f)
                    lineTo(6.2f, 14.2f)
                    verticalLineTo(9.8f)
                    lineTo(4.4f, 8.4f)
                    lineTo(6.0f, 5.6f)
                    lineTo(7.9f, 6.6f)
                    lineTo(9.8f, 5.8f)
                    close()
                }
            }

            StillGlyph.STORE -> builder.strokePath {
                moveTo(5.5f, 8.5f)
                horizontalLineTo(18.5f)
                lineTo(17.5f, 19f)
                horizontalLineTo(6.5f)
                close()
                moveTo(9f, 8.5f)
                curveTo(9f, 5.5f, 15f, 5.5f, 15f, 8.5f)
            }

            StillGlyph.TERMINAL -> builder.strokePath {
                moveTo(4.5f, 5.5f)
                horizontalLineTo(19.5f)
                verticalLineTo(18.5f)
                horizontalLineTo(4.5f)
                close()
                moveTo(8f, 10f)
                lineTo(10.8f, 12.2f)
                lineTo(8f, 14.4f)
                moveTo(12.5f, 14.5f)
                horizontalLineTo(16f)
            }

            StillGlyph.MICROPHONE -> builder.strokePath {
                moveTo(9.5f, 6.5f)
                curveTo(9.5f, 5.1f, 10.6f, 4f, 12f, 4f)
                curveTo(13.4f, 4f, 14.5f, 5.1f, 14.5f, 6.5f)
                verticalLineTo(11.5f)
                curveTo(14.5f, 12.9f, 13.4f, 14f, 12f, 14f)
                curveTo(10.6f, 14f, 9.5f, 12.9f, 9.5f, 11.5f)
                close()
                moveTo(6.8f, 11.5f)
                curveTo(6.8f, 14.5f, 9.1f, 16.8f, 12f, 16.8f)
                curveTo(14.9f, 16.8f, 17.2f, 14.5f, 17.2f, 11.5f)
                moveTo(12f, 16.8f)
                verticalLineTo(20f)
                moveTo(9.5f, 20f)
                horizontalLineTo(14.5f)
            }

            StillGlyph.GENERIC_APP -> builder.strokePath {
                moveTo(6f, 6f)
                horizontalLineTo(18f)
                verticalLineTo(18f)
                horizontalLineTo(6f)
                close()
                moveTo(12f, 6f)
                verticalLineTo(18f)
                moveTo(6f, 12f)
                horizontalLineTo(12f)
            }

            StillGlyph.SEARCH -> {
                builder.strokeCircle(10.8f, 10.8f, 6f)
                builder.strokePath {
                    moveTo(15.4f, 15.4f)
                    lineTo(19.5f, 19.5f)
                }
            }

            StillGlyph.BACK -> builder.strokePath {
                moveTo(18.5f, 12f)
                horizontalLineTo(5.5f)
                moveTo(11f, 6.5f)
                lineTo(5.5f, 12f)
                lineTo(11f, 17.5f)
            }

            StillGlyph.CHEVRON_RIGHT -> builder.strokePath {
                moveTo(9.5f, 6.5f)
                lineTo(15f, 12f)
                lineTo(9.5f, 17.5f)
            }

            StillGlyph.ARROW_UP_RIGHT -> builder.strokePath {
                moveTo(7.5f, 16.5f)
                lineTo(16.5f, 7.5f)
                moveTo(9.5f, 7.5f)
                horizontalLineTo(16.5f)
                verticalLineTo(14.5f)
            }

            StillGlyph.CLOSE -> builder.strokePath {
                moveTo(6.5f, 6.5f)
                lineTo(17.5f, 17.5f)
                moveTo(17.5f, 6.5f)
                lineTo(6.5f, 17.5f)
            }

            StillGlyph.APPEARANCE -> {
                builder.strokeCircle(12f, 12f, 7.5f)
                builder.strokePath {
                    moveTo(12f, 4.5f)
                    verticalLineTo(19.5f)
                    moveTo(12f, 12f)
                    lineTo(18.5f, 8.5f)
                }
            }

            StillGlyph.HOME -> builder.strokePath {
                moveTo(4.8f, 11.2f)
                lineTo(12f, 5f)
                lineTo(19.2f, 11.2f)
                moveTo(6.8f, 10f)
                verticalLineTo(18.8f)
                horizontalLineTo(17.2f)
                verticalLineTo(10f)
            }

            StillGlyph.DRAWER_GRID -> builder.strokePath {
                moveTo(5.5f, 5.5f)
                horizontalLineTo(10.5f)
                verticalLineTo(10.5f)
                horizontalLineTo(5.5f)
                close()
                moveTo(13.5f, 5.5f)
                horizontalLineTo(18.5f)
                verticalLineTo(10.5f)
                horizontalLineTo(13.5f)
                close()
                moveTo(5.5f, 13.5f)
                horizontalLineTo(10.5f)
                verticalLineTo(18.5f)
                horizontalLineTo(5.5f)
                close()
                moveTo(13.5f, 13.5f)
                horizontalLineTo(18.5f)
                verticalLineTo(18.5f)
                horizontalLineTo(13.5f)
                close()
            }

            StillGlyph.GESTURES -> builder.strokePath {
                moveTo(6f, 16f)
                curveTo(6f, 11f, 10f, 12f, 12f, 8f)
                curveTo(13f, 6f, 16f, 5.5f, 18f, 6.5f)
                moveTo(15f, 4.5f)
                lineTo(18.2f, 6.5f)
                lineTo(16.2f, 9.5f)
                moveTo(6f, 18.5f)
                horizontalLineTo(12.5f)
            }

            StillGlyph.CLOUD_BACKUP -> builder.strokePath {
                moveTo(7.2f, 17.5f)
                horizontalLineTo(17f)
                curveTo(19f, 17.5f, 20f, 16f, 20f, 14.3f)
                curveTo(20f, 12.6f, 18.7f, 11.3f, 17f, 11.2f)
                curveTo(16.5f, 8.2f, 14f, 6.2f, 11.2f, 6.5f)
                curveTo(8.8f, 6.8f, 7f, 8.7f, 6.8f, 11.1f)
                curveTo(5.1f, 11.4f, 4f, 12.8f, 4f, 14.4f)
                curveTo(4f, 16.2f, 5.4f, 17.5f, 7.2f, 17.5f)
                close()
            }

            StillGlyph.INFO -> {
                builder.strokeCircle(12f, 12f, 8f)
                builder.strokePath {
                    moveTo(12f, 11f)
                    verticalLineTo(16f)
                    moveTo(12f, 8.2f)
                    verticalLineTo(8.5f)
                }
            }

            StillGlyph.CHECK -> builder.strokePath {
                moveTo(5.5f, 12.5f)
                lineTo(10f, 17f)
                lineTo(18.5f, 7.5f)
            }

            StillGlyph.PIN -> builder.strokePath {
                moveTo(9f, 5f)
                horizontalLineTo(15f)
                lineTo(14f, 11f)
                lineTo(17f, 13.5f)
                horizontalLineTo(7f)
                lineTo(10f, 11f)
                close()
                moveTo(12f, 13.5f)
                verticalLineTo(19.5f)
            }

            StillGlyph.EYE_OFF -> builder.strokePath {
                moveTo(4.5f, 12f)
                curveTo(6.8f, 8.2f, 9.2f, 7f, 12f, 7f)
                curveTo(14.8f, 7f, 17.2f, 8.2f, 19.5f, 12f)
                curveTo(17.2f, 15.8f, 14.8f, 17f, 12f, 17f)
                curveTo(9.2f, 17f, 6.8f, 15.8f, 4.5f, 12f)
                close()
                moveTo(5f, 19f)
                lineTo(19f, 5f)
            }

            StillGlyph.EDIT -> builder.strokePath {
                moveTo(5.5f, 18.5f)
                lineTo(9.2f, 17.6f)
                lineTo(18.2f, 8.6f)
                lineTo(15.4f, 5.8f)
                lineTo(6.4f, 14.8f)
                close()
            }

            StillGlyph.FOLDER -> builder.strokePath {
                moveTo(4f, 7.2f)
                lineTo(9.4f, 7.2f)
                lineTo(11.2f, 9.2f)
                horizontalLineTo(20f)
                verticalLineTo(17.8f)
                horizontalLineTo(4f)
                close()
            }

            StillGlyph.BELL -> builder.strokePath {
                moveTo(18f, 16f)
                horizontalLineTo(6f)
                lineTo(7.4f, 14.2f)
                verticalLineTo(10.5f)
                curveTo(7.4f, 7.6f, 9.4f, 5.5f, 12f, 5.5f)
                curveTo(14.6f, 5.5f, 16.6f, 7.6f, 16.6f, 10.5f)
                verticalLineTo(14.2f)
                close()
                moveTo(10.2f, 18.5f)
                curveTo(10.6f, 19.3f, 11.2f, 19.7f, 12f, 19.7f)
                curveTo(12.8f, 19.7f, 13.4f, 19.3f, 13.8f, 18.5f)
            }

            StillGlyph.BELL_OFF -> builder.strokePath {
                moveTo(18f, 16f)
                horizontalLineTo(6f)
                lineTo(7.4f, 14.2f)
                verticalLineTo(10.5f)
                curveTo(7.4f, 7.6f, 9.4f, 5.5f, 12f, 5.5f)
                curveTo(14.6f, 5.5f, 16.6f, 7.6f, 16.6f, 10.5f)
                verticalLineTo(14.2f)
                close()
                moveTo(10.2f, 18.5f)
                curveTo(10.6f, 19.3f, 11.2f, 19.7f, 12f, 19.7f)
                curveTo(12.8f, 19.7f, 13.4f, 19.3f, 13.8f, 18.5f)
                moveTo(5f, 19f)
                lineTo(19f, 5f)
            }

            StillGlyph.TRASH -> builder.strokePath {
                moveTo(5.5f, 7f)
                horizontalLineTo(18.5f)
                moveTo(9.5f, 7f)
                verticalLineTo(5f)
                horizontalLineTo(14.5f)
                verticalLineTo(7f)
                moveTo(7.5f, 7f)
                lineTo(8.3f, 19f)
                horizontalLineTo(15.7f)
                lineTo(16.5f, 7f)
            }
        }
        return builder.build()
    }

    private fun ImageVector.Builder.strokePath(block: PathBuilder.() -> Unit) {
        path(
            fill = null,
            fillAlpha = 1f,
            stroke = SolidColor(Color.White),
            strokeAlpha = 1f,
            strokeLineWidth = 1.55f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round,
            pathFillType = PathFillType.NonZero,
            pathBuilder = block,
        )
    }

    private fun ImageVector.Builder.strokeCircle(cx: Float, cy: Float, r: Float) {
        strokePath {
            moveTo(cx + r, cy)
            arcTo(r, r, 0f, isMoreThanHalf = true, isPositiveArc = true, cx - r, cy)
            arcTo(r, r, 0f, isMoreThanHalf = true, isPositiveArc = true, cx + r, cy)
            close()
        }
    }
}
