package com.example.kirvana.feature.auth

import com.example.kirvana.data.auth.OtpChannel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class OtpCopyTest {

    @Test fun titles() {
        assertEquals("Enter the 6-digit code", OtpCopy.title(OtpChannel.SMS))
        assertEquals("Check your email for a code", OtpCopy.title(OtpChannel.EMAIL))
        assertEquals("We sent a text to ", OtpCopy.sentPrefix(OtpChannel.SMS))
        assertEquals("We sent a 6-digit code to ", OtpCopy.sentPrefix(OtpChannel.EMAIL))
        assertEquals("Change number", OtpCopy.changeLabel(OtpChannel.SMS))
        assertEquals("Change email", OtpCopy.changeLabel(OtpChannel.EMAIL))
    }

    @Test fun timers() {
        assertEquals("Code expires in 9:58", OtpCopy.expiresIn(598))
        assertEquals("Code expires in 10:00", OtpCopy.expiresIn(600))
        assertEquals("Resend in 0:58", OtpCopy.resendIn(58))
        assertEquals("Resend in 0:05", OtpCopy.resendIn(5))
    }

    @Test fun verifyHints() {
        assertEquals("Enter all 6 numbers to continue.", OtpCopy.verifyHint(0))
        assertEquals("3 more numbers to go.", OtpCopy.verifyHint(3))
        assertEquals("1 more number to go.", OtpCopy.verifyHint(5))
        assertNull(OtpCopy.verifyHint(6))
    }

    @Test fun wrongCodePluralises() {
        assertEquals(
            "That code doesn't match. Check your texts and try again. You have 2 tries left.",
            OtpCopy.wrongCode(OtpChannel.SMS, 2),
        )
        assertEquals(
            "That code doesn't match. Check your texts and try again. You have 1 try left.",
            OtpCopy.wrongCode(OtpChannel.SMS, 1),
        )
        assertEquals(
            "That code doesn't match. Check your email and try again. You have 2 tries left.",
            OtpCopy.wrongCode(OtpChannel.EMAIL, 2),
        )
    }

    @Test fun fixedCopy() {
        assertEquals("This code has expired. For your safety, codes only work for 10 minutes.", OtpCopy.EXPIRED)
        assertEquals("That code didn't work 3 times. For your safety, send a new code.", OtpCopy.LOCKED)
        assertEquals("Phone number confirmed", OtpCopy.success(OtpChannel.SMS))
        assertEquals("Email confirmed", OtpCopy.success(OtpChannel.EMAIL))
        assertEquals("Not in your inbox? Check your Spam or Promotions folder.", OtpCopy.SPAM_HINT)
    }

    @Test fun announcementRoundsUpTo30sBuckets() {
        assertEquals("Code expires in 10 minutes.", OtpCopy.announcement(600))
        assertEquals("Code expires in 10 minutes.", OtpCopy.announcement(571))
        assertEquals("Code expires in 9 minutes 30 seconds.", OtpCopy.announcement(570))
        assertEquals("Code expires in 1 minute.", OtpCopy.announcement(45))
        assertEquals("Code expires in 30 seconds.", OtpCopy.announcement(30))
        assertEquals("Code expires in 30 seconds.", OtpCopy.announcement(1))
        assertEquals("", OtpCopy.announcement(0))
    }
}
