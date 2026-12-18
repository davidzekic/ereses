package me.ash.reader.infrastructure.preference

import android.content.Context
import androidx.compose.runtime.compositionLocalOf
import androidx.datastore.preferences.core.Preferences
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import me.ash.reader.ui.ext.DataStoreKey
import me.ash.reader.ui.ext.DataStoreKey.Companion.paletteStyle
import me.ash.reader.ui.ext.dataStore
import me.ash.reader.ui.ext.put

val LocalPaletteStyle = compositionLocalOf { PaletteStylePreference.default }

/** How colourful the scheme generated from a seed colour is. */
object PaletteStylePreference {

    const val calm = 0
    const val vibrant = 1
    const val expressive = 2
    const val mono = 3
    const val default = expressive

    fun put(context: Context, scope: CoroutineScope, value: Int) {
        scope.launch(Dispatchers.IO) { context.dataStore.put(DataStoreKey.paletteStyle, value) }
    }

    fun fromPreferences(preferences: Preferences) =
        preferences[DataStoreKey.keys[paletteStyle]?.key as Preferences.Key<Int>] ?: default
}
