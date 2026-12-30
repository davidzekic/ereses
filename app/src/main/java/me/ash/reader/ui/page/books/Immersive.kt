package me.ash.reader.ui.page.books

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat

private tailrec fun Context.activity(): Activity? =
    when (this) {
        is Activity -> this
        is ContextWrapper -> baseContext.activity()
        else -> null
    }

/** Keeps the system bars hidden unless [visible], and gives them back when the page is left. */
@Composable
fun SystemBars(visible: Boolean) {
    val view = LocalView.current
    val controller =
        remember(view) {
            view.context.activity()?.window?.let { WindowCompat.getInsetsController(it, view) }
        }
    LaunchedEffect(controller, visible) {
        controller?.systemBarsBehavior =
            WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        if (visible) controller?.show(WindowInsetsCompat.Type.systemBars())
        else controller?.hide(WindowInsetsCompat.Type.systemBars())
    }
    DisposableEffect(controller) {
        onDispose { controller?.show(WindowInsetsCompat.Type.systemBars()) }
    }
}

/**
 * Calls [onReadOn] as the text is dragged onwards, which is when the controls should get out of the
 * way, and [onReadBack] as it is dragged back.
 */
@Composable
fun rememberHideOnScroll(
    onReadOn: () -> Unit,
    onReadBack: () -> Unit,
): NestedScrollConnection {
    // Far enough that a finger resting on the text does not flicker the bars.
    val enough = with(LocalDensity.current) { 24.dp.toPx() }
    return remember(onReadOn, onReadBack, enough) {
        object : NestedScrollConnection {
            private var travelled = 0f

            override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                if (source == NestedScrollSource.UserInput) {
                    if (travelled * available.y < 0f) travelled = 0f
                    travelled += available.y
                    if (travelled <= -enough) onReadOn()
                    if (travelled >= enough) onReadBack()
                }
                return Offset.Zero
            }
        }
    }
}
