package com.example.kirvana.ui.components

import org.junit.Assert.assertEquals
import org.junit.Test

class OtpInputTest {

    @Test fun typing_filters_non_digits() {
        assertEquals("482", sanitizeOtpInput(previous = "", raw = "48a2", length = 6))
    }

    @Test fun paste_into_empty_field_takes_first_six() {
        assertEquals("482735", sanitizeOtpInput(previous = "", raw = "482735999", length = 6))
    }

    @Test fun paste_after_existing_digits_replaces_with_pasted_code() {
        assertEquals("482735", sanitizeOtpInput(previous = "48", raw = "48482735", length = 6))
    }

    @Test fun typing_seventh_digit_is_ignored() {
        assertEquals("482735", sanitizeOtpInput(previous = "482735", raw = "4827351", length = 6))
    }

    @Test fun backspace_removes_last_digit() {
        assertEquals("4827", sanitizeOtpInput(previous = "48273", raw = "4827", length = 6))
    }

    @Test fun formatted_sms_code_with_spaces_and_dash() {
        assertEquals("482735", sanitizeOtpInput(previous = "", raw = "482-735", length = 6))
    }
}
