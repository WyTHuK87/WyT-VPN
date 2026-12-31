package com.www.wythuk.domain.model

import com.www.wythuk.domain.enums.TunnelMode

data class GeneralSettings(
    val id: Int = 0,
    val tunnelMode: TunnelMode = TunnelMode.fromValue(0),
    val isMultiTunnelEnabled: Boolean = false,
    val isGlobalSplitTunnelEnabled: Boolean = true,
    val isGlobalAmneziaEnabled: Boolean = false,
    val strictSplitTunnelEnabled: Boolean = true,
    val tunnelScriptingEnabled: Boolean = false,
    val packetTtl: Int? = null,
)
