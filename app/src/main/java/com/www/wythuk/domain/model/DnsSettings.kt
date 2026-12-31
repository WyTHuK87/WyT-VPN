package com.www.wythuk.domain.model

import com.www.wythuk.domain.enums.BootstrapDnsProtocol
import com.www.wythuk.domain.enums.SplitDnsSuffixTarget
import com.www.wythuk.domain.enums.TransitDnsPolicy
import com.www.wythuk.domain.enums.TunnelDnsMode
import com.www.wythuk.domain.enums.TunnelDnsProtocol

data class DnsSettings(
    val id: Int = 0,
    val bootstrapDnsProtocol: BootstrapDnsProtocol = BootstrapDnsProtocol.fromValue(0),
    val bootstrapDnsEndpoint: String? = null,
    val isGlobalTunnelConfigDnsEnabled: Boolean = false,
    val tunnelDnsMode: TunnelDnsMode = TunnelDnsMode.Off,
    val tunnelDnsProtocol: TunnelDnsProtocol = TunnelDnsProtocol.Doh,
    val tunnelDnsEndpoint: String? = null,
    val useTunnelDnsServersInSplit: Boolean = true,
    val localSuffixes: String? = null,
    val transitDnsPolicy: TransitDnsPolicy = TransitDnsPolicy.Redirect,
    val splitSuffixTarget: SplitDnsSuffixTarget = SplitDnsSuffixTarget.System,
)
