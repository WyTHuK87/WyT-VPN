package com.www.wythuk.ui.screens.tunnels.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.wgtunnel.backend.state.ActiveTunnel
import com.www.wythuk.R
import com.www.wythuk.domain.model.DisplaySettings
import com.www.wythuk.util.extensions.statusText
import com.www.wythuk.util.extensions.uptimeText

@Composable
fun TunnelOverviewSection(activeTunnel: ActiveTunnel, now: Long, display: DisplaySettings) {
    val context = LocalContext.current
    val style = MaterialTheme.typography.bodySmall
    val color = MaterialTheme.colorScheme.outline

    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        if (display.showStatus) {
            Text(text = activeTunnel.statusText(context), style = style, color = color)
        }
        if (display.showUptime) {
            activeTunnel.uptimeText(context, now)?.let {
                Text(text = it, style = style, color = color)
            }
        }
        if (display.showRestoreCount && activeTunnel.recoveryAttempts > 0) {
            Text(
                text =
                    stringResource(
                        R.string.recovery_attempts_template,
                        activeTunnel.recoveryAttempts,
                    ),
                style = style,
                color = color,
            )
        }
    }
}
