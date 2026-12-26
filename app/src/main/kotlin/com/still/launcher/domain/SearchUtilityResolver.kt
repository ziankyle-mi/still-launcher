package com.still.launcher.domain

import androidx.compose.runtime.Immutable
import java.math.BigDecimal
import java.math.RoundingMode
import kotlin.math.abs
import kotlin.math.pow
import kotlin.math.sqrt

@Immutable
sealed interface QuickSearchUtility {
    @Immutable
    data class Calculation(
        val expression: String,
        val result: String,
    ) : QuickSearchUtility

    @Immutable
    data class DialNumber(
        val displayNumber: String,
        val dialUri: String,
    ) : QuickSearchUtility

    @Immutable
    data class SettingsShortcut(
        val title: String,
        val subtitle: String,
        val targetKey: String,
    ) : QuickSearchUtility
}

/**
 * Pure-Kotlin offline search utility resolver for `/ Search`:
 * - Arithmetic expressions (`24*15`, `(1200 + 350) / 4`, `15% of 800`, `2^8`, `sqrt(144)`)
 * - Direct phone number dialing (`Intent.ACTION_DIAL`, zero permissions)
 * - Fast jumps into still. settings pages
 */
object SearchUtilityResolver {

    private data class ShortcutDef(
        val title: String,
        val subtitle: String,
        val targetKey: String,
        val keywords: List<String>,
    )

    private val shortcuts = listOf(
        ShortcutDef("Settings", "Launcher preferences", "ROOT", listOf("settings", "prefs", "config")),
        ShortcutDef("Appearance", "Surface, accent, wallpaper, graphics", "APPEARANCE", listOf("appearance", "theme", "wallpaper", "obsidian", "paper", "graphics", "motion")),
        ShortcutDef("Home & Clock", "Clock format, folders, pinned apps", "HOME", listOf("clock", "analog", "inline", "stacked", "folder", "folders", "home")),
        ShortcutDef("App Drawer", "Icons, A–Z rail, renamed apps", "DRAWER", listOf("drawer", "rename", "renamed", "alias", "aliases", "alphabet", "auto launch")),
        ShortcutDef("Gestures", "Swipes and double-tap lock", "GESTURES", listOf("gesture", "gestures", "swipe", "double tap", "lock")),
        ShortcutDef("Focus & Hidden", "Focus mode, hidden apps, mindful pause", "FOCUS", listOf("focus", "hide", "hidden", "pause", "mindful", "mute")),
        ShortcutDef("Notifications", "Dots, quiet digest, per-app rules", "NOTIFICATIONS", listOf("notification", "notifications", "dots", "digest", "snooze", "dnd")),
        ShortcutDef("Backup & Restore", "Export or import local JSON", "BACKUP", listOf("backup", "restore", "export", "import")),
        ShortcutDef("About & Guide", "Version, default home, setup guide", "ABOUT", listOf("about", "onboarding", "setup", "guide", "default")),
    )

    fun resolve(query: String): List<QuickSearchUtility> {
        val trimmed = query.trim()
        if (trimmed.isEmpty()) return emptyList()

        val out = mutableListOf<QuickSearchUtility>()

        evaluateMath(trimmed)?.let { result ->
            out += QuickSearchUtility.Calculation(
                expression = trimmed,
                result = result,
            )
        }

        resolvePhoneNumber(trimmed)?.let { dial ->
            out += dial
        }

        if (trimmed.length >= 2) {
            val lower = trimmed.lowercase()
            shortcuts
                .firstOrNull { def ->
                    def.keywords.any { kw -> kw.startsWith(lower) || lower == kw }
                }
                ?.let { def ->
                    out += QuickSearchUtility.SettingsShortcut(
                        title = def.title,
                        subtitle = def.subtitle,
                        targetKey = def.targetKey,
                    )
                }
        }

        return out
    }

    fun evaluateMath(raw: String): String? {
        val trimmed = raw.trim().removePrefix("=").removeSuffix("=").trim()
            .replace('−', '-')
        if (trimmed.length < 2 || trimmed.length > 256) return null

        // Support natural percentage phrasing: "15% of 800"
        val pctOfRegex = Regex("""^(-?\d+(?:\.\d+)?)\s*%\s*of\s*(-?\d+(?:\.\d+)?)$""", RegexOption.IGNORE_CASE)
        pctOfRegex.matchEntire(trimmed)?.let { match ->
            val pct = match.groupValues[1].toDoubleOrNull() ?: return null
            val base = match.groupValues[2].toDoubleOrNull() ?: return null
            val value = (pct / 100.0) * base
            return formatNumber(value)
        }

        // Normalize typographic symbols
        val normalized = trimmed
            .replace('x', '*', ignoreCase = true)
            .replace('×', '*')
            .replace('÷', '/')
            .filterNot { it.isWhitespace() }

        // Must contain at least one operator or sqrt() so plain numbers/dates don't trigger calculator
        val hasOperator = normalized.any { it in charArrayOf('+', '-', '*', '/', '^', '%') } ||
            normalized.startsWith("sqrt(", ignoreCase = true)
        if (!hasOperator) return null

        // Avoid treating phone numbers like "0917-123-4567" or "+63 917..." as subtraction
        if (resolvePhoneNumber(trimmed) != null &&
            (trimmed.startsWith("+") || Regex("""\d{3,4}-\d{3,4}(-\d{3,4})?""").matches(trimmed))
        ) return null

        val parser = MathParser(normalized)
        val value = runCatching { parser.parse() }.getOrNull() ?: return null
        if (!value.isFinite() || abs(value) > 1e15) return null
        return formatNumber(value)
    }

