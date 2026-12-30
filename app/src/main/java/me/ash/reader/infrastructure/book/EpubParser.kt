package me.ash.reader.infrastructure.book

import java.io.File
import java.net.URLDecoder
import org.jsoup.Jsoup
import org.jsoup.nodes.Document
import org.jsoup.nodes.Element
import org.jsoup.parser.Parser

/** An unpacked EPUB: its chapters in reading order and its table of contents. */
data class EpubBook(
    val title: String,
    val author: String,
    val cover: File?,
    val chapters: List<File>,
    val toc: List<TocEntry>,
)

data class TocEntry(val title: String, val chapter: Int, val anchor: String?, val depth: Int)

object EpubParser {

    fun parse(root: File): EpubBook {
        val container = xml(File(root, "META-INF/container.xml"))
        val opfPath =
            container.getElementsByTag("rootfile").firstOrNull()?.attr("full-path")
                ?: throw EpubException(EpubException.Reason.Invalid)
        val opfFile = root.child(opfPath) ?: throw EpubException(EpubException.Reason.Invalid)
        val opf = xml(opfFile)
        val base = opfFile.parentFile ?: root

        val items =
            opf.named("item")
                .mapNotNull { item ->
                    val file = root.resolve(base, item.attr("href")) ?: return@mapNotNull null
                    item.attr("id") to
                        Item(file, item.attr("media-type"), item.attr("properties").split(' '))
                }
                .toMap()

        val chapters =
            opf.named("itemref")
                .mapNotNull { items[it.attr("idref")]?.file }
                .filter { it.isFile }
        if (chapters.isEmpty()) throw EpubException(EpubException.Reason.Invalid)

        val coverId =
            opf.named("meta").firstOrNull { it.attr("name") == "cover" }?.attr("content")
        val cover =
            (items.values.firstOrNull { "cover-image" in it.properties }
                    ?: coverId?.let { items[it] }?.takeIf { it.isImage }
                    ?: items.entries
                        .firstOrNull { (id, item) ->
                            item.isImage &&
                                (id.contains("cover", true) || item.file.name.contains("cover", true))
                        }
                        ?.value)
                ?.file
                ?.takeIf { it.isFile }

        val nav = items.values.firstOrNull { "nav" in it.properties }?.file?.takeIf { it.isFile }
        val ncx =
            items.values
                .firstOrNull { it.mediaType == "application/x-dtbncx+xml" }
                ?.file
                ?.takeIf { it.isFile }
        val toc =
            nav?.let { navToc(root, it, chapters) }.orEmpty().ifEmpty {
                ncx?.let { ncxToc(root, it, chapters) }.orEmpty()
            }

        return EpubBook(
            title = opf.named("title").firstOrNull()?.text().orEmpty().trim(),
            author = opf.named("creator").joinToString { it.text().trim() },
            cover = cover,
            chapters = chapters,
            toc = toc,
        )
    }

    private class Item(val file: File, val mediaType: String, val properties: List<String>) {
        val isImage
            get() = mediaType.startsWith("image/")
    }

    private fun navToc(root: File, nav: File, chapters: List<File>): List<TocEntry> {
        val navs = xml(nav).named("nav")
        val list =
            (navs.firstOrNull { "toc" in it.attr("epub:type").split(' ') } ?: navs.firstOrNull())
                ?: return emptyList()
        return list.named("a").mapNotNull { link ->
            val depth = link.parents().count { it.localName() == "ol" } - 1
            entry(root, nav, chapters, link.attr("href"), link.text(), depth.coerceAtLeast(0))
        }
    }

    private fun ncxToc(root: File, ncx: File, chapters: List<File>): List<TocEntry> =
        xml(ncx).named("navPoint").mapNotNull { point ->
            val label = point.children().firstOrNull { it.localName() == "navLabel" }?.text()
            val source =
                point.children().firstOrNull { it.localName() == "content" }?.attr("src")
            val depth = point.parents().count { it.localName() == "navPoint" }
            entry(root, ncx, chapters, source.orEmpty(), label.orEmpty(), depth)
        }

    private fun entry(
        root: File,
        from: File,
        chapters: List<File>,
        href: String,
        title: String,
        depth: Int,
    ): TocEntry? {
        if (href.isBlank() || title.isBlank()) return null
        val file = root.resolve(from.parentFile ?: root, href) ?: return null
        val chapter = chapters.indexOf(file)
        if (chapter < 0) return null
        val anchor = href.substringAfter('#', "").ifEmpty { null }
        return TocEntry(title.trim(), chapter, anchor, depth)
    }

    private fun xml(file: File): Document {
        if (!file.isFile) throw EpubException(EpubException.Reason.Invalid)
        return file.inputStream().use { Jsoup.parse(it, null, "", Parser.xmlParser()) }
    }

    /** Elements by name, whatever namespace prefix the book writes them with. */
    private fun Element.named(name: String): List<Element> =
        allElements.filter { it.localName() == name }

    private fun Element.localName() = tagName().substringAfter(':')

    /** The file a link inside the book points at, or null if it leads out of the book. */
    private fun File.resolve(base: File, href: String): File? {
        val path = href.substringBefore('#')
        if (path.isEmpty() || "://" in path) return null
        val decoded =
            runCatching { URLDecoder.decode(path.replace("+", "%2B"), "UTF-8") }.getOrDefault(path)
        return File(base, decoded).canonicalFile.takeIf { it.isInside(this) }
    }

    private fun File.child(path: String): File? =
        File(this, path).canonicalFile.takeIf { it.isInside(this) }
}

internal fun File.isInside(directory: File): Boolean =
    canonicalPath.startsWith(directory.canonicalPath + File.separator)
