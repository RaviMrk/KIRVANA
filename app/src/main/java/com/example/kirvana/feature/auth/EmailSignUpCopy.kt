package com.example.kirvana.feature.auth

import com.example.kirvana.domain.validation.EmailError
import com.example.kirvana.domain.validation.EmailValidator
import com.example.kirvana.domain.validation.PasswordRule

/**
 * Explains why "Create account" is disabled on S-06. Returns null when the form is valid.
 *
 * @param emailError null = valid, [EmailError.Empty] = nothing typed (or not yet left the field), anything else = wrong email.
 * @param met password rules met so far.
 */
fun disabledReason(emailError: EmailError?, met: Set<PasswordRule>): String? {
    val total = PasswordRule.entries.size
    val left = total - met.size
    val needs = if (left == 1) "need" else "needs"
    return when {
        emailError == null && left == 0 -> null
        emailError == null && met.isEmpty() -> "Enter a password that meets all $total needs."
        emailError == null -> "Finish the $left password $needs left."
        emailError is EmailError.Empty && met.isEmpty() -> "Enter your email and a password that meets all $total needs."
        emailError is EmailError.Empty && left == 0 -> "Enter your email."
        emailError is EmailError.Empty -> "Enter your email and finish the $left password $needs left."
        left == 0 -> "Fix your email."
        else -> "Fix your email and finish the $left password $needs left."
    }
}

/**
 * The reason shown under "Create account". If the email is invalid but the user hasn't left the field yet,
 * it counts as Empty ("Enter your email…"). That way the copy never hints at an error before blur.
 */
val AuthUiState.createAccountDisabledReason: String?
    get() {
        if (canCreateAccount) return null
        val raw = EmailValidator.validate(email)
        val forReason = when {
            raw == null -> null
            raw is EmailError.Empty || !emailTouched -> EmailError.Empty
            else -> raw
        }
        return disabledReason(forReason, passwordRules)
    }
