package com.www.wythuk.ui.state

import com.www.wythuk.domain.model.DisplaySettings
import com.www.wythuk.domain.model.GeneralSettings
import com.www.wythuk.domain.model.IntegrationSettings
import com.www.wythuk.domain.model.MonitoringSettings
import com.www.wythuk.domain.model.NotificationSettings
import com.www.wythuk.domain.model.TunnelConfig

data class SettingUiState(
    val settings: GeneralSettings = GeneralSettings(),
    val display: DisplaySettings = DisplaySettings(),
    val notifications: NotificationSettings = NotificationSettings(),
    val integrations: IntegrationSettings = IntegrationSettings(),
    val monitoring: MonitoringSettings = MonitoringSettings(),
    val isLoading: Boolean = true,
    val globalTunnelConfig: TunnelConfig? = null,
    val tunnels: List<TunnelConfig> = emptyList(),
    val tunnelActive: Boolean = false,
) {
    val remoteKey: String?
        get() = integrations.remoteKey

    val isRemoteEnabled: Boolean
        get() = integrations.isRemoteControlEnabled
}
