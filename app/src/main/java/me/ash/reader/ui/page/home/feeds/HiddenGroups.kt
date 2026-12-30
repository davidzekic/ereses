package me.ash.reader.ui.page.home.feeds

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import me.ash.reader.domain.model.group.Group
import me.ash.reader.domain.service.RssService
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringSetPreferencesKey
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import me.ash.reader.ui.ext.dataStore

private val Key = stringSetPreferencesKey("hiddenHomeGroups")

/** Categories left off the home page. Their feeds and articles stay as they are. */
fun Context.hiddenGroups(): Flow<Set<String>> = dataStore.data.map { it[Key].orEmpty() }

suspend fun Context.toggleHiddenGroup(id: String) {
    dataStore.edit {
        val hidden = it[Key].orEmpty()
        it[Key] = if (id in hidden) hidden - id else hidden + id
    }
}

/** The categories of the current account that are off the home page, for bringing them back. */
@HiltViewModel
class HiddenGroupsViewModel
@Inject
constructor(
    @ApplicationContext private val context: Context,
    rssService: RssService,
) : ViewModel() {

    val hiddenFlow =
        combine(rssService.get().pullGroups(), context.hiddenGroups()) { groups, hidden ->
                groups.filter { it.id in hidden }
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList<Group>())

    fun show(id: String) {
        viewModelScope.launch { context.toggleHiddenGroup(id) }
    }
}
