package me.ash.reader.ui.page.home.feeds

import me.ash.reader.ui.theme.connectedShape
import me.ash.reader.ui.theme.GroupPlace
import me.ash.reader.ui.theme.GroupGap
import me.ash.reader.ui.component.base.rememberControlShape
import me.ash.reader.ui.component.base.AppIconButton
import me.ash.reader.ui.component.base.ButtonSize
import me.ash.reader.ui.component.base.PanelTitleStyle
import me.ash.reader.ui.component.base.ScreenTitleStyle
import me.ash.reader.ui.theme.PressedRadius
import me.ash.reader.ui.theme.CardRadius
import me.ash.reader.ui.theme.PillShape
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.ui.unit.Dp
import androidx.compose.foundation.interaction.InteractionSource
import me.ash.reader.ui.interaction.rememberPressRadius
import kotlin.math.roundToInt
import androidx.compose.ui.graphics.addOutline
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.draw.drawBehind
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.shape.CircleShape
import android.view.SoundEffectConstants
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import java.io.File
import me.ash.reader.R
import me.ash.reader.domain.model.general.Filter
import me.ash.reader.infrastructure.book.Book
import me.ash.reader.ui.interaction.rememberPressShape
import me.ash.reader.ui.motion.popOnSelect
import me.ash.reader.ui.page.books.BookCover
import me.ash.reader.ui.theme.HeroFontFamily
import me.ash.reader.ui.theme.SmoothCornerShape

private val heroStyle =
    TextStyle(
        fontFamily = HeroFontFamily,
        lineHeight = 1.em,
        lineHeightStyle =
            LineHeightStyle(
                alignment = LineHeightStyle.Alignment.Center,
                trim = LineHeightStyle.Trim.Both,
            ),
    )

/** Top row of the home screen: the account switcher on the left, settings on the right. */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun HomeHeader(
    accountName: String,
    showSettingsBadge: Boolean,
    onSettings: () -> Unit,
    onClick: () -> Unit,
) {
    val interaction = remember { MutableInteractionSource() }
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp).height(ButtonSize),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(modifier = Modifier.weight(1f)) {
            Row(
                modifier =
                    Modifier.clip(
                            rememberPressShape(
                                interaction,
                                rest = CardRadius,
                                pressed = PressedRadius,
                            )
                        )
                        .combinedClickable(
                            interactionSource = interaction,
                            indication = ripple(),
                            onClick = onClick,
                        )
                        .padding(end = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier =
                        Modifier.size(ButtonSize)
                            .background(
                                MaterialTheme.colorScheme.primary,
                                MaterialShapes.Cookie6Sided.toShape(),
                            ),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = accountName.take(1).uppercase(),
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onPrimary,
                    )
                }
                Text(
                    text = accountName,
                    modifier = Modifier.weight(1f, fill = false).padding(start = 16.dp),
                    style = PanelTitleStyle,
                    color = MaterialTheme.colorScheme.primary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Icon(
                    imageVector = Icons.Rounded.ExpandMore,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp),
                )
            }
        }
        AppIconButton(onClick = onSettings) {
            BadgedBox(badge = { if (showSettingsBadge) Badge() }) {
                Icon(
                    Icons.Outlined.Settings,
                    contentDescription = stringResource(R.string.settings),
                )
            }
        }
    }
}

/**
 * Heads the category tiles. The button on the right opens everything the filter lets through,
 * across all of them.
 */
@Composable
fun HomeSectionHeader(
    text: String,
    count: Int?,
    modifier: Modifier = Modifier,
    onViewAll: () -> Unit,
) {
    val view = LocalView.current
    Row(
        modifier = modifier.fillMaxWidth().padding(start = 8.dp, top = 4.dp).heightIn(min = 48.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = text,
            modifier = Modifier.weight(1f),
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurface,
        )
        val color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
        Row(
            modifier =
                Modifier.clip(CircleShape)
                    .clickable {
                        view.playSoundEffect(SoundEffectConstants.CLICK)
                        onViewAll()
                    }
                    .padding(horizontal = 10.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = stringResource(R.string.view_all),
                style = MaterialTheme.typography.labelLarge,
                color = color,
            )
            count?.let {
                Text(
                    text = it.toString(),
                    style = MaterialTheme.typography.labelMedium,
                    color = color,
                )
            }
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                contentDescription = null,
                modifier = Modifier.size(16.dp),
                tint = color,
            )
        }
    }
}

