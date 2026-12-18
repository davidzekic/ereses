package me.ash.reader.ui.page.home.feeds

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import me.ash.reader.ui.motion.popOnSelect
import androidx.compose.runtime.getValue
import androidx.compose.ui.semantics.Role
import androidx.compose.foundation.selection.selectable
import android.view.SoundEffectConstants
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.Add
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
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import me.ash.reader.R
import me.ash.reader.domain.model.general.Filter
import me.ash.reader.ui.component.base.BarButton
import me.ash.reader.ui.interaction.rememberPressShape
import me.ash.reader.ui.page.home.flow.FeedChip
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
        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(
            modifier =
                Modifier.clip(rememberPressShape(interaction, rest = 32.dp, pressed = 16.dp))
                    .combinedClickable(
                        interactionSource = interaction,
                        indication = ripple(),
                        onClick = onClick,
                    )
                    .padding(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier =
                    Modifier.size(48.dp)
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
            Spacer(Modifier.width(12.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = accountName,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Icon(
                    imageVector = Icons.Rounded.ExpandMore,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.size(20.dp),
                )
            }
        }
        BarButton(onClick = onSettings) {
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
        modifier = modifier.fillMaxWidth().padding(start = 8.dp, top = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = text,
            modifier = Modifier.weight(1f),
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurface,
        )
        FeedChip(
            selected = false,
            onClick = {
                view.playSoundEffect(SoundEffectConstants.CLICK)
                onViewAll()
            },
        ) {
            Text(
                text = stringResource(R.string.view_all),
                style = MaterialTheme.typography.titleSmall,
            )
            count?.let {
                Text(
                    text = it.toString(),
                    style = MaterialTheme.typography.labelMedium,
                    color = LocalContentColor.current.copy(alpha = 0.7f),
                )
            }
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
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
    modifier: Modifier = Modifier,
    onLongClick: () -> Unit,
    onClick: () -> Unit,
) {
    val view = LocalView.current
    val style = tileStyle(index)
    val interaction = remember { MutableInteractionSource() }
    val badgeShape =
        listOf(
                MaterialShapes.Sunny,
                MaterialShapes.Clover4Leaf,
                MaterialShapes.Cookie9Sided,
                MaterialShapes.Pill,
                MaterialShapes.Gem,
            )[index.mod(5)]
            .toShape()

    Column(
        modifier =
            modifier
                .fillMaxWidth()
                .then(if (wide) Modifier.heightIn(min = 168.dp) else Modifier.aspectRatio(0.86f))
                .clip(rememberPressShape(interaction, rest = 32.dp, pressed = 18.dp))
                .background(style.container)
                .combinedClickable(
                    interactionSource = interaction,
                    indication = ripple(),
                    onLongClick = onLongClick,
                    onClick = {
                        view.playSoundEffect(SoundEffectConstants.CLICK)
                        onClick()
                    },
                )
                .padding(18.dp)
    ) {
        Box(
            modifier = Modifier.size(56.dp).background(style.badge, badgeShape),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = if (count > 999) "999+" else count.toString(),
                style = MaterialTheme.typography.titleMedium,
                color = style.onBadge,
                maxLines = 1,
            )
        }
        Spacer(Modifier.weight(1f).heightIn(min = 16.dp))
        Text(
            text = name,
            style = heroStyle.copy(fontSize = if (wide) 52.sp else 40.sp, color = style.content),
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = stringResource(R.string.feeds) + " · $feedCount",
            style = MaterialTheme.typography.labelLarge,
            color = style.content.copy(alpha = 0.8f),
        )
    }
}

/** The filters as a row of equal chips under the account row. */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun HomeFilterChips(filter: Filter, onFilter: (Filter) -> Unit, modifier: Modifier = Modifier) {
    val view = LocalView.current
    val colors = MaterialTheme.colorScheme
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Filter.values.forEach { item ->
            val selected = item == filter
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
            // The chosen tile takes room from its neighbours and rounds off a little more.
            val weight by
                animateFloatAsState(
                    if (selected) 1.3f else 1f,
                    motion.fastSpatialSpec(),
                    label = "chipWeight",
                )
            Column(
                modifier =
                    Modifier.weight(weight)
                        .height(68.dp)
                        .clip(
                            rememberPressShape(
                                interaction,
                                rest = if (selected) 24.dp else 20.dp,
                                pressed = 12.dp,
                            )
                        )
                        .background(container)
                        .selectable(
                            selected = selected,
                            interactionSource = interaction,
                            indication = ripple(),
                            role = Role.Tab,
                        ) {
                            view.playSoundEffect(SoundEffectConstants.CLICK)
                            onFilter(item)
                        },
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterVertically),
            ) {
                Icon(
                    imageVector = if (selected) item.iconFilled else item.iconOutline,
                    contentDescription = null,
                    tint = content,
                    modifier = Modifier.size(22.dp).popOnSelect(selected),
                )
                Text(
                    text = item.toName(),
                    style = MaterialTheme.typography.labelMedium,
                    color = content,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

/** Adds a feed. */
@Composable
fun SubscribeButton(modifier: Modifier = Modifier, onClick: () -> Unit) {
    val view = LocalView.current
    FloatingActionButton(
        modifier = modifier,
        shape = SmoothCornerShape(BottomBarRadius),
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
