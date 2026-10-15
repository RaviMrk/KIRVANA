package com.example.kirvana.domain.validation

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PhoneFormatterTest {

    @Test
    fun digitsStripsFormatting() {
        assertEquals("5550123456", PhoneFormatter.digits("(555) 012-3456"))
        assertEquals("555012", PhoneFormatter.digits("555.012"))
        assertEquals("", PhoneFormatter.digits("abc-()"))
    }

    @Test
    fun pastedNumberWithUsCountryCodeDropsLeadingOne() {
        assertEquals("5550123456", PhoneFormatter.digits("+1 (555) 012-3456"))
        assertEquals("5550123456", PhoneFormatter.digits("1-555-012-3456"))
        assertEquals("5550123456", PhoneFormatter.digits("15550123456"))
    }

    @Test
    fun elevenDigitsNotStartingWithOneAreTruncated() {
        assertEquals("5550123456", PhoneFormatter.digits("55501234567"))
    }

    @Test
    fun tenDigitsStartingWithOneAreKept() {
        assertEquals("1550123456", PhoneFormatter.digits("1550123456"))
    }

    @Test
    fun capsAtMax() {
        assertEquals("5550123456", PhoneFormatter.digits("5550123456789"))
        assertEquals("91234", PhoneFormatter.digits("9123456", max = 5))
    }

    @Test
    fun countryCodeStripOnlyAppliesToTenDigitMax() {
        assertEquals("155501234567", PhoneFormatter.digits("155501234567", max = 12))
    }

    @Test
    fun nonAsciiDigitsAreNormalised() {
        assertEquals("555", PhoneFormatter.digits("５５５"))      // full-width
        assertEquals("555", PhoneFormatter.digits("٥٥٥"))         // Arabic-Indic
    }

    @Test
    fun formatUsIsProgressive() {
        assertEquals("", PhoneFormatter.formatUs(""))
        assertEquals("(5", PhoneFormatter.formatUs("5"))
        assertEquals("(55", PhoneFormatter.formatUs("55"))
        assertEquals("(555", PhoneFormatter.formatUs("555"))
        assertEquals("(555) 0", PhoneFormatter.formatUs("5550"))
        assertEquals("(555) 01", PhoneFormatter.formatUs("55501"))
        assertEquals("(555) 012", PhoneFormatter.formatUs("555012"))
        assertEquals("(555) 012-3", PhoneFormatter.formatUs("5550123"))
        assertEquals("(555) 012-34", PhoneFormatter.formatUs("55501234"))
        assertEquals("(555) 012-345", PhoneFormatter.formatUs("555012345"))
        assertEquals("(555) 012-3456", PhoneFormatter.formatUs("5550123456"))
    }

    @Test
    fun formatUsIgnoresNonDigitsAndExtraDigits() {
        assertEquals("(555) 012-3456", PhoneFormatter.formatUs("(555) 012-3456"))
        assertEquals("(555) 012-3456", PhoneFormatter.formatUs("555012345678"))
    }

    @Test
    fun isCompleteNeedsExactlyTenDigits() {
        assertTrue(PhoneFormatter.isComplete("5550123456"))
        assertFalse(PhoneFormatter.isComplete("555012345"))
        assertFalse(PhoneFormatter.isComplete("55501234567"))
        assertFalse(PhoneFormatter.isComplete("(555) 012-3456"))
        assertFalse(PhoneFormatter.isComplete(""))
    }
}
