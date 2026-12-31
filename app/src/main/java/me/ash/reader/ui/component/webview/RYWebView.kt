package me.ash.reader.ui.component.webview

import androidx.compose.runtime.setValue
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.rememberUpdatedState
import android.util.Log
import me.ash.reader.ui.component.reader.textHorizontalPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import me.ash.reader.infrastructure.preference.LocalOpenLink
import me.ash.reader.infrastructure.preference.LocalOpenLinkSpecificBrowser
import me.ash.reader.infrastructure.preference.LocalReadingBoldCharacters
import me.ash.reader.infrastructure.preference.LocalReadingFonts
import me.ash.reader.infrastructure.preference.LocalReadingImageHorizontalPadding
import me.ash.reader.infrastructure.preference.LocalReadingImageRoundedCorners
import me.ash.reader.infrastructure.preference.LocalReadingSubheadBold
import me.ash.reader.infrastructure.preference.LocalReadingSubheadUpperCase
import me.ash.reader.infrastructure.preference.LocalReadingTextAlign
import me.ash.reader.infrastructure.preference.LocalReadingTextBold
import me.ash.reader.infrastructure.preference.LocalReadingTextFontSize
import me.ash.reader.infrastructure.preference.LocalReadingTextHorizontalPadding
import me.ash.reader.infrastructure.preference.LocalReadingTextLetterSpacing
import me.ash.reader.infrastructure.preference.LocalReadingTextLineHeight
import me.ash.reader.infrastructure.preference.LocalReadingTextRoundness
import me.ash.reader.infrastructure.preference.ReadingFontsPreference
import me.ash.reader.ui.ext.ExternalFonts
import me.ash.reader.ui.ext.openURL
import me.ash.reader.ui.theme.palette.alwaysLight

/** Words to mark in the page, and which occurrence of them to step to. */
data class PageFind(val query: String, val index: Int)

private data class LoadedPage(val key: Any, val css: String)

