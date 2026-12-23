package me.ash.reader.domain.model.general

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Layers
import androidx.compose.material.icons.outlined.MarkEmailUnread
import androidx.compose.material.icons.outlined.WatchLater
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.MarkEmailUnread
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarOutline
import androidx.compose.material.icons.rounded.WatchLater
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import me.ash.reader.R
import me.ash.reader.domain.model.general.Filter.Companion.All
import me.ash.reader.domain.model.general.Filter.Companion.ReadLater
import me.ash.reader.domain.model.general.Filter.Companion.Starred
import me.ash.reader.domain.model.general.Filter.Companion.Unread

/**
 * Indicates filter conditions.
 *
 * - [All]: all items
 * - [Unread]: unread items
 * - [Starred]: starred items
 * - [ReadLater]: items saved to be read later
 */
class Filter private constructor(
    val index: Int,
    val iconOutline: ImageVector,
    val iconFilled: ImageVector,
) {

    fun isStarred(): Boolean = this == Starred
    fun isReadLater(): Boolean = this == ReadLater
    fun isUnread(): Boolean = this == Unread
    fun isAll(): Boolean = this == All

    @Stable
    @Composable
    fun toName(): String = when (this) {
        Unread -> stringResource(R.string.unread)
        Starred -> stringResource(R.string.starred)
        ReadLater -> stringResource(R.string.read_later)
        else -> stringResource(R.string.all)
    }

    companion object {

        val Starred = Filter(
            index = 3,
            iconOutline = Icons.Rounded.StarOutline,
            iconFilled = Icons.Rounded.Star,
        )
        val ReadLater = Filter(
            index = 2,
            iconOutline = Icons.Outlined.WatchLater,
            iconFilled = Icons.Rounded.WatchLater,
        )
        val Unread = Filter(
            index = 1,
            iconOutline = Icons.Outlined.MarkEmailUnread,
            iconFilled = Icons.Rounded.MarkEmailUnread,
        )
        val All = Filter(
            index = 0,
            iconOutline = Icons.Outlined.Layers,
            iconFilled = Icons.Rounded.Layers,
        )
        val values = listOf(All, Unread, ReadLater, Starred)
    }
}
