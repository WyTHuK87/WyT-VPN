package com.www.wythuk.ui.screens.settings.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.CallSplit
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.res.stringResource
import com.www.wythuk.R
import com.www.wythuk.ui.LocalNavController
import com.www.wythuk.ui.common.button.SurfaceRow
import com.www.wythuk.ui.common.text.DescriptionText
import com.www.wythuk.ui.navigation.Route
import com.www.wythuk.ui.screens.tunnels.splittunnel.components.splitAppsLabel
import com.www.wythuk.ui.state.splitAppListSummary
import com.www.wythuk.viewmodel.SettingsViewModel
import com.www.wythuk.viewmodel.SharedAppViewModel
import org.orbitmvi.orbit.compose.collectAsState

/** Opens the app list shared by all tunnels, which is always in use. */
@Composable
fun GlobalSplitRow(viewModel: SettingsViewModel, sharedViewModel: SharedAppViewModel) {
    val navController = LocalNavController.current
    val sharedUiState by sharedViewModel.collectAsState()
    val uiState by viewModel.collectAsState()

    val globalQuickConfig = uiState.globalTunnelConfig?.quickConfig
    val globalSummary =
        remember(globalQuickConfig) {
            val iface = uiState.globalTunnelConfig?.getConfig()?.`interface`
            splitAppListSummary(
                includedCount = iface?.allIncludedApps?.size ?: 0,
                excludedCount = iface?.allExcludedApps?.size ?: 0,
                emptyMeansAllTunneled = true,
            )
        }

    SurfaceRow(
        leading = { Icon(Icons.AutoMirrored.Outlined.CallSplit, contentDescription = null) },
        title = stringResource(R.string.split_tunneling),
        description = { globalSummary?.let { DescriptionText(splitAppsLabel(it)) } },
        inactiveReason = sharedUiState.vpnOnlyInactiveReason?.let { stringResource(it) },
        onClick = {
            uiState.globalTunnelConfig?.let {
                navController.push(Route.SplitTunnelGlobal(id = it.id))
            }
        },
    )
}