@Composable
fun RYWebView(
    modifier: Modifier = Modifier,
    content: String,
    refererDomain: String? = null,
    onImageClick: ((imgUrl: String, altText: String) -> Unit)? = null,
    onTap: () -> Unit = {},
    find: PageFind? = null,
    // How many occurrences there are, how far down the view the current one is, in pixels, and
    // the text around each of the first of them.
    onFound: (count: Int, top: Float, snippets: List<String>) -> Unit = { _, _, _ -> },
) {
    val found by rememberUpdatedState(onFound)
    val markColor = MaterialTheme.colorScheme.primary.toArgb()
    val onMarkColor = MaterialTheme.colorScheme.onPrimary.toArgb()
    // The view outlives recompositions, so it must not hold on to the first callback.
    val currentOnTap by rememberUpdatedState(onTap)
    val context = LocalContext.current
    val maxWidth = LocalConfiguration.current.screenWidthDp.dp.value
    val openLink = LocalOpenLink.current
    val openLinkSpecificBrowser = LocalOpenLinkSpecificBrowser.current
    val backgroundColor =
        MaterialTheme.colorScheme.surface.toArgb()
    val selectionTextColor = Color.Black.toArgb()
    val selectionBgColor = (MaterialTheme.colorScheme.tertiaryContainer alwaysLight true).toArgb()
    val textColor: Int = MaterialTheme.colorScheme.onSurfaceVariant.toArgb()
    val textBold: Boolean = LocalReadingTextBold.current.value
    val textAlign: String = LocalReadingTextAlign.current.toTextAlignCSS()
    val textMargin: Int = textHorizontalPadding()
    val boldTextColor: Int = MaterialTheme.colorScheme.onSurface.toArgb()
    val linkTextColor: Int = MaterialTheme.colorScheme.primary.toArgb()
    val subheadBold: Boolean = LocalReadingSubheadBold.current.value
    val subheadUpperCase: Boolean = LocalReadingSubheadUpperCase.current.value
    val readingFonts = LocalReadingFonts.current
    val fontSize: Int = LocalReadingTextFontSize.current
    val letterSpacing: Float = LocalReadingTextLetterSpacing.current
    val lineHeight: Float = LocalReadingTextLineHeight.current
    val imgMargin: Int = LocalReadingImageHorizontalPadding.current
    val imgBorderRadius: Int = LocalReadingImageRoundedCorners.current
    val codeTextColor: Int = MaterialTheme.colorScheme.tertiary.toArgb()
    val codeBgColor: Int =
        MaterialTheme.colorScheme.surfaceContainerHigh.toArgb()
    val boldCharacters = LocalReadingBoldCharacters.current
    val roundness = LocalReadingTextRoundness.current

    val webView by
        remember(readingFonts) {
            mutableStateOf(
                WebViewLayout.get(
                    context = context,
                    readingFontsPreference = readingFonts,
                    webViewClient =
                        WebViewClient(
                            context = context,
                            refererDomain = refererDomain,
                            onOpenLink = { url ->
                                context.openURL(url, openLink, openLinkSpecificBrowser)
                            },
                        ),
                    onImageClick = onImageClick,
                    onTap = { currentOnTap() },
                )
            )
        }

    val fontPath =
        if (readingFonts is ReadingFontsPreference.External)
            ExternalFonts.FontType.ReadingFont.toPath(context)
        else if (readingFonts is ReadingFontsPreference.GoogleSans) {
            "/android_res/font/google_sans_flex.ttf"
        } else null

    var marked by remember { mutableStateOf(false) }
    LaunchedEffect(webView, content, find) {
        if (find == null && !marked) return@LaunchedEffect
        marked = find != null
        fun css(color: Int) = "#%06X".format(color and 0xFFFFFF)
        webView.evaluateJavascript(
            "ryFind(${org.json.JSONObject.quote(find?.query.orEmpty())}, ${find?.index ?: 0}, " +
                "'${css(markColor)}', '${css(onMarkColor)}')"
        ) { result ->
            runCatching {
                val values = org.json.JSONArray(result)
                val density = webView.resources.displayMetrics.density
                val texts = values.optJSONArray(2)
                val snippets = List(texts?.length() ?: 0) { texts!!.getString(it) }
                found(values.getInt(0), values.getDouble(1).toFloat() * density, snippets)
            }
        }
    }

    AndroidView(
        modifier = modifier,
        factory = { webView },
        update = {
            it.apply {
                Log.i("RLog", "maxWidth: ${maxWidth}")
                Log.i("RLog", "readingFont: ${context.filesDir.absolutePath}")
                settings.defaultFontSize = fontSize
                val css =
                    WebViewStyle.get(
                        fontSize = fontSize,
                        fontPath = fontPath,
                        roundness = roundness,
                        lineHeight = lineHeight,
                        letterSpacing = letterSpacing,
                        textMargin = textMargin,
                        textColor = textColor,
                        textBold = textBold,
                        textAlign = textAlign,
                        boldTextColor = boldTextColor,
                        subheadBold = subheadBold,
                        subheadUpperCase = subheadUpperCase,
                        imgMargin = imgMargin,
                        imgBorderRadius = imgBorderRadius,
                        linkTextColor = linkTextColor,
                        codeTextColor = codeTextColor,
                        codeBgColor = codeBgColor,
                        tableMargin = textMargin,
                        selectionTextColor = selectionTextColor,
                        selectionBgColor = selectionBgColor,
                    )
                // Only the text itself reloads the page. A colour or size change (the theme settles
                // while the article opens) restyles it in place; reloading blanked and redrew the
                // body, which showed as flicker.
                val pageKey = Triple(content, fontPath, boldCharacters.value)
                val loaded = tag as? LoadedPage
                if (loaded == null || loaded.key != pageKey) {
                    tag = LoadedPage(pageKey, css)
                    loadDataWithBaseURL(
                        null,
                        WebViewHtml.HTML.format(
                            css,
                            url,
                            content,
                            WebViewScript.get(boldCharacters.value),
                        ),
                        "text/HTML",
                        "UTF-8",
                        null,
                    )
                } else if (loaded.css != css) {
                    tag = loaded.copy(css = css)
                    evaluateJavascript(
                        "document.getElementById('ry-style').textContent = " +
                            org.json.JSONObject.quote(css),
                        null,
                    )
                }
            }
        },
    )
}
