package me.ash.reader.ui.component.base

import me.ash.reader.ui.theme.CardShape
import me.ash.reader.ui.component.reader.isPhoneLandscape
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.isImeVisible
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.BasicAlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.material3.Surface
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogProperties
import me.ash.reader.ui.theme.SmoothCornerShape

/**
 * The app's dialog: a smooth-cornered sheet with a shaped icon badge beside the title and full-width
 * actions side by side underneath, the main one last. [DialogButton]s pick their style from the slot
 * they are placed in.
 */
@OptIn(
    ExperimentalMaterial3Api::class,
    ExperimentalMaterial3ExpressiveApi::class,
    ExperimentalLayoutApi::class,
)
@Composable
fun RYDialog(
    modifier: Modifier = Modifier,
    visible: Boolean,
    properties: DialogProperties = DialogProperties(),
    onDismissRequest: () -> Unit = {},
    icon: @Composable (() -> Unit)? = null,
    title: @Composable (() -> Unit)? = null,
    text: @Composable (() -> Unit)? = null,
    confirmButton: @Composable () -> Unit,
    dismissButton: @Composable (() -> Unit)? = null,
) {
    if (!visible) return

    val card: @Composable (Modifier, Boolean) -> Unit = { surfaceModifier, cramped ->
        Surface(
            modifier = surfaceModifier.widthIn(min = 280.dp, max = 480.dp).fillMaxWidth(),
            shape = CardShape,
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
        ) {
            Column(
                modifier =
                    Modifier.padding(
                        horizontal = if (cramped) 16.dp else 20.dp,
                        vertical = if (cramped) 4.dp else 20.dp,
                    ),
                verticalArrangement = Arrangement.spacedBy(if (cramped) 4.dp else 16.dp),
            ) {
                if (!cramped && (icon != null || title != null)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                    ) {
                        icon?.let {
                            Box(
                                modifier =
                                    Modifier.size(56.dp)
                                        .clip(MaterialShapes.Cookie9Sided.toShape())
                                        .background(MaterialTheme.colorScheme.primary),
                                contentAlignment = Alignment.Center,
                            ) {
                                CompositionLocalProvider(
                                    LocalContentColor provides MaterialTheme.colorScheme.onPrimary,
                                    content = it,
                                )
                            }
                        }
                        title?.let {
                            ProvideTextStyle(MaterialTheme.typography.headlineSmall, it)
                        }
                    }
                }
                text?.let {
                    Box(modifier = Modifier.weight(1f, fill = false)) {
                        CompositionLocalProvider(
                            LocalContentColor provides MaterialTheme.colorScheme.onSurfaceVariant
                        ) {
                            ProvideTextStyle(MaterialTheme.typography.bodyMedium, it)
                        }
                    }
                }
                // Side by side, so the actions stay above the keyboard in taller forms.
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    dismissButton?.let {
                        Box(modifier = Modifier.weight(1f)) {
                            CompositionLocalProvider(
                                LocalDialogButtonRole provides DialogButtonRole.Dismiss,
                                content = it,
                            )
                        }
                    }
                    Box(modifier = Modifier.weight(1f)) {
                        CompositionLocalProvider(
                            LocalDialogButtonRole provides DialogButtonRole.Confirm,
                            content = confirmButton,
                        )
                    }
                }
            }
        }
    }

    if (!isPhoneLandscape()) {
        BasicAlertDialog(
            onDismissRequest = onDismissRequest,
            modifier = modifier,
            properties = properties,
        ) {
            card(Modifier, false)
        }
        return
    }

    // On a phone on its side the keyboard leaves room for little more than the field and the
    // actions, so the dialog takes the whole window to move above it.
    Dialog(
        onDismissRequest = onDismissRequest,
        properties =
            DialogProperties(
                dismissOnBackPress = properties.dismissOnBackPress,
                usePlatformDefaultWidth = false,
                decorFitsSystemWindows = false,
            ),
    ) {
        val cramped = WindowInsets.isImeVisible
        Box(
            modifier =
                Modifier.fillMaxSize()
                    .pointerInput(properties.dismissOnClickOutside) {
                        detectTapGestures {
                            if (properties.dismissOnClickOutside) onDismissRequest()
                        }
                    }
                    .imePadding()
                    .then(if (cramped) Modifier else Modifier.systemBarsPadding())
                    .padding(vertical = if (cramped) 0.dp else 8.dp),
            contentAlignment = Alignment.Center,
        ) {
            // Taps on the card stay there.
            card(Modifier.pointerInput(Unit) { detectTapGestures {} }, cramped)
        }
    }
}
