package me.ash.reader.infrastructure.preference

import android.content.Context
import androidx.compose.runtime.compositionLocalOf
import androidx.datastore.preferences.core.Preferences
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import me.ash.reader.ui.ext.DataStoreKey
import me.ash.reader.ui.ext.DataStoreKey.Companion.bouncyMotion
import me.ash.reader.ui.ext.dataStore
import me.ash.reader.ui.ext.put

val LocalBouncyMotion = compositionLocalOf { BouncyMotionPreference.default }

/** Springy M3 Expressive motion, or the calmer standard scheme. */
object BouncyMotionPreference {

    const val default = true

    fun put(context: Context, scope: CoroutineScope, value: Boolean) {
        scope.launch { context.dataStore.put(DataStoreKey.bouncyMotion, value) }
    }

    @Suppress("UNCHECKED_CAST")
    fun fromPreferences(preferences: Preferences) =
        preferences[DataStoreKey.keys[bouncyMotion]?.key as Preferences.Key<Boolean>] ?: default
}
