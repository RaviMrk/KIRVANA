package com.example.kirvana.feature.auth

import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import com.example.kirvana.data.model.Countries
import com.example.kirvana.data.model.Country
import com.example.kirvana.domain.validation.PhoneFormatter

private const val PHONE_DIGITS = 10

/**
 * Shows raw digits ("5550123456") as "(555) 012-3456" while the field value stays digits-only.
 * It is an `object`, so the field doesn't re-run the transformation because of a new instance on every recomposition.
 */
internal object UsPhoneVisualTransformation : VisualTransformation {
    override fun filter(text: AnnotatedString): TransformedText {
        val digits = text.text
        val formatted = PhoneFormatter.formatUs(digits)
        return TransformedText(AnnotatedString(formatted), PhoneOffsetMapping(digits.length, formatted))
    }
}

/**
 * Maps cursor positions between the raw digits and the formatted text.
 * original → transformed: the cursor after `o` digits sits just before the (o)th digit in the formatted text,
 *                         or at the end once all digits are passed.
 * transformed → original: the number of digits to the left of the cursor.
 */
internal class PhoneOffsetMapping(
    private val digitCount: Int,
    private val formatted: String,
) : OffsetMapping {

    private val digitPositions: IntArray =
        formatted.indices.filter { formatted[it].isDigit() }.toIntArray()

    override fun originalToTransformed(offset: Int): Int = when {
        offset <= 0 -> if (digitPositions.isEmpty()) 0 else digitPositions[0]
        offset >= digitPositions.size -> formatted.length
        else -> digitPositions[offset]
    }

    override fun transformedToOriginal(offset: Int): Int {
        val end = offset.coerceIn(0, formatted.length)
        return formatted.substring(0, end).count(Char::isDigit).coerceAtMost(digitCount)
    }
}

/** What the OTP screen shows and the mock "sends" to. */
fun smsDestination(country: Country, digits: String): String {
    val national = PhoneFormatter.formatUs(digits)
    return if (country.dialCode == "+1") national else "${country.dialCode} $national"
}

/** Reason shown under the disabled "Send code" button. Null once the number is complete. */
fun phoneDisabledReason(digits: String): String? = when (val left = PHONE_DIGITS - digits.length) {
    PHONE_DIGITS -> "Enter your 10-digit mobile number."
    1 -> "1 more number to go."
    in 2 until PHONE_DIGITS -> "$left more numbers to go."
    else -> null
}

val AuthUiState.sendCodeDisabledReason: String?
    get() = if (canSendCode) null else phoneDisabledReason(phoneDigits)

/**
 * Matches the country name (case-insensitive substring), the ISO code, or the start of the dial code ("+52" or "52").
 * Keeps the order of [Countries.all], so US stays first whenever it matches.
 */
fun filterCountries(query: String, all: List<Country> = Countries.all): List<Country> {
    val q = query.trim().lowercase()
    if (q.isEmpty()) return all
    val dial = q.removePrefix("+")
    val isDial = dial.isNotEmpty() && dial.all(Char::isDigit)
    return all.filter { c ->
        c.name.lowercase().contains(q) ||
            c.iso.lowercase() == q ||
            (isDial && c.dialCode.removePrefix("+").startsWith(dial))
    }
}
