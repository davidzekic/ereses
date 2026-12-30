package me.ash.reader.infrastructure.book

import java.io.File
import java.text.Normalizer
import org.jsoup.Jsoup
import org.jsoup.nodes.Document
import org.jsoup.nodes.Element
import org.jsoup.nodes.Node
import org.jsoup.nodes.TextNode
import org.jsoup.parser.Parser
import org.jsoup.parser.Tag

/**
 * A paragraph, heading, picture or list of a chapter. A chapter and the index of one of its blocks
 * is a place in a book, whatever the font size or the way it is laid out.
 */
data class Block(val html: String, val text: String, val anchors: Set<String>) {
    /** A heading of the first two levels, without a picture that would be lost as plain text. */
    val isTitle
        get() =
            (html.startsWith("<h1") || html.startsWith("<h2")) &&
                text.isNotEmpty() &&
                "<img" !in html
}

data class SearchHit(val chapter: Int, val block: Int, val snippet: String)

object ChapterText {

    private val containers = setOf("body", "div", "section", "article", "main", "aside", "header", "footer")

    private val blockTags =
        containers +
            setOf(
                "p", "h1", "h2", "h3", "h4", "h5", "h6", "ul", "ol", "dl", "table", "blockquote",
                "pre", "figure", "hr", "nav", "img",
            )

    fun blocks(file: File): List<Block> {
        val base = file.toURI().toString()
        // As XML first: an HTML parser lets a self-closed <title/> or <a/> swallow what follows.
        val document = file.inputStream().use { Jsoup.parse(it, null, base, Parser.xmlParser()) }
        clean(document)
        val body =
            document.allElements.firstOrNull { it.tagName() == "body" } ?: return emptyList()
        val blocks = mutableListOf<Block>()
        val pending = mutableSetOf<String>()
        collect(body, blocks, pending)
        return blocks
    }

    private fun clean(document: Document) {
        document.outputSettings().syntax(Document.OutputSettings.Syntax.html).prettyPrint(false)
        // Pictures wrapped in SVG, which is how covers usually come.
        document.allElements
            .filter { it.tagName().substringAfter(':') == "svg" }
            .forEach { svg ->
                svg.allElements
                    .filter { it.tagName().substringAfter(':') == "image" }
                    .forEach { image ->
                        val source = image.attr("xlink:href").ifEmpty { image.attr("href") }
                        val picture = Element(Tag.valueOf("img"), svg.baseUri())
                        svg.before(picture.attr("src", source))
                    }
                svg.remove()
            }
        document.select("script, style, head").remove()
        for (element in document.allElements) {
            for (name in listOf("src", "href")) {
                if (element.hasAttr(name)) {
                    val absolute = element.absUrl(name)
                    if (absolute.isNotEmpty()) element.attr(name, absolute)
                }
            }
        }
        // <a></a> and not <a />, which would be read as left open.
        document.allElements
            .filter { it.childNodeSize() == 0 && !it.tag().isEmpty && it.tagName() !in setOf("img", "br", "hr") }
            .forEach { it.appendChild(TextNode("")) }
    }

    private fun collect(parent: Element, blocks: MutableList<Block>, pending: MutableSet<String>) {
        val inline = mutableListOf<Node>()

        fun flush() {
            if (inline.isEmpty()) return
            val paragraph = Element("p")
            inline.forEach { paragraph.appendChild(it.clone()) }
            inline.clear()
            add(paragraph, blocks, pending)
        }

        for (node in parent.childNodes().toList()) {
            if (node is Element && node.tagName() in blockTags) {
                flush()
                if (node.tagName() in containers && node.children().any { it.tagName() in blockTags }) {
                    pending.addAll(anchorsOf(node))
                    collect(node, blocks, pending)
                } else {
                    add(node, blocks, pending)
                }
            } else if (node is Element || (node is TextNode && !node.isBlank)) {
                inline.add(node)
            }
        }
        flush()
    }

    private fun add(element: Element, blocks: MutableList<Block>, pending: MutableSet<String>) {
        val text = element.text().trim()
        val anchors = element.allElements.flatMapTo(mutableSetOf()) { anchorsOf(it) }
        val hasPicture = element.tagName() == "img" || element.selectFirst("img") != null
        if (text.isEmpty() && !hasPicture) {
            // Nothing to show, but links may still point here.
            pending.addAll(anchors)
            return
        }
        // A wrapper is not drawn as a paragraph of its own, so its text becomes one.
        val html =
            if (element.tagName() in containers) {
                "<p>" + element.html() + "</p>"
            } else element.outerHtml()
        blocks.add(Block(html, text, anchors + pending))
        pending.clear()
    }

    private fun anchorsOf(element: Element): List<String> =
        listOf(element.id(), if (element.tagName() == "a") element.attr("name") else "")
            .filter { it.isNotEmpty() }

    /** Lowercase and without diacritics, one character for one, so positions stay the same. */
    fun fold(text: String): String = buildString(text.length) {
        for (char in text) {
            val plain =
                when (char) {
                    'đ', 'Đ' -> 'd'
                    else ->
                        if (char.code < 128) char
                        else Normalizer.normalize(char.toString(), Normalizer.Form.NFD)[0]
                }
            append(plain.lowercaseChar())
        }
    }

    fun search(chapter: Int, blocks: List<Block>, query: String): List<SearchHit> {
        val needle = fold(query.trim())
        if (needle.isEmpty()) return emptyList()
        return blocks.mapIndexedNotNull { index, block ->
            // Composed, so a letter written as two code points still counts as one.
            val text = Normalizer.normalize(block.text, Normalizer.Form.NFC)
            val at = fold(text).indexOf(needle)
            if (at < 0) null else SearchHit(chapter, index, snippet(text, at, needle.length))
        }
    }

    private fun snippet(text: String, at: Int, length: Int): String {
        val from = (at - 40).coerceAtLeast(0)
        val to = (at + length + 60).coerceAtMost(text.length)
        return (if (from > 0) "…" else "") +
            text.substring(from, to).trim() +
            (if (to < text.length) "…" else "")
    }
}
