package me.ash.reader.ui.page.reader

import me.ash.reader.ui.theme.GroupPlace
import me.ash.reader.ui.theme.GroupGap
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ripple
import androidx.compose.foundation.selection.toggleable
import androidx.compose.animation.animateColorAsState
import me.ash.reader.ui.page.books.TextSheet
import me.ash.reader.ui.page.books.TextSettings
import me.ash.reader.ui.component.reader.isLandscape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.ui.zIndex
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.slideInVertically
import me.ash.reader.ui.component.base.rememberControlShape
import me.ash.reader.ui.component.base.ButtonSize
import me.ash.reader.ui.component.base.SheetColor
import me.ash.reader.ui.theme.Spacing
import me.ash.reader.ui.theme.SidePanelShape
import me.ash.reader.ui.theme.PillShape
import me.ash.reader.ui.theme.CardShape
import androidx.compose.ui.graphics.graphicsLayer
import me.ash.reader.ui.motion.backProgress
import androidx.compose.runtime.rememberUpdatedState
import me.ash.reader.ui.component.base.AppIconButton
import me.ash.reader.ui.component.base.TopBarHeight
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.getValue
import androidx.compose.material3.HorizontalDivider
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.clickable
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsIgnoringVisibility
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsIgnoringVisibility
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.windowInsetsTopHeight
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Icon
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import me.ash.reader.R
import me.ash.reader.ui.theme.SmoothCornerShape

/** The system bars and the cutout, whether the bars are showing or not. */
@OptIn(ExperimentalLayoutApi::class)
private val screenEdges: WindowInsets
    @Composable
    get() =
        WindowInsets.statusBarsIgnoringVisibility
            .union(WindowInsets.navigationBarsIgnoringVisibility)
            .union(WindowInsets.displayCutout)

/**
 * A tap on the page that nothing on it claimed, such as a link or a picture. Holding, which selects
 * text, and dragging are not taps.
 */
@Composable
fun Modifier.onPageTap(onTap: () -> Unit): Modifier {
    val current by rememberUpdatedState(onTap)
    return pointerInput(Unit) { detectTapGestures(onLongPress = {}, onTap = { current() }) }
}

/** The bar across the top of an upright screen: the way back, what is being read, one action. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ReaderTopBar(
    title: String,
    place: String?,
    scrolled: Boolean,
    onBack: () -> Unit,
    backIcon: ImageVector = Icons.AutoMirrored.Rounded.ArrowBack,
    backDescription: String = stringResource(R.string.back),
    onClick: (() -> Unit)? = null,
    action: @Composable () -> Unit,
) {
    Column(Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surface)) {
        Row(
            modifier =
                Modifier.windowInsetsPadding(WindowInsets.statusBarsIgnoringVisibility)
                    .height(TopBarHeight)
                    .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            AppIconButton(icon = backIcon, description = backDescription, onClick = onBack)
            Spacer(Modifier.width(12.dp))
            ReaderTitle(
                title = title,
                place = place,
                modifier = Modifier.weight(1f).clickableIfAny(onClick),
            )
            Spacer(Modifier.width(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(GroupGap)) { action() }
        }
        if (scrolled) {
            HorizontalDivider(
                color = MaterialTheme.colorScheme.surfaceContainerHighest,
                thickness = 0.5.dp,
            )
        }
    }
}

@Composable
private fun ReaderTitle(title: String, place: String?, modifier: Modifier = Modifier) {
    Column(modifier) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        if (place != null) {
            Text(
                text = place,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun Modifier.clickableIfAny(onClick: (() -> Unit)?): Modifier =
    if (onClick == null) this
    else
        clickable(
            interactionSource = remember { MutableInteractionSource() },
            indication = null,
            onClick = onClick,
        )

/**
 * The place of a button among the actions of a page, which lie in a row on an upright screen and
 * stand in a column on a wide one.
 */
@Composable
fun actionPlace(first: Boolean, last: Boolean): GroupPlace =
    if (isLandscape()) GroupPlace(top = first, bottom = last)
    else GroupPlace(start = first, end = last)

/** The action of a page's top bar or side, beside the way back. */
@Composable
fun ReaderActionButton(
    icon: ImageVector,
    description: String,
    place: GroupPlace,
    onClick: () -> Unit,
) {
    AppIconButton(icon = icon, description = description, onClick = onClick, place = place)
}

