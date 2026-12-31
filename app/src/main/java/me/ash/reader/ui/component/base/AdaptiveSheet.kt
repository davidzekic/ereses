package me.ash.reader.ui.component.base

import me.ash.reader.infrastructure.preference.LocalDarkTheme
import androidx.core.view.WindowCompat
import android.view.WindowManager
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.window.DialogWindowProvider
import me.ash.reader.ui.component.reader.isPhoneLandscape
import me.ash.reader.ui.page.reader.SidePanel
import me.ash.reader.ui.theme.SheetShape

/** A bottom sheet, or a panel from the right on a phone on its side. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdaptiveSheet(onDismiss: () -> Unit, content: @Composable ColumnScope.() -> Unit) {
    if (isPhoneLandscape()) {
        PanelDialog(onDismiss = onDismiss) { Column(content = content) }
    } else {
        ModalBottomSheet(
            onDismissRequest = onDismiss,
            shape = SheetShape,
            containerColor = SheetColor,
            content = content,
        )
    }
}

/** [SidePanel] in a window of its own, so it lies over whatever opened it. */
@Composable
fun PanelDialog(
    onDismiss: () -> Unit,
    color: Color = SheetColor,
    content: @Composable () -> Unit,
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties =
            DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false),
    ) {
        // The panel brings its own scrim.
        val window = (LocalView.current.parent as? DialogWindowProvider)?.window
        // Every panel is a color of the theme, so the icons go by the theme as elsewhere.
        val light = !LocalDarkTheme.current.isDarkTheme()
        val view = LocalView.current
        SideEffect {
            // The bar's icons now lie over the panel.
            window?.let {
                WindowCompat.getInsetsController(it, view).isAppearanceLightStatusBars = light
            }
            window?.clearFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND)
            window?.setWindowAnimations(0)
        }
        var shown by remember { mutableStateOf(false) }
        LaunchedEffect(Unit) { shown = true }
        androidx.compose.foundation.layout.Box(Modifier.fillMaxSize().imePadding()) {
            SidePanel(visible = shown, onDismiss = onDismiss, color = color, content = content)
        }
    }
}
