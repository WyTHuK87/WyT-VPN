package com.www.wythuk.domain.repository

import com.www.wythuk.domain.model.AutoTunnelSettings
import kotlinx.coroutines.flow.Flow

interface AutoTunnelSettingsRepository {
    suspend fun upsert(autoTunnelSettings: AutoTunnelSettings)

    val flow: Flow<AutoTunnelSettings>

    suspend fun getAutoTunnelSettings(): AutoTunnelSettings

    suspend fun updateAutoTunnelEnabled(enabled: Boolean)

    suspend fun updateDisableOnCaptivePortal(enabled: Boolean)

    suspend fun updateWifiWithoutInternetAsMobile(enabled: Boolean)

    suspend fun updateAndroidAutoSettle(enabled: Boolean)

    suspend fun updateRespectOtherVpn(enabled: Boolean)

    suspend fun updateTunnelFallback(enabled: Boolean)

    suspend fun updateWifiStopDelay(seconds: Int)
}
