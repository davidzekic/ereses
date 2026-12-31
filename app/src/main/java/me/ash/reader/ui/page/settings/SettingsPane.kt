package me.ash.reader.ui.page.settings

import me.ash.reader.ui.theme.groupShape
import me.ash.reader.ui.theme.GroupPlace
import me.ash.reader.ui.theme.GroupGap
import me.ash.reader.ui.theme.CardShape
import me.ash.reader.ui.component.base.PanelTitleStyle
import me.ash.reader.ui.theme.PressedRadius
import me.ash.reader.ui.theme.CardRadius
import me.ash.reader.ui.interaction.rememberPressShape
import androidx.compose.runtime.setValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.ripple
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.ScrollState
import androidx.compose.animation.animateColorAsState
import android.view.SoundEffectConstants
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.AccountCircle
import androidx.compose.material.icons.outlined.BugReport
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.TipsAndUpdates
import androidx.compose.material.icons.outlined.TouchApp
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import me.ash.reader.R
import me.ash.reader.ui.component.base.FeedbackIconButton
import me.ash.reader.ui.component.base.LocalInPane
import me.ash.reader.ui.component.base.LocalPaneRoot
import me.ash.reader.ui.component.reader.isPhoneLandscape
import me.ash.reader.ui.page.nav3.key.Route
import me.ash.reader.ui.theme.HeroFontFamily
import me.ash.reader.ui.theme.SmoothCornerShape

/** The category a settings page belongs to, null for a page that is not part of the settings. */
fun settingsCategory(route: Any?): Route? =
    when (route) {
        Route.Settings,
        Route.Accounts,
        Route.AddAccounts,
        is Route.AccountDetails -> Route.Accounts
        Route.ColorAndStyle,
        Route.FlowPageStyle,
        Route.ReadingPageStyle,
        Route.ReadingBoldCharacters,
        Route.ReadingPageTitle,
        Route.ReadingPageImage -> Route.ColorAndStyle
        Route.Interaction -> Route.Interaction
        Route.Languages -> Route.Languages
        Route.Troubleshooting -> Route.Troubleshooting
        Route.TipsAndSupport,
        Route.LicenseList -> Route.TipsAndSupport
        else -> null
    }

/** A settings page, with the list of categories beside it on a phone on its side. */
@Composable
fun SettingsFrame(
    route: Route,
    list: SettingsListState,
    /** How the page beside the list comes and goes, apart from the list. */
    contentModifier: Modifier,
    modifier: Modifier = Modifier,
    onSelect: (Route) -> Unit,
    onBack: () -> Unit,
    content: @Composable () -> Unit,
) {
    val twoPane = isPhoneLandscape()
    val colors = MaterialTheme.colorScheme
    Row(
        modifier =
            if (!twoPane) Modifier.fillMaxSize()
            else
                modifier
                    .fillMaxSize()
                    .background(colors.surface)
                    .windowInsetsPadding(
                        WindowInsets.navigationBars
                            .union(WindowInsets.displayCutout)
                            .only(WindowInsetsSides.Horizontal)
                    )
    ) {
        if (twoPane)
            Categories(settingsCategory(route), list, onSelect, onBack)
        Box(Modifier.weight(1f).fillMaxHeight().then(contentModifier)) {
            CompositionLocalProvider(
                LocalInPane provides twoPane,
                // The list beside it is the way out of a category's first page.
                LocalPaneRoot provides
                    (twoPane && (route == Route.Settings || route == settingsCategory(route))),
                content = content,
            )
        }
    }
}

/** What the list of categories remembers from one page to the next. */
class SettingsListState {
    var marked by mutableStateOf<Route?>(null)
    val scroll = ScrollState(0)
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun Categories(
    selected: Route?,
    state: SettingsListState,
    onSelect: (Route) -> Unit,
    onBack: () -> Unit,
) {
    // Starts from what was marked before and moves on, so the mark is seen to change.
    LaunchedEffect(selected) { state.marked = selected }
    val view = LocalView.current
    val colors = MaterialTheme.colorScheme
    val entries =
        listOf(
            Triple(Route.Accounts, R.string.accounts, Icons.Outlined.AccountCircle),
            Triple(Route.ColorAndStyle, R.string.color_and_style, Icons.Outlined.Palette),
            Triple(Route.Interaction, R.string.interaction, Icons.Outlined.TouchApp),
            Triple(Route.Languages, R.string.languages, Icons.Outlined.Language),
            Triple(Route.Troubleshooting, R.string.troubleshooting, Icons.Outlined.BugReport),
            Triple(Route.TipsAndSupport, R.string.tips_and_support, Icons.Outlined.TipsAndUpdates),
        )
    Column(
        modifier =
            Modifier.width(272.dp)
                .fillMaxHeight()
                .statusBarsPadding()
                .verticalScroll(state.scroll)
                .padding(start = 12.dp, end = 8.dp, bottom = 16.dp),
    ) {
        Row(
            modifier = Modifier.padding(bottom = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            FeedbackIconButton(
                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                contentDescription = stringResource(R.string.back),
                tint = colors.onSurface,
                onClick = onBack,
            )
            Text(
                text = stringResource(R.string.settings),
                modifier = Modifier.padding(start = 8.dp),
                style = PanelTitleStyle,
                color = colors.primary,
                maxLines = 1,
            )
        }
        Column(
            modifier = Modifier.clip(CardShape),
            verticalArrangement = Arrangement.spacedBy(GroupGap),
        ) {
            entries.forEach { (route, title, icon) ->
                val chosen = route == (state.marked ?: selected)
                val motion = MaterialTheme.motionScheme
                val content by
                    animateColorAsState(
                        if (chosen) colors.onPrimary else colors.onSurface,
                        motion.defaultEffectsSpec(),
                        label = "categoryContent",
                    )
                val container by
                    animateColorAsState(
                        if (chosen) colors.primary else colors.surfaceContainerHigh,
                        motion.defaultEffectsSpec(),
                        label = "categoryContainer",
                    )
                val interaction = remember { MutableInteractionSource() }
                Row(
                    modifier =
                        Modifier.fillMaxWidth()
                            .clip(groupShape(GroupPlace.Inner, interaction))
                            .background(container)
                            .selectable(
                                selected = chosen,
                                interactionSource = interaction,
                                indication = ripple(),
                            ) {
                                view.playSoundEffect(SoundEffectConstants.CLICK)
                                onSelect(route)
                            }
                            .heightIn(min = 46.dp)
                            .padding(horizontal = 14.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(icon, contentDescription = null, Modifier.size(22.dp), tint = content)
                    Text(
                        text = stringResource(title),
                        modifier = Modifier.padding(start = 12.dp),
                        style = MaterialTheme.typography.titleSmall,
                        color = content,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}
