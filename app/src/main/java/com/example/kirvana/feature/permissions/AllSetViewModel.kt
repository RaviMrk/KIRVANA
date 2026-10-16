package com.example.kirvana.feature.permissions

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.kirvana.data.session.SessionStore
import com.example.kirvana.di.appContainer
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

class AllSetViewModel(session: SessionStore) : ViewModel() {

    val title: StateFlow<String> = session.profile
        .map { allSetTitle(it.displayName) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = allSetTitle(session.profile.value.displayName),
        )

    companion object {
        fun allSetTitle(displayName: String): String {
            val name = displayName.trim()
            return if (name.isEmpty()) "You're all set" else "You're all set, $name"
        }

        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer { AllSetViewModel(session = appContainer().session) }
        }
    }
}
