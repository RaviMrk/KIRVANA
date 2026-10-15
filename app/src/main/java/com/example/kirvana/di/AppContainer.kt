package com.example.kirvana.di

import android.content.Context
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.CreationExtras
import com.example.kirvana.KirvanaApp
import com.example.kirvana.core.Clock
import com.example.kirvana.core.SystemClock
import com.example.kirvana.data.auth.AuthRepository
import com.example.kirvana.data.auth.MockAuthRepository
import com.example.kirvana.data.content.ContentRepository
import com.example.kirvana.data.content.MockContentRepository
import com.example.kirvana.data.prefs.DataStoreReadingPrefs
import com.example.kirvana.data.prefs.ReadingPrefsRepository
import com.example.kirvana.data.session.SessionStore

/** Manual DI. One instance per process, owned by KirvanaApp. */
class AppContainer(context: Context) {
    val clock: Clock = SystemClock
    val session = SessionStore()
    val auth: AuthRepository = MockAuthRepository(clock)
    val content: ContentRepository = MockContentRepository()
    val readingPrefs: ReadingPrefsRepository = DataStoreReadingPrefs(context.applicationContext)
}

/**
 * Use inside `viewModelFactory { initializer { val c = appContainer(); MyViewModel(c.auth) } }`.
 */
fun CreationExtras.appContainer(): AppContainer =
    (this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as KirvanaApp).container