private data class TileStyle(val container: Color, val content: Color, val badge: Color, val onBadge: Color)

@Composable
private fun tileStyle(index: Int): TileStyle {
    val c = MaterialTheme.colorScheme
    return when (index.mod(4)) {
        0 -> TileStyle(c.primary, c.onPrimary, c.onPrimary, c.primary)
        1 -> TileStyle(c.secondary, c.onSecondary, c.onSecondary, c.secondary)
        2 -> TileStyle(c.tertiaryContainer, c.onTertiaryContainer, c.primaryContainer, c.onPrimaryContainer)
        else -> TileStyle(c.surfaceContainerHighest, c.onSurface, c.primary, c.onPrimary)
    }
}

/** A group on the home grid: a counter in a morphing shape and the group's name in the hero face. */
@OptIn(ExperimentalMaterial3ExpressiveApi::class, ExperimentalFoundationApi::class)
@Composable
fun GroupTile(
    name: String,
    count: Int,
    feedCount: Int,
    index: Int,
    wide: Boolean,
    arranging: Boolean,
    modifier: Modifier = Modifier,
    interaction: MutableInteractionSource = remember { MutableInteractionSource() },
    onClick: () -> Unit,
) {
    val view = LocalView.current
    val style = tileStyle(index)
    val badgeShape =
        listOf(
                MaterialShapes.Sunny,
                MaterialShapes.Clover4Leaf,
                MaterialShapes.Cookie9Sided,
                MaterialShapes.Pill,
                MaterialShapes.Gem,
            )[index.mod(5)]
            .toShape()

    val badge: @Composable () -> Unit = {
        Box(
            modifier =
                Modifier.size(if (wide) 56.dp else SmallBadge).background(style.badge, badgeShape),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = if (count > 999) "999+" else count.toString(),
                style =
                    if (wide) MaterialTheme.typography.titleMedium
                    else MaterialTheme.typography.labelMedium,
                color = style.onBadge,
                maxLines = 1,
            )
        }
    }
    val title: @Composable () -> Unit = {
        Text(
            text = name,
            style =
                (if (wide) ScreenTitleStyle else PanelTitleStyle).copy(color = style.content),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = stringResource(R.string.feeds) + " · $feedCount",
            style = MaterialTheme.typography.labelLarge,
            color = style.content.copy(alpha = 0.8f),
        )
    }

    Box(
        modifier =
            modifier
                .fillMaxWidth()
                .height(CardHeight)
                .clip(rememberPressShape(interaction, rest = TileRadius, pressed = TilePressedRadius))
                .background(style.container)
                .combinedClickable(
                    interactionSource = interaction,
                    indication = ripple(),
                    onClick = {
                        view.playSoundEffect(SoundEffectConstants.CLICK)
                        onClick()
                    },
                )
                .padding(if (wide) 18.dp else SmallPadding)
    ) {
        if (wide) {
            Row(
                modifier = Modifier.fillMaxSize(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Column(Modifier.weight(1f)) { title() }
                Box(Modifier.padding(end = if (arranging) 36.dp else 0.dp)) { badge() }
            }
        } else {
            Column(Modifier.fillMaxSize()) {
                badge()
                Spacer(Modifier.weight(1f))
                title()
            }
        }
    }
}

private val TileRadius = CardRadius
private val TilePressedRadius = PressedRadius

/**
 * The corner of a card as it is pressed and let go. It has to be watching before the press: the
 * arrange chrome only appears once a card is already held, too late to hear of it.
 */
