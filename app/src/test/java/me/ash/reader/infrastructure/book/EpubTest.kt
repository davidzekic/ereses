package me.ash.reader.infrastructure.book

import java.io.File
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class EpubTest {

    @get:Rule val folder = TemporaryFolder()

    private fun epub(vararg entries: Pair<String, String>): File {
        val file = folder.newFile()
        ZipOutputStream(file.outputStream()).use { zip ->
            entries.forEach { (name, text) ->
                zip.putNextEntry(ZipEntry(name))
                zip.write(text.toByteArray())
                zip.closeEntry()
            }
        }
        return file
    }

    private fun unpack(vararg entries: Pair<String, String>): File =
        File(folder.newFolder(), "book").also { EpubExtractor.extract(epub(*entries), it) }

    private val container =
        "META-INF/container.xml" to
            """<?xml version="1.0"?><container><rootfiles>
            <rootfile full-path="OEBPS/content.opf"/></rootfiles></container>"""

    private fun opf(manifest: String) =
        "OEBPS/content.opf" to
            """<?xml version="1.0"?>
            <package xmlns:dc="http://purl.org/dc/elements/1.1/">
              <metadata><dc:title>Na Drini ćuprija</dc:title><dc:creator>Ivo Andrić</dc:creator>
                <meta name="cover" content="pic"/></metadata>
              <manifest>$manifest
                <item id="a" href="one%20a.xhtml" media-type="application/xhtml+xml"/>
                <item id="b" href="two.xhtml" media-type="application/xhtml+xml"/>
                <item id="pic" href="pic.jpg" media-type="image/jpeg"/>
              </manifest>
              <spine><itemref idref="a"/><itemref idref="b"/></spine>
            </package>"""

    private fun page(body: String) =
        """<?xml version="1.0" encoding="utf-8"?>
        <html xmlns="http://www.w3.org/1999/xhtml"><head><title/></head><body>$body</body></html>"""

    private val chapters =
        arrayOf(
            "OEBPS/one a.xhtml" to page("<h1>I</h1><p>Prva.</p>"),
            "OEBPS/two.xhtml" to page("<p id=\"here\">Druga.</p>"),
            "OEBPS/pic.jpg" to "jpg",
        )

    @Test
    fun readsAnEpub3() {
        val book =
            EpubParser.parse(
                unpack(
                    container,
                    opf(
                        """<item id="nav" href="nav.xhtml" properties="nav" media-type="application/xhtml+xml"/>"""
                    ),
                    "OEBPS/nav.xhtml" to
                        page(
                            """<nav epub:type="toc"><ol><li><a href="one%20a.xhtml">Prvo</a>
                            <ol><li><a href="two.xhtml#here">Drugo</a></li></ol></li></ol></nav>"""
                        ),
                    *chapters,
                )
            )

        assertEquals("Na Drini ćuprija", book.title)
        assertEquals("Ivo Andrić", book.author)
        assertEquals("pic.jpg", book.cover?.name)
        assertEquals(listOf("one a.xhtml", "two.xhtml"), book.chapters.map { it.name })
        assertEquals(
            listOf(TocEntry("Prvo", 0, null, 0), TocEntry("Drugo", 1, "here", 1)),
            book.toc,
        )
    }

    @Test
    fun readsTheContentsOfAnEpub2() {
        val book =
            EpubParser.parse(
                unpack(
                    container,
                    opf("""<item id="ncx" href="toc.ncx" media-type="application/x-dtbncx+xml"/>"""),
                    "OEBPS/toc.ncx" to
                        """<ncx><navMap><navPoint><navLabel><text>Prvo</text></navLabel>
                        <content src="one%20a.xhtml"/></navPoint></navMap></ncx>""",
                    *chapters,
                )
            )

        assertEquals(listOf(TocEntry("Prvo", 0, null, 0)), book.toc)
    }

    @Test(expected = EpubException::class)
    fun refusesFilesThatLeaveTheFolder() {
        unpack("../escaped.txt" to "x")
    }

    @Test(expected = EpubException::class)
    fun refusesBooksThatUnpackTooLarge() {
        EpubExtractor.extract(epub("big" to "x".repeat(2000)), folder.newFolder(), maxBytes = 1000)
    }

    @Test
    fun refusesProtectedBooksButNotScrambledFonts() {
        fun encryption(algorithm: String) =
            "META-INF/encryption.xml" to
                """<encryption><enc:EncryptedData><enc:EncryptionMethod Algorithm="$algorithm"/>
                </enc:EncryptedData></encryption>"""

        unpack(encryption("http://www.idpf.org/2008/embedding"))
        val error =
            runCatching { unpack(encryption("http://www.w3.org/2001/04/xmlenc#aes128-cbc")) }
                .exceptionOrNull()
        assertEquals(EpubException.Reason.Protected, (error as EpubException).reason)
    }

    private fun blocks(body: String): List<Block> =
        ChapterText.blocks(folder.newFile().apply { writeText(page(body)) })

    @Test
    fun selfClosedTagsDoNotSwallowTheChapter() {
        val blocks = blocks("""<p><a id="x"/>Jedan</p><div/><p>Dva</p>""")

        assertEquals(listOf("Jedan", "Dva"), blocks.map { it.text })
        assertTrue("x" in blocks[0].anchors)
        assertFalse(blocks[0].html.contains("/>"))
    }

    @Test
    fun splitsWrappersIntoBlocksAndKeepsTheirAnchors() {
        val blocks =
            blocks(
                """<div id="part"><section><h2>Glava</h2>Goli tekst
                <p>Pasus</p></section></div><ul><li>a</li><li>b</li></ul>"""
            )

        assertEquals(listOf("Glava", "Goli tekst", "Pasus", "a b"), blocks.map { it.text })
        assertTrue("part" in blocks[0].anchors)
        assertTrue(blocks[1].html.startsWith("<p>"))
    }

    @Test
    fun turnsSvgCoversIntoPicturesWithFullAddresses() {
        val blocks =
            blocks(
                """<div><svg xmlns:xlink="http://www.w3.org/1999/xlink"><image xlink:href="pic.jpg"/></svg></div>"""
            )

        assertEquals(1, blocks.size)
        assertTrue(blocks[0].html, blocks[0].html.contains("src=\"file:"))
    }

    @Test
    fun searchIgnoresCaseAndDiacritics() {
        val blocks = blocks("<p>Ništa</p><p>Na ĆUPRIJI kod đavola</p>")

        assertEquals(listOf(1), ChapterText.search(0, blocks, "cuprij").map { it.block })
        assertEquals("Na ĆUPRIJI kod đavola", ChapterText.search(0, blocks, "davol").single().snippet)
        assertNull(ChapterText.search(0, blocks, "nema").firstOrNull())
    }
}
