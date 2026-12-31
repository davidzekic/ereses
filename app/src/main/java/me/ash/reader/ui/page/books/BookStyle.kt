package me.ash.reader.ui.page.books

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import me.ash.reader.ui.interaction.rememberPressShape
import me.ash.reader.ui.theme.HeroFontFamily
import me.ash.reader.ui.theme.SmoothCornerShape

/** How far into a book, as one smooth line. */
@Composable
fun BookProgress(progress: Float, modifier: Modifier = Modifier) {
    Box(
        modifier =
            modifier
                .fillMaxWidth()
                .height(5.dp)
                .clip(SmoothCornerShape(2.5.dp))
                .background(MaterialTheme.colorScheme.secondaryContainer)
    ) {
        if (progress > 0f) {
            Box(
                Modifier.fillMaxWidth(progress.coerceAtMost(1f))
                    .height(5.dp)
                    .clip(SmoothCornerShape(2.5.dp))
                    .background(MaterialTheme.colorScheme.primary)
            )
        }
    }
}
