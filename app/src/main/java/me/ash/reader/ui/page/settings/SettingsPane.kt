package me.ash.reader.ui.page.settings

import me.ash.reader.ui.component.base.BarButton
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
import androidx.compose.foundation.rememberScrollState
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
                Modifier.fillMaxSize()
                    .background(colors.surface)
                    .windowInsetsPadding(
                        WindowInsets.navigationBars
                            .union(WindowInsets.displayCutout)
                            .only(WindowInsetsSides.Horizontal)
                    )
    ) {
        if (twoPane) Categories(settingsCategory(route), onSelect, onBack)
        Box(Modifier.weight(1f).fillMaxHeight()) {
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

@Composable
private fun Categories(selected: Route?, onSelect: (Route) -> Unit, onBack: () -> Unit) {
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
                .verticalScroll(rememberScrollState())
                .padding(start = 16.dp, top = 4.dp, end = 8.dp, bottom = 8.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        Row(
            modifier = Modifier.padding(bottom = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            BarButton(onClick = onBack, modifier = Modifier.size(44.dp)) {
                Icon(
                    Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = stringResource(R.string.back),
                )
            }
            Text(
                text = stringResource(R.string.settings),
                modifier = Modifier.padding(start = 12.dp),
                style =
                    MaterialTheme.typography.headlineMedium.copy(
                        fontFamily = HeroFontFamily,
                        fontSize = 30.sp,
                    ),
                color = colors.primary,
                maxLines = 1,
            )
        }
        // One block: round at its two ends, barely parted within.
        entries.forEachIndexed { index, (route, title, icon) ->
            val top = if (index == 0) 20.dp else 6.dp
            val bottom = if (index == entries.lastIndex) 20.dp else 6.dp
            val chosen = route == selected
            val content = if (chosen) colors.onPrimary else colors.onSurface
            Row(
                modifier =
                    Modifier.fillMaxWidth()
                        .clip(SmoothCornerShape(top, top, bottom, bottom))
                        .background(if (chosen) colors.primary else colors.surfaceContainerHigh)
                        .selectable(selected = chosen) {
                            view.playSoundEffect(SoundEffectConstants.CLICK)
                            onSelect(route)
                        }
                        .heightIn(min = 40.dp)
                        .padding(horizontal = 14.dp, vertical = 6.dp),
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
