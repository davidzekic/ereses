package me.ash.reader.ui.page.home.feeds.accounts

import me.ash.reader.ui.theme.groupShape
import me.ash.reader.ui.theme.GroupPlace
import me.ash.reader.ui.theme.GroupGap
import me.ash.reader.ui.theme.CardShape
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.selection.selectable
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.IconButton
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import me.ash.reader.ui.component.base.DialogButton
import me.ash.reader.ui.theme.SmoothCornerShape
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.People
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import me.ash.reader.R
import me.ash.reader.domain.model.account.Account
import me.ash.reader.ui.component.base.RYDialog

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun AccountsTab(
    modifier: Modifier = Modifier,
    visible: Boolean = false,
    currentAccountId: Int?,
    accounts: List<Account>,
    onAccountSwitch: (Account) -> Unit = {},
    onClickSettings: () -> Unit = {},
    onClickAdd: () -> Unit = {},
    onClickManage: () -> Unit = {},
    onDismissRequest: () -> Unit = {},
) {
    val context = LocalContext.current
    RYDialog(
        modifier = modifier,
        visible = visible,
        onDismissRequest = onDismissRequest,
        icon = { Icon(imageVector = Icons.Outlined.People, contentDescription = null) },
        title = { Text(text = stringResource(R.string.accounts)) },
        text = {
            Column(
                modifier =
                    Modifier.clip(CardShape).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(GroupGap),
            ) {
                accounts.forEach { account ->
                    val selected = account.id == currentAccountId
                    AccountRow(
                        account = account,
                        type = account.type.toDesc(context),
                        selected = selected,
                        onClick = { if (selected) onDismissRequest() else onAccountSwitch(account) },
                        onSettings = onClickSettings,
                    )
                }
            }
        },
        confirmButton = {
            DialogButton(onClick = onClickAdd) { Text(stringResource(R.string.add)) }
        },
        dismissButton = {
            DialogButton(onClick = onClickManage) { Text(stringResource(R.string.manage)) }
        },
    )
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun AccountRow(
    account: Account,
    type: String,
    selected: Boolean,
    onClick: () -> Unit,
    onSettings: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val content = if (selected) colors.onPrimary else colors.onSurface
    Row(
        modifier =
            Modifier.fillMaxWidth()
                .clip(groupShape(GroupPlace.Inner))
                .background(if (selected) colors.primary else colors.surfaceContainerLowest)
                .selectable(selected = selected, onClick = onClick)
                .heightIn(min = 72.dp)
                .padding(horizontal = 12.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier =
                Modifier.size(48.dp)
                    .clip(CircleShape)
                    .background(if (selected) colors.primaryContainer else colors.surfaceContainer),
            contentAlignment = Alignment.Center,
        ) {
            AccountIcon(
                account = account,
                tint = if (selected) colors.onPrimaryContainer else colors.onSurfaceVariant,
            )
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = account.name,
                style = MaterialTheme.typography.titleMedium,
                color = content,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = type,
                style = MaterialTheme.typography.bodySmall,
                color = content.copy(alpha = 0.8f),
                maxLines = 1,
            )
        }
        if (selected) {
            IconButton(onClick = onSettings) {
                Icon(
                    imageVector = Icons.Outlined.Settings,
                    contentDescription = stringResource(R.string.settings),
                    tint = content,
                )
            }
        }
    }
}

@Composable
private fun AccountIcon(account: Account, tint: Color) {
    val icon = account.type.toIcon()
    val modifier = Modifier.size(24.dp)
    if (icon is ImageVector) {
        Icon(icon, contentDescription = null, modifier = modifier, tint = tint)
    } else if (icon is Painter) {
        Icon(icon, contentDescription = null, modifier = modifier, tint = tint)
    }
}
