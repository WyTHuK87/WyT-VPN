package com.www.wythuk.util.extensions

import com.wgtunnel.backend.model.dns.TunnelDnsConfig
import com.wgtunnel.backend.model.dns.TunnelDnsSettings
import com.wgtunnel.backend.model.dns.toTunnelDnsConfig
import com.wgtunnel.parser.Config
import com.wgtunnel.parser.ConfigParseException
import com.wgtunnel.parser.InterfaceSection
import com.www.wythuk.R
import com.www.wythuk.domain.model.DnsSettings
import com.www.wythuk.util.NumberUtils
import com.www.wythuk.util.StringValue

fun ConfigParseException.asStringValue(): StringValue {
    return StringValue.StringResource(
        R.string.config_error_template,
        this.errorType.name,
        this.field,
    )
}

fun Config.defaultName(): String {
    return this.peers[0].host ?: NumberUtils.generateRandomTunnelName()
}

fun InterfaceSection.isAmneziaEnabled(): Boolean {
    return listOfNotNull(
            jC?.toString(),
            jMin?.toString(),
            jMax?.toString(),
            s1?.toString(),
            s2?.toString(),
            s3?.toString(),
            s4?.toString(),
            h1,
            h2,
            h3,
            h4,
            i1,
            i2,
            i3,
            i4,
            i5,
            headerProtectionKey,
            contentPaddingAddition,
            rekeyAfterTime,
            rekeyTimeout,
            rejectAfterTime,
            keepaliveTimeout,
            maxHandshakeAttempts,
        )
        .any { it.isNotBlank() }
}

fun DnsSettings.toTunnelDnsConfigOrNull(config: Config): TunnelDnsConfig? =
    TunnelDnsSettings(
            mode = tunnelDnsMode.toCore(),
            protocol = tunnelDnsProtocol.toCore(),
            endpoint = tunnelDnsEndpoint,
            useTunnelDnsServersInSplit = useTunnelDnsServersInSplit,
            localSuffixes = localSuffixes,
            foreignDnsPolicy = transitDnsPolicy.toCore(),
            splitMode = splitSuffixTarget.toCore(),
        )
        .toTunnelDnsConfig(config)
