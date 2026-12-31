package me.ash.reader.ui.page.books

import androidx.compose.foundation.layout.offset
import me.ash.reader.ui.theme.Spacing
import me.ash.reader.ui.component.base.SheetTitle
import me.ash.reader.ui.theme.CardShape
import me.ash.reader.ui.theme.PillShape
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.contextmenu.data.TextContextMenuItem
import androidx.compose.foundation.text.contextmenu.data.TextContextMenuKeys
import androidx.compose.foundation.text.contextmenu.data.TextContextMenuSession
import androidx.compose.foundation.text.contextmenu.provider.TextContextMenuDataProvider
import androidx.compose.foundation.text.contextmenu.provider.TextContextMenuProvider
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.platform.Clipboard
import androidx.compose.ui.platform.ClipEntry
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.coroutines.resume
import kotlin.math.roundToInt
import kotlinx.coroutines.suspendCancellableCoroutine
import me.ash.reader.R
import me.ash.reader.infrastructure.book.Highlight
import me.ash.reader.ui.component.reader.HighlightColors
import me.ash.reader.ui.component.reader.highlightColor
import me.ash.reader.ui.theme.SmoothCornerShape

/**
 * Stands in for the menu the system shows over selected text, so the reader can offer its own.
 */
class SelectionMenu : TextContextMenuProvider {
    var data by mutableStateOf<TextContextMenuDataProvider?>(null)
        private set

    private var session: TextContextMenuSession? = null

    override suspend fun showTextContextMenu(dataProvider: TextContextMenuDataProvider) {
        try {
            suspendCancellableCoroutine { continuation ->
                session =
                    object : TextContextMenuSession {
                        override fun close() {
                            if (continuation.isActive) continuation.resume(Unit)
                        }
                    }
                data = dataProvider
            }
        } finally {
            if (data === dataProvider) data = null
        }
    }

    /** What the system menu would do on Copy. */
    fun copy() {
        val session = session ?: return
        val item =
            data?.data()?.components?.filterIsInstance<TextContextMenuItem>()?.find {
                it.key == TextContextMenuKeys.CopyKey
            } ?: return
        item.onClick(session)
    }
}

/**
 * The clipboard of the page. Copying is the only way a selection gives up its words, so it can be
 * asked to hand the next copy over instead of keeping it.
 */
class CapturingClipboard(private val system: Clipboard) : Clipboard by system {
    private var capture: ((String) -> Unit)? = null

    fun captureNext(take: (String) -> Unit) {
        capture = take
    }

    override suspend fun setClipEntry(clipEntry: ClipEntry?) {
        val take = capture
        if (take == null || clipEntry == null) system.setClipEntry(clipEntry)
        else {
            capture = null
            take(clipEntry.clipData.getItemAt(0).text.toString())
        }
    }
}

/** The bar over selected text, above it where there is room and otherwise below. */
@Composable
fun HighlightBar(
    selection: Rect,
    /** How much of the top of the screen is taken, by the status bar and the bar of the page. */
    top: Dp,
    onColor: (Int) -> Unit,
    onNote: () -> Unit,
    onCopy: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val density = LocalDensity.current
    Layout(
        modifier = modifier,
        content = {
            Surface(
                shape = PillShape,
                color = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    HighlightColors.indices.forEach { ColorDot(it, onClick = { onColor(it) }) }
                    IconButton(onClick = onNote) {
                        Icon(Icons.Rounded.EditNote, stringResource(R.string.highlight_note))
                    }
                    IconButton(onClick = onCopy) {
                        Icon(Icons.Rounded.ContentCopy, stringResource(android.R.string.copy))
                    }
                }
            }
        },
    ) { measurables, constraints ->
        val bar = measurables.first().measure(constraints.copy(minWidth = 0, minHeight = 0))
        layout(constraints.maxWidth, constraints.maxHeight) {
            with(density) {
                val gap = 8.dp.roundToPx()
                val above = selection.top.roundToInt() - bar.height - gap
                // Below the handles of the selection, which hang under it.
                val below = selection.bottom.roundToInt() + 32.dp.roundToPx()
                val y =
                    if (above >= top.roundToPx()) above
                    else below.coerceAtMost(constraints.maxHeight - bar.height - gap)
                val x =
                    (selection.center.x.roundToInt() - bar.width / 2)
                        .coerceIn(gap, (constraints.maxWidth - bar.width - gap).coerceAtLeast(gap))
                bar.place(x, y)
            }
        }
    }
}

@Composable
private fun ColorDot(color: Int, selected: Boolean = false, onClick: () -> Unit) {
    val name =
        stringResource(
            when (color) {
                0 -> R.string.highlight_yellow
                1 -> R.string.highlight_green
                2 -> R.string.highlight_pink
                else -> R.string.highlight_purple
            }
        )
    Box(
        modifier =
            Modifier.size(40.dp)
                .clip(CircleShape)
                .clickable(onClick = onClick)
                .semantics { contentDescription = name },
        contentAlignment = Alignment.Center,
    ) {
        Box(
            Modifier.size(28.dp).background(highlightColor(color), CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            if (selected) Icon(Icons.Rounded.Check, contentDescription = null, tint = Color.Black)
        }
    }
}

/** The quoted words with the color of their highlight down the side. */
@Composable
fun Quote(highlight: Highlight, modifier: Modifier = Modifier, maxLines: Int = 4) {
    Row(modifier.height(IntrinsicSize.Min)) {
        Box(
            Modifier.width(4.dp)
                .fillMaxHeight()
                .background(highlightColor(highlight.color), CircleShape)
        )
        Spacer(Modifier.width(12.dp))
        Text(
            text = highlight.quote,
            maxLines = maxLines,
            overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
            style = MaterialTheme.typography.bodyMedium,
        )
    }
}

/** A highlight and its note, for the sheet and for the panel of a wide screen. */
@Composable
fun HighlightEditor(
    highlight: Highlight,
    onNote: (String) -> Unit,
    onColor: (Int) -> Unit,
    onDelete: () -> Unit,
    onDone: () -> Unit,
    modifier: Modifier = Modifier,
) {
    // The field keeps its own text and cursor; the highlight only hears of it.
    var note by remember(highlight.id) { mutableStateOf(TextFieldValue(highlight.note)) }
    Column(
        modifier =
            modifier
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(start = 24.dp, end = 24.dp, bottom = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        SheetTitle(
            stringResource(R.string.highlight_note),
            Modifier.offset(x = -Spacing.xl),
        )
        Quote(highlight)
        Row {
            HighlightColors.indices.forEach {
                ColorDot(it, selected = it == highlight.color, onClick = { onColor(it) })
            }
        }
        TextField(
            value = note,
            onValueChange = {
                note = it
                onNote(it.text)
            },
            modifier = Modifier.fillMaxWidth().heightIn(min = 112.dp),
            placeholder = { Text(stringResource(R.string.highlight_note_hint)) },
            shape = CardShape,
            colors =
                TextFieldDefaults.colors(
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent,
                ),
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            TextButton(onClick = onDelete) {
                Icon(Icons.Rounded.Delete, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text(stringResource(R.string.delete))
            }
            Button(onClick = onDone) { Text(stringResource(R.string.save)) }
        }
    }
}
