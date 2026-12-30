package me.ash.reader.ui.page.home.feeds

import org.junit.Assert.assertEquals
import org.junit.Test

class HomeCardsTest {
    @Test
    fun aLoneCardWithoutAChosenSizeFillsItsRow() {
        assertEquals(listOf(true, false, false, true), wideCards(listOf(true, null, null, null)))
        assertEquals(listOf(true, true, true), wideCards(listOf(null, true, null)))
    }

    @Test
    fun arrangedCardsKeepTheirPlacesAndNewOnesFollow() {
        assertEquals(listOf("b", "gone", "a", "new"), arrangeCards(listOf("a", "b", "new"), listOf("b", "gone", "a")))
        assertEquals(listOf("a", "b"), arrangeCards(listOf("a", "b"), emptyList()))
    }

    @Test
    fun aCardMovesEitherWay() {
        assertEquals(listOf("b", "c", "a"), moveCard(listOf("a", "b", "c"), "a", "c"))
        assertEquals(listOf("c", "a", "b"), moveCard(listOf("a", "b", "c"), "c", "a"))
    }

    @Test
    fun aChosenSizeIsKept() {
        assertEquals(listOf(false, false, false), wideCards(listOf(false, null, false)))
    }
}
