package com.example.kirvana.domain.validation

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class EmailValidatorTest {

    @Test
    fun emptyAndBlankAreEmpty() {
        assertEquals(EmailError.Empty, EmailValidator.validate(""))
        assertEquals(EmailError.Empty, EmailValidator.validate("   "))
        assertEquals(EmailError.Empty, EmailValidator.validate("\t\n"))
    }

    @Test
    fun validEmailPasses() {
        assertNull(EmailValidator.validate("margaret.ellis@gmail.com"))
        assertNull(EmailValidator.validate("name@example.com"))
        assertNull(EmailValidator.validate("a+tag@sub.example.co.uk"))
        assertNull(EmailValidator.validate("MARGARET@GMAIL.COM"))
        assertNull(EmailValidator.validate("o'brien@example.ie"))
    }

    @Test
    fun surroundingWhitespaceIsIgnored() {
        assertNull(EmailValidator.validate("  margaret.ellis@gmail.com "))
        assertNull(EmailValidator.validate("margaret.ellis@gmail.com\n"))
    }

    @Test
    fun missingTldSuggestsDotCom() {
        assertEquals(
            EmailError.MissingEnding("margaret.ellis@gmail.com"),
            EmailValidator.validate("margaret.ellis@gmail"),
        )
    }

    @Test
    fun trailingDotSuggestsDotCom() {
        assertEquals(
            EmailError.MissingEnding("margaret.ellis@gmail.com"),
            EmailValidator.validate("margaret.ellis@gmail."),
        )
    }

    @Test
    fun missingTldIsDetectedAfterTrimming() {
        assertEquals(
            EmailError.MissingEnding("margaret.ellis@gmail.com"),
            EmailValidator.validate("  margaret.ellis@gmail  "),
        )
    }

    @Test
    fun missingEndingMessageMatchesDesign() {
        assertEquals(
            "This email is missing its ending. Try margaret.ellis@gmail.com",
            EmailValidator.message(EmailError.MissingEnding("margaret.ellis@gmail.com")),
        )
    }

    @Test
    fun noAtSignIsMissingAt() {
        assertEquals(EmailError.MissingAt, EmailValidator.validate("margaret.ellisgmail.com"))
        assertEquals(EmailError.MissingAt, EmailValidator.validate("margaret"))
    }

    @Test
    fun malformedAddressesAreInvalid() {
        listOf(
            "margaret ellis@gmail.com",  // inner space
            "@gmail.com",                // no local part
            "margaret@",                 // no domain
            "a@@b.com",
            "a@b@c.com",
            "a@gmail..com",
            "a@.com",
            ".a@b.com",
            "a.@b.com",
            "a..b@c.com",
            "a@b.c",                     // 1-letter ending
            "a@gmail.c0m",               // ending must be letters
            "a@-gmail.com",
            "a@gmail-.com",
            "a@gm_ail.com",
            "a(b)@c.com",
        ).forEach { email ->
            assertEquals("for \"$email\"", EmailError.Invalid, EmailValidator.validate(email))
        }
    }

    @Test
    fun otherMessagesAreHelpful() {
        assertEquals("Enter your email address.", EmailValidator.message(EmailError.Empty))
        assertEquals(
            "This email is missing an @. Check it looks like name@example.com",
            EmailValidator.message(EmailError.MissingAt),
        )
        assertEquals(
            "Check your email. It should look like name@example.com",
            EmailValidator.message(EmailError.Invalid),
        )
    }
}
