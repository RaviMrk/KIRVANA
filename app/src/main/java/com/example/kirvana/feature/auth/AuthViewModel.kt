package com.example.kirvana.feature.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.kirvana.data.auth.AuthRepository
import com.example.kirvana.data.auth.OtpChannel
import com.example.kirvana.data.auth.SocialProvider
import com.example.kirvana.data.model.Countries
import com.example.kirvana.data.model.Country
import com.example.kirvana.data.session.SessionStore
import com.example.kirvana.di.appContainer
import com.example.kirvana.domain.validation.EmailError
import com.example.kirvana.domain.validation.EmailValidator
import com.example.kirvana.domain.validation.PasswordRule
import com.example.kirvana.domain.validation.PasswordRules
import com.example.kirvana.domain.validation.PhoneFormatter
import com.example.kirvana.ui.components.FieldStatus
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AuthUiState(
    val email: String = "",
    val password: String = "",
    /** True once the email field has lost focus at least once. */
    val emailTouched: Boolean = false,
    /** The error that is SHOWN. It is only set on blur, and after that it updates live until it clears. */
    val emailError: EmailError? = null,
    val passwordRules: Set<PasswordRule> = emptySet(),
    val phoneDigits: String = "",
    val country: Country = Countries.all.first(),
    val socialLoading: SocialProvider? = null,
    val loginLoading: Boolean = false,
    val loginError: String? = null,
    val signUpLoading: Boolean = false,
    val smsLoading: Boolean = false,
) {
    val emailStatus: FieldStatus
        get() = when {
            emailError != null -> FieldStatus.Error
            emailTouched && EmailValidator.validate(email) == null -> FieldStatus.Valid
            else -> FieldStatus.Default
        }

    val emailErrorMessage: String? get() = emailError?.let(EmailValidator::message)

    val canCreateAccount: Boolean
        get() = EmailValidator.validate(email) == null && passwordRules.size == PasswordRule.entries.size

    val canSendCode: Boolean get() = PhoneFormatter.isComplete(phoneDigits)
}

sealed interface AuthEvent {
    data object LoggedIn : AuthEvent
    data object SocialSignedIn : AuthEvent
    data object EmailCodeSent : AuthEvent
    data object SmsCodeSent : AuthEvent
}

/**
 * Keeps digits only and at most 10 of them. If the user pastes "+1 555 012 3456"
 * (11 digits starting with 1), the leading country 1 is dropped.
 */
internal fun normalizePhoneDigits(raw: String): String {
    val all = raw.filter(Char::isDigit)
    val national = if (all.length == 11 && all.startsWith("1")) all.drop(1) else all
    return PhoneFormatter.digits(national)
}

class AuthViewModel(
    private val auth: AuthRepository,
    private val session: SessionStore,
) : ViewModel() {

    private val _state = MutableStateFlow(
        AuthUiState(email = session.email, phoneDigits = session.phoneDigits, country = session.country),
    )
    val state: StateFlow<AuthUiState> = _state.asStateFlow()

    private val _events = Channel<AuthEvent>(Channel.BUFFERED)
    val events: Flow<AuthEvent> = _events.receiveAsFlow()

    fun onEmailChange(value: String) {
        val email = value.filterNot(Char::isWhitespace)
        session.email = email
        _state.update { s ->
            s.copy(
                email = email,
                // Before an error has been shown: never validate while typing.
                // After an error has been shown: update it live so it disappears as soon as the email is fixed.
                emailError = if (s.emailError != null) EmailValidator.validate(email) else null,
                loginError = null,
            )
        }
    }

    fun onEmailBlur() {
        _state.update { s ->
            s.copy(
                emailTouched = true,
                emailError = if (s.email.isEmpty()) null else EmailValidator.validate(s.email),
            )
        }
    }

    fun onPasswordChange(value: String) {
        _state.update { it.copy(password = value, passwordRules = PasswordRules.evaluate(value), loginError = null) }
    }

    /** Called when moving between the log-in and sign-up flows so one flow's password never seeds the other. */
    fun clearPassword() {
        _state.update { it.copy(password = "", passwordRules = emptySet(), loginError = null) }
    }

    fun onPhoneChange(raw: String) {
        val current = _state.value.phoneDigits
        // A field that already holds 10 digits ignores an 11th keystroke. Without this, a leading "1"
        // would be read as a country code and shift every digit. Pasted text ("+1 (555) ...") contains
        // non-digits, so it still goes through normalisation.
        if (current.length >= 10 && raw.length == current.length + 1 && raw.all { it in '0'..'9' }) return
        val digits = normalizePhoneDigits(raw)
        session.phoneDigits = digits
        _state.update { it.copy(phoneDigits = digits) }
    }

    fun onCountrySelected(country: Country) {
        session.country = country
        _state.update { it.copy(country = country) }
    }

    fun createAccount() {
        val s = _state.value
        if (!s.canCreateAccount || s.signUpLoading) return
        _state.update { it.copy(signUpLoading = true) }
        viewModelScope.launch {
            val result = auth.startEmailSignUp(s.email, s.password)
                .mapCatching { auth.sendCode(OtpChannel.EMAIL, s.email).getOrThrow() }
            _state.update { it.copy(signUpLoading = false) }
            if (result.isSuccess) _events.send(AuthEvent.EmailCodeSent)
        }
    }

    fun sendSmsCode() {
        val s = _state.value
        if (!s.canSendCode || s.smsLoading) return
        _state.update { it.copy(smsLoading = true) }
        viewModelScope.launch {
            val result = auth.sendCode(OtpChannel.SMS, smsDestination(s.country, s.phoneDigits))
            _state.update { it.copy(smsLoading = false) }
            if (result.isSuccess) _events.send(AuthEvent.SmsCodeSent)
        }
    }

    fun logIn() {
        val s = _state.value
        if (s.loginLoading) return
        _state.update { it.copy(loginLoading = true, loginError = null) }
        viewModelScope.launch {
            val result = auth.logIn(s.email, s.password)
            _state.update {
                it.copy(
                    loginLoading = false,
                    loginError = result.exceptionOrNull()?.let { e -> e.message ?: LOGIN_FAILED },
                )
            }
            if (result.isSuccess) _events.send(AuthEvent.LoggedIn)
        }
    }

    fun signInWith(provider: SocialProvider) {
        if (_state.value.socialLoading != null) return
        _state.update { it.copy(socialLoading = provider, loginError = null) }
        viewModelScope.launch {
            val result = auth.signInWithProvider(provider)
            _state.update { it.copy(socialLoading = null, loginError = result.exceptionOrNull()?.message) }
            if (result.isSuccess) _events.send(AuthEvent.SocialSignedIn)
        }
    }

    companion object {
        const val LOGIN_FAILED = "Check your email and password and try again."

        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val container = appContainer()
                AuthViewModel(container.auth, container.session)
            }
        }
    }
}
