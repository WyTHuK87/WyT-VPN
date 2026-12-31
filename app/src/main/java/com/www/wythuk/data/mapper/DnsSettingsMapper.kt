package com.www.wythuk.data.mapper

import com.www.wythuk.data.entity.DnsSettings as Entity
import com.www.wythuk.domain.model.DnsSettings as Domain

fun Entity.toDomain(): Domain =
    Domain(
        id = id,
        bootstrapDnsProtocol = bootstrapDnsProtocol,
        bootstrapDnsEndpoint = bootstrapDnsEndpoint,
        isGlobalTunnelConfigDnsEnabled = isGlobalTunnelConfigDnsEnabled,
        tunnelDnsMode = tunnelDnsMode,
        tunnelDnsProtocol = tunnelDnsProtocol,
        tunnelDnsEndpoint = tunnelDnsEndpoint,
        useTunnelDnsServersInSplit = useTunnelDnsServersInSplit,
        localSuffixes = localSuffixes,
        transitDnsPolicy = transitDnsPolicy,
        splitSuffixTarget = splitSuffixTarget,
    )

fun Domain.toEntity(): Entity =
    Entity(
        id = id,
        bootstrapDnsProtocol = bootstrapDnsProtocol,
        bootstrapDnsEndpoint = bootstrapDnsEndpoint,
        isGlobalTunnelConfigDnsEnabled = isGlobalTunnelConfigDnsEnabled,
        tunnelDnsMode = tunnelDnsMode,
        tunnelDnsProtocol = tunnelDnsProtocol,
        useTunnelDnsServersInSplit = useTunnelDnsServersInSplit,
        tunnelDnsEndpoint = tunnelDnsEndpoint,
        localSuffixes = localSuffixes,
        transitDnsPolicy = transitDnsPolicy,
        splitSuffixTarget = splitSuffixTarget,
    )
