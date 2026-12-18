package me.ash.reader.infrastructure.preference

import android.content.Context
import androidx.compose.runtime.compositionLocalOf
import androidx.datastore.preferences.core.Preferences
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import me.ash.reader.ui.ext.DataStoreKey
import me.ash.reader.ui.ext.DataStoreKey.Companion.readingPalette
import me.ash.reader.ui.ext.dataStore
import me.ash.reader.ui.ext.put

val LocalReadingPalette = compositionLocalOf { ReadingPalettePreference.default }

object ReadingPalettePreference {

    const val default = 0

    fun put(context: Context, scope: CoroutineScope, value: Int) {
        scope.launch {
            context.dataStore.put(DataStoreKey.readingPalette, value)
        }
    }

    @Suppress("UNCHECKED_CAST")
    fun fromPreferences(preferences: Preferences) =
        preferences[DataStoreKey.keys[readingPalette]?.key as Preferences.Key<Int>] ?: default
}
