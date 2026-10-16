package com.example.kirvana.feature.permissions

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.kirvana.data.model.Consents
import com.example.kirvana.data.session.SessionStore
import com.example.kirvana.di.appContainer
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class ConsentUiState(
    val hipaaAgreed: Boolean = false,
    val personalisedTips: Boolean = false,
    val research: Boolean = false,
) {
    val canContinue: Boolean get() = hipaaAgreed
    val disabledReason: String? get() = if (canContinue) null else "Agree to the HIPAA Authorization to continue."
    fun toConsents() = Consents(hipaaAgreed = hipaaAgreed, personalisedTips = personalisedTips, research = research)
}

class ConsentViewModel(private val session: SessionStore) : ViewModel() {

    private val _state = MutableStateFlow(
        session.consents.value.let { ConsentUiState(it.hipaaAgreed, it.personalisedTips, it.research) },
    )
    val state: StateFlow<ConsentUiState> = _state.asStateFlow()

    fun setHipaaAgreed(value: Boolean) = _state.update { it.copy(hipaaAgreed = value) }
    fun setPersonalisedTips(value: Boolean) = _state.update { it.copy(personalisedTips = value) }
    fun setResearch(value: Boolean) = _state.update { it.copy(research = value) }

    /** Saves the choices to the session. Returns false (and saves nothing) until HIPAA is agreed. */
    fun submit(): Boolean {
        val s = _state.value
        if (!s.canContinue) return false
        session.updateConsents { s.toConsents() }
        return true
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer { ConsentViewModel(session = appContainer().session) }
        }
    }
}
