package me.ash.reader.ui.page.books

import androidx.compose.ui.unit.Velocity
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.geometry.Offset
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.statusBars
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import me.ash.reader.ui.theme.SheetShape

/**
 * Keeps what is left of a scroll past the end of the page from the sheet, which would otherwise be
 * flung upwards and bounce. Pulling down from the top still closes it.
 */
internal val StopAtEnd =
    object : NestedScrollConnection {
        override fun onPostScroll(consumed: Offset, available: Offset, source: NestedScrollSource) =
            Offset(0f, available.y.coerceAtMost(0f))

        override suspend fun onPostFling(consumed: Velocity, available: Velocity) =
            Velocity(0f, available.y.coerceAtMost(0f))
    }

/** A whole settings page over most of the screen, with the book still behind it. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StyleSheet(onDismiss: () -> Unit, content: @Composable () -> Unit) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        shape = SheetShape,
        containerColor = MaterialTheme.colorScheme.surface,
    ) {
        // The sheet stops short of the status bar, so the page must not leave room for it.
        Box(
            Modifier.fillMaxHeight(0.92f)
                .consumeWindowInsets(WindowInsets.statusBars)
                .nestedScroll(StopAtEnd)
        ) {
            content()
        }
    }
}
