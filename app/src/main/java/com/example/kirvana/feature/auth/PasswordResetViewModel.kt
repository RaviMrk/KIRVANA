package com.example.kirvana.feature.auth

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.kirvana.data.auth.AuthRepository
import com.example.kirvana.di.appContainer
import com.example.kirvana.domain.validation.EmailError
import com.example.kirvana.domain.validation.EmailValidator
import com.example.kirvana.ui.components.FieldStatus
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class PasswordResetUiState(
    val email: String = "",
    val emailError: EmailError? = null,
    val sending: Boolean = false,
) {
    val emailStatus: FieldStatus get() = if (emailError != null) FieldStatus.Error else FieldStatus.Default
    val emailErrorMessage: String? get() = emailError?.let(EmailValidator::message)
}

sealed interface PasswordResetEvent {
    data class LinkSent(val email: String) : PasswordResetEvent
    data object SentAgain : PasswordResetEvent
}

class PasswordResetViewModel(
    private val auth: AuthRepository,
    handle: SavedStateHandle,
) : ViewModel() {

    private val _state = MutableStateFlow(PasswordResetUiState(email = handle.get<String>(ARG_EMAIL).orEmpty()))
    val state: StateFlow<PasswordResetUiState> = _state.asStateFlow()

    private val _events = Channel<PasswordResetEvent>(Channel.BUFFERED)
    val events: Flow<PasswordResetEvent> = _events.receiveAsFlow()

    fun onEmailChange(value: String) {
        val email = value.filterNot(Char::isWhitespace)
        _state.update { s -> s.copy(email = email, emailError = if (s.emailError != null) EmailValidator.validate(email) else null) }
    }

    fun onEmailBlur() {
        _state.update { s -> s.copy(emailError = if (s.email.isEmpty()) null else EmailValidator.validate(s.email)) }
    }

    /** The user pressed Send, so showing the validation result now counts as after the action, not mid-typing. */
    fun sendLink() {
        val s = _state.value
        if (s.sending) return
        val error = EmailValidator.validate(s.email)
        if (error != null) {
            _state.update { it.copy(emailError = error) }
            return
        }
        _state.update { it.copy(sending = true) }
        viewModelScope.launch {
            auth.sendPasswordReset(s.email)       // always succeeds: same message whether or not the email exists
            _state.update { it.copy(sending = false) }
            _events.send(PasswordResetEvent.LinkSent(s.email))
        }
    }

    fun resend() {
        val email = _state.value.email
        viewModelScope.launch {
            auth.sendPasswordReset(email)
            _events.send(PasswordResetEvent.SentAgain)
        }
    }

    companion object {
        const val ARG_EMAIL = "email"

        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer { PasswordResetViewModel(appContainer().auth, createSavedStateHandle()) }
        }
    }
}
