package com.www.wythuk.domain.model

import com.www.wythuk.domain.enums.WifiDetectionMethod
import com.www.wythuk.domain.enums.WifiStopDelay

data class AutoTunnelSettings(
    val id: Int = 0,
    val isAutoTunnelEnabled: Boolean = false,
    val isTunnelOnMobileDataEnabled: Boolean = false,
    val trustedNetworkSSIDs: List<String> = emptyList(),
    val isTunnelOnEthernetEnabled: Boolean = false,
    val isTunnelOnWifiEnabled: Boolean = false,
    val isWildcardsEnabled: Boolean = false,
    val isStopOnNoInternetEnabled: Boolean = false,
    val isTunnelOnUnsecureEnabled: Boolean = false,
    val wifiDetectionMethod: WifiDetectionMethod = WifiDetectionMethod.fromValue(0),
    val startOnBoot: Boolean = false,
    val disableTunnelOnCaptivePortal: Boolean = true,
    val trustedNetworkBSSIDs: List<String> = emptyList(),
    val isWifiWithoutInternetAsMobileEnabled: Boolean = true,
    val isAndroidAutoSettleEnabled: Boolean = true,
    val wifiStopDelaySec: Int = WifiStopDelay.DEFAULT.seconds,
    val isRespectOtherVpnEnabled: Boolean = false,
    val isTunnelFallbackEnabled: Boolean = true,
)
