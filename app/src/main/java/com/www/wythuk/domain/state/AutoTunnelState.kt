package com.www.wythuk.domain.state

import com.www.wythuk.domain.enums.TunnelMode
import com.www.wythuk.domain.model.AutoTunnelSettings
import com.www.wythuk.domain.model.TunnelConfig

data class AutoTunnelState(
    val networkState: NetworkState = NetworkState(),
    val settings: AutoTunnelSettings = AutoTunnelSettings(),
    val tunnelMode: TunnelMode = TunnelMode.VPN,
    val tunnels: List<TunnelConfig> = emptyList(),
    // Debounced separately from networkState.activeNetwork's raw captive-portal capability.
    // Android's captive portal can flap on flaky networks, so this only reports
    // false once the raw signal has held false for a certain duration.
    val confirmedCaptivePortal: Boolean = false,
    // Debounced separately from networkState.hasUsableNetwork. Android's connectivity
    // validation can flap true/false for an extended period during network transitions
    val confirmedHasUsableNetwork: Boolean = false,
    // Another app's VPN is connected, never our own
    val otherVpnActive: Boolean = false,
)
