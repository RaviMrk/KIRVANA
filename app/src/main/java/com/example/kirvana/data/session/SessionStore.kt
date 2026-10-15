package com.example.kirvana.data.session

import com.example.kirvana.data.model.Consents
import com.example.kirvana.data.model.Countries
import com.example.kirvana.data.model.Country
import com.example.kirvana.data.model.UserProfile
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/** In-memory session for the current run. One instance lives in AppContainer. */
class SessionStore {

    private val _profile = MutableStateFlow(UserProfile())
    val profile: StateFlow<UserProfile> = _profile.asStateFlow()
    fun updateProfile(transform: (UserProfile) -> UserProfile) = _profile.update(transform)

    private val _consents = MutableStateFlow(Consents())
    val consents: StateFlow<Consents> = _consents.asStateFlow()
    fun updateConsents(transform: (Consents) -> Consents) = _consents.update(transform)

    /** Last values typed in the auth flow (used to prefill Forgot password, OTP "sent to"). */
    @Volatile var email: String = ""
    @Volatile var phoneDigits: String = ""
    @Volatile var country: Country = Countries.all.first()
}
