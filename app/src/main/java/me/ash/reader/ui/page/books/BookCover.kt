package me.ash.reader.ui.page.books

import me.ash.reader.ui.theme.NestedRadius
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import java.io.File
import me.ash.reader.ui.theme.SmoothCornerShape

@Composable
fun coverColors(id: String): Pair<Color, Color> {
    val c = MaterialTheme.colorScheme
    return when (id.hashCode().mod(4)) {
        0 -> c.primary to c.onPrimary
        1 -> c.primaryContainer to c.onPrimaryContainer
        2 -> c.tertiaryContainer to c.onTertiaryContainer
        else -> c.surfaceContainerHighest to c.onSurface
    }
}

/** The picture of the book, or its title and author on a color of its own. */
@Composable
fun BookCover(
    id: String,
    title: String,
    author: String,
    file: File?,
    modifier: Modifier = Modifier,
    radius: Dp = NestedRadius,
    showText: Boolean = true,
) {
    val (container, content) = coverColors(id)
    Box(modifier = modifier.clip(SmoothCornerShape(radius)).background(container)) {
        if (file != null) {
            AsyncImage(
                model = file,
                contentDescription = title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
        } else if (showText) {
            Column(
                modifier = Modifier.fillMaxSize().padding(14.dp),
                verticalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = content,
                    maxLines = 5,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = author,
                    style = MaterialTheme.typography.labelMedium,
                    color = content.copy(alpha = 0.8f),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}