    private fun resolvePhoneNumber(raw: String): QuickSearchUtility.DialNumber? {
        if (raw.any { it !in "0123456789+-() " }) return null
        // Don't mistake a math sum like "123+456" for a phone number (plus only valid at start)
        if (raw.indexOf('+', startIndex = 1) >= 0) return null
        val digits = raw.filter { it.isDigit() }
        if (digits.length !in 5..16) return null
        // If it looks like simple subtraction between two short numbers without phone formatting, skip
        if (raw.contains('-') && !raw.startsWith('+') && digits.length < 7) return null
        val uriPart = buildString {
            if (raw.startsWith('+')) append('+')
            append(digits)
        }
        return QuickSearchUtility.DialNumber(
            displayNumber = raw,
            dialUri = "tel:$uriPart",
        )
    }

    private fun formatNumber(value: Double): String? {
        if (!value.isFinite()) return null
        val cleanZero = if (abs(value) < 1e-12) 0.0 else value
        val bd = runCatching {
            BigDecimal.valueOf(cleanZero)
                .setScale(6, RoundingMode.HALF_UP)
                .stripTrailingZeros()
        }.getOrNull() ?: return null
        return bd.toPlainString()
    }

    private class MathParser(private val input: String) {
        private var pos = 0

        fun parse(): Double {
            val result = parseExpression()
            if (pos != input.length) error("Unexpected trailing characters")
            return result
        }

        private fun parseExpression(): Double {
            var left = parseTerm()
            while (pos < input.length) {
                when (input[pos]) {
                    '+' -> {
                        pos++
                        left += parseTerm()
                    }
                    '-' -> {
                        pos++
                        left -= parseTerm()
                    }
                    else -> break
                }
            }
            return left
        }

        private fun parseTerm(): Double {
            var left = parsePower()
            while (pos < input.length) {
                when (input[pos]) {
                    '*' -> {
                        pos++
                        left *= parsePower()
                    }
                    '/' -> {
                        pos++
                        val right = parsePower()
                        if (right == 0.0) error("Division by zero")
                        left /= right
                    }
                    '%' -> {
                        pos++
                        val right = parsePower()
                        if (right == 0.0) error("Modulo by zero")
                        left %= right
                    }
                    else -> break
                }
            }
            return left
        }

        private fun parsePower(): Double {
            val base = parseUnary()
            return if (pos < input.length && input[pos] == '^') {
                pos++
                val exp = parsePower()
                base.pow(exp)
            } else {
                base
            }
        }

        private fun parseUnary(): Double {
            if (pos < input.length) {
                when (input[pos]) {
                    '+' -> {
                        pos++
                        return parseUnary()
                    }
                    '-' -> {
                        pos++
                        return -parseUnary()
                    }
                }
            }
            return parsePrimary()
        }

        private fun parsePrimary(): Double {
            if (pos >= input.length) error("Unexpected end")

            // sqrt(...)
            if (input.regionMatches(pos, "sqrt(", 0, 5, ignoreCase = true)) {
                pos += 5
                val inside = parseExpression()
                if (pos >= input.length || input[pos] != ')') error("Missing closing paren")
                pos++
                if (inside < 0.0) error("Negative sqrt")
                return sqrt(inside)
            }

            if (input[pos] == '(') {
                pos++
                val value = parseExpression()
                if (pos >= input.length || input[pos] != ')') error("Missing closing paren")
                pos++
                return value
            }

            val start = pos
            var hasDot = false
            while (pos < input.length) {
                val ch = input[pos]
                if (ch.isDigit()) {
                    pos++
                } else if (ch == '.' && !hasDot) {
                    hasDot = true
                    pos++
                } else {
                    break
                }
            }
            if (pos == start) error("Expected number")
            var num = input.substring(start, pos).toDouble()
            // Support trailing % as /100 when followed by operator or end
            if (pos < input.length && input[pos] == '%' &&
                (pos + 1 == input.length || input[pos + 1] in charArrayOf('+', '-', '*', '/', ')'))
            ) {
                pos++
                num /= 100.0
            }
            return num
        }
    }
}
