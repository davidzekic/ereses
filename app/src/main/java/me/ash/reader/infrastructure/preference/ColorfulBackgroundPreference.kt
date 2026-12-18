package me.ash.reader.infrastructure.preference

import android.content.Context
import androidx.compose.runtime.compositionLocalOf
import androidx.datastore.preferences.core.Preferences
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import me.ash.reader.ui.ext.DataStoreKey
import me.ash.reader.ui.ext.DataStoreKey.Companion.colorfulBackground
import me.ash.reader.ui.ext.dataStore
import me.ash.reader.ui.ext.put

val LocalColorfulBackground = compositionLocalOf { ColorfulBackgroundPreference.default }

/** Paints screen backgrounds in the accent colour instead of white or near-black. */
object ColorfulBackgroundPreference {

    const val default = true

    fun put(context: Context, scope: CoroutineScope, value: Boolean) {
        scope.launch(Dispatchers.IO) {
            context.dataStore.put(DataStoreKey.colorfulBackground, value)
        }
    }

    fun fromPreferences(preferences: Preferences) =
        preferences[DataStoreKey.keys[colorfulBackground]?.key as Preferences.Key<Boolean>]
            ?: default
}
