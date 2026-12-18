package me.ash.reader.infrastructure.preference

import android.content.Context
import androidx.compose.runtime.compositionLocalOf
import androidx.datastore.preferences.core.Preferences
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import me.ash.reader.ui.ext.DataStoreKey
import me.ash.reader.ui.ext.DataStoreKey.Companion.readingCustomText
import me.ash.reader.ui.ext.dataStore
import me.ash.reader.ui.ext.put

val LocalReadingCustomText = compositionLocalOf { ReadingCustomTextPreference.default }

object ReadingCustomTextPreference {

    const val default = "#3B2F1E"

    fun put(context: Context, scope: CoroutineScope, value: String) {
        scope.launch {
            context.dataStore.put(DataStoreKey.readingCustomText, value)
        }
    }

    @Suppress("UNCHECKED_CAST")
    fun fromPreferences(preferences: Preferences) =
        preferences[DataStoreKey.keys[readingCustomText]?.key as Preferences.Key<String>] ?: default
}
