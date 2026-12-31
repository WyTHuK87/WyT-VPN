package com.www.wythuk.ui.screens.settings.tgproxy

import android.content.ActivityNotFoundException
import android.content.Intent
import android.widget.Toast
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Launch
import androidx.compose.material.icons.automirrored.outlined.Send
import androidx.compose.material.icons.outlined.PowerSettingsNew
import androidx.compose.material.icons.outlined.Key
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import com.www.wythuk.R
import com.www.wythuk.tgproxy.TgProxyService
import com.www.wythuk.ui.common.button.SurfaceRow
import com.www.wythuk.ui.common.button.ThemedSwitch
import com.www.wythuk.ui.common.dialog.InfoDialog
import com.www.wythuk.ui.common.text.DescriptionText
import com.www.wythuk.ui.common.textbox.ConfigurationTextBox

@Composable
fun TgProxyScreen() {
    val context = LocalContext.current
    val running by TgProxyService.isRunning.collectAsState()
    var portText by rememberSaveable { mutableStateOf(TgProxyService.port(context).toString()) }
    val port = portText.toIntOrNull()?.takeIf { it in TgProxyService.PORTS }
    val canToggle = running || port != null
    var showNewKeyDialog by rememberSaveable { mutableStateOf(false) }

    if (showNewKeyDialog) {
        InfoDialog(
            onAttest = {
                TgProxyService.resetSecret(context)
                showNewKeyDialog = false
                Toast.makeText(context, R.string.tg_proxy_new_key_done, Toast.LENGTH_LONG).show()
            },
            onDismiss = { showNewKeyDialog = false },
            title = stringResource(R.string.tg_proxy_new_key),
            body = { Text(stringResource(R.string.tg_proxy_new_key_confirm)) },
            confirmText = stringResource(R.string.tg_proxy_new_key_create),
        )
    }

    fun toggle() {
        val intent = Intent(context, TgProxyService::class.java)
        if (running) context.stopService(intent) else context.startForegroundService(intent)
    }

    fun openTelegram() {
        val uri = TgProxyService.config(context).buildTgProxyUri().toUri()
        try {
            context.startActivity(Intent(Intent.ACTION_VIEW, uri))
        } catch (_: ActivityNotFoundException) {
            Toast.makeText(context, R.string.tg_proxy_no_telegram, Toast.LENGTH_LONG).show()
        }
    }

    Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        SurfaceRow(
            leading = { Icon(Icons.Outlined.PowerSettingsNew, contentDescription = null) },
            title =
                stringResource(
                    if (running) R.string.tg_proxy_stop else R.string.tg_proxy_start,
                ),
            description = { DescriptionText(stringResource(R.string.tg_proxy_desc)) },
            trailing = {
                ThemedSwitch(checked = running, onClick = { if (canToggle) toggle() })
            },
            enabled = canToggle,
            onClick = { toggle() },
        )
        ConfigurationTextBox(
            value = portText,
            label = stringResource(R.string.tg_proxy_port),
            hint = stringResource(R.string.tg_proxy_port_hint),
            onValueChange = { input ->
                portText = input.filter(Char::isDigit).take(5)
                portText
                    .toIntOrNull()
                    ?.takeIf { it in TgProxyService.PORTS }
                    ?.let { TgProxyService.setPort(context, it) }
            },
            supportingText = {
                DescriptionText(stringResource(R.string.tg_proxy_port_hint))
            },
            isError = port == null,
            // A running proxy keeps its port until it is stopped
            enabled = !running,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
        )
        SurfaceRow(
            leading = { Icon(Icons.AutoMirrored.Outlined.Send, contentDescription = null) },
            title = stringResource(R.string.tg_proxy_connect),
            trailing = { Icon(Icons.AutoMirrored.Outlined.Launch, contentDescription = null) },
            enabled = running,
            onClick = { openTelegram() },
        )
        SurfaceRow(
            leading = { Icon(Icons.Outlined.Key, contentDescription = null) },
            title = stringResource(R.string.tg_proxy_new_key),
            description = {
                DescriptionText(stringResource(R.string.tg_proxy_new_key_desc))
            },
            // A running proxy keeps its secret until it is stopped
            enabled = !running,
            onClick = { showNewKeyDialog = true },
        )
    }
}
