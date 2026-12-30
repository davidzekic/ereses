package me.ash.reader.infrastructure.preference

import android.content.Context
import androidx.compose.runtime.compositionLocalOf
import androidx.datastore.preferences.core.Preferences
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import me.ash.reader.ui.ext.DataStoreKey
import me.ash.reader.ui.ext.DataStoreKey.Companion.readingAutoScrollSpeed
import me.ash.reader.ui.ext.dataStore
import me.ash.reader.ui.ext.put

val LocalReadingAutoScrollSpeed =
    compositionLocalOf { ReadingAutoScrollSpeedPreference.default }

/** How fast the text moves by itself, from 1 to 10. */
object ReadingAutoScrollSpeedPreference {

    const val default = 3

    fun put(context: Context, scope: CoroutineScope, value: Int) {
        scope.launch {
            context.dataStore.put(DataStoreKey.readingAutoScrollSpeed, value)
        }
    }

    fun fromPreferences(preferences: Preferences) =
        preferences[DataStoreKey.keys[readingAutoScrollSpeed]?.key as Preferences.Key<Int>] ?: default
}
