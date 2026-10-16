package com.example.kirvana.feature.auth

import com.example.kirvana.data.auth.MockAuthRepository
import com.example.kirvana.data.auth.OtpChannel

object OtpCopy {
    const val VERIFY = "Verify"
    const val TRY_AGAIN = "Try again"
    const val SEND_NEW_CODE = "Send a new code"
    const val CONTINUE = "Continue"
    const val DIDNT_GET_IT = "Didn't get it?"
    const val RESEND_CODE = "Resend code"
    const val EXPIRED = "This code has expired. For your safety, codes only work for 10 minutes."
    val LOCKED = "That code didn't work ${MockAuthRepository.MAX_TRIES} times. For your safety, send a new code."
    const val SPAM_HINT = "Not in your inbox? Check your Spam or Promotions folder."

    fun title(channel: OtpChannel) = when (channel) {
        OtpChannel.SMS -> "Enter the 6-digit code"
        OtpChannel.EMAIL -> "Check your email for a code"
    }

    /** Followed by the destination in ink/500, then "." */
    fun sentPrefix(channel: OtpChannel) = when (channel) {
        OtpChannel.SMS -> "We sent a text to "
        OtpChannel.EMAIL -> "We sent a 6-digit code to "
    }

    fun changeLabel(channel: OtpChannel) = when (channel) {
        OtpChannel.SMS -> "Change number"
        OtpChannel.EMAIL -> "Change email"
    }

    fun clock(seconds: Int): String = "%d:%02d".format(seconds / 60, seconds % 60)

    fun expiresIn(seconds: Int) = "Code expires in ${clock(seconds)}"

    fun resendIn(seconds: Int) = "Resend in ${clock(seconds)}"

    /** Disabled reason under Verify. Null when all 6 digits are in. */
    fun verifyHint(entered: Int): String? = when (val left = OtpViewModel.OTP_LENGTH - entered) {
        OtpViewModel.OTP_LENGTH -> "Enter all 6 numbers to continue."
        1 -> "1 more number to go."
        in 2 until OtpViewModel.OTP_LENGTH -> "$left more numbers to go."
        else -> null
    }

    fun wrongCode(channel: OtpChannel, triesLeft: Int): String {
        val where = if (channel == OtpChannel.SMS) "texts" else "email"
        val tries = if (triesLeft == 1) "try" else "tries"
        return "That code doesn't match. Check your $where and try again. You have $triesLeft $tries left."
    }

    fun success(channel: OtpChannel) = when (channel) {
        OtpChannel.SMS -> "Phone number confirmed"
        OtpChannel.EMAIL -> "Email confirmed"
    }

    /**
     * Spoken text for the polite live region. The seconds are rounded UP to a 30s bucket, so the text
     * (and therefore the TalkBack announcement) changes at most once every 30 seconds.
     */
    fun announcement(seconds: Int): String {
        if (seconds <= 0) return ""
        val bucket = ((seconds + 29) / 30) * 30
        val m = bucket / 60
        val s = bucket % 60
        val parts = buildList {
            if (m > 0) add(if (m == 1) "1 minute" else "$m minutes")
            if (s > 0) add("$s seconds")
        }
        return "Code expires in ${parts.joinToString(" ")}."
    }
}
