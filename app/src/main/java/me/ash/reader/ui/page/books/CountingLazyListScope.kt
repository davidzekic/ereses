package me.ash.reader.ui.page.books

import me.ash.reader.ui.component.reader.BlockHighlights
import me.ash.reader.ui.component.reader.LocalBlockHighlights
import me.ash.reader.ui.component.reader.LocalSearchMark
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.foundation.lazy.LazyItemScope
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.runtime.Composable

/** Counts the items put into a list, to tell which of them each block of a chapter became. */
class CountingLazyListScope(private val list: LazyListScope) : LazyListScope by list {
    var count = 0
        private set

    /** Searched words to pick out in whatever is put into the list from now on. */
    var mark: String? = null

    /** The highlights of the block now being put into the list. */
    var highlights: BlockHighlights? = null

    override fun item(
        key: Any?,
        contentType: Any?,
        content: @Composable LazyItemScope.() -> Unit,
    ) {
        count++
        val marked = mark
        val highlighted = highlights
        list.item(key, contentType) {
            CompositionLocalProvider(
                LocalSearchMark provides marked,
                LocalBlockHighlights provides highlighted,
            ) {
                content()
            }
        }
    }

    override fun items(
        count: Int,
        key: ((index: Int) -> Any)?,
        contentType: (index: Int) -> Any?,
        itemContent: @Composable LazyItemScope.(index: Int) -> Unit,
    ) {
        this.count += count
        val marked = mark
        val highlighted = highlights
        list.items(count, key, contentType) { index ->
            CompositionLocalProvider(
                LocalSearchMark provides marked,
                LocalBlockHighlights provides highlighted,
            ) {
                itemContent(index)
            }
        }
    }
}

/** Where in the list each block starts. */
class ChapterLayout {
    private var starts = IntArray(0)

    fun update(starts: IntArray) {
        this.starts = starts
    }

    fun itemOf(block: Int): Int = starts.getOrElse(block) { 0 }

    /** The block the item belongs to. */
    fun blockAt(item: Int): Int = starts.indexOfLast { it <= item }.coerceAtLeast(0)
}
