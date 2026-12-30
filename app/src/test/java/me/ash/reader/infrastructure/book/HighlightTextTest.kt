package me.ash.reader.infrastructure.book

import org.junit.Assert.assertEquals
import org.junit.Test

class HighlightTextTest {

    private fun block(text: String) = Block("<p>$text</p>", text, emptySet())

    private val blocks =
        listOf(block("The clock had stopped."), block(""), block("The clock was old."))

    private fun marked(text: String, block: Int, range: TextRange) =
        HighlightText.inText(blocks[block].text, text, block, range).map { text.substring(it) }

    @Test
    fun `finds every place the selection appears at`() {
        assertEquals(
            listOf(TextRange(0, 0, 0, 8), TextRange(2, 0, 2, 8)),
            HighlightText.find(blocks, "The clock"),
        )
    }

    @Test
    fun `a selection over two blocks keeps both ends`() {
        val range = HighlightText.find(blocks, "stopped.\nThe clock").single()
        assertEquals(TextRange(0, 11, 2, 8), range)
        assertEquals("stopped.\nThe clock", HighlightText.quote(blocks, range))
        assertEquals(listOf("stopped."), marked(blocks[0].text, 0, range))
        assertEquals(listOf("The clock"), marked(blocks[2].text, 2, range))
    }

    @Test
    fun `a piece of a block is marked where it lies in the whole`() {
        val range = HighlightText.find(blocks, "had stopped").single()
        assertEquals(listOf("had stopped"), marked("had stopped.", 0, range))
        assertEquals(emptyList<String>(), marked("The clock", 0, range))
    }

    @Test
    fun `list numbers on screen are not part of the book`() {
        val list = listOf(block("first second"))
        val range = HighlightText.find(list, "1. first\n2. second").single()
        assertEquals(TextRange(0, 0, 0, 11), range)
        val drawn = "1. first\n2. second"
        assertEquals(
            listOf("first", "second"),
            HighlightText.inText(list[0].text, drawn, 0, range).map { drawn.substring(it) },
        )
    }

    @Test
    fun `highlights overlap only when they share a character`() {
        val first = TextRange(0, 0, 0, 5)
        assertEquals(false, first.overlaps(TextRange(0, 5, 0, 8)))
        assertEquals(true, first.overlaps(TextRange(0, 4, 2, 1)))
        assertEquals(TextRange(0, 0, 2, 1), first.union(TextRange(0, 4, 2, 1)))
    }
}
