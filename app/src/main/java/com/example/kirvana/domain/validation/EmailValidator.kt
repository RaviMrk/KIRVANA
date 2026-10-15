package com.example.kirvana.domain.validation

sealed interface EmailError {
    data object Empty : EmailError
    data object MissingAt : EmailError
    /** The domain has no ending such as ".com". [suggestion] is the full corrected address. */
    data class MissingEnding(val suggestion: String) : EmailError
    data object Invalid : EmailError
}

object EmailValidator {

    private const val LOCAL_SPECIALS = ".!#$%&'*+/=?^_`{|}~-"

    /** Returns null when the (trimmed) email is valid. */
    fun validate(email: String): EmailError? {
        val e = email.trim()
        if (e.isEmpty()) return EmailError.Empty
        if (e.any { it.isWhitespace() }) return EmailError.Invalid

        val atCount = e.count { it == '@' }
        if (atCount == 0) return EmailError.MissingAt
        if (atCount > 1) return EmailError.Invalid

        val local = e.substringBefore('@')
        val domain = e.substringAfter('@')
        if (!isValidLocal(local) || domain.isEmpty()) return EmailError.Invalid

        val domainNoTrailingDot = domain.trimEnd('.')
        if (!domainNoTrailingDot.contains('.')) {
            return if (isValidLabel(domainNoTrailingDot)) {
                EmailError.MissingEnding("$local@$domainNoTrailingDot.com")
            } else {
                EmailError.Invalid
            }
        }

        val labels = domain.split('.')
        if (labels.any { !isValidLabel(it) }) return EmailError.Invalid
        val tld = labels.last()
        if (tld.length < 2 || !tld.all { it in 'a'..'z' || it in 'A'..'Z' }) return EmailError.Invalid
        return null
    }

    fun message(error: EmailError): String = when (error) {
        EmailError.Empty -> "Enter your email address."
        EmailError.MissingAt -> "This email is missing an @. Check it looks like name@example.com"
        is EmailError.MissingEnding -> "This email is missing its ending. Try ${error.suggestion}"
        EmailError.Invalid -> "Check your email. It should look like name@example.com"
    }

    private fun isValidLocal(local: String): Boolean =
        local.isNotEmpty() &&
            !local.startsWith('.') &&
            !local.endsWith('.') &&
            !local.contains("..") &&
            local.all { it.isAsciiLetterOrDigit() || it in LOCAL_SPECIALS }

    private fun isValidLabel(label: String): Boolean =
        label.isNotEmpty() &&
            !label.startsWith('-') &&
            !label.endsWith('-') &&
            label.all { it.isAsciiLetterOrDigit() || it == '-' }

    private fun Char.isAsciiLetterOrDigit(): Boolean =
        this in 'a'..'z' || this in 'A'..'Z' || this in '0'..'9'
}
