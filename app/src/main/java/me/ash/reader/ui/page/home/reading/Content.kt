package me.ash.reader.ui.page.home.reading

import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.getValue
import me.ash.reader.ui.component.webview.PageFind
import me.ash.reader.ui.component.base.TopBarHeight
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.text.selection.DisableSelection
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.LoadingIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import me.ash.reader.ui.component.reader.isLandscape
import me.ash.reader.ui.component.reader.textHorizontalPadding
import java.util.Date
import me.ash.reader.infrastructure.preference.LocalReadingRenderer
import me.ash.reader.infrastructure.preference.LocalReadingSubheadUpperCase
import me.ash.reader.infrastructure.preference.ReadingRendererPreference
import me.ash.reader.ui.component.reader.LocalTextContentWidth
import me.ash.reader.ui.component.reader.Reader
import me.ash.reader.ui.component.scrollbar.drawVerticalScrollIndicator
import me.ash.reader.ui.component.webview.RYWebView
import me.ash.reader.ui.ext.extractDomain
import me.ash.reader.ui.ext.roundClick
import me.ash.reader.ui.page.home.isSubtitleRepeated

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun Content(
    modifier: Modifier = Modifier,
    content: String,
    feedName: String,
    title: String,
    author: String? = null,
    subtitle: String = "",
    link: String? = null,
    publishedDate: Date,
    scrollState: ScrollState,
    listState: LazyListState,
    isLoading: Boolean,
    contentPadding: PaddingValues = PaddingValues(),
    topBarHeight: Dp = TopBarHeight,
    onImageClick: ((imgUrl: String, altText: String) -> Unit)? = null,
    onTap: () -> Unit = {},
    find: PageFind? = null,
    // With where the current occurrence is in the whole of the scrolled text.
    onFound: (count: Int, top: Float, snippets: List<String>) -> Unit = { _, _, _ -> },
) {
    var pageTop by remember { mutableFloatStateOf(0f) }
    val context = LocalContext.current
    val subheadUpperCase = LocalReadingSubheadUpperCase.current
    val renderer = LocalReadingRenderer.current

    val textContentWidth = LocalTextContentWidth.current
    val maxWidthModifier = Modifier.widthIn(max = textContentWidth)
    val uriHandler = LocalUriHandler.current
    // On a wide screen the headline starts where the text does, whatever margin was chosen.
    val headlineMargin =
        if (isLandscape()) (textHorizontalPadding() - 12).coerceAtLeast(0).dp else 12.dp
    val shownSubtitle =
        remember(subtitle, content) {
            subtitle.takeUnless { it.isBlank() || isSubtitleRepeated(it, content) }
        }

    val headline =
        @Composable {
            Column(modifier = Modifier.then(maxWidthModifier).padding(horizontal = headlineMargin)) {
                DisableSelection {
                    Metadata(
                        feedName = feedName,
                        title = title,
                        author = author,
                        subtitle = shownSubtitle,
                        publishedDate = publishedDate,
                        modifier = Modifier.roundClick { link?.let { uriHandler.openUri(it) } },
                    )
                }
            }
        }

    if (isLoading) {
        Column { LoadingIndicator(modifier = Modifier.size(56.dp)) }
    } else {

        when (renderer) {
            ReadingRendererPreference.WebView -> {
                Column(
                    modifier =
                        modifier
                            .fillMaxSize()
                            .drawVerticalScrollIndicator(
                                scrollState,
                                topInset = contentPadding.calculateTopPadding() + topBarHeight,
                                bottomInset = contentPadding.calculateBottomPadding() + 96.dp,
                            )
                ) {
                    Column(
                        modifier = Modifier.fillMaxSize().verticalScroll(scrollState),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Column(modifier = Modifier.then(maxWidthModifier)) {
                            // Status and top bar height, scrolled away with the text
                            Spacer(
                                modifier =
                                    Modifier.height(
                                        contentPadding.calculateTopPadding() + topBarHeight
                                    )
                            )
                            headline()

                            RYWebView(
                                modifier =
                                    Modifier.fillMaxSize().onGloballyPositioned {
                                        pageTop = it.positionInParent().y
                                    },
                                find = find,
                                onFound = { count, top, snippets ->
                                    onFound(count, pageTop + top, snippets)
                                },
                                content = content,
                                refererDomain = link.extractDomain(),
                                onImageClick = onImageClick,
                                onTap = onTap,
                            )
                            Spacer(modifier = Modifier.height(128.dp))
                            Spacer(
                                modifier = Modifier.height(contentPadding.calculateBottomPadding())
                            )
                        }
                    }
                }
            }

            ReadingRendererPreference.NativeComponent -> {
                SelectionContainer {
                    LazyColumn(
                        modifier =
                            modifier
                                .fillMaxSize()
                                .drawVerticalScrollIndicator(
                                    listState,
                                    topInset =
                                        contentPadding.calculateTopPadding() + topBarHeight,
                                    bottomInset =
                                        contentPadding.calculateBottomPadding() + 96.dp,
                                ),
                        state = listState,
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        item {
                            // Top bar height
                            Spacer(modifier = Modifier.height(topBarHeight))
                            // padding
                            Spacer(modifier = Modifier.height(contentPadding.calculateTopPadding()))
                            headline()
                        }

                        Reader(
                            context = context,
                            subheadUpperCase = subheadUpperCase.value,
                            link = link ?: "",
                            content = content,
                            onImageClick = onImageClick,
                            onLinkClick = { uriHandler.openUri(it) },
                        )

                        item {
                            Spacer(modifier = Modifier.height(128.dp))
                            Spacer(
                                modifier = Modifier.height(contentPadding.calculateBottomPadding())
                            )
                        }
                    }
                }
            }
        }
    }
}
