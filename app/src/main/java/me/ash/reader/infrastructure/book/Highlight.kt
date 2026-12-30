package me.ash.reader.infrastructure.book

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Text the reader picked out, with a note if they wrote one. It runs from [start] in block [block]
 * to [end] in block [endBlock] of a chapter. Both offsets count only the characters that
 * [HighlightText.key] keeps, so they hold however the block is broken into lines on screen.
 */
@Entity(tableName = "highlight")
data class Highlight(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val bookId: String,
    val chapter: Int,
    val block: Int,
    val start: Int,
    val endBlock: Int,
    val end: Int,
    val quote: String,
    val color: Int,
    val note: String = "",
    val createdAt: Long,
)

/** A stretch of the text of a chapter, [end] excluded. */
data class TextRange(val block: Int, val start: Int, val endBlock: Int, val end: Int) {
    fun overlaps(other: TextRange) =
        before(block, start, other.endBlock, other.end) &&
            before(other.block, other.start, endBlock, end)

    fun union(other: TextRange): TextRange {
        val first = if (before(block, start, other.block, other.start)) this else other
        val last = if (before(endBlock, end, other.endBlock, other.end)) other else this
        return TextRange(first.block, first.start, last.endBlock, last.end)
    }

    private fun before(block: Int, at: Int, otherBlock: Int, otherAt: Int) =
        block < otherBlock || (block == otherBlock && at < otherAt)
}

val Highlight.range
    get() = TextRange(block, start, endBlock, end)

object HighlightText {

    /** Space and list bullets come and go between a book, the screen and a copied selection. */
    private fun kept(char: Char) = !char.isWhitespace() && char != ' ' && char != '•'

    private val listNumber = Regex("""(?m)^\s*\d+\.\s+""")

    fun key(text: String): String = buildString(text.length) {
        for (char in text) if (kept(char)) append(char.lowercaseChar())
    }

    /** Every place in the chapter where [selected] appears. */
    fun find(blocks: List<Block>, selected: String): List<TextRange> {
        val keys = blocks.map { key(it.text) }
        val all = keys.joinToString("")
        // The numbers of a numbered list are drawn, but are not part of the text of the book.
        val needle =
            key(selected).let { if (it in all) it else key(selected.replace(listNumber, "")) }
        if (needle.isEmpty()) return emptyList()

        val starts = IntArray(keys.size)
        for (index in 1 until keys.size) starts[index] = starts[index - 1] + keys[index - 1].length
        fun blockAt(at: Int) = starts.indices.last { starts[it] <= at && keys[it].isNotEmpty() }

        return generateSequence(all.indexOf(needle).takeIf { it >= 0 }) { previous ->
                all.indexOf(needle, previous + 1).takeIf { it >= 0 }
            }
            .map { at ->
                val last = at + needle.length - 1
                val block = blockAt(at)
                val endBlock = blockAt(last)
                TextRange(block, at - starts[block], endBlock, last - starts[endBlock] + 1)
            }
            .toList()
    }

    /** The words of [range], as they stand in the book. */
    fun quote(blocks: List<Block>, range: TextRange): String =
        (range.block..range.endBlock)
            .mapNotNull { index ->
                val text = blocks.getOrNull(index)?.text ?: return@mapNotNull null
                val at = positions(text)
                val from = if (index == range.block) range.start else 0
                val to = if (index == range.endBlock) range.end else at.size
                if (from >= to || from !in at.indices) null
                else text.substring(at[from], at[(to - 1).coerceAtMost(at.lastIndex)] + 1)
            }
            .joinToString("\n")

    /** Where in [text] each character of its key stands. */
    private fun positions(text: String): IntArray =
        text.indices.filter { kept(text[it]) }.toIntArray()

    /**
     * Where [text], a piece of a block as it is drawn, begins in the key of the whole [blockText],
     * line by line: each line that is found comes with its offset.
     */
    private fun lines(blockText: String, text: String): List<Pair<IntRange, Int>> {
        val block = key(blockText)
        val whole = block.indexOf(key(text))
        if (whole >= 0) return listOf(text.indices to whole)

        var searched = 0
        var at = 0
        return text.split('\n').mapNotNull { line ->
            val from = at
            at += line.length + 1
            val number = listNumber.find(line)?.value?.length ?: 0
            val key = key(line.substring(number))
            val found = if (key.isEmpty()) -1 else block.indexOf(key, searched)
            if (found < 0) null
            else {
                searched = found + key.length
                (from + number until from + line.length) to found
            }
        }
    }

    /**
     * Which characters of [text], drawn for block [block], fall inside [range]. Spaces between two
     * marked characters are marked with them.
     */
    fun inText(blockText: String, text: String, block: Int, range: TextRange): List<IntRange> {
        if (block < range.block || block > range.endBlock) return emptyList()
        val from = if (block == range.block) range.start else 0
        val to = if (block == range.endBlock) range.end else Int.MAX_VALUE

        return lines(blockText, text).mapNotNull { (line, offset) ->
            var position = offset
            var first = -1
            var last = -1
            for (index in line) {
                if (!kept(text[index])) continue
                if (position >= from && position < to) {
                    if (first < 0) first = index
                    last = index
                }
                position++
            }
            if (first < 0) null else first..last
        }
    }

    /** Where in [text] the character [offset] of the key of its block stands, if it is there. */
    fun indexIn(blockText: String, text: String, offset: Int): Int? {
        val range = TextRange(0, offset, 0, offset + 1)
        return inText(blockText, text, 0, range).firstOrNull()?.first
    }
}