/**
 * A button of the reading toolbar or rail. One that switches something on or off is filled while it
 * is on, as the auto-scroll and the bookmark are.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun ReaderBarButton(
    icon: ImageVector,
    description: String,
    onClick: () -> Unit,
    checked: Boolean = false,
    enabled: Boolean = true,
) {
    val interaction = remember { MutableInteractionSource() }
    val colors = MaterialTheme.colorScheme
    val content by
        animateColorAsState(
            if (checked) colors.onPrimary else colors.onPrimaryContainer,
            MaterialTheme.motionScheme.defaultEffectsSpec(),
            label = "barButton",
        )
    Box(
        modifier =
            Modifier.barSegment(interaction, checked)
                .size(ButtonSize)
                .clip(CircleShape)
                .toggleable(
                    value = checked,
                    interactionSource = interaction,
                    indication = ripple(),
                    enabled = enabled,
                    role = Role.Checkbox,
                    onValueChange = { onClick() },
                ),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            icon,
            contentDescription = description,
            modifier = Modifier.size(24.dp),
            tint = if (enabled) content else content.copy(alpha = .38f),
        )
    }
}

/** The same two buttons down the left of a wide screen, and what is being read in its corner. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun BoxScope.ReaderSideButtons(
    visible: Boolean,
    title: String,
    place: String?,
    onBack: () -> Unit,
    backIcon: ImageVector = Icons.AutoMirrored.Rounded.ArrowBack,
    backDescription: String = stringResource(R.string.back),
    onClick: (() -> Unit)? = null,
    action: @Composable () -> Unit,
) {
    // The text runs under the status bar, whose clock and icons would be lost in it.
    AnimatedVisibility(
        visible = visible,
        modifier = Modifier.align(Alignment.TopCenter),
        enter = fadeIn(),
        exit = fadeOut(),
    ) {
        Box(
            Modifier.fillMaxWidth()
                .background(MaterialTheme.colorScheme.surface)
                .windowInsetsTopHeight(WindowInsets.statusBarsIgnoringVisibility)
        )
    }
    AnimatedVisibility(
        visible = visible,
        modifier = Modifier.align(Alignment.TopStart),
        enter = slideInHorizontally { -it } + fadeIn(),
        exit = slideOutHorizontally { -it } + fadeOut(),
    ) {
        Column(
            modifier =
                Modifier.windowInsetsPadding(
                        screenEdges.only(WindowInsetsSides.Start + WindowInsetsSides.Top)
                    )
                    .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            AppIconButton(icon = backIcon, description = backDescription, onClick = onBack)
            Column(verticalArrangement = Arrangement.spacedBy(GroupGap)) { action() }
        }
    }
    AnimatedVisibility(
        visible = visible,
        modifier = Modifier.align(Alignment.BottomStart),
        enter = slideInHorizontally { -it } + fadeIn(),
        exit = slideOutHorizontally { -it } + fadeOut(),
    ) {
        // Backed, since the text runs underneath. Narrow enough to stay clear of the player.
        Surface(
            modifier =
                Modifier.windowInsetsPadding(
                        screenEdges.only(WindowInsetsSides.Start + WindowInsetsSides.Bottom)
                    )
                    .padding(16.dp)
                    .widthIn(max = 200.dp),
            shape = CardShape,
            color = MaterialTheme.colorScheme.primaryContainer,
        ) {
            ReaderTitle(
                title = title,
                place = place,
                modifier =
                    Modifier.clickableIfAny(onClick)
                        .padding(horizontal = 16.dp, vertical = 8.dp),
            )
        }
    }
}

/** The reading toolbar across the bottom of an upright screen. */
@Composable
fun ReaderBar(content: @Composable () -> Unit) {
    ConnectedBar(vertical = false, modifier = Modifier.padding(horizontal = 8.dp), content = content)
}

/** The same toolbar stood on end, under the right thumb. */
@Composable
fun ReaderRail(content: @Composable () -> Unit) {
    ConnectedBar(
        vertical = true,
        modifier =
            Modifier.windowInsetsPadding(
                    screenEdges.only(WindowInsetsSides.End + WindowInsetsSides.Vertical)
                )
                .padding(end = 16.dp),
        content = content,
    )
}

/** What would be a bottom sheet, coming in from the right where the screen is too low for one. */
@Composable
fun SidePanel(
    visible: Boolean,
    onDismiss: () -> Unit,
    scrim: Color = Color.Black.copy(alpha = 0.4f),
    color: Color = SheetColor,
    content: @Composable () -> Unit,
) {
    val back = backProgress(visible, onDismiss)
    AnimatedVisibility(visible = visible, enter = fadeIn(), exit = fadeOut()) {
        Box(
            Modifier.fillMaxSize().background(scrim).pointerInput(onDismiss) {
                detectTapGestures { onDismiss() }
            }
        )
    }
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.CenterEnd) {
        AnimatedVisibility(
            visible = visible,
            enter = slideInHorizontally { it },
            exit = slideOutHorizontally { it },
        ) {
            Surface(
                // A tap on the panel itself must not reach the scrim.
                modifier =
                    Modifier.fillMaxHeight()
                        // Gives way to the back gesture.
                        .graphicsLayer { translationX = back() * size.width * 0.35f }
                        .pointerInput(Unit) { detectTapGestures {} },
                shape = SidePanelShape,
                color = color,
            ) {
                Box(
                    Modifier.windowInsetsPadding(
                            screenEdges.only(WindowInsetsSides.End + WindowInsetsSides.Vertical)
                        )
                        .width(360.dp)
                ) {
                    content()
                }
            }
        }
    }
}

