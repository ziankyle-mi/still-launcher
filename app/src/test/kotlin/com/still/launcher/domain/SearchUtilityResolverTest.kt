package com.still.launcher.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SearchUtilityResolverTest {

    @Test
    fun evaluatesArithmeticPercentagesPowersAndSquareRoot() {
        assertEquals("360", SearchUtilityResolver.evaluateMath("24*15"))
        assertEquals("360", SearchUtilityResolver.evaluateMath("24 × 15"))
        assertEquals("387.5", SearchUtilityResolver.evaluateMath("(1200 + 350) / 4"))
        assertEquals("120", SearchUtilityResolver.evaluateMath("15% of 800"))
        assertEquals("256", SearchUtilityResolver.evaluateMath("2^8"))
        assertEquals("12", SearchUtilityResolver.evaluateMath("sqrt(144)"))
        assertEquals("7.5", SearchUtilityResolver.evaluateMath("15 ÷ 2"))
    }

    @Test
    fun keyboardMultiplicationKeepsTheTypedExpressionAndReturnsACopyableAnswer() {
        for (query in listOf("24x15", "24 X 15", "24×15", "24*15", "24x15=", "=24x15", "24 × 15")) {
            assertEquals(
                listOf(QuickSearchUtility.Calculation(query, "360")),
                SearchUtilityResolver.resolve(query),
            )
        }
    }

    @Test
    fun handlesCommonKeyboardVariantsWithoutInterpretingAppNamesOrDialStringsAsMath() {
        assertEquals("50", SearchUtilityResolver.evaluateMath("150−100"))
        assertEquals("100", SearchUtilityResolver.evaluateMath("200-100"))
        assertEquals("9", SearchUtilityResolver.evaluateMath("1+2x4"))
        assertEquals("0.05", SearchUtilityResolver.evaluateMath("5%"))
        assertEquals("120", SearchUtilityResolver.evaluateMath("15% of 800="))
        for (text in listOf("24x", "x", "XBox", "2xDrive", "555-1234", "0917-123-4567", "24x15/0")) {
            assertNull(text, SearchUtilityResolver.evaluateMath(text))
        }
    }

    @Test
    fun ignoresInvalidMathPlainNumbersAndDivisionByZero() {
        assertNull(SearchUtilityResolver.evaluateMath("2026"))
        assertNull(SearchUtilityResolver.evaluateMath("10 / 0"))
        assertNull(SearchUtilityResolver.evaluateMath("youtube"))
        assertNull(SearchUtilityResolver.evaluateMath("0917-123-4567"))
        assertNull(SearchUtilityResolver.evaluateMath("+63 917 123 4567"))
    }

    @Test
    fun resolvesPhoneNumbersWithoutCollidingWithMath() {
        val dial = SearchUtilityResolver.resolve("+63 917 123 4567")
            .filterIsInstance<QuickSearchUtility.DialNumber>()
            .single()
        assertEquals("tel:+639171234567", dial.dialUri)

        // Math sum should resolve as Calculation, not DialNumber
        val mathResults = SearchUtilityResolver.resolve("123+456")
        assertTrue(mathResults.any { it is QuickSearchUtility.Calculation && it.result == "579" })
        assertTrue(mathResults.none { it is QuickSearchUtility.DialNumber })
    }

    @Test
    fun resolvesSettingsShortcutsByKeyword() {
        val clockShortcut = SearchUtilityResolver.resolve("clock")
            .filterIsInstance<QuickSearchUtility.SettingsShortcut>()
            .single()
        assertEquals("HOME", clockShortcut.targetKey)

        val renameShortcut = SearchUtilityResolver.resolve("rename")
            .filterIsInstance<QuickSearchUtility.SettingsShortcut>()
            .single()
        assertEquals("DRAWER", renameShortcut.targetKey)

        val dotsShortcut = SearchUtilityResolver.resolve("dots")
            .filterIsInstance<QuickSearchUtility.SettingsShortcut>()
            .single()
        assertEquals("NOTIFICATIONS", dotsShortcut.targetKey)
    }
}
