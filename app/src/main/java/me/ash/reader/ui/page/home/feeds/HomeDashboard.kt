package me.ash.reader.ui.page.home.feeds

import android.view.SoundEffectConstants
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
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
import androidx.compose.material3.FilledIconToggleButton
import androidx.compose.material3.FloatingToolbarDefaults
import androidx.compose.material3.HorizontalFloatingToolbar
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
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
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale
import me.ash.reader.R
import me.ash.reader.domain.model.general.Filter
import me.ash.reader.ui.interaction.rememberPressShape
import me.ash.reader.ui.theme.HeroFontFamily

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

/** Account switcher row at the top of the home screen: shaped avatar, account name, today's date. */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun HomeHeader(accountName: String, onClick: () -> Unit) {
    val today = remember {
        LocalDate.now().format(DateTimeFormatter.ofPattern("EEEE, d MMMM", Locale.getDefault()))
    }
    val interaction = remember { MutableInteractionSource() }
    Row(
        modifier =
            Modifier.padding(vertical = 8.dp)
                .clip(rememberPressShape(interaction, rest = 32.dp, pressed = 16.dp))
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
        Column {
            Text(
                text = today,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.75f),
            )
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
    }
}

/**
 * The big card at the top of home: the unread total set in the hero face, with a slowly turning
 * scalloped shape that doubles as the "open everything" affordance.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun UnreadHeroCard(
    count: Int?,
    filter: Filter,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    val view = LocalView.current
    val interaction = remember { MutableInteractionSource() }
    val spin by
        rememberInfiniteTransition(label = "heroSpin")
            .animateFloat(
                initialValue = 0f,
                targetValue = 360f,
                animationSpec = infiniteRepeatable(tween(24_000, easing = LinearEasing)),
                label = "heroSpinValue",
            )
    val container = MaterialTheme.colorScheme.primaryContainer
    val content = MaterialTheme.colorScheme.onPrimaryContainer

    Box(
        modifier =
            modifier
                .fillMaxWidth()
                .height(264.dp)
                .clip(rememberPressShape(interaction, rest = 40.dp, pressed = 24.dp))
                .background(container)
                .combinedClickable(
                    interactionSource = interaction,
                    indication = ripple(),
                    onClick = {
                        view.playSoundEffect(SoundEffectConstants.CLICK)
                        onClick()
                    },
                )
    ) {
        // Decorative scallop bleeding off the bottom-right corner.
        Box(
            modifier =
                Modifier.align(Alignment.BottomEnd)
                    .offset(x = 56.dp, y = 56.dp)
                    .size(220.dp)
                    .rotate(spin)
                    .background(
                        MaterialTheme.colorScheme.primary,
                        MaterialShapes.Cookie12Sided.toShape(),
                    )
        )
        Box(
            modifier =
                Modifier.align(Alignment.BottomEnd)
                    .padding(20.dp)
                    .size(64.dp)
                    .background(MaterialTheme.colorScheme.onPrimary, MaterialShapes.Circle.toShape()),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(28.dp),
            )
        }
        Column(modifier = Modifier.fillMaxSize().padding(24.dp)) {
            Text(
                text = filter.toName(),
                style = MaterialTheme.typography.titleMedium,
                color = content,
            )
            Spacer(Modifier.weight(1f))
            Text(
                text = count?.toString() ?: "–",
                style = heroStyle.copy(fontSize = 120.sp, color = content),
                maxLines = 1,
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text =
                    if (count == null) stringResource(R.string.loading)
                    else filter.toDesc(count),
                style = MaterialTheme.typography.bodyLarge,
                color = content,
            )
        }
    }
}

@Composable
fun HomeSectionLabel(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text,
        modifier = modifier.padding(start = 8.dp, end = 8.dp, top = 20.dp, bottom = 4.dp),
        style = MaterialTheme.typography.titleLarge,
        color = MaterialTheme.colorScheme.onSurface,
    )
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

/**
 * Bottom floating toolbar for home: settings, the filter (starred / unread / all) as toggles, and
 * the subscribe action as the vibrant FAB.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun HomeToolbar(
    filter: Filter,
    showSettingsBadge: Boolean,
    canSubscribe: Boolean,
    modifier: Modifier = Modifier,
    onFilter: (Filter) -> Unit,
    onSettings: () -> Unit,
    onSubscribe: () -> Unit,
) {
    val view = LocalView.current
    HorizontalFloatingToolbar(
        expanded = true,
        modifier = modifier,
        colors = FloatingToolbarDefaults.vibrantFloatingToolbarColors(),
        floatingActionButton = {
            if (canSubscribe) {
                FloatingToolbarDefaults.VibrantFloatingActionButton(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                    onClick = {
                        view.playSoundEffect(SoundEffectConstants.CLICK)
                        onSubscribe()
                    }
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = stringResource(R.string.subscribe))
                }
            }
        },
    ) {
        IconButton(onClick = onSettings) {
            BadgedBox(badge = { if (showSettingsBadge) Badge() }) {
                Icon(Icons.Outlined.Settings, contentDescription = stringResource(R.string.settings))
            }
        }
        Filter.values.forEach { item ->
            val checked = item == filter
            FilledIconToggleButton(
                checked = checked,
                onCheckedChange = {
                    view.playSoundEffect(SoundEffectConstants.CLICK)
                    onFilter(item)
                },
                shapes = IconButtonDefaults.toggleableShapes(),
                colors =
                    IconButtonDefaults.filledIconToggleButtonColors(
                        containerColor = Color.Transparent,
                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                        checkedContainerColor = MaterialTheme.colorScheme.onPrimaryContainer,
                        checkedContentColor = MaterialTheme.colorScheme.primaryContainer,
                    ),
            ) {
                Icon(
                    imageVector = if (checked) item.iconFilled else item.iconOutline,
                    contentDescription = item.toName(),
                )
            }
        }
    }
}