@Composable
fun rememberTileRadius(card: InteractionSource): Dp =
    rememberPressRadius(card, rest = TileRadius, pressed = TilePressedRadius)

/** Every card is this tall; a large one takes the whole row, a small one half of it. */
private val CardHeight = 132.dp
private val SmallPadding = 16.dp
private val SmallBadge = 36.dp

/** Leads to the library, with a few of the books peeking out. */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun BooksTile(
    books: List<Book>,
    coverFile: (Book) -> File?,
    wide: Boolean,
    arranging: Boolean,
    modifier: Modifier = Modifier,
    interaction: MutableInteractionSource = remember { MutableInteractionSource() },
    onClick: () -> Unit,
) {
    val view = LocalView.current
    val colors = MaterialTheme.colorScheme
    val reading = books.count { it.openedAt > 0 && it.progress < 0.99f }
    // The fan of covers shrinks to fit above the title of a small card.
    val scale = if (wide) 1f else 0.46f

    Box(
        modifier =
            modifier
                .fillMaxWidth()
                .height(CardHeight)
                .clip(rememberPressShape(interaction, rest = TileRadius, pressed = TilePressedRadius))
                .background(colors.primaryContainer)
                .combinedClickable(
                    interactionSource = interaction,
                    indication = ripple(),
                    onClick = {
                        view.playSoundEffect(SoundEffectConstants.CLICK)
                        onClick()
                    },
                )
    ) {
        Column(
            modifier =
                Modifier.align(if (wide) Alignment.CenterStart else Alignment.BottomStart)
                    .padding(
                        start = if (wide) 18.dp else SmallPadding,
                        end = if (wide) 18.dp else SmallPadding,
                        bottom = if (wide) 0.dp else SmallPadding,
                    )
        ) {
            Text(
                text = stringResource(R.string.books),
                style =
                    (if (wide) ScreenTitleStyle else PanelTitleStyle)
                        .copy(color = colors.onPrimaryContainer),
                maxLines = 1,
            )
            Spacer(Modifier.height(4.dp))
            val count = pluralStringResource(R.plurals.book_count, books.size, books.size)
            Text(
                text =
                    if (reading == 0) count
                    else count + " · " + stringResource(R.string.books_in_progress, reading),
                style = MaterialTheme.typography.labelLarge,
                color = colors.onPrimaryContainer.copy(alpha = 0.8f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        // A fan of three, the last book opened on top. Blank cards fill in while there are fewer.
        Box(
            modifier =
                (if (wide) // Clear of the settings button while arranging.
                    Modifier.align(Alignment.CenterEnd)
                            .padding(end = if (arranging) 62.dp else 24.dp)
                    else
                        Modifier.align(Alignment.TopStart)
                            // Room for the card that tilts out to the left.
                            .padding(start = SmallPadding + 4.dp, top = SmallPadding - 4.dp))
                    .size(width = 124.dp * scale, height = 86.dp * scale)
        ) {
            val spots =
                listOf(
                    Triple(35.dp, 0.dp, 0f),
                    Triple(0.dp, 4.dp, -8f),
                    Triple(70.dp, 4.dp, 8f),
                )
            val blanks =
                listOf(
                    colors.primary,
                    lerp(colors.primary, colors.onPrimaryContainer, 0.3f),
                    lerp(colors.primary, colors.onPrimaryContainer, 0.7f),
                )
            listOf(2, 1, 0).forEach { index ->
                val (x, y, tilt) = spots[index]
                val book = books.getOrNull(index)
                val card =
                    Modifier.offset(x = x * scale, y = y * scale)
                        .rotate(tilt)
                        .size(width = 54.dp * scale, height = 82.dp * scale)
                // The rim keeps overlapping cards apart.
                val rim = card.background(colors.primaryContainer, SmoothCornerShape(12.dp * scale))
                Box(modifier = rim.padding(if (wide) 2.dp else 1.dp)) {
                    // A cover drawn from the theme can be the tile's own color.
                    if (book == null || coverFile(book) == null) {
                        Box(
                            Modifier.fillMaxSize()
                                .background(blanks[index], SmoothCornerShape(10.dp * scale))
                        )
                    } else {
                        BookCover(
                            id = book.id,
                            title = book.title,
                            author = book.author,
                            file = coverFile(book),
                            radius = 10.dp * scale,
                            showText = false,
                            modifier = Modifier.fillMaxSize(),
                        )
                    }
                }
            }
        }
    }
}

/** "View all" as a button of its own, where no category tiles follow it to be headed. */
@Composable
fun HomeViewAll(count: Int?, modifier: Modifier = Modifier, onClick: () -> Unit) {
    val view = LocalView.current
    val colors = MaterialTheme.colorScheme
    val interaction = remember { MutableInteractionSource() }
    Row(
        modifier =
            modifier
                .fillMaxWidth()
                .height(40.dp)
                .clip(rememberControlShape(interaction, 40.dp))
                .background(colors.surfaceContainerHigh)
                .clickable(interactionSource = interaction, indication = ripple()) {
                    view.playSoundEffect(SoundEffectConstants.CLICK)
                    onClick()
                }
                .padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = stringResource(R.string.view_all),
            modifier = Modifier.weight(1f),
            style = MaterialTheme.typography.labelLarge,
            color = colors.onSurface,
        )
        count?.let {
            Text(
                text = it.toString(),
                style = MaterialTheme.typography.labelMedium,
                color = colors.onSurface.copy(alpha = 0.7f),
            )
        }
        Icon(
            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
            contentDescription = null,
            modifier = Modifier.size(18.dp),
            tint = colors.onSurface,
        )
    }
}

/** The filters as a row of pills under the account row. Only the chosen one carries its icon. */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun HomeFilterChips(
    filter: Filter,
    onFilter: (Filter) -> Unit,
    modifier: Modifier = Modifier,
    perRow: Int = Filter.values.size,
) {
    val view = LocalView.current
    val colors = MaterialTheme.colorScheme
    val rows = Filter.values.toList().chunked(perRow)
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(GroupGap)) {
        rows.forEachIndexed { rowIndex, row ->
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(GroupGap),
    ) {
        row.forEachIndexed { index, item ->
            val place =
                GroupPlace(
                    top = rowIndex == 0,
                    bottom = rowIndex == rows.lastIndex,
                    start = index == 0,
                    end = index == row.lastIndex,
                )
            val selected = item == filter
            val name = item.toName()
            val interaction = remember { MutableInteractionSource() }
            val motion = MaterialTheme.motionScheme
            val content by
                animateColorAsState(
                    if (selected) colors.onPrimary else colors.onSecondaryContainer,
                    motion.defaultEffectsSpec(),
                    label = "chipContent",
                )
            val container by
                animateColorAsState(
                    if (selected) colors.primary else colors.secondaryContainer,
                    motion.defaultEffectsSpec(),
                    label = "chipContainer",
                )
            // Longer names get more of the row, and the chosen one room for its icon.
            val weight by
                animateFloatAsState(
                    name.length + if (selected) 8f else 4f,
                    motion.fastSpatialSpec(),
                    label = "chipWeight",
                )
            Row(
                modifier =
                    Modifier.weight(weight)
                        .height(40.dp)
                        .clip(connectedShape(place, 40.dp, interaction))
                        .background(container)
                        .selectable(
                            selected = selected,
                            interactionSource = interaction,
                            indication = ripple(),
                            role = Role.Tab,
                        ) {
                            view.playSoundEffect(SoundEffectConstants.CLICK)
                            onFilter(item)
                        }
                        .padding(horizontal = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (selected) {
                    Icon(
                        imageVector = item.iconFilled,
                        contentDescription = null,
                        tint = content,
                        modifier = Modifier.size(16.dp).popOnSelect(selected),
                    )
                }
                Text(
                    text = name,
                    style = MaterialTheme.typography.labelLarge,
                    color = content,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
        }
    }
}

/** Adds a feed. */
@Composable
fun SubscribeButton(modifier: Modifier = Modifier, onClick: () -> Unit) {
    val view = LocalView.current
    FloatingActionButton(
        elevation = FloatingActionButtonDefaults.elevation(0.dp, 0.dp, 0.dp, 0.dp),
        modifier = modifier,
        shape = PillShape,
        containerColor = MaterialTheme.colorScheme.primary,
        contentColor = MaterialTheme.colorScheme.onPrimary,
        onClick = {
            view.playSoundEffect(SoundEffectConstants.CLICK)
            onClick()
        },
    ) {
        Icon(Icons.Rounded.Add, contentDescription = stringResource(R.string.subscribe))
    }
}

/** Ends the arranging of the cards, in the place of the bottom bar. */
@Composable
fun ArrangeDoneButton(modifier: Modifier = Modifier, onClick: () -> Unit) {
    val view = LocalView.current
    val colors = MaterialTheme.colorScheme
    val interaction = remember { MutableInteractionSource() }
    Row(
        modifier =
            modifier
                .clip(rememberPressShape(interaction, rest = BottomBarRadius, pressed = PressedRadius))
                .background(colors.primary)
                .clickable(interactionSource = interaction, indication = ripple()) {
                    view.playSoundEffect(SoundEffectConstants.CLICK)
                    onClick()
                },
        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(Icons.Rounded.Check, contentDescription = null, tint = colors.onPrimary)
        Text(
            text = stringResource(R.string.done),
            style = MaterialTheme.typography.titleMedium,
            color = colors.onPrimary,
        )
    }
}

/**
 * What a card wears while the cards are arranged: a dashed outline just off its edge, and the way
 * into its settings in the card's own badge colors.
 *
 * @param radius the card's corner as it is now, from [rememberTileRadius].
 * @param index the tile's place among the categories, null for the books card.
 */
@Composable
fun BoxScope.ArrangeChrome(index: Int?, radius: Dp, onSettings: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    val style = index?.let { tileStyle(it) }
    val outline = colors.primaryContainer
    Box(
        Modifier.matchParentSize().drawBehind {
            val away = 4.dp.toPx()
            // The card's corner as SmoothCornerShape draws it, moved out with the same smoothing
            // so the line stays parallel to it.
            val half = size.minDimension / 2
            val corner = radius.toPx().coerceAtMost(half / 1.6f)
            val smoothing = (half / corner - 1f).coerceIn(0f, 1f)
            val outer = (corner + away).coerceAtMost((half + away) / (1f + smoothing))
            val path =
                Path().apply {
                    addOutline(
                        SmoothCornerShape(outer.toDp())
                            .createOutline(
                                Size(size.width + 2 * away, size.height + 2 * away),
                                layoutDirection,
                                this@drawBehind,
                            )
                    )
                    translate(Offset(-away, -away))
                }
            // Whole dashes all the way round, so none is cut short where the line meets itself.
            val length = PathMeasure().apply { setPath(path, false) }.length
            val period = length / (length / 18.dp.toPx()).roundToInt().coerceAtLeast(1)
            drawPath(
                path = path,
                color = outline,
                style =
                    Stroke(
                        width = 2.5.dp.toPx(),
                        pathEffect =
                            PathEffect.dashPathEffect(floatArrayOf(period * 0.74f, period * 0.26f)),
                    ),
            )
        }
    )
    Box(
        modifier =
            Modifier.align(Alignment.TopEnd)
                // Well inside the rounded corner.
                .padding(14.dp)
                .size(36.dp)
                .clip(CircleShape)
                .background(style?.badge ?: colors.onPrimaryContainer)
                .clickable(onClick = onSettings),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = Icons.Rounded.Tune,
            contentDescription = stringResource(R.string.card_settings),
            modifier = Modifier.size(20.dp),
            tint = style?.onBadge ?: colors.primaryContainer,
        )
    }
}
