package me.ash.reader.ui.page.settings.accounts.addition

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Column
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material3.TextButton
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import android.app.Activity
import android.security.KeyChain
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Key
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import kotlinx.coroutines.launch
import me.ash.reader.R
import me.ash.reader.ui.ext.findActivity
import me.ash.reader.ui.ext.showToastSuspend

@Composable
fun CertificateSelector(
    value: String,
    modifier: Modifier = Modifier,
    onValueChange: (String) -> Unit,
) {
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    OutlinedTextField(
        shape = me.ash.reader.ui.component.base.RYFieldShape,
        colors = me.ash.reader.ui.component.base.outlinedFieldColors(),
        value = value,
        onValueChange = {},
        readOnly = true,
        trailingIcon = {
            IconButton(onClick = {
                KeyChain.choosePrivateKeyAlias(
                    context.findActivity() ?: context as Activity,
                    { alias ->
                        if (alias == null) {
                            scope.launch {
                                context.showToastSuspend("No client certificate found")
                            }
                        } else {
                            onValueChange(alias)
                        }
                    },
                    null,
                    null,
                    null,
                    null
                )
            }) {
                Icon(
                    imageVector = Icons.Default.Key,
                    contentDescription = null,
                )
            }
        },
        placeholder = {
            Text(stringResource(R.string.client_certificate))
        }, modifier = modifier
            .fillMaxWidth()
    )
}
/** Rarely needed settings, folded away until asked for. */
@Composable
fun AdvancedSection(content: @Composable () -> Unit) {
    var expanded by rememberSaveable { mutableStateOf(false) }
    Column {
        TextButton(onClick = { expanded = !expanded }) {
            Text(stringResource(R.string.advanced_options))
            Icon(
                imageVector =
                    if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                contentDescription = null,
            )
        }
        AnimatedVisibility(visible = expanded) { content() }
    }
}
