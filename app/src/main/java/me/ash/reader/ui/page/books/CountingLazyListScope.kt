package me.ash.reader.ui.page.books

import androidx.compose.foundation.lazy.LazyItemScope
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.runtime.Composable

/** Counts the items put into a list, to tell which of them each block of a chapter became. */
class CountingLazyListScope(private val list: LazyListScope) : LazyListScope by list {
    var count = 0
        private set

    override fun item(
        key: Any?,
        contentType: Any?,
        content: @Composable LazyItemScope.() -> Unit,
    ) {
        count++
        list.item(key, contentType, content)
    }

    override fun items(
        count: Int,
        key: ((index: Int) -> Any)?,
        contentType: (index: Int) -> Any?,
        itemContent: @Composable LazyItemScope.(index: Int) -> Unit,
    ) {
        this.count += count
        list.items(count, key, contentType, itemContent)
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
