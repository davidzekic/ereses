package me.ash.reader.ui.page.home.flow

import me.ash.reader.ui.component.base.ButtonSize
import me.ash.reader.ui.theme.PillShape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.windowInsetsPadding
import me.ash.reader.ui.component.base.AppIconButton
import android.view.HapticFeedbackConstants
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import me.ash.reader.R
import me.ash.reader.ui.theme.SmoothCornerShape

/**
 * The article list's top bar: a back button and one search field filling the rest, both in the card
 * colour and aligned with the card edges. Once the large title has scrolled away the field shows the
 * list's name; tapping the name returns to the top.
 */
@Composable
fun FlowTopBar(
    title: String,
    showTitle: Boolean,
    searching: Boolean,
    value: String,
    placeholder: String,
    focusRequester: FocusRequester,
    onBack: (() -> Unit)?,
    onTitleClick: () -> Unit,
    onOpenSearch: () -> Unit,
    onValueChange: (String) -> Unit,
    onCloseSearch: () -> Unit,
    /** Less air above and below, for a screen on its side. */
    compact: Boolean = false,
    /** Kept free before the bar, for the column of buttons at the side. */
    startSpace: Dp = 0.dp,
    /** Slid up out of sight, under the status bar. */
    hidden: Boolean = false,
) {
    val away by animateFloatAsState(if (hidden) 1f else 0f, label = "topBarAway")
    val view = LocalView.current
    val focusManager = LocalFocusManager.current
    val colors = MaterialTheme.colorScheme
    val shape = PillShape

    Row(
        modifier =
            Modifier.statusBarsPadding()
                .windowInsetsPadding(WindowInsets.displayCutout.only(WindowInsetsSides.Horizontal))
                .fillMaxWidth()
                .clipToBounds()
                .graphicsLayer { translationY = -away * size.height }
                .padding(
                    start = 16.dp + startSpace,
                    end = 16.dp,
                    top = if (compact) 4.dp else 8.dp,
                    bottom = if (compact) 4.dp else 8.dp,
                )
                .height(ButtonSize),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        onBack?.let {
            AppIconButton(
                onClick = {
                    view.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
                    if (searching) onCloseSearch() else it()
                }
            ) {
                Icon(
                    Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = stringResource(R.string.back),
                )
            }
        }
        Row(
            modifier =
                Modifier.weight(1f)
                    .fillMaxHeight()
                    .clip(shape)
                    .background(colors.surfaceContainerHigh)
                    .clickable(enabled = !searching) {
                        if (showTitle) onTitleClick() else onOpenSearch()
                    }
                    .padding(start = 20.dp, end = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(modifier = Modifier.weight(1f)) {
                if (searching) {
                    var input by remember { mutableStateOf(value) }
                    val textStyle =
                        MaterialTheme.typography.bodyLarge.copy(color = colors.onSurface)
                    BasicTextField(
                        value = input,
                        onValueChange = {
                            input = it
                            onValueChange(it)
                        },
                        modifier = Modifier.fillMaxWidth().focusRequester(focusRequester),
                        textStyle = textStyle,
                        cursorBrush = SolidColor(colors.onSurface),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                        keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus() }),
                        decorationBox = { field ->
                            if (input.isEmpty()) {
                                Text(
                                    text = placeholder,
                                    style = textStyle,
                                    color = colors.onSurfaceVariant.copy(alpha = 0.7f),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            field()
                        },
                    )
                } else {
                    Crossfade(targetState = showTitle, label = "topBarLabel") {
                        Text(
                            text = if (it) title else stringResource(R.string.search),
                            style =
                                if (it) MaterialTheme.typography.titleLarge
                                else MaterialTheme.typography.bodyLarge,
                            color = if (it) colors.onSurface else colors.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
            IconButton(onClick = { if (searching) onCloseSearch() else onOpenSearch() }) {
                Icon(
                    imageVector = if (searching) Icons.Rounded.Close else Icons.Rounded.Search,
                    contentDescription =
                        stringResource(if (searching) R.string.clear else R.string.search),
                    tint = colors.onSurface,
                )
            }
        }
    }
}
