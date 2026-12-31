package me.ash.reader.ui.page.home.feeds

import me.ash.reader.ui.page.books.SheetOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
import me.ash.reader.ui.component.base.AdaptiveSheet
import android.content.Intent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.LibraryBooks
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.OpenInBrowser
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import me.ash.reader.R
import me.ash.reader.ui.page.books.SheetOption

/**
 * What can be done with the thing in the bar, short of opening it.
 *
 * @param link the address of an article, null for a book.
 * @param onStop stops reading aloud, null when nothing is being read.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ContinueReadingSheet(
    title: String,
    link: String?,
    onOpenLibrary: () -> Unit,
    onStop: (() -> Unit)?,
    onRemove: () -> Unit,
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val uriHandler = LocalUriHandler.current
    fun then(action: () -> Unit) {
        onDismiss()
        action()
    }

    AdaptiveSheet(onDismiss = onDismiss) {
        Column(
            modifier =
                Modifier.verticalScroll(rememberScrollState())
                    .padding(start = 12.dp, end = 12.dp, bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(
                text = title,
                modifier = Modifier.padding(start = 12.dp, end = 12.dp, bottom = 12.dp),
                style = MaterialTheme.typography.titleLarge,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            SheetOptions {
                if (link != null) {
                    SheetOption(Icons.Rounded.OpenInBrowser, stringResource(R.string.open_in_browser)) {
                        then { runCatching { uriHandler.openUri(link) } }
                    }
                    SheetOption(Icons.Rounded.Share, stringResource(R.string.share)) {
                        then {
                            val send =
                                Intent(Intent.ACTION_SEND)
                                    .setType("text/plain")
                                    .putExtra(Intent.EXTRA_TEXT, link)
                            context.startActivity(Intent.createChooser(send, null))
                        }
                    }
                } else {
                    SheetOption(Icons.AutoMirrored.Rounded.LibraryBooks, stringResource(R.string.books)) {
                        then(onOpenLibrary)
                    }
                }
                if (onStop != null) {
                    SheetOption(Icons.Rounded.Stop, stringResource(R.string.stop_reading_aloud)) {
                        then(onStop)
                    }
                }
                SheetOption(Icons.Rounded.Close, stringResource(R.string.remove_from_bar)) {
                    then(onRemove)
                }
            }
        }
    }
}
