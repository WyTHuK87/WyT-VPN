package com.www.wythuk.ui.screens.autotunnel

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ViewQuilt
import androidx.compose.material.icons.outlined.RestartAlt
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.www.wythuk.R
import com.www.wythuk.ui.LocalIsAndroidTV
import com.www.wythuk.ui.LocalNavController
import com.www.wythuk.ui.common.button.SurfaceRow
import com.www.wythuk.ui.common.button.ThemedSwitch
import com.www.wythuk.ui.common.text.DescriptionText
import com.www.wythuk.ui.navigation.Route
import com.www.wythuk.ui.screens.settings.TunnelSection
import com.www.wythuk.viewmodel.AutoTunnelViewModel
import org.koin.androidx.compose.koinViewModel
import org.orbitmvi.orbit.compose.collectAsState

@Composable
fun AutoTunnelScreen(viewModel: AutoTunnelViewModel = koinViewModel()) {
    val navController = LocalNavController.current
    val isTv = LocalIsAndroidTV.current
    val uiState by viewModel.collectAsState()

    if (uiState.isLoading) return

    val focusRequester = remember { FocusRequester() }

    LaunchedEffect(Unit) {
        if (isTv) {
            focusRequester.requestFocus()
        }
    }

    Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        SurfaceRow(
            leading = { Icon(Icons.Outlined.RestartAlt, contentDescription = null) },
            title = stringResource(R.string.restart_at_boot),
            trailing = {
                ThemedSwitch(
                    checked = uiState.autoTunnelSettings.startOnBoot,
                    onClick = { viewModel.setStartAtBoot(it) },
                )
            },
            description = { DescriptionText(stringResource(R.string.start_on_boot_desc)) },
            onClick = { viewModel.setStartAtBoot(!uiState.autoTunnelSettings.startOnBoot) },
            modifier = Modifier.focusRequester(focusRequester),
        )
        SurfaceRow(
            leading = {
                Icon(Icons.AutoMirrored.Outlined.ViewQuilt, contentDescription = null)
            },
            title = stringResource(R.string.appearance),
            onClick = { navController.push(Route.Appearance) },
        )
        WarpRepairRow()
        Column(modifier = Modifier.padding(vertical = 16.dp)) { TunnelSection() }
        Text(
            text = "by WyTHuK",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
        )
    }
}
