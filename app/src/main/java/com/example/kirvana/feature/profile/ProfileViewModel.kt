package com.example.kirvana.feature.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.kirvana.data.model.AgeRange
import com.example.kirvana.data.model.AppLanguage
import com.example.kirvana.data.model.Sex
import com.example.kirvana.data.model.UserProfile
import com.example.kirvana.data.session.SessionStore
import com.example.kirvana.di.appContainer
import java.util.Locale
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class ProfileUiState(
    val step: Int = 1,
    val firstName: String = "",
    val lastName: String = "",
    val nickname: String = "",
    val ageRange: AgeRange? = null,
    val sex: Sex? = null,
    val language: AppLanguage = AppLanguage.EN,
) {
    val hasName: Boolean get() = firstName.isNotBlank() && lastName.isNotBlank()

    val canContinue: Boolean
        get() = when (step) {
            1 -> hasName
            2 -> ageRange != null
            3 -> sex != null
            else -> true
        }

    val disabledReason: String?
        get() = if (canContinue) null else when (step) {
            1 -> "Enter your first and last name to continue."
            2 -> "Choose your age range to continue."
            else -> "Choose an option to continue."
        }

    val isLastStep: Boolean get() = step == ProfileViewModel.STEP_COUNT

    val ctaLabel: String get() = if (isLastStep) "Finish profile" else "Continue"
}

class ProfileViewModel(
    private val session: SessionStore,
    defaultLanguage: AppLanguage = AppLanguage.fromLocale(Locale.getDefault()),
) : ViewModel() {

    private val _state = MutableStateFlow(initialState(session.profile.value, defaultLanguage))
    val state: StateFlow<ProfileUiState> = _state.asStateFlow()

    fun onFirstNameChange(value: String) = _state.update { it.copy(firstName = value) }
    fun onLastNameChange(value: String) = _state.update { it.copy(lastName = value) }
    fun onNicknameChange(value: String) = _state.update { it.copy(nickname = value) }
    fun onAgeSelect(value: AgeRange) = _state.update { it.copy(ageRange = value) }
    fun onSexSelect(value: Sex) = _state.update { it.copy(sex = value) }
    fun onLanguageSelect(value: AppLanguage) = _state.update { it.copy(language = value) }

    /** Moves to the next step. Returns false if the step is incomplete or this is the last step. */
    fun next(): Boolean {
        val s = _state.value
        if (!s.canContinue || s.isLastStep) return false
        _state.update { it.copy(step = it.step + 1) }
        return true
    }

    /** Goes back one step. Returns false on step 1, so the caller pops the screen. */
    fun back(): Boolean {
        if (_state.value.step <= 1) return false
        _state.update { it.copy(step = it.step - 1) }
        return true
    }

    /** Persists the profile. Only valid on the last step with every required answer present. */
    fun finish(): Boolean {
        val s = _state.value
        if (!s.isLastStep || !s.hasName || s.ageRange == null || s.sex == null) return false
        session.updateProfile {
            it.copy(
                firstName = s.firstName.trim(),
                lastName = s.lastName.trim(),
                nickname = s.nickname.trim().ifBlank { null },
                ageRange = s.ageRange,
                sex = s.sex,
                language = s.language,
            )
        }
        return true
    }

    companion object {
        const val STEP_COUNT = 4

        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer { ProfileViewModel(session = appContainer().session) }
        }

        private fun initialState(existing: UserProfile, defaultLanguage: AppLanguage) = ProfileUiState(
            firstName = existing.firstName,
            lastName = existing.lastName,
            nickname = existing.nickname.orEmpty(),
            ageRange = existing.ageRange,
            sex = existing.sex,
            // A profile that was never finished has a blank first name: pre-select from the device locale.
            language = if (existing.firstName.isBlank()) defaultLanguage else existing.language,
        )
    }
}
