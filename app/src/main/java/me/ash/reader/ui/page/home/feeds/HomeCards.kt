package me.ash.reader.ui.page.home.feeds

import androidx.datastore.preferences.core.stringPreferencesKey
import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringSetPreferencesKey
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import me.ash.reader.ui.ext.dataStore

/** The id of the books card among the ids of the categories. */
const val BooksCard = "books"

// Every chosen size, as "L:id" for a large card and "S:id" for a small one.
private val Sizes = stringSetPreferencesKey("homeCardSizes")

private val Order = stringPreferencesKey("homeCardOrder")

/** The ids of the cards as they were last arranged, empty before that. */
fun Context.homeCardOrder(): Flow<List<String>> =
    dataStore.data.map { preferences ->
        preferences[Order].orEmpty().split('\n').filter { it.isNotEmpty() }
    }

suspend fun Context.setHomeCardOrder(ids: List<String>) {
    dataStore.edit { it[Order] = ids.joinToString("\n") }
}

/**
 * The cards in the arranged order, new ones after them. Ids that are not around at the moment, such
 * as of a category the filter leaves empty, keep their places.
 */
fun arrangeCards(present: List<String>, saved: List<String>): List<String> =
    saved + present.filter { it !in saved }

/** [ids] with [id] moved to where [target] is. */
fun moveCard(ids: List<String>, id: String, target: String): List<String> {
    val from = ids.indexOf(id)
    val to = ids.indexOf(target)
    if (from < 0 || to < 0 || from == to) return ids
    return ids.toMutableList().apply { add(to, removeAt(from)) }
}

/** The cards whose size was chosen: true for large. */
fun Context.homeCardSizes(): Flow<Map<String, Boolean>> =
    dataStore.data.map { preferences ->
        preferences[Sizes].orEmpty().associate { it.drop(2) to it.startsWith("L:") }
    }

suspend fun Context.setHomeCardSize(id: String, large: Boolean) {
    dataStore.edit { preferences ->
        val others = preferences[Sizes].orEmpty().filterNot { it.drop(2) == id }.toSet()
        preferences[Sizes] = others + ((if (large) "L:" else "S:") + id)
    }
}

/**
 * Which cards take a whole row of the two columns. A card nobody chose a size for is small, unless
 * it would be left alone in its row.
 */
fun wideCards(chosen: List<Boolean?>): List<Boolean> {
    var column = 0
    return chosen.mapIndexed { index, large ->
        val alone = column == 0 && (index == chosen.lastIndex || chosen[index + 1] == true)
        val wide = large ?: alone
        column = if (wide) 0 else 1 - column
        wide
    }
}