/**
 * The reading page settings beside the text on a wide screen, undimmed so that what they change
 * can be watched.
 */
@Composable
fun StylePanel(visible: Boolean, onDismiss: () -> Unit, content: @Composable () -> Unit) {
    Box(Modifier.fillMaxSize()) {
        SidePanel(
            visible = visible,
            onDismiss = onDismiss,
            scrim = Color.Transparent,
            color = MaterialTheme.colorScheme.surface,
            content = content,
        )
    }
}

/**
 * The more button of a top bar and what it opens, the same in a book and in an article: the menu
 * hangs a little below the button, clear of the bar.
 */
@Composable
fun ReaderMenu(
    place: GroupPlace,
    content: @Composable ColumnScope.(close: () -> Unit) -> Unit,
) {
    var expanded by remember { mutableStateOf(false) }
    Box {
        ReaderActionButton(
            icon = Icons.Rounded.MoreVert,
            description = stringResource(R.string.more_actions),
            place = place,
            onClick = { expanded = true },
        )
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            offset = DpOffset(x = 0.dp, y = 8.dp),
            shape = CardShape,
            shadowElevation = 0.dp,
            containerColor = SheetColor,
        ) {
            content { expanded = false }
        }
    }
}

/**
 * Everything that lies over the page while reading, the same for a book and for an article: the top
 * bar and the toolbar across an upright screen, the side buttons and the rail of a wide one, and
 * whatever floats above the toolbar.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun BoxScope.ReaderControls(
    visible: Boolean,
    title: String,
    place: String?,
    scrolled: Boolean,
    onBack: () -> Unit,
    backIcon: ImageVector = Icons.AutoMirrored.Rounded.ArrowBack,
    backDescription: String = stringResource(R.string.back),
    onTitleClick: (() -> Unit)? = null,
    actions: @Composable () -> Unit,
    // Null while there is nothing to read yet.
    buttons: (@Composable () -> Unit)?,
    floating: @Composable () -> Unit,
) {
    val landscape = isLandscape()
    if (landscape) {
        Box(Modifier.fillMaxSize()) {
            ReaderSideButtons(
                visible = visible,
                title = title,
                place = place,
                onBack = onBack,
                backIcon = backIcon,
                backDescription = backDescription,
                onClick = onTitleClick,
                action = actions,
            )
        }
        if (buttons != null) {
            AnimatedVisibility(
                visible = visible,
                modifier = Modifier.align(Alignment.CenterEnd),
                enter = slideInHorizontally { it } + fadeIn(),
                exit = slideOutHorizontally { it } + fadeOut(),
            ) {
                ReaderRail { buttons() }
            }
        }
    } else {
        AnimatedVisibility(
            visible = visible,
            modifier = Modifier.align(Alignment.TopCenter),
            enter = slideInVertically { -it } + fadeIn(),
            exit = slideOutVertically { -it } + fadeOut(),
        ) {
            ReaderTopBar(
                title = title,
                place = place,
                scrolled = scrolled,
                onBack = onBack,
                backIcon = backIcon,
                backDescription = backDescription,
                onClick = onTitleClick,
                action = actions,
            )
        }
    }
    AnimatedVisibility(
        visible = visible,
        modifier = Modifier.align(Alignment.BottomCenter),
        enter = slideInVertically { it } + fadeIn(),
        exit = slideOutVertically { it } + fadeOut(),
    ) {
        Column(
            modifier =
                Modifier.windowInsetsPadding(WindowInsets.navigationBarsIgnoringVisibility)
                    .padding(bottom = Spacing.s),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(Spacing.s),
        ) {
            floating()
            if (!landscape && buttons != null) ReaderBar { buttons() }
        }
    }
}

/** The quick text settings: a sheet, or on a wide screen a panel undimmed so their effect shows. */
@Composable
fun TextPanel(visible: Boolean, onMore: () -> Unit, onDismiss: () -> Unit) {
    if (isLandscape()) {
        Box(Modifier.fillMaxSize().zIndex(2f)) {
            SidePanel(visible = visible, onDismiss = onDismiss, scrim = Color.Transparent) {
                Column(Modifier.verticalScroll(rememberScrollState()).padding(top = Spacing.l)) {
                    TextSettings(onMore)
                }
            }
        }
    } else if (visible) {
        TextSheet(onMore = onMore, onDismiss = onDismiss)
    }
}
