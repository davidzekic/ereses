package me.ash.reader.ui.page.home

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SubtitleTest {

    @Test
    fun subtitleOpeningTheBodyIsRepeated() {
        val content = "<figure><figcaption>Photo</figcaption></figure><p>The council  voted\non Monday.</p>"

        assertTrue(isSubtitleRepeated("The council voted on Monday.", content))
    }

    @Test
    fun separateSummaryIsNotRepeated() {
        val content = "<p>The council voted on Monday after a long debate.</p>"

        assertFalse(isSubtitleRepeated("New rules start in spring", content))
    }
}
