package com.example.kirvana.data.prefs

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.kirvana.data.model.TextSize
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import java.io.IOException

interface ReadingPrefsRepository {
    val textSize: Flow<TextSize>
    suspend fun setTextSize(size: TextSize)
}

private val Context.readingPrefsDataStore: DataStore<Preferences> by preferencesDataStore(name = "reading_prefs")

class DataStoreReadingPrefs(context: Context) : ReadingPrefsRepository {

    private val store = context.applicationContext.readingPrefsDataStore
    private val key = stringPreferencesKey("text_size")

    override val textSize: Flow<TextSize> = store.data
        .catch { e -> if (e is IOException) emit(emptyPreferences()) else throw e }
        .map { prefs -> prefs[key]?.let { name -> TextSize.entries.firstOrNull { it.name == name } } ?: TextSize.DEFAULT }
        .distinctUntilChanged()

    override suspend fun setTextSize(size: TextSize) {
        store.edit { it[key] = size.name }
    }
}

class InMemoryReadingPrefs(initial: TextSize = TextSize.DEFAULT) : ReadingPrefsRepository {
    private val state = MutableStateFlow(initial)
    override val textSize: Flow<TextSize> = state.asStateFlow()
    override suspend fun setTextSize(size: TextSize) {
        state.value = size
    }
}
