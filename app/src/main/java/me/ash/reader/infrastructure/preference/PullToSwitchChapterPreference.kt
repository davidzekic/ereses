package me.ash.reader.infrastructure.preference

import android.content.Context
import androidx.compose.runtime.compositionLocalOf
import androidx.datastore.preferences.core.Preferences
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import me.ash.reader.ui.ext.DataStoreKey
import me.ash.reader.ui.ext.DataStoreKey.Companion.pullToSwitchChapter
import me.ash.reader.ui.ext.dataStore
import me.ash.reader.ui.ext.put

val LocalPullToSwitchChapter = compositionLocalOf { PullToSwitchChapterPreference.default }

class PullToSwitchChapterPreference(val value: Boolean) : Preference() {
    override fun put(context: Context, scope: CoroutineScope) {
        scope.launch {
            context.dataStore.put(DataStoreKey.pullToSwitchChapter, value)
        }
    }

    fun toggle(context: Context, scope: CoroutineScope) =
        PullToSwitchChapterPreference(!value).put(context, scope)

    companion object {
        val default = PullToSwitchChapterPreference(true)
        fun fromPreference(preference: Preferences): PullToSwitchChapterPreference {
            return PullToSwitchChapterPreference(
                preference[DataStoreKey.keys[pullToSwitchChapter]?.key as Preferences.Key<Boolean>] ?: return default
            )
        }
    }
}
