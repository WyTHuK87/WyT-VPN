package com.www.wythuk.ui.state

import com.zaneschepke.networkmonitor.ConnectivityState
import com.www.wythuk.domain.model.AutoTunnelSettings
import com.www.wythuk.domain.model.TunnelConfig

data class AutoTunnelUiState(
    val connectivityState: ConnectivityState? = null,
    val autoTunnelActive: Boolean = false,
    val autoTunnelSettings: AutoTunnelSettings = AutoTunnelSettings(),
    val isBatteryOptimizationShown: Boolean = false,
    val isLocationDisclosureShown: Boolean = false,
    val tunnels: List<TunnelConfig> = emptyList(),
    val isLoading: Boolean = true,
)
