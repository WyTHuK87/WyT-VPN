package com.www.wythuk.ui.state

import com.www.wythuk.R
import com.www.wythuk.core.lock.AppLockState
import com.www.wythuk.core.lock.LockConfirmation
import com.www.wythuk.domain.enums.TunnelMode
import com.www.wythuk.domain.model.DisplaySettings

data class GlobalAppUiState(
    val isAppLoaded: Boolean = false,
    val appLock: AppLockState = AppLockState(),
    val lockConfirmation: LockConfirmation? = null,
    val tunnelMode: TunnelMode = TunnelMode.VPN,
    val killSwitchEnabled: Boolean = false,
    val shouldShowDonationSnackbar: Boolean = false,
    val isDesktopPromptShown: Boolean = false,
    val isLocationDisclosureShown: Boolean = false,
    val isBatteryOptimizationShown: Boolean = false,
    val isAutoTunnelActive: Boolean = false,
    val tunnelNames: Map<Int, String> = emptyMap(),
    val anyTunnelStopsWhenUnreachable: Boolean = false,
    val selectedTunnelCount: Int = 0,
    val canMoveToGroup: Boolean = false,
    val isReorderMode: Boolean = false,
    val reorderScopeTitle: String? = null,
    val hasGroups: Boolean = false,
    val canReorder: Boolean = false,
    val hasActiveTunnel: Boolean = false,
    val alreadyDonated: Boolean = false,
    val isPinVerified: Boolean = false,
    val pendingWgImportUrl: String? = null,
    val isScreenRecordingProtectionEnabled: Boolean = false,
    val display: DisplaySettings = DisplaySettings(),
) {
    /**
     * Tunnels get their own VPN interface, so per-app and per-tunnel VPN settings apply. Behind the
     * kill switch they share its interface instead.
     */
    val nativeVpn: Boolean
        get() = tunnelMode == TunnelMode.VPN && !killSwitchEnabled

    /** Why VPN only settings are saved but not applied, or null when they apply. */
    val vpnOnlyInactiveReason: Int?
        get() =
            when {
                nativeVpn -> null
                tunnelMode == TunnelMode.PROXY -> R.string.not_applied_in_proxy_mode
                else -> R.string.not_applied_with_kill_switch
            }
}
