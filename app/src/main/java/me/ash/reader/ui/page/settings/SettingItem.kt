/**
 * Copyright (C) 2021 Kyant0
 *
 * @link https://github.com/Kyant0/MusicYou
 * @author Kyant0
 * @modifier Ashinch
 */

package me.ash.reader.ui.page.settings

import androidx.compose.ui.graphics.takeOrElse
import me.ash.reader.ui.theme.LocalGroupItemColor
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.layout.heightIn
import me.ash.reader.ui.interaction.rememberPressShape
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import me.ash.reader.ui.theme.palette.LocalTonalPalettes
import me.ash.reader.ui.theme.palette.onDark

val LocalInteractionSources = compositionLocalOf<MutableInteractionSource?> { null }

@Composable
fun SettingItem(
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    title: String,
    desc: String? = null,
    icon: ImageVector? = null,
    iconPainter: Painter? = null,
    separatedActions: Boolean = false,
    onClick: () -> Unit,
    action: (@Composable () -> Unit)? = null,
) {
    val interactionSource = remember { MutableInteractionSource() }

    val inGroup = LocalInSettingsGroup.current
    val shape =
        if (inGroup) rememberPressShape(interactionSource, rest = SettingsGroupInnerRadius, pressed = 20.dp)
        else rememberPressShape(interactionSource)

    Surface(
        modifier = modifier
            .then(if (inGroup) Modifier else Modifier.padding(horizontal = 16.dp, vertical = 2.dp))
            .clip(shape)
            .clickable(enabled = enabled, interactionSource = interactionSource) { onClick() }
            .alpha(if (enabled) 1f else 0.5f),
        color = LocalGroupItemColor.current.takeOrElse { MaterialTheme.colorScheme.surfaceContainer },
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 72.dp)
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (icon != null || iconPainter != null) {
                Box(
                    modifier =
                        Modifier.padding(end = 16.dp)
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primaryContainer),
                    contentAlignment = Alignment.Center,
                ) {
                    val tint = MaterialTheme.colorScheme.onPrimaryContainer
                    if (icon != null) {
                        Icon(imageVector = icon, contentDescription = title, tint = tint)
                    } else if (iconPainter != null) {
                        Icon(
                            modifier = Modifier.size(24.dp),
                            painter = iconPainter,
                            contentDescription = title,
                            tint = tint,
                        )
                    }
                }
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    maxLines = if (desc == null) 2 else 1,
                    style = MaterialTheme.typography.titleMedium
                )
                desc?.let {
                    Text(
                        text = it,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
            }
            action?.let {
                if (separatedActions) {
                    VerticalDivider(
                        modifier = Modifier
                            .padding(start = 16.dp)
                            .size(1.dp, 32.dp),
                        color = MaterialTheme.colorScheme.outlineVariant
                    )
                }
                CompositionLocalProvider(LocalInteractionSources provides if (separatedActions) null else interactionSource) {
                    Box(Modifier.padding(start = 16.dp)) {
                        it()
                    }
                }
            }
        }
    }
}
