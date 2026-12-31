package me.ash.reader.ui.page.settings

import me.ash.reader.ui.component.base.PanelTitleStyle
import me.ash.reader.ui.theme.PressedRadius
import me.ash.reader.ui.theme.CardRadius
import me.ash.reader.ui.ext.UPDATE_CHECK_ENABLED
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.windowInsetsBottomHeight
import android.view.SoundEffectConstants
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.material3.toShape
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.sp
import me.ash.reader.ui.interaction.rememberPressShape
import me.ash.reader.ui.theme.HeroFontFamily
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.AccountCircle
import androidx.compose.material.icons.outlined.BugReport
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.Lightbulb
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.TipsAndUpdates
import androidx.compose.material.icons.outlined.TouchApp
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import me.ash.reader.R
import me.ash.reader.infrastructure.preference.LocalNewVersionNumber
import me.ash.reader.infrastructure.preference.LocalSkipVersionNumber
import me.ash.reader.infrastructure.preference.toDisplayName
import me.ash.reader.ui.component.base.Banner
import me.ash.reader.ui.component.base.DisplayText
import me.ash.reader.ui.component.base.FeedbackIconButton
import me.ash.reader.ui.component.base.RYScaffold
import me.ash.reader.ui.ext.getCurrentVersion
import me.ash.reader.ui.page.settings.tips.UpdateDialog
import me.ash.reader.ui.page.settings.tips.UpdateViewModel
import me.ash.reader.ui.theme.palette.onLight
import java.util.Locale

@Composable
fun SettingsPage(
    updateViewModel: UpdateViewModel = hiltViewModel(),
    onBack: () -> Unit,
    navigateToAccounts: () -> Unit,
    navigateToColorAndStyle: () -> Unit,
    navigateToInteraction: () -> Unit,
    navigateToLanguages: () -> Unit,
    navigateToTroubleshooting: () -> Unit,
    navigateToTipsAndSupport: () -> Unit,
) {
    val context = LocalContext.current
    val newVersion = LocalNewVersionNumber.current
    val skipVersion = LocalSkipVersionNumber.current
    val currentVersion by remember { mutableStateOf(context.getCurrentVersion()) }

    data class Entry(val title: String, val desc: String, val icon: ImageVector, val onClick: () -> Unit)
    val entries =
        listOf(
            Entry(stringResource(R.string.accounts), stringResource(R.string.accounts_desc), Icons.Outlined.AccountCircle, navigateToAccounts),
            Entry(stringResource(R.string.color_and_style), stringResource(R.string.color_and_style_desc), Icons.Outlined.Palette, navigateToColorAndStyle),
            Entry(stringResource(R.string.interaction), stringResource(R.string.interaction_desc), Icons.Outlined.TouchApp, navigateToInteraction),
            Entry(stringResource(R.string.languages), Locale.getDefault().toDisplayName(), Icons.Outlined.Language, navigateToLanguages),
            Entry(stringResource(R.string.troubleshooting), stringResource(R.string.troubleshooting_desc), Icons.Outlined.BugReport, navigateToTroubleshooting),
            Entry(stringResource(R.string.tips_and_support), stringResource(R.string.tips_and_support_desc), Icons.Outlined.TipsAndUpdates, navigateToTipsAndSupport),
        )

    RYScaffold(
        navigationIcon = {
            FeedbackIconButton(
                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                contentDescription = stringResource(R.string.back),
                tint = MaterialTheme.colorScheme.onSurface,
                onClick = onBack
            )
        },
        content = {
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                item(span = { GridItemSpan(maxLineSpan) }) {
                    DisplayText(
                        modifier = Modifier.offset(x = (-16).dp),
                        text = stringResource(R.string.settings),
                        desc = "",
                    )
                }
                if (UPDATE_CHECK_ENABLED && newVersion.whetherNeedUpdate(currentVersion, skipVersion)) {
                    item(span = { GridItemSpan(maxLineSpan) }) {
                        Banner(
                            modifier = Modifier.zIndex(1f),
                            title = stringResource(R.string.get_new_updates),
                            desc = stringResource(R.string.get_new_updates_desc, newVersion.toString()),
                            icon = Icons.Outlined.Lightbulb,
                            action = {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = stringResource(R.string.close),
                                )
                            },
                        ) {
                            updateViewModel.showDialog()
                        }
                    }
                }
                itemsIndexed(entries) { index, entry ->
                    SettingsCategoryTile(
                        index = index,
                        title = entry.title,
                        desc = entry.desc,
                        icon = entry.icon,
                        onClick = entry.onClick,
                    )
                }
                item(span = { GridItemSpan(maxLineSpan) }) {
                    Column {
                        Spacer(modifier = Modifier.height(24.dp))
                        Spacer(modifier = Modifier.windowInsetsBottomHeight(WindowInsets.navigationBars))
                    }
                }
            }
        }
    )

    UpdateDialog()
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun SettingsCategoryTile(
    index: Int,
    title: String,
    desc: String,
    icon: ImageVector,
    onClick: () -> Unit,
) {
    val view = LocalView.current
    val c = MaterialTheme.colorScheme
    val (container, content) =
        when (index.mod(3)) {
            0 -> c.primaryContainer to c.onPrimaryContainer
            1 -> c.primary to c.onPrimary
            else -> c.secondary to c.onSecondary
        }
    val shape =
        listOf(
                MaterialShapes.Cookie9Sided,
                MaterialShapes.Clover4Leaf,
                MaterialShapes.Sunny,
                MaterialShapes.Pentagon,
                MaterialShapes.Cookie6Sided,
                MaterialShapes.Gem,
            )[index.mod(6)]
            .toShape()
    val interaction = remember { MutableInteractionSource() }
    Column(
        modifier =
            Modifier.fillMaxWidth()
                .aspectRatio(0.92f)
                .clip(rememberPressShape(interaction, rest = CardRadius, pressed = PressedRadius))
                .background(container)
                .clickable(interactionSource = interaction, indication = ripple()) {
                    view.playSoundEffect(SoundEffectConstants.CLICK)
                    onClick()
                }
                .padding(18.dp)
    ) {
        Box(
            modifier = Modifier.size(56.dp).background(content, shape),
            contentAlignment = Alignment.Center,
        ) {
            Icon(imageVector = icon, contentDescription = null, tint = container)
        }
        Spacer(Modifier.weight(1f))
        Text(
            text = title,
            style = PanelTitleStyle,
            color = content,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = desc,
            style = MaterialTheme.typography.bodySmall,
            color = content.copy(alpha = 0.8f),
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
    }
}
