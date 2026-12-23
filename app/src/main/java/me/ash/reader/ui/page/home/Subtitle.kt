package me.ash.reader.ui.page.home

import me.ash.reader.infrastructure.html.Readability
import org.jsoup.Jsoup

/** Longest subtitle kept for an article. */
const val SUBTITLE_MAX_LENGTH = 1000

/** Articles synced by earlier versions had their subtitle cut at this length. */
private const val OLD_SUBTITLE_MAX_LENGTH = 280

/** How far into the body a repeated subtitle may start, past a byline or an image caption. */
private const val DUPLICATE_SEARCH_WINDOW = 300

private const val DUPLICATE_PROBE_LENGTH = 60

private val whitespace = Regex("[\\s\\u00A0]+")

private fun String.normalized() = replace(whitespace, " ").trim()

/** The subtitle in full, recovered from the body if it had been cut short. */
fun fullSubtitle(shortDescription: String, rawDescription: String, link: String?): String {
    if (shortDescription.length < OLD_SUBTITLE_MAX_LENGTH) return shortDescription
    val text = Readability.parseToText(rawDescription, link)
    return if (text.startsWith(shortDescription)) text.take(SUBTITLE_MAX_LENGTH).trim()
    else shortDescription
}

/** Whether the body opens with this subtitle, as it does when a feed has no summary of its own. */
fun isSubtitleRepeated(subtitle: String, content: String): Boolean {
    val probe = subtitle.normalized().take(DUPLICATE_PROBE_LENGTH)
    val body = Jsoup.parse(content).text().normalized()
    return body.take(DUPLICATE_SEARCH_WINDOW + probe.length).contains(probe)
}
