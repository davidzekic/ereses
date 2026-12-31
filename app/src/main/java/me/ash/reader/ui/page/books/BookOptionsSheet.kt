package me.ash.reader.ui.page.books

import me.ash.reader.ui.theme.CardShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
import me.ash.reader.ui.component.base.AdaptiveSheet
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import me.ash.reader.R
import me.ash.reader.infrastructure.book.Book
import me.ash.reader.ui.theme.SmoothCornerShape

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookOptionsSheet(
    book: Book,
    canReset: Boolean,
    onChangeCover: () -> Unit,
    onCoverFromFile: () -> Unit,
    onResetCover: () -> Unit,
    onDelete: () -> Unit,
    onDismiss: () -> Unit,
) {
    AdaptiveSheet(onDismiss = onDismiss) {
        Column(
            modifier =
                Modifier.verticalScroll(rememberScrollState())
                    .padding(start = 12.dp, end = 12.dp, bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(
                text = book.title,
                modifier = Modifier.padding(start = 12.dp, end = 12.dp, bottom = 12.dp),
                style = MaterialTheme.typography.titleLarge,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            SheetOption(Icons.Rounded.Image, stringResource(R.string.change_cover), onChangeCover)
            SheetOption(Icons.Rounded.Folder, stringResource(R.string.cover_from_file), onCoverFromFile)
            if (canReset) {
                SheetOption(Icons.Rounded.Restore, stringResource(R.string.reset_cover), onResetCover)
            }
            SheetOption(Icons.Rounded.Delete, stringResource(R.string.delete), onDelete)
        }
    }
}

@Composable
internal fun SheetOption(icon: ImageVector, text: String, onClick: () -> Unit) {
    Row(
        modifier =
            Modifier.fillMaxWidth()
                .clip(CardShape)
                .background(MaterialTheme.colorScheme.surfaceContainerHighest)
                .clickable(onClick = onClick)
                .padding(20.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icon, contentDescription = null)
        Spacer(Modifier.width(16.dp))
        Text(text, style = MaterialTheme.typography.titleSmall)
    }
}
