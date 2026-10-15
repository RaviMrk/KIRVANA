package com.example.kirvana.domain.validation

enum class PasswordRule(val label: String) {
    MIN_LENGTH("At least 8 characters"),
    CAPITAL("One capital letter"),
    NUMBER("One number"),
    SYMBOL("One symbol, like ! or #"),
}

object PasswordRules {

    private const val MIN_LENGTH = 8

    /** Rules the password currently meets. Evaluated live on every keystroke. */
    fun evaluate(password: String): Set<PasswordRule> {
        val met = mutableSetOf<PasswordRule>()
        if (password.codePointCount(0, password.length) >= MIN_LENGTH) met += PasswordRule.MIN_LENGTH
        if (password.any { it.isUpperCase() }) met += PasswordRule.CAPITAL
        if (password.any { it.isDigit() }) met += PasswordRule.NUMBER
        // Anything that is not a letter, digit or whitespace counts: ASCII punctuation, €, ✓, emoji (surrogates).
        if (password.any { !it.isLetterOrDigit() && !it.isWhitespace() }) met += PasswordRule.SYMBOL
        return met
    }

    fun header(met: Set<PasswordRule>): String {
        val total = PasswordRule.entries.size
        val done = met.size
        return when {
            done == 0 -> "Your password needs"
            done >= total -> "All $total needs met"
            else -> "Your password needs · $done of $total done"
        }
    }
}
