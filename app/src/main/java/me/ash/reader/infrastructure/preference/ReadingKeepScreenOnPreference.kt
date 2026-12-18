package me.ash.reader.infrastructure.preference

import android.content.Context
import androidx.compose.runtime.compositionLocalOf
import androidx.datastore.preferences.core.Preferences
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import me.ash.reader.ui.ext.DataStoreKey
import me.ash.reader.ui.ext.DataStoreKey.Companion.readingKeepScreenOn
import me.ash.reader.ui.ext.dataStore
import me.ash.reader.ui.ext.put

val LocalReadingKeepScreenOn = compositionLocalOf { ReadingKeepScreenOnPreference.default }

object ReadingKeepScreenOnPreference {

    const val default = false

    fun put(context: Context, scope: CoroutineScope, value: Boolean) {
        scope.launch {
            context.dataStore.put(DataStoreKey.readingKeepScreenOn, value)
        }
    }

    @Suppress("UNCHECKED_CAST")
    fun fromPreferences(preferences: Preferences) =
        preferences[DataStoreKey.keys[readingKeepScreenOn]?.key as Preferences.Key<Boolean>] ?: default
}
