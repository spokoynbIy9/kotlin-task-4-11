package ru.urfu.chucknorrisdemo.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.first

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "joke_prefs")

class JokeLocalDataSource(private val context: Context) {
    private val jokeTextKey = stringPreferencesKey("last_joke_text")
    private val jokeCategoryKey = stringPreferencesKey("last_joke_category")

    suspend fun saveJoke(text: String, category: String?) {
        context.dataStore.edit { preferences ->
            preferences[jokeTextKey] = text
            category?.let {
                preferences[jokeCategoryKey] = it
            } ?: run {
                preferences.remove(jokeCategoryKey)
            }
        }
    }

    suspend fun getLastJoke(): Pair<String, String?>? {
        return try {
            val prefs = context.dataStore.data.first()
            val text = prefs[jokeTextKey] ?: return null
            val category = prefs[jokeCategoryKey]
            Pair(text, category)
        } catch (e: Exception) {
            null
        }
    }
}

