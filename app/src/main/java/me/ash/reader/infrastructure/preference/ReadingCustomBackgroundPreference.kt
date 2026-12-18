package me.ash.reader.infrastructure.preference

import android.content.Context
import androidx.compose.runtime.compositionLocalOf
import androidx.datastore.preferences.core.Preferences
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import me.ash.reader.ui.ext.DataStoreKey
import me.ash.reader.ui.ext.DataStoreKey.Companion.readingCustomBackground
import me.ash.reader.ui.ext.dataStore
import me.ash.reader.ui.ext.put

val LocalReadingCustomBackground = compositionLocalOf { ReadingCustomBackgroundPreference.default }

object ReadingCustomBackgroundPreference {

    const val default = "#F4ECD8"

    fun put(context: Context, scope: CoroutineScope, value: String) {
        scope.launch {
            context.dataStore.put(DataStoreKey.readingCustomBackground, value)
        }
    }

    @Suppress("UNCHECKED_CAST")
    fun fromPreferences(preferences: Preferences) =
        preferences[DataStoreKey.keys[readingCustomBackground]?.key as Preferences.Key<String>] ?: default
}
