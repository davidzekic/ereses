package me.ash.reader.ui.page.settings

import me.ash.reader.ui.theme.GroupGap
import me.ash.reader.ui.theme.GroupInnerRadius
import me.ash.reader.ui.theme.CardShape
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import me.ash.reader.ui.theme.CardRadius
import me.ash.reader.ui.theme.SmoothCornerShape

/** True inside a [SettingsGroup]: items drop their own margins and use the small inner radius. */
val LocalInSettingsGroup = staticCompositionLocalOf { false }

/** Radius of an item's corners inside a group; the group's own clip supplies the outer corners. */
val SettingsGroupInnerRadius = GroupInnerRadius

/**
 * M3 Expressive segmented list: items sit 2dp apart and the group is clipped with the large smooth
 * radius, so the first and last items get big outer corners and the joins stay tight.
 */
@Composable
fun SettingsGroup(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier =
            modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 4.dp)
                .clip(CardShape),
        verticalArrangement = Arrangement.spacedBy(GroupGap),
    ) {
        CompositionLocalProvider(LocalInSettingsGroup provides true) { content() }
    }
}
