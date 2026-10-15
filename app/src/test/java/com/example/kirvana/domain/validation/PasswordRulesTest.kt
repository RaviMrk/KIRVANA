package com.example.kirvana.domain.validation

import com.example.kirvana.domain.validation.PasswordRule.CAPITAL
import com.example.kirvana.domain.validation.PasswordRule.MIN_LENGTH
import com.example.kirvana.domain.validation.PasswordRule.NUMBER
import com.example.kirvana.domain.validation.PasswordRule.SYMBOL
import org.junit.Assert.assertEquals
import org.junit.Test

class PasswordRulesTest {

    @Test
    fun labelsMatchDesignCopy() {
        assertEquals("At least 8 characters", MIN_LENGTH.label)
        assertEquals("One capital letter", CAPITAL.label)
        assertEquals("One number", NUMBER.label)
        assertEquals("One symbol, like ! or #", SYMBOL.label)
    }

    @Test
    fun emptyPasswordMeetsNothing() {
        assertEquals(emptySet<PasswordRule>(), PasswordRules.evaluate(""))
    }

    @Test
    fun designExamplePasswordMeetsAll() {
        assertEquals(setOf(MIN_LENGTH, CAPITAL, NUMBER, SYMBOL), PasswordRules.evaluate("Sunrise#2026"))
    }

    @Test
    fun sevenCharsWithCapitalAndNumberIsTwoOfFour() {
        // S-06b shows 7 dots with "2 of 4 done": capital + number met
        assertEquals(setOf(CAPITAL, NUMBER), PasswordRules.evaluate("Sunris1"))
    }

    @Test
    fun exactlyEightCharactersMeetsLength() {
        assertEquals(setOf(MIN_LENGTH), PasswordRules.evaluate("abcdefgh"))
        assertEquals(emptySet<PasswordRule>(), PasswordRules.evaluate("abcdefg"))
    }

    @Test
    fun spacesCountTowardsLengthButAreNotSymbols() {
        assertEquals(setOf(MIN_LENGTH), PasswordRules.evaluate("abc defgh"))
    }

    @Test
    fun unicodeSymbolsCountAsSymbols() {
        assertEquals(setOf(SYMBOL), PasswordRules.evaluate("€"))
        assertEquals(setOf(SYMBOL), PasswordRules.evaluate("✓"))
        assertEquals(setOf(SYMBOL), PasswordRules.evaluate("£"))
        assertEquals(setOf(SYMBOL), PasswordRules.evaluate("😀"))
    }

    @Test
    fun asciiPunctuationCountsAsSymbol() {
        "!#@\$%^&*()-_=+[]{};:'\",.<>/?\\|`~".forEach { c ->
            assertEquals("char $c", setOf(SYMBOL), PasswordRules.evaluate(c.toString()))
        }
    }

    @Test
    fun accentedCapitalCountsAsCapital() {
        assertEquals(setOf(CAPITAL), PasswordRules.evaluate("É"))
    }

    @Test
    fun accentedLowercaseIsNotASymbol() {
        assertEquals(emptySet<PasswordRule>(), PasswordRules.evaluate("é"))
    }

    @Test
    fun lengthCountsCharactersNotUtf16Units() {
        // 4 emoji (8 UTF-16 units) + "Aa1" = 7 visible characters → length not met
        val result = PasswordRules.evaluate("😀😀😀😀Aa1")
        assertEquals(setOf(CAPITAL, NUMBER, SYMBOL), result)
    }

    @Test
    fun headerWithNothingMet() {
        assertEquals("Your password needs", PasswordRules.header(emptySet()))
    }

    @Test
    fun headerWithSomeMet() {
        assertEquals("Your password needs · 1 of 4 done", PasswordRules.header(setOf(NUMBER)))
        assertEquals("Your password needs · 2 of 4 done", PasswordRules.header(setOf(CAPITAL, NUMBER)))
        assertEquals("Your password needs · 3 of 4 done", PasswordRules.header(setOf(CAPITAL, NUMBER, SYMBOL)))
    }

    @Test
    fun headerWithAllMet() {
        assertEquals("All 4 needs met", PasswordRules.header(PasswordRule.entries.toSet()))
    }
}
